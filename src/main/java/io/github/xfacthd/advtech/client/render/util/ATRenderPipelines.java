package io.github.xfacthd.advtech.client.render.util;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class ATRenderPipelines {
    public static final RenderPipeline ENTITY_SOLID_NO_SHADE = RenderPipelines.ENTITY_SOLID.toBuilder()
            .withLocation(Utils.id("pipeline/entity_solid_no_shade"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .build();
    public static final RenderPipeline ENTITY_CUTOUT_CULL_NO_SHADE = RenderPipelines.ENTITY_CUTOUT_CULL.toBuilder()
            .withLocation(Utils.id("pipeline/entity_cutout_cull_no_shade"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .build();
    public static final RenderPipeline ENTITY_TRANSLUCENT_CULL_NO_SHADE = RenderPipelines.ENTITY_TRANSLUCENT_CULL.toBuilder()
            .withLocation(Utils.id("pipeline/entity_translucent_cull_no_shade"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .build();

    public static void onRegisterRenderPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ENTITY_SOLID_NO_SHADE);
        event.registerPipeline(ENTITY_CUTOUT_CULL_NO_SHADE);
        event.registerPipeline(ENTITY_TRANSLUCENT_CULL_NO_SHADE);
    }

    private ATRenderPipelines() { }
}
