package com.example.zombiefirlat.network;

import com.example.zombiefirlat.event.GrabThrowHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class GrabActionPacket {
    // 0 = TUT (Hold), 1 = BIRAK (Release), 2 = FIRLAT (Throw)
    private final int action;
    private final int targetEntityId;

    public GrabActionPacket(int action, int targetEntityId) {
        this.action = action;
        this.targetEntityId = targetEntityId;
    }

    public static void encode(GrabActionPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.action);
        buf.writeInt(msg.targetEntityId);
    }

    public static GrabActionPacket decode(FriendlyByteBuf buf) {
        return new GrabActionPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(GrabActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            if (msg.action == 0) {
                GrabThrowHandler.tryGrabEntity(player, msg.targetEntityId);
            } else if (msg.action == 1) {
                GrabThrowHandler.releaseEntity(player);
            } else if (msg.action == 2) {
                GrabThrowHandler.throwEntity(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
