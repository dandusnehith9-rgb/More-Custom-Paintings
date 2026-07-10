package com.dandusnehith.morepaintings.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public final class PaintingDataHelper {
    public static final String TAG_IMAGE_BYTES = "ImageBytes";
    public static final String TAG_IMAGE_WIDTH = "ImageWidth";
    public static final String TAG_IMAGE_HEIGHT = "ImageHeight";
    public static final String TAG_IMAGE_NAME = "ImageName";

    private PaintingDataHelper() {
    }

    public static boolean hasPaintingData(final ItemStack stack) {
        if (!stack.hasTag()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return false;
        }
        return tag.contains(TAG_IMAGE_BYTES, Tag.TAG_BYTE_ARRAY)
                && tag.contains(TAG_IMAGE_WIDTH, Tag.TAG_INT)
                && tag.contains(TAG_IMAGE_HEIGHT, Tag.TAG_INT);
    }

    public static void writeToStack(final ItemStack stack, final String imageName, final int width, final int height, final byte[] pngBytes) {
        CompoundTag tag = stack.getOrCreateTag();
        writeToTag(tag, imageName, width, height, pngBytes);
    }

    public static void writeToTag(final CompoundTag tag, final String imageName, final int width, final int height, final byte[] pngBytes) {
        tag.putByteArray(TAG_IMAGE_BYTES, pngBytes);
        tag.putInt(TAG_IMAGE_WIDTH, width);
        tag.putInt(TAG_IMAGE_HEIGHT, height);
        tag.putString(TAG_IMAGE_NAME, sanitizeImageName(imageName));
    }

    public static String getImageName(final CompoundTag tag) {
        return tag.getString(TAG_IMAGE_NAME);
    }

    public static int getImageWidth(final CompoundTag tag) {
        return tag.getInt(TAG_IMAGE_WIDTH);
    }

    public static int getImageHeight(final CompoundTag tag) {
        return tag.getInt(TAG_IMAGE_HEIGHT);
    }

    public static byte[] getImageBytes(final CompoundTag tag) {
        return tag.getByteArray(TAG_IMAGE_BYTES);
    }

    public static String sanitizeImageName(final String input) {
        if (input == null || input.isBlank()) {
            return "custom_painting";
        }

        String normalized = input.trim().replace(' ', '_').toLowerCase(Locale.ROOT);
        if (normalized.endsWith(".png")) {
            normalized = normalized.substring(0, normalized.length() - 4);
        }
        if (normalized.isBlank()) {
            return "custom_painting";
        }
        return normalized;
    }
}
