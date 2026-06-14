package com.dandusnehith.morepaintings.network;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.util.PaintingDataHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UploadPaintingPacket {
    private static final int MAX_NAME_LENGTH = 64;

    private final boolean mainHand;
    private final String imageName;
    private final int width;
    private final int height;
    private final byte[] pngData;

    public UploadPaintingPacket(final boolean mainHand, final String imageName, final int width, final int height, final byte[] pngData) {
        this.mainHand = mainHand;
        this.imageName = PaintingDataHelper.sanitizeImageName(imageName);
        this.width = width;
        this.height = height;
        this.pngData = pngData;
    }

    public static void encode(final UploadPaintingPacket message, final FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.mainHand);
        buffer.writeUtf(message.imageName, MAX_NAME_LENGTH);
        buffer.writeVarInt(message.width);
        buffer.writeVarInt(message.height);
        buffer.writeByteArray(message.pngData);
    }

    public static UploadPaintingPacket decode(final FriendlyByteBuf buffer) {
        boolean mainHand = buffer.readBoolean();
        String imageName = buffer.readUtf(MAX_NAME_LENGTH);
        int width = buffer.readVarInt();
        int height = buffer.readVarInt();
        byte[] pngData = buffer.readByteArray();
        return new UploadPaintingPacket(mainHand, imageName, width, height, pngData);
    }

    public static void handle(final UploadPaintingPacket message, final Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            InteractionHand hand = message.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack heldStack = player.getItemInHand(hand);

            if (!heldStack.is(MorePaintingsMod.CUSTOM_PAINTING_ITEM.get())) {
                return;
            }

            if (message.width <= 0 || message.height <= 0) {
                player.displayClientMessage(Component.literal("Invalid PNG size."), true);
                return;
            }

            if (message.pngData.length == 0 || message.pngData.length > MorePaintingsMod.MAX_IMAGE_BYTES) {
                player.displayClientMessage(Component.literal("PNG is too large. Keep it under 1 MB."), true);
                return;
            }

            PaintingDataHelper.writeToStack(heldStack, message.imageName, message.width, message.height, message.pngData);
            heldStack.setHoverName(Component.literal(message.imageName));
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();

            player.displayClientMessage(
                    Component.literal("Saved custom painting: " + message.imageName + " (" + message.width + "x" + message.height + ")"),
                    true
            );
        });
        context.setPacketHandled(true);
    }
}
