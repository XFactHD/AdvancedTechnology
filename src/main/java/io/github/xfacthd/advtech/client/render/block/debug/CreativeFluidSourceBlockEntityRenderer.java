package io.github.xfacthd.advtech.client.render.block.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.advtech.client.render.block.debug.renderstate.CreativeFluidSourceBlockEntityRenderState;
import io.github.xfacthd.advtech.client.render.util.ATRenderTypes;
import io.github.xfacthd.advtech.client.render.util.ExtFaceInfo;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class CreativeFluidSourceBlockEntityRenderer implements BlockEntityRenderer<CreativeResourceSourceBlockEntity<FluidResource>, CreativeFluidSourceBlockEntityRenderState> {
    private static final Direction[] HOR_DIRECTIONS = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
    private static final float MIN_XZ = 1F/16F;
    private static final float MAX_XZ = 15F/16F;
    private static final float MIN_Y = 3F/16F;
    private static final float MAX_Y = 13F/16F;

    private final FluidStateModelSet fluidModels;

    public CreativeFluidSourceBlockEntityRenderer(BlockEntityRendererProvider.Context ignored) {
        this.fluidModels = Minecraft.getInstance().getModelManager().getFluidStateModelSet();
    }

    @Override
    public void submit(CreativeFluidSourceBlockEntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        submitContents(renderState.fluidModel, renderState.fluidTint, renderState.lightCoords, renderState.fluidLight, poseStack, collector);
    }

    public static void submitContents(FluidModel model, int tint, int lightCoords, int fluidLight, PoseStack poseStack, SubmitNodeCollector collector) {
        TextureAtlasSprite sprite = model.flowingMaterial().sprite();
        boolean same = sprite == model.stillMaterial().sprite();
        float minU = sprite.getU(same ? MIN_XZ : (MIN_XZ / 2F));
        float minV = sprite.getV(same ? MIN_Y : (MIN_Y / 2F));
        float maxU = sprite.getU(same ? MAX_XZ : (MAX_XZ / 2F));
        float maxV = sprite.getV(same ? MAX_Y : (MAX_Y / 2F));
        int light = LightCoordsUtil.lightCoordsWithEmission(lightCoords, fluidLight);

        collector.submitCustomGeometry(poseStack, ATRenderTypes.forLayer(model.layer(), fluidLight > 0), (pose, buffer) -> {
            for (Direction dir : HOR_DIRECTIONS) {
                ExtFaceInfo faceInfo = ExtFaceInfo.fromFacing(dir);
                for (int i = 0; i < 4; i++) {
                    ExtFaceInfo.ExtVertexInfo vertex = faceInfo.vertex(i);
                    float x = vertex.xFace().select(MIN_XZ, MIN_Y, MIN_XZ, MAX_XZ, MAX_Y, MAX_XZ);
                    float y = vertex.yFace().select(MIN_XZ, MIN_Y, MIN_XZ, MAX_XZ, MAX_Y, MAX_XZ);
                    float z = vertex.zFace().select(MIN_XZ, MIN_Y, MIN_XZ, MAX_XZ, MAX_Y, MAX_XZ);
                    float u = vertex.uFace().select(minU, minV, maxU, maxV);
                    float v = vertex.vFace().select(minU, minV, maxU, maxV);
                    buffer.addVertex(pose, x, y, z).setColor(tint).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, dir.getUnitVec3f());
                }
            }
        });
    }

    @Override
    public void extractRenderState(
            CreativeResourceSourceBlockEntity<FluidResource> blockEntity,
            CreativeFluidSourceBlockEntityRenderState renderState,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTicks, cameraPosition, breakProgress);
        FluidStack fluidStack = blockEntity.getResource().toStack(1);
        renderState.fluidModel = fluidModels.get(fluidStack.getFluid().defaultFluidState());
        FluidTintSource tintSource = renderState.fluidModel.fluidTintSource();
        if (tintSource != null) {
            renderState.fluidTint = tintSource.colorAsStack(fluidStack);
        }
        renderState.fluidLight = fluidStack.getFluidType().getLightLevel(fluidStack);
    }

    @Override
    public CreativeFluidSourceBlockEntityRenderState createRenderState() {
        return new CreativeFluidSourceBlockEntityRenderState();
    }

    @Override
    public boolean shouldRender(CreativeResourceSourceBlockEntity<FluidResource> blockEntity, Vec3 cameraPosition) {
        return !blockEntity.getResource().isEmpty() && BlockEntityRenderer.super.shouldRender(blockEntity, cameraPosition);
    }
}
