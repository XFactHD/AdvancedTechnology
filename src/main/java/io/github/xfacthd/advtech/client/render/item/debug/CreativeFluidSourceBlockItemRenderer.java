package io.github.xfacthd.advtech.client.render.item.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.advtech.client.render.block.debug.CreativeFluidSourceBlockEntityRenderer;
import io.github.xfacthd.advtech.common.ATContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public final class CreativeFluidSourceBlockItemRenderer implements SpecialModelRenderer<CreativeFluidSourceBlockItemRenderer.RenderState> {
    private static final CreativeFluidSourceBlockItemRenderer INSTANCE = new CreativeFluidSourceBlockItemRenderer();

    private CreativeFluidSourceBlockItemRenderer() { }

    @Override
    public void submit(
            @Nullable RenderState argument,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
        if (argument != null) {
            CreativeFluidSourceBlockEntityRenderer.submitContents(argument.fluidModel, argument.fluidTint, lightCoords, argument.fluidLight, poseStack, collector);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) { }

    @Override
    public @Nullable RenderState extractArgument(ItemStack stack) {
        FluidResource resource = stack.get(ATContent.DC_TYPE_FLUID_RESOURCE);
        if (resource != null && !resource.isEmpty()) {
            FluidStack fluidStack = resource.toStack(1);
            FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidStack.getFluid().defaultFluidState());
            FluidTintSource tintSource = fluidModel.fluidTintSource();
            int fluidTint;
            if (tintSource != null) {
                fluidTint = tintSource.colorAsStack(fluidStack);
            } else {
                fluidTint = 0xFFFFFFFF;
            }
            int fluidLight = fluidStack.getFluidType().getLightLevel(fluidStack);
            return new RenderState(fluidModel, fluidTint, fluidLight);
        }
        return null;
    }

    public record RenderState(FluidModel fluidModel, int fluidTint, int fluidLight) { }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked<RenderState> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public SpecialModelRenderer<RenderState> bake(BakingContext context) {
            return CreativeFluidSourceBlockItemRenderer.INSTANCE;
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
