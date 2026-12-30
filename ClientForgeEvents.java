package com.dr1xx.cs2awp.client;

import com.dr1xx.cs2awp.AwpConfig;
import com.dr1xx.cs2awp.Cs2Awp;
import com.dr1xx.cs2awp.item.AwpItem;
import com.dr1xx.cs2awp.network.AwpNetwork;
import com.dr1xx.cs2awp.network.FirePacket;
import com.dr1xx.cs2awp.network.ReloadPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Cs2Awp.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {
    }

    private static boolean isHoldingAwp(Player player) {
        return player.getMainHandItem().getItem() instanceof AwpItem;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        boolean usable = player != null && mc.screen == null && isHoldingAwp(player);

        if (!usable
                || AwpItem.isReloading(player.getMainHandItem())
                || !mc.options.getCameraType().isFirstPerson()) {
            ScopeState.reset();
        }
        while (ClientKeys.RELOAD.consumeClick()) {
            if (usable) {
                ScopeState.reset();
                AwpNetwork.CHANNEL.sendToServer(new ReloadPacket());
            }
        }
    }

    /** LMB fires, RMB cycles the scope. Both are cancelled so vanilla attack/use never runs with the AWP. */
    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND || !isHoldingAwp(player)) {
            return;
        }
        if (event.isAttack()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            clientFire(mc, player);
        } else if (event.isUseItem()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (!AwpItem.isReloading(player.getMainHandItem()) && mc.options.getCameraType().isFirstPerson()) {
                ScopeState.cycle();
                mc.getSoundManager().play(SimpleSoundInstance.forUI(
                        ScopeState.active() ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F));
            }
        }
    }

    private static void clientFire(Minecraft mc, LocalPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (AwpItem.isReloading(stack) || player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }
        if (AwpItem.getAmmo(stack) <= 0) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.DISPENSER_FAIL, 1.6F));
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        float speed = (float) Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        AwpNetwork.CHANNEL.sendToServer(new FirePacket(ScopeState.level(), speed));

        float kick = AwpConfig.CLIENT.recoilPitchDegrees.get().floatValue();
        player.setXRot(Mth.clamp(player.getXRot() - kick, -90.0F, 90.0F));
        player.xRotO = player.getXRot();

        if (AwpConfig.CLIENT.unscopeOnFire.get()) {
            ScopeState.reset();
        }
    }

    /** Scope zoom. Magnification is relative to the player's own FOV setting. */
    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!ScopeState.active() || !event.usedConfiguredFov()) {
            return;
        }
        double half = Math.toRadians(event.getFOV()) / 2.0D;
        event.setFOV(Math.toDegrees(2.0D * Math.atan(Math.tan(half) / ScopeState.magnification())));
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (ScopeState.active()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (ScopeState.active() && event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type()) {
            event.setCanceled(true);
        }
    }
}
