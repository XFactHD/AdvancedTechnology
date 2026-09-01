package io.github.xfacthd.advtech.client.render.block.debug.renderstate;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jetbrains.annotations.UnknownNullability;

public final class CreativeFluidSourceBlockEntityRenderState extends BlockEntityRenderState {
    @UnknownNullability
    public FluidModel fluidModel = null;
    public int fluidTint = 0xFFFFFFFF;
    public int fluidLight;
}
