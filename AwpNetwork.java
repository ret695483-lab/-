package com.dr1xx.cs2awp.network;

import com.dr1xx.cs2awp.Cs2Awp;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class AwpNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Cs2Awp.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private AwpNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, FirePacket.class, FirePacket::encode, FirePacket::decode, FirePacket::handle);
        CHANNEL.registerMessage(id++, ReloadPacket.class, ReloadPacket::encode, ReloadPacket::decode, ReloadPacket::handle);
    }
}
