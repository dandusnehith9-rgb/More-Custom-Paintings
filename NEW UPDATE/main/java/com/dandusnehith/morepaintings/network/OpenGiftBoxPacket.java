package com.dandusnehith.morepaintings.network;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.util.GiftBoxDataHelper;
import com.dandusnehith.morepaintings.util.PaintingDataHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class OpenGiftBoxPacket {
    private final boolean mainHand;

    public OpenGiftBoxPacket(final boolean mainHand) {
        this.mainHand = mainHand;
    }

    public static void encode(final OpenGiftBoxPacket message, final FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.mainHand);
    }

    public static OpenGiftBoxPacket decode(final FriendlyByteBuf buffer) {
        return new OpenGiftBoxPacket(buffer.readBoolean());
    }

    public static void handle(final OpenGiftBoxPacket message, final Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            InteractionHand hand = message.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack giftStack = player.getItemInHand(hand);
            if (!giftStack.is(MorePaintingsMod.GIFT_BOX_ITEM.get()) || !GiftBoxDataHelper.hasGiftData(giftStack)) {
                player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_no_box"), true);
                return;
            }

            if (!giftStack.hasTag()) {
                player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_no_data"), true);
                return;
            }

            if (giftStack.getTag() == null) {
                player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_no_data"), true);
                return;
            }

            if (GiftBoxDataHelper.isPhysicalGift(giftStack.getTag())) {
                if (!GiftBoxDataHelper.hasGiftItem(giftStack.getTag())) {
                    player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_physical_missing"), true);
                    return;
                }

                ItemStack giftItem = GiftBoxDataHelper.getGiftItem(giftStack.getTag());
                if (!player.getInventory().add(giftItem.copy())) {
                    player.drop(giftItem.copy(), false);
                }
                player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_physical_success", GiftBoxDataHelper.getGiftSender(giftStack.getTag())), true);
            } else {
                if (!GiftBoxDataHelper.hasGiftImage(giftStack.getTag())) {
                    player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_gui_no_image"), true);
                } else {
                    ItemStack painting = new ItemStack(MorePaintingsMod.CUSTOM_PAINTING_ITEM.get());
                    PaintingDataHelper.writeToStack(
                            painting,
                            GiftBoxDataHelper.getGiftImageName(giftStack.getTag()),
                            GiftBoxDataHelper.getGiftImageWidth(giftStack.getTag()),
                            GiftBoxDataHelper.getGiftImageHeight(giftStack.getTag()),
                            GiftBoxDataHelper.getGiftImageBytes(giftStack.getTag())
                    );
                    painting.setHoverName(Component.literal(GiftBoxDataHelper.getGiftImageName(giftStack.getTag())));
                    if (!player.getInventory().add(painting.copy())) {
                        player.drop(painting.copy(), false);
                    }
                    player.displayClientMessage(Component.translatable("chat.morepaintings.gift_open_gui_success", GiftBoxDataHelper.getGiftSender(giftStack.getTag())), true);
                }
            }

            giftStack.shrink(1);
        });
        context.setPacketHandled(true);
    }
}
