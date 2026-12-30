package com.dr1xx.cs2awp.client;

import com.dr1xx.cs2awp.item.AwpItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class AwpOverlays {
    private static final int BLACK = 0xFF000000;
    private static final float SCOPE_RADIUS_FRACTION = 0.96F;
    private static final int RETICLE_GAP = 4;

    private AwpOverlays() {
    }

    /** Black frame with a circular opening plus thin reticle lines. Drawn with fills only, no texture. */
    public static void renderScope(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        if (!ScopeState.active()) {
            return;
        }
        int cx = width / 2;
        int cy = height / 2;
        int radius = Math.round(Math.min(width, height) * 0.5F * SCOPE_RADIUS_FRACTION);
        int top = cy - radius;
        int bottom = cy + radius;

        if (top > 0) {
            g.fill(0, 0, width, top, BLACK);
        }
        if (bottom < height) {
            g.fill(0, bottom, width, height, BLACK);
        }
        int yStart = Math.max(0, top);
        int yEnd = Math.min(height, bottom);
        for (int y = yStart; y < yEnd; y++) {
            double dy = (y + 0.5D) - cy;
            double half = Math.sqrt(Math.max(0.0D, (double) radius * radius - dy * dy));
            int x0 = (int) Math.floor(cx - half);
            int x1 = (int) Math.ceil(cx + half);
            if (x0 > 0) {
                g.fill(0, y, x0, y + 1, BLACK);
            }
            if (x1 < width) {
                g.fill(x1, y, width, y + 1, BLACK);
            }
        }

        int left = Math.max(0, cx - radius);
        int right = Math.min(width, cx + radius);
        g.fill(left, cy, cx - RETICLE_GAP, cy + 1, BLACK);
        g.fill(cx + RETICLE_GAP, cy, right, cy + 1, BLACK);
        g.fill(cx, yStart, cx + 1, cy - RETICLE_GAP, BLACK);
        g.fill(cx, cy + RETICLE_GAP, cx + 1, yEnd, BLACK);
    }

    public static void renderAmmoHud(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof AwpItem)) {
            return;
        }
        String text;
        int color;
        if (AwpItem.isReloading(stack)) {
            text = I18n.get("hud.cs2awp.reloading");
            color = 0xFFAA00;
        } else {
            String reserve = player.getAbilities().instabuild ? "\u221E" : Integer.toString(AwpItem.countReserve(player));
            text = AwpItem.getAmmo(stack) + " / " + reserve;
            color = AwpItem.getAmmo(stack) == 0 ? 0xFF5555 : 0xFFFFFF;
        }
        g.drawString(mc.font, text, width - mc.font.width(text) - 8, height - 20, color, true);
    }
}
