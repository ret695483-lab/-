package com.dr1xx.cs2awp.server;

import com.dr1xx.cs2awp.AwpConfig;
import com.dr1xx.cs2awp.Cs2Awp;
import com.dr1xx.cs2awp.ballistics.Ballistics;
import com.dr1xx.cs2awp.item.AwpItem;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

/** Server-authoritative fire and reload logic. */
public final class AwpShooter {
    private static final ResourceKey<DamageType> AWP_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(Cs2Awp.MOD_ID, "awp"));

    private static final double TRAIL_START = 3.0D;
    private static final double TRAIL_SPACING = 2.0D;
    private static final int TRAIL_MAX = 64;
    private static final int BOLT_DELAY_TICKS = 14;

    private AwpShooter() {
    }

    private record EntityHit(Entity entity, Vec3 position) {
    }

    public static void fire(ServerPlayer player, int scopeLevelRaw, float speedRaw) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof AwpItem awp)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(awp) || AwpItem.isReloading(stack)) {
            return;
        }
        int ammo = AwpItem.getAmmo(stack);
        if (ammo <= 0) {
            return;
        }

        ServerLevel level = player.serverLevel();
        AwpConfig.Common cfg = AwpConfig.COMMON;

        int scopeLevel = Mth.clamp(scopeLevelRaw, 0, 2);
        double speed = Float.isFinite(speedRaw) ? Mth.clamp(speedRaw, 0.0F, 2.0F) : 0.0D;
        double spread = Ballistics.spreadDegrees(scopeLevel, speed, player.onGround(),
                cfg.unscopedSpread.get(), cfg.movingSpread.get(), cfg.airborneSpread.get(),
                cfg.movingSpeedThreshold.get());

        Vec3 eye = player.getEyePosition();
        Vec3 dir = Ballistics.applySpread(player.getLookAngle(), spread, player.getRandom());
        Vec3 farEnd = eye.add(dir.scale(cfg.maxRange.get()));

        BlockHitResult blockHit = level.clip(
                new ClipContext(eye, farEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = blockHit.getType() == HitResult.Type.MISS ? farEnd : blockHit.getLocation();
        EntityHit entityHit = traceEntities(level, player, eye, stop);
        Vec3 impact = entityHit != null ? entityHit.position() : stop;

        boolean hurt = false;
        Ballistics.HitZone zone = null;
        if (entityHit != null) {
            Entity target = entityHit.entity();
            AABB box = target.getBoundingBox();
            zone = Ballistics.classifyZone(entityHit.position().y, box.minY, box.maxY);
            double multiplier = switch (zone) {
                case HEAD -> cfg.headMultiplier.get().doubleValue();
                case LEG -> cfg.legMultiplier.get().doubleValue();
                case BODY -> 1.0D;
            };
            float damage = (float) (cfg.bodyDamage.get() * multiplier);
            hurt = target.hurt(awpDamageSource(level, player), damage);
        }

        AwpItem.setAmmo(stack, ammo - 1);
        stack.getOrCreateTag().putLong(AwpItem.TAG_BOLT_AT, level.getGameTime() + BOLT_DELAY_TICKS);
        player.getCooldowns().addCooldown(awp, cfg.fireCooldownTicks.get());

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 1.9F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.6F);
        spawnTrail(level, eye, dir, impact);

        if (hurt && zone != null) {
            player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F,
                    zone == Ballistics.HitZone.HEAD ? 0.6F : 1.2F);
        }
    }

    public static void startReload(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof AwpItem) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (AwpItem.isReloading(stack) || AwpItem.getAmmo(stack) >= AwpItem.magazineSize()) {
            return;
        }
        boolean creative = player.getAbilities().instabuild;
        if (!creative && AwpItem.countReserve(player) <= 0) {
            return;
        }
        ServerLevel level = player.serverLevel();
        stack.getOrCreateTag().putLong(AwpItem.TAG_RELOAD_END,
                level.getGameTime() + AwpConfig.COMMON.reloadTicks.get());
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CROSSBOW_LOADING_START, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    /** Called from AwpItem.inventoryTick when the reload timer has elapsed. */
    public static void finishReload(ServerPlayer player, ItemStack stack) {
        stack.getOrCreateTag().remove(AwpItem.TAG_RELOAD_END);
        int current = AwpItem.getAmmo(stack);
        int missing = AwpItem.magazineSize() - current;
        int taken = player.getAbilities().instabuild ? missing : AwpItem.takeReserve(player, missing);
        AwpItem.setAmmo(stack, current + taken);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CROSSBOW_LOADING_END, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    @Nullable
    private static EntityHit traceEntities(ServerLevel level, ServerPlayer shooter, Vec3 from, Vec3 to) {
        AABB search = new AABB(from, to).inflate(1.0D);
        Entity best = null;
        Vec3 bestPos = null;
        double bestDistSqr = Double.MAX_VALUE;
        for (Entity candidate : level.getEntities(shooter, search, AwpShooter::isShootable)) {
            AABB box = candidate.getBoundingBox().inflate(candidate.getPickRadius());
            Optional<Vec3> hit = box.clip(from, to);
            if (hit.isEmpty()) {
                continue;
            }
            double d = from.distanceToSqr(hit.get());
            if (d < bestDistSqr) {
                best = candidate;
                bestPos = hit.get();
                bestDistSqr = d;
            }
        }
        return best == null ? null : new EntityHit(best, bestPos);
    }

    private static boolean isShootable(Entity e) {
        return e.isAlive() && e.isPickable() && !e.isSpectator()
                && (e instanceof LivingEntity || e instanceof PartEntity<?>);
    }

    private static DamageSource awpDamageSource(ServerLevel level, ServerPlayer shooter) {
        return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(AWP_DAMAGE)
                .map(holder -> new DamageSource(holder, shooter, shooter))
                .orElseGet(() -> level.damageSources().playerAttack(shooter));
    }

    private static void spawnTrail(ServerLevel level, Vec3 eye, Vec3 dir, Vec3 impact) {
        double length = eye.distanceTo(impact);
        if (length <= TRAIL_START) {
            return;
        }
        int count = (int) Math.min(TRAIL_MAX, (length - TRAIL_START) / TRAIL_SPACING);
        for (int i = 0; i < count; i++) {
            Vec3 p = eye.add(dir.scale(TRAIL_START + i * TRAIL_SPACING));
            level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
