package com.example.zombiefirlat.network;

import com.example.zombiefirlat.ZombieFirlatMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ZombieFirlatMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(GrabActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(GrabActionPacket::decode)
                .encoder(GrabActionPacket::encode)
                .consumerMainThread(GrabActionPacket::handle)
                .add();
    }
}
