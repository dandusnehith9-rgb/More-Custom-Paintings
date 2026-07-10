package com.dandusnehith.morepaintings.network;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.network.CreateGiftBoxPacket;
import com.dandusnehith.morepaintings.network.OpenGiftBoxPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class MorePaintingsNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MorePaintingsMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private MorePaintingsNetwork() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        int index = 0;
        CHANNEL.registerMessage(index++, UploadPaintingPacket.class, UploadPaintingPacket::encode, UploadPaintingPacket::decode, UploadPaintingPacket::handle);
        CHANNEL.registerMessage(index++, CreateGiftBoxPacket.class, CreateGiftBoxPacket::encode, CreateGiftBoxPacket::decode, CreateGiftBoxPacket::handle);
        CHANNEL.registerMessage(index++, OpenGiftBoxPacket.class, OpenGiftBoxPacket::encode, OpenGiftBoxPacket::decode, OpenGiftBoxPacket::handle);
        registered = true;
    }

    public static void sendToServer(final Object message) {
        CHANNEL.sendToServer(message);
    }
}
