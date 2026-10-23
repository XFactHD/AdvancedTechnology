package io.github.xfacthd.advtech.client;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.client.model.tint.BlockAndItemTintSources;
import io.github.xfacthd.advtech.client.render.block.debug.CreativeFluidSourceBlockEntityRenderer;
import io.github.xfacthd.advtech.client.render.block.debug.CreativeItemSourceBlockEntityRenderer;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeFluidSourceBlockItemRenderer;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeItemSourceBlockItemRenderer;
import io.github.xfacthd.advtech.client.render.util.ATRenderPipelines;
import io.github.xfacthd.advtech.client.screen.machine.producer.ElectricFurnaceScreen;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.util.Utils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

@Mod(value = AdvancedTechnology.MOD_ID, dist = Dist.CLIENT)
public final class ATClient {
    public ATClient(IEventBus modBus) {
        modBus.addListener(ATClient::onRegisterEntityRenderers);
        modBus.addListener(ATClient::onRegisterSpecialModelRenderers);
        modBus.addListener(ATClient::onRegisterMenuScreens);
        modBus.addListener(ATRenderPipelines::onRegisterRenderPipelines);
        modBus.addListener(BlockAndItemTintSources::onRegisterBlockTintSources);
        modBus.addListener(BlockAndItemTintSources::onRegisterItemTintSources);
    }

    private static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE.value(), CreativeItemSourceBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE.value(), CreativeFluidSourceBlockEntityRenderer::new);
    }

    private static void onRegisterSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(Utils.id("creative_item_source"), CreativeItemSourceBlockItemRenderer.Unbaked.CODEC);
        event.register(Utils.id("creative_fluid_source"), CreativeFluidSourceBlockItemRenderer.Unbaked.CODEC);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ATContent.MENU_TYPE_ELECTRIC_FURNACE.value(), ElectricFurnaceScreen::new);
    }
}
