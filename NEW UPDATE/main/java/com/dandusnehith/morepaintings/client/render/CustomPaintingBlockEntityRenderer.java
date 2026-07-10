package com.dandusnehith.morepaintings.client.render;

import com.dandusnehith.morepaintings.block.CustomPaintingBlock;
import com.dandusnehith.morepaintings.block.entity.CustomPaintingBlockEntity;
import com.dandusnehith.morepaintings.client.ClientPaintingTextureCache;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class CustomPaintingBlockEntityRenderer implements BlockEntityRenderer<CustomPaintingBlockEntity> {
    public CustomPaintingBlockEntityRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            final CustomPaintingBlockEntity blockEntity,
            final float partialTick,
            final PoseStack poseStack,
            final MultiBufferSource buffer,
            final int packedLight,
            final int packedOverlay
    ) {
        if (!blockEntity.hasPainting()) {
            return;
        }

        ResourceLocation texture = ClientPaintingTextureCache.getTexture(blockEntity);
        Direction facing = blockEntity.getBlockState().getValue(CustomPaintingBlock.FACING);

        float yRotation = switch (facing) {
            case NORTH -> 180.0F;
            case EAST -> -90.0F;
            case WEST -> 90.0F;
            case SOUTH -> 0.0F;
            default -> 0.0F;
        };

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRotation));
        poseStack.translate(0.0D, 0.0D, -0.495D);

        float aspect = (float) blockEntity.getImageWidth() / (float) blockEntity.getImageHeight();
        float halfWidth;
        float halfHeight;
        if (aspect >= 1.0F) {
            halfWidth = 0.49F;
            halfHeight = Math.max(0.08F, halfWidth / aspect);
        } else {
            halfHeight = 0.49F;
            halfWidth = Math.max(0.08F, halfHeight * aspect);
        }

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        addVertex(consumer, pose, normal, -halfWidth, halfHeight, 0.0F, 0.0F, 0.0F, packedLight, packedOverlay);
        addVertex(consumer, pose, normal, -halfWidth, -halfHeight, 0.0F, 0.0F, 1.0F, packedLight, packedOverlay);
        addVertex(consumer, pose, normal, halfWidth, -halfHeight, 0.0F, 1.0F, 1.0F, packedLight, packedOverlay);
        addVertex(consumer, pose, normal, halfWidth, halfHeight, 0.0F, 1.0F, 0.0F, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void addVertex(
            final VertexConsumer consumer,
            final Matrix4f pose,
            final Matrix3f normal,
            final float x,
            final float y,
            final float z,
            final float u,
            final float v,
            final int light,
            final int overlay
    ) {
        consumer.vertex(pose, x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, 0.0F, 0.0F, 1.0F)
                .endVertex();
    }
}
