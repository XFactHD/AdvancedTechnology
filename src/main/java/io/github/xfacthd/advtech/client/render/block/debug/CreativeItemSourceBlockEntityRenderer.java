package io.github.xfacthd.advtech.client.render.block.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.xfacthd.advtech.client.render.block.debug.renderstate.CreativeItemSourceBlockEntityRenderState;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public final class CreativeItemSourceBlockEntityRenderer implements BlockEntityRenderer<CreativeResourceSourceBlockEntity<ItemResource>, CreativeItemSourceBlockEntityRenderState> {
    private final ItemModelResolver itemModelResolver;

    public CreativeItemSourceBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public void submit(CreativeItemSourceBlockEntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        submitContents(renderState.itemRenderState, renderState.angle, poseStack, collector);
    }

    public static void submitContents(ItemStackRenderState renderState, float angle, PoseStack poseStack, SubmitNodeCollector collector) {
        poseStack.pushPose();
        AABB bounds = renderState.getModelBoundingBox();
        double y = -bounds.minY + .5 - ((bounds.maxY - bounds.minY) / 2D);
        poseStack.translate(.5F, (float) y, .5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        renderState.submit(poseStack, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    @Override
    public void extractRenderState(
            CreativeResourceSourceBlockEntity<ItemResource> blockEntity,
            CreativeItemSourceBlockEntityRenderState renderState,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTicks, cameraPosition, breakProgress);

        Level level = blockEntity.getLevel();
        ItemStack stack = blockEntity.getResource().toStack();
        itemModelResolver.updateForTopItem(renderState.itemRenderState, stack, ItemDisplayContext.GROUND, level, null, 0);
        if (level != null) {
            renderState.angle = ((level.getGameTime() + partialTicks) % 180F) * 2;
        }
    }

    @Override
    public CreativeItemSourceBlockEntityRenderState createRenderState() {
        return new CreativeItemSourceBlockEntityRenderState();
    }

    @Override
    public boolean shouldRender(CreativeResourceSourceBlockEntity<ItemResource> blockEntity, Vec3 cameraPosition) {
        return !blockEntity.getResource().isEmpty() && BlockEntityRenderer.super.shouldRender(blockEntity, cameraPosition);
    }
}
