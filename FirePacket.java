package com.dr1xx.cs2awp.network;

import com.dr1xx.cs2awp.server.AwpShooter;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client to server. Scope level and horizontal speed are client-reported inputs to spread only. */
public record FirePacket(int scopeLevel, float horizontalSpeed) {

    public static void encode(FirePacket msg, FriendlyByteBuf buf) {
        buf.writeByte(msg.scopeLevel);
        buf.writeFloat(msg.horizontalSpeed);
    }

    public static FirePacket decode(FriendlyByteBuf buf) {
        return new FirePacket(buf.readByte(), buf.readFloat());
    }

    public static void handle(FirePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                AwpShooter.fire(player, msg.scopeLevel, msg.horizontalSpeed);
            }
        });
        ctx.setPacketHandled(true);
    }
}
