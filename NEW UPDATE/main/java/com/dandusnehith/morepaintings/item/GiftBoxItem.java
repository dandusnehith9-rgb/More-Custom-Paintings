package com.dandusnehith.morepaintings.item;

import com.dandusnehith.morepaintings.client.ClientHooks;
import com.dandusnehith.morepaintings.network.MorePaintingsNetwork;
import com.dandusnehith.morepaintings.network.OpenGiftBoxPacket;
import com.dandusnehith.morepaintings.util.GiftBoxDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GiftBoxItem extends Item {
    public GiftBoxItem(final Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.hasTag() && GiftBoxDataHelper.hasGiftData(stack)) {
            if (level.isClientSide) {
                MorePaintingsNetwork.sendToServer(new OpenGiftBoxPacket(hand == InteractionHand.MAIN_HAND));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (level.isClientSide) {
            ClientHooks.openGiftBoxSendScreen(hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(
            final ItemStack stack,
            @Nullable final net.minecraft.world.level.Level level,
            final List<Component> tooltip,
            final TooltipFlag flag
    ) {
        if (stack.hasTag() && GiftBoxDataHelper.hasGiftData(stack)) {
            CompoundTag tag = stack.getOrCreateTag();
            String sender = GiftBoxDataHelper.getGiftSender(tag);
            String giftType = GiftBoxDataHelper.getGiftType(tag);
            tooltip.add(Component.literal("Gift from: " + sender).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Type: " + giftType).withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.morepaintings.giftbox_open_hint").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.morepaintings.giftbox_hint").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.morepaintings.giftbox_send_hint").withStyle(ChatFormatting.GRAY));
        }
    }
}
