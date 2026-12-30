package com.dr1xx.cs2awp.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ClientKeys {
    public static final KeyMapping RELOAD = new KeyMapping(
            "key.cs2awp.reload", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R, "key.categories.cs2awp");

    private ClientKeys() {
    }
}
