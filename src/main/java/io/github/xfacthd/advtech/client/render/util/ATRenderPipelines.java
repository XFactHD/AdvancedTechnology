package io.github.xfacthd.advtech.client.render.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class ATRenderPipelines {
    public static final RenderPipeline ENTITY_SOLID_NO_SHADE = RenderPipelines.entity(new RenderPipelines.EntityParameters(new EntityRenderPipelineVariant(
            "advtech_solid_no_shade",
            ColorTargetState.DEFAULT,
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.NONE,
            false,
            true,
            false,
            true,
            false,
            false,
            false,
            false,
            false
    ), null));
    public static final RenderPipeline ENTITY_CUTOUT_CULL_NO_SHADE = RenderPipelines.entity(new RenderPipelines.EntityParameters(new EntityRenderPipelineVariant(
            "advtech_cutout_no_shade",
            ColorTargetState.DEFAULT,
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.NONE,
            false,
            true,
            true,
            false,
            false,
            false,
            false,
            false,
            false
    ), null));

    public static void onRegisterRenderPipelines(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(ENTITY_SOLID_NO_SHADE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ENTITY_CUTOUT_CULL_NO_SHADE, RenderPassLayouts.COLOR_DEPTH);
    }

    private ATRenderPipelines() { }
}
