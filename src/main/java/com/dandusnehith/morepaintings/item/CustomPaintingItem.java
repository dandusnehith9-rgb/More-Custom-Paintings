package com.dandusnehith.morepaintings.item;

import com.dandusnehith.morepaintings.MorePaintingsMod;
import com.dandusnehith.morepaintings.block.CustomPaintingBlock;
import com.dandusnehith.morepaintings.block.entity.CustomPaintingBlockEntity;
import com.dandusnehith.morepaintings.client.ClientHooks;
import com.dandusnehith.morepaintings.util.PaintingDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CustomPaintingItem extends Item {
    public CustomPaintingItem(final Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openUploadScreen(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(final UseOnContext context) {
        Level level = context.getLevel();
        Direction face = context.getClickedFace();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (!face.getAxis().isHorizontal()) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(Component.literal("Place this on a wall side."), true);
            }
            return InteractionResult.FAIL;
        }

        if (!PaintingDataHelper.hasPaintingData(stack)) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(Component.literal("Right-click first to upload a PNG."), true);
            }
            return InteractionResult.FAIL;
        }

        BlockPos placePos = context.getClickedPos().relative(face);
        if (!level.getBlockState(placePos).canBeReplaced()) {
            return InteractionResult.FAIL;
        }

        BlockState stateToPlace = MorePaintingsMod.CUSTOM_PAINTING_BLOCK.get().defaultBlockState().setValue(CustomPaintingBlock.FACING, face);
        if (!stateToPlace.canSurvive(level, placePos)) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(Component.literal("That wall cannot hold a painting here."), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.setBlock(placePos, stateToPlace, Block.UPDATE_ALL)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            if (level.getBlockEntity(placePos) instanceof CustomPaintingBlockEntity blockEntity) {
                blockEntity.setPaintingData(
                        PaintingDataHelper.getImageName(tag),
                        PaintingDataHelper.getImageWidth(tag),
                        PaintingDataHelper.getImageHeight(tag),
                        PaintingDataHelper.getImageBytes(tag)
                );
            }

            if (player != null && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(
            final ItemStack stack,
            @Nullable final Level level,
            final List<Component> tooltip,
            final TooltipFlag flag
    ) {
        tooltip.add(Component.translatable("tooltip.morepaintings.upload_hint").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.morepaintings.author_hint").withStyle(ChatFormatting.GRAY));

        if (PaintingDataHelper.hasPaintingData(stack)) {
            CompoundTag tag = stack.getOrCreateTag();
            tooltip.add(Component.literal("PNG: " + PaintingDataHelper.getImageName(tag)).withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.literal("Size: " + PaintingDataHelper.getImageWidth(tag) + "x" + PaintingDataHelper.getImageHeight(tag)).withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.morepaintings.no_png").withStyle(ChatFormatting.RED));
        }
    }
}
