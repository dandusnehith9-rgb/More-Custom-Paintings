package com.dandusnehith.morepaintings.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public final class GiftBoxDataHelper {
    public static final String TAG_GIFT_TYPE = "GiftType";
    public static final String TAG_GIFT_MESSAGE = "GiftMessage";
    public static final String TAG_GIFT_SENDER = "GiftSender";
    public static final String TAG_BOX_IMAGE_BYTES = "BoxImageBytes";
    public static final String TAG_BOX_IMAGE_WIDTH = "BoxImageWidth";
    public static final String TAG_BOX_IMAGE_HEIGHT = "BoxImageHeight";
    public static final String TAG_BOX_IMAGE_NAME = "BoxImageName";
    public static final String TAG_GIFT_IMAGE_BYTES = "GiftImageBytes";
    public static final String TAG_GIFT_IMAGE_WIDTH = "GiftImageWidth";
    public static final String TAG_GIFT_IMAGE_HEIGHT = "GiftImageHeight";
    public static final String TAG_GIFT_IMAGE_NAME = "GiftImageName";
    public static final String TAG_GIFT_ITEM = "GiftItem";

    private GiftBoxDataHelper() {
    }

    public static boolean hasGiftData(final ItemStack stack) {
        if (!stack.hasTag()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_GIFT_TYPE, Tag.TAG_STRING) && tag.contains(TAG_GIFT_SENDER, Tag.TAG_STRING);
    }

    public static void writeToStack(
            final ItemStack stack,
            final String giftType,
            final String senderName,
            final String message,
            final String boxImageName,
            final int boxImageWidth,
            final int boxImageHeight,
            final byte[] boxImageBytes,
            final String giftImageName,
            final int giftImageWidth,
            final int giftImageHeight,
            final byte[] giftImageBytes,
            final ItemStack giftItem
    ) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(TAG_GIFT_TYPE, giftType);
        tag.putString(TAG_GIFT_SENDER, senderName);
        tag.putString(TAG_GIFT_MESSAGE, message == null ? "" : message);
        writeBoxImageToTag(tag, boxImageName, boxImageWidth, boxImageHeight, boxImageBytes);
        writeGiftImageToTag(tag, giftImageName, giftImageWidth, giftImageHeight, giftImageBytes);
        if (giftItem != null && !giftItem.isEmpty()) {
            writeGiftItemToTag(tag, giftItem);
        }
    }

    public static boolean isPhysicalGift(final CompoundTag tag) {
        return "physical".equals(tag.getString(TAG_GIFT_TYPE));
    }

    public static String getGiftType(final CompoundTag tag) {
        return tag.getString(TAG_GIFT_TYPE);
    }

    public static String getGiftMessage(final CompoundTag tag) {
        return tag.getString(TAG_GIFT_MESSAGE);
    }

    public static String getGiftSender(final CompoundTag tag) {
        return tag.getString(TAG_GIFT_SENDER);
    }

    public static void writeBoxImageToTag(
            final CompoundTag tag,
            final String name,
            final int width,
            final int height,
            final byte[] bytes
    ) {
        tag.putByteArray(TAG_BOX_IMAGE_BYTES, bytes == null ? new byte[0] : bytes);
        tag.putInt(TAG_BOX_IMAGE_WIDTH, width);
        tag.putInt(TAG_BOX_IMAGE_HEIGHT, height);
        tag.putString(TAG_BOX_IMAGE_NAME, sanitizeName(name));
    }

    public static void writeGiftImageToTag(
            final CompoundTag tag,
            final String name,
            final int width,
            final int height,
            final byte[] bytes
    ) {
        tag.putByteArray(TAG_GIFT_IMAGE_BYTES, bytes == null ? new byte[0] : bytes);
        tag.putInt(TAG_GIFT_IMAGE_WIDTH, width);
        tag.putInt(TAG_GIFT_IMAGE_HEIGHT, height);
        tag.putString(TAG_GIFT_IMAGE_NAME, sanitizeName(name));
    }

    public static void writeGiftItemToTag(final CompoundTag tag, final ItemStack giftItem) {
        tag.put(TAG_GIFT_ITEM, giftItem.save(new CompoundTag()));
    }

    public static boolean hasBoxImage(final CompoundTag tag) {
        return tag.contains(TAG_BOX_IMAGE_BYTES, Tag.TAG_BYTE_ARRAY) && tag.contains(TAG_BOX_IMAGE_WIDTH, Tag.TAG_INT) && tag.contains(TAG_BOX_IMAGE_HEIGHT, Tag.TAG_INT);
    }

    public static boolean hasGiftImage(final CompoundTag tag) {
        return tag.contains(TAG_GIFT_IMAGE_BYTES, Tag.TAG_BYTE_ARRAY) && tag.contains(TAG_GIFT_IMAGE_WIDTH, Tag.TAG_INT) && tag.contains(TAG_GIFT_IMAGE_HEIGHT, Tag.TAG_INT);
    }

    public static boolean hasGiftItem(final CompoundTag tag) {
        return tag.contains(TAG_GIFT_ITEM, Tag.TAG_COMPOUND);
    }

    public static byte[] getBoxImageBytes(final CompoundTag tag) {
        return tag.getByteArray(TAG_BOX_IMAGE_BYTES);
    }

    public static int getBoxImageWidth(final CompoundTag tag) {
        return tag.getInt(TAG_BOX_IMAGE_WIDTH);
    }

    public static int getBoxImageHeight(final CompoundTag tag) {
        return tag.getInt(TAG_BOX_IMAGE_HEIGHT);
    }

    public static String getBoxImageName(final CompoundTag tag) {
        return tag.getString(TAG_BOX_IMAGE_NAME);
    }

    public static byte[] getGiftImageBytes(final CompoundTag tag) {
        return tag.getByteArray(TAG_GIFT_IMAGE_BYTES);
    }

    public static int getGiftImageWidth(final CompoundTag tag) {
        return tag.getInt(TAG_GIFT_IMAGE_WIDTH);
    }

    public static int getGiftImageHeight(final CompoundTag tag) {
        return tag.getInt(TAG_GIFT_IMAGE_HEIGHT);
    }

    public static String getGiftImageName(final CompoundTag tag) {
        return tag.getString(TAG_GIFT_IMAGE_NAME);
    }

    public static ItemStack getGiftItem(final CompoundTag tag) {
        return ItemStack.of(tag.getCompound(TAG_GIFT_ITEM));
    }

    public static String sanitizeName(final String input) {
        if (input == null || input.isBlank()) {
            return "gift_image";
        }
        String normalized = input.trim().replace(' ', '_').toLowerCase();
        if (normalized.endsWith(".png")) {
            normalized = normalized.substring(0, normalized.length() - 4);
        }
        if (normalized.isBlank()) {
            return "gift_image";
        }
        return normalized;
    }
}
