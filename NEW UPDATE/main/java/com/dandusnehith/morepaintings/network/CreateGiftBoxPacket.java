package com.dandusnehith.morepaintings.network;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.util.GiftBoxDataHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CreateGiftBoxPacket {
    private static final int MAX_NAME_LENGTH = 64;
    private static final int MAX_MESSAGE_LENGTH = 256;

    private final boolean mainHand;
    private final String recipientName;
    private final String giftMessage;
    private final boolean physicalGift;
    private final String boxImageName;
    private final int boxImageWidth;
    private final int boxImageHeight;
    private final byte[] boxImageData;
    private final String giftImageName;
    private final int giftImageWidth;
    private final int giftImageHeight;
    private final byte[] giftImageData;

    public CreateGiftBoxPacket(
            final boolean mainHand,
            final String recipientName,
            final String giftMessage,
            final boolean physicalGift,
            final String boxImageName,
            final int boxImageWidth,
            final int boxImageHeight,
            final byte[] boxImageData,
            final String giftImageName,
            final int giftImageWidth,
            final int giftImageHeight,
            final byte[] giftImageData
    ) {
        this.mainHand = mainHand;
        this.recipientName = recipientName == null ? "" : recipientName.trim();
        this.giftMessage = giftMessage == null ? "" : giftMessage.trim();
        this.physicalGift = physicalGift;
        this.boxImageName = GiftBoxDataHelper.sanitizeName(boxImageName);
        this.boxImageWidth = boxImageWidth;
        this.boxImageHeight = boxImageHeight;
        this.boxImageData = boxImageData == null ? new byte[0] : boxImageData;
        this.giftImageName = GiftBoxDataHelper.sanitizeName(giftImageName);
        this.giftImageWidth = giftImageWidth;
        this.giftImageHeight = giftImageHeight;
        this.giftImageData = giftImageData == null ? new byte[0] : giftImageData;
    }

    public static void encode(final CreateGiftBoxPacket message, final FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.mainHand);
        buffer.writeUtf(message.recipientName, MAX_NAME_LENGTH);
        buffer.writeUtf(message.giftMessage, MAX_MESSAGE_LENGTH);
        buffer.writeBoolean(message.physicalGift);
        buffer.writeUtf(message.boxImageName, MAX_NAME_LENGTH);
        buffer.writeVarInt(message.boxImageWidth);
        buffer.writeVarInt(message.boxImageHeight);
        buffer.writeByteArray(message.boxImageData);
        buffer.writeUtf(message.giftImageName, MAX_NAME_LENGTH);
        buffer.writeVarInt(message.giftImageWidth);
        buffer.writeVarInt(message.giftImageHeight);
        buffer.writeByteArray(message.giftImageData);
    }

    public static CreateGiftBoxPacket decode(final FriendlyByteBuf buffer) {
        boolean mainHand = buffer.readBoolean();
        String recipientName = buffer.readUtf(MAX_NAME_LENGTH);
        String giftMessage = buffer.readUtf(MAX_MESSAGE_LENGTH);
        boolean physicalGift = buffer.readBoolean();
        String boxImageName = buffer.readUtf(MAX_NAME_LENGTH);
        int boxImageWidth = buffer.readVarInt();
        int boxImageHeight = buffer.readVarInt();
        byte[] boxImageData = buffer.readByteArray();
        String giftImageName = buffer.readUtf(MAX_NAME_LENGTH);
        int giftImageWidth = buffer.readVarInt();
        int giftImageHeight = buffer.readVarInt();
        byte[] giftImageData = buffer.readByteArray();
        return new CreateGiftBoxPacket(
                mainHand,
                recipientName,
                giftMessage,
                physicalGift,
                boxImageName,
                boxImageWidth,
                boxImageHeight,
                boxImageData,
                giftImageName,
                giftImageWidth,
                giftImageHeight,
                giftImageData
        );
    }

    public static void handle(final CreateGiftBoxPacket message, final Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) {
                return;
            }

            if (message.recipientName.isBlank()) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_no_recipient"), true);
                return;
            }

            ServerPlayer recipient = sender.server.getPlayerList().getPlayerByName(message.recipientName);
            if (recipient == null) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_recipient_offline", message.recipientName), true);
                return;
            }

            if (message.boxImageData.length == 0 || message.boxImageData.length > MorePaintingsMod.MAX_IMAGE_BYTES) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_box_image_invalid"), true);
                return;
            }

            if (message.giftImageData.length == 0 || message.giftImageData.length > MorePaintingsMod.MAX_IMAGE_BYTES) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_preview_image_invalid"), true);
                return;
            }

            if (message.boxImageWidth <= 0 || message.boxImageHeight <= 0 || message.boxImageWidth > MorePaintingsMod.MAX_IMAGE_DIMENSION || message.boxImageHeight > MorePaintingsMod.MAX_IMAGE_DIMENSION) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_box_image_invalid"), true);
                return;
            }

            if (message.giftImageWidth <= 0 || message.giftImageHeight <= 0 || message.giftImageWidth > MorePaintingsMod.MAX_IMAGE_DIMENSION || message.giftImageHeight > MorePaintingsMod.MAX_IMAGE_DIMENSION) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_preview_image_invalid"), true);
                return;
            }

            InteractionHand hand = message.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack senderBox = sender.getItemInHand(hand);
            if (!senderBox.is(MorePaintingsMod.GIFT_BOX_ITEM.get())) {
                sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_no_box"), true);
                return;
            }

            ItemStack giftItem = ItemStack.EMPTY;
            if (message.physicalGift) {
                giftItem = sender.getItemInHand(InteractionHand.OFF_HAND);
                if (giftItem.isEmpty() || giftItem.is(MorePaintingsMod.GIFT_BOX_ITEM.get())) {
                    sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_no_physical_item"), true);
                    return;
                }
            }

            ItemStack sealedGift = new ItemStack(MorePaintingsMod.GIFT_BOX_ITEM.get());
            GiftBoxDataHelper.writeToStack(
                    sealedGift,
                    message.physicalGift ? "physical" : "gui",
                    sender.getName().getString(),
                    message.giftMessage,
                    message.boxImageName,
                    message.boxImageWidth,
                    message.boxImageHeight,
                    message.boxImageData,
                    message.giftImageName,
                    message.giftImageWidth,
                    message.giftImageHeight,
                    message.giftImageData,
                    message.physicalGift ? giftItem.copy() : ItemStack.EMPTY
            );

            if (!sender.getAbilities().instabuild) {
                senderBox.shrink(1);
            }
            if (message.physicalGift && !sender.getAbilities().instabuild) {
                sender.getItemInHand(InteractionHand.OFF_HAND).shrink(1);
            }

            if (!recipient.getInventory().add(sealedGift.copy())) {
                recipient.drop(sealedGift.copy(), false);
            }

            sender.displayClientMessage(Component.translatable("chat.morepaintings.gift_send_success", message.recipientName), true);
            if (!recipient.equals(sender)) {
                recipient.displayClientMessage(Component.translatable("chat.morepaintings.gift_receive_notice", sender.getName().getString()), true);
            }
        });
        context.setPacketHandled(true);
    }
}
