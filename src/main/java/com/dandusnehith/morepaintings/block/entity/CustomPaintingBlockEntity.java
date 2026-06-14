package com.dandusnehith.morepaintings.block.entity;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.util.PaintingDataHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CustomPaintingBlockEntity extends BlockEntity {
    private byte[] pngData = new byte[0];
    private int imageWidth = 0;
    private int imageHeight = 0;
    private String imageName = "custom_painting";

    public CustomPaintingBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(MorePaintingsMod.CUSTOM_PAINTING_BLOCK_ENTITY.get(), pos, blockState);
    }

    public void setPaintingData(final String name, final int width, final int height, final byte[] bytes) {
        this.imageName = PaintingDataHelper.sanitizeImageName(name);
        this.imageWidth = width;
        this.imageHeight = height;
        this.pngData = bytes;
        setChanged();

        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public boolean hasPainting() {
        return this.pngData.length > 0 && this.imageWidth > 0 && this.imageHeight > 0;
    }

    public byte[] getPngData() {
        return this.pngData;
    }

    public int getImageWidth() {
        return this.imageWidth;
    }

    public int getImageHeight() {
        return this.imageHeight;
    }

    public String getImageName() {
        return this.imageName;
    }

    @Override
    protected void saveAdditional(final CompoundTag tag) {
        super.saveAdditional(tag);
        if (hasPainting()) {
            PaintingDataHelper.writeToTag(tag, this.imageName, this.imageWidth, this.imageHeight, this.pngData);
        }
    }

    @Override
    public void load(final CompoundTag tag) {
        super.load(tag);
        if (tag.contains(PaintingDataHelper.TAG_IMAGE_BYTES)) {
            this.pngData = PaintingDataHelper.getImageBytes(tag);
            this.imageWidth = PaintingDataHelper.getImageWidth(tag);
            this.imageHeight = PaintingDataHelper.getImageHeight(tag);
            this.imageName = PaintingDataHelper.getImageName(tag);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
