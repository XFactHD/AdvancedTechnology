package io.github.xfacthd.advtech.client.render.util;

import io.github.xfacthd.advtech.client.util.ClientUtils;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.NeoForgeRenderTypes;

public final class ATRenderTypes {
    private static final boolean IRIS_LOADED = ModList.get().isLoaded("iris");

    public static final RenderType BLOCK_ENTITY_SOLID_NO_SHADE = RenderType.create(
            "entity_solid_no_shade",
            RenderSetup.builder(ATRenderPipelines.ENTITY_SOLID_NO_SHADE)
                    .withTexture("Sampler0", ClientUtils.BLOCK_ATLAS)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()
    );
    public static final RenderType BLOCK_ENTITY_CUTOUT_CULL_NO_SHADE = RenderType.create(
            "entity_cutout_cull_no_shade",
            RenderSetup.builder(ATRenderPipelines.ENTITY_CUTOUT_CULL_NO_SHADE)
                    .withTexture("Sampler0", ClientUtils.BLOCK_ATLAS)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()
    );
    public static final RenderType BLOCK_ENTITY_TRANSLUCENT_CULL_ITEM_TARGET_NO_SHADE = RenderType.create(
            "entity_translucent_cull_item_target_no_shade",
            RenderSetup.builder(ATRenderPipelines.ENTITY_TRANSLUCENT_CULL_NO_SHADE)
                    .withTexture("Sampler0", ClientUtils.BLOCK_ATLAS)
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()
    );

    public static RenderType forLayer(ChunkSectionLayer layer, boolean noShade) {
        if (noShade && !IRIS_LOADED) {
            return switch (layer) {
                case SOLID -> BLOCK_ENTITY_SOLID_NO_SHADE;
                case CUTOUT -> BLOCK_ENTITY_CUTOUT_CULL_NO_SHADE;
                case TRANSLUCENT -> BLOCK_ENTITY_TRANSLUCENT_CULL_ITEM_TARGET_NO_SHADE;
            };
        } else {
            return switch (layer) {
                case SOLID -> NeoForgeRenderTypes.SOLID_BLOCK_SHEET;
                case CUTOUT -> Sheets.cutoutBlockItemSheet();
                case TRANSLUCENT -> Sheets.translucentBlockItemSheet();
            };
        }
    }

    private ATRenderTypes() { }
}
