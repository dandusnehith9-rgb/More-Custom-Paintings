package com.dandusnehith.morepaintings.client;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.block.entity.CustomPaintingBlockEntity;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class ClientPaintingTextureCache {
    private static final Map<String, ResourceLocation> TEXTURE_LOCATION_BY_KEY = new HashMap<>();

    private ClientPaintingTextureCache() {
    }

    public static ResourceLocation getTexture(final CustomPaintingBlockEntity blockEntity) {
        if (!blockEntity.hasPainting()) {
            return MissingTextureAtlasSprite.getLocation();
        }

        String key = createKey(blockEntity);
        ResourceLocation existing = TEXTURE_LOCATION_BY_KEY.get(key);
        if (existing != null) {
            return existing;
        }

        try {
            NativeImage image = NativeImage.read(blockEntity.getPngData());
            DynamicTexture dynamicTexture = new DynamicTexture(image);
            ResourceLocation textureLocation = Minecraft.getInstance().getTextureManager().register("more_paintings_" + Integer.toHexString(key.hashCode()), dynamicTexture);
            TEXTURE_LOCATION_BY_KEY.put(key, textureLocation);
            return textureLocation;
        } catch (IOException exception) {
            return MissingTextureAtlasSprite.getLocation();
        }
    }

    private static String createKey(final CustomPaintingBlockEntity blockEntity) {
        return MorePaintingsMod.MODID + ":"
                + blockEntity.getImageName() + ":"
                + blockEntity.getImageWidth() + "x" + blockEntity.getImageHeight() + ":"
                + java.util.Arrays.hashCode(blockEntity.getPngData());
    }
}
