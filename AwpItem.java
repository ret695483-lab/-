package com.dr1xx.cs2awp.item;

import com.dr1xx.cs2awp.AwpConfig;
import com.dr1xx.cs2awp.Cs2Awp;
import com.dr1xx.cs2awp.server.AwpShooter;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class AwpItem extends Item {
    public static final String TAG_AMMO = "Ammo";
    public static final String TAG_RELOAD_END = "ReloadEnd";
    public static final String TAG_BOLT_AT = "BoltAt";

    public AwpItem(Properties properties) {
        super(properties);
    }

    public static int magazineSize() {
        return AwpConfig.COMMON.magazineSize.get();
    }

    /** A stack without the Ammo tag counts as a full magazine. */
    public static int getAmmo(ItemStack stack) {
        int max = magazineSize();
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_AMMO, Tag.TAG_INT)) {
            return max;
        }
        return Mth.clamp(tag.getInt(TAG_AMMO), 0, max);
    }

    public static void setAmmo(ItemStack stack, int ammo) {
        stack.getOrCreateTag().putInt(TAG_AMMO, Math.max(0, ammo));
    }

    public static boolean isReloading(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_RELOAD_END, Tag.TAG_LONG);
    }

    public static int countReserve(Player player) {
        Item ammo = Cs2Awp.AWP_AMMO.get();
        Inventory inv = player.getInventory();
        int total = 0;
        for (List<ItemStack> list : List.of(inv.items, inv.offhand)) {
            for (ItemStack s : list) {
                if (s.is(ammo)) {
                    total += s.getCount();
                }
            }
        }
        return total;
    }

    /** Removes up to {@code wanted} ammo items. Returns how many were actually removed. */
    public static int takeReserve(Player player, int wanted) {
        Item ammo = Cs2Awp.AWP_AMMO.get();
        Inventory inv = player.getInventory();
        int left = wanted;
        for (List<ItemStack> list : List.of(inv.items, inv.offhand)) {
            for (ItemStack s : list) {
                if (left <= 0) {
                    break;
                }
                if (s.is(ammo)) {
                    int n = Math.min(left, s.getCount());
                    s.shrink(n);
                    left -= n;
                }
            }
        }
        return wanted - left;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        boolean held = player.getMainHandItem() == stack;
        long now = level.getGameTime();

        if (tag.contains(TAG_RELOAD_END, Tag.TAG_LONG)) {
            if (!held) {
                tag.remove(TAG_RELOAD_END);
            } else if (now >= tag.getLong(TAG_RELOAD_END)) {
                AwpShooter.finishReload(player, stack);
            }
        }
        if (tag.contains(TAG_BOLT_AT, Tag.TAG_LONG)) {
            if (!held) {
                tag.remove(TAG_BOLT_AT);
            } else if (now >= tag.getLong(TAG_BOLT_AT)) {
                tag.remove(TAG_BOLT_AT);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.7F, 1.7F);
            }
        }
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getAmmo(stack) / (float) magazineSize());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return isReloading(stack) ? 0xFFAA00 : 0x55AAFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cs2awp.awp.ammo", getAmmo(stack), magazineSize())
                .withStyle(ChatFormatting.GRAY));
        if (isReloading(stack)) {
            tooltip.add(Component.translatable("tooltip.cs2awp.awp.reloading").withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.translatable("tooltip.cs2awp.awp.controls").withStyle(ChatFormatting.DARK_GRAY));
    }
}
