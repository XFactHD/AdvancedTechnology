package io.github.xfacthd.advtech.client;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.client.model.tint.item.MachineLevelItemTintSource;
import io.github.xfacthd.advtech.client.model.tint.item.MachinePortItemTintSource;
import io.github.xfacthd.advtech.client.render.block.debug.*;
import io.github.xfacthd.advtech.client.render.item.debug.*;
import io.github.xfacthd.advtech.client.screen.machine.producer.ElectricFurnaceScreen;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.util.register.DeferredMapCodecRegister;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ATClientContent {
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(AdvancedTechnology.MOD_ID);
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(AdvancedTechnology.MOD_ID);
    private static final DeferredMapCodecRegister<ItemTintSource> ITEM_TINT_SOURCES = mapCodecRegister(ClientRegistries.ITEM_TINT_SOURCE_TYPE);
    private static final DeferredMapCodecRegister<SpecialModelRenderer.Unbaked<?>> SPECIAL_MODEL_RENDERERS = mapCodecRegister(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE);

    static {
        BLOCK_ENTITY_RENDERERS.registerRenderer(ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE, CreativeItemSourceBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE, CreativeFluidSourceBlockEntityRenderer::new);

        MENU_SCREENS.registerScreen(ATContent.MENU_TYPE_ELECTRIC_FURNACE, ElectricFurnaceScreen::new);

        ITEM_TINT_SOURCES.register("machine_level", MachineLevelItemTintSource.CODEC);
        ITEM_TINT_SOURCES.register("machine_port", MachinePortItemTintSource.CODEC);

        SPECIAL_MODEL_RENDERERS.register("creative_item_source", CreativeItemSourceBlockItemRenderer.Unbaked.CODEC);
        SPECIAL_MODEL_RENDERERS.register("creative_fluid_source", CreativeFluidSourceBlockItemRenderer.Unbaked.CODEC);
    }

    public static void init(IEventBus modBus) {
        BLOCK_ENTITY_RENDERERS.register(modBus);
        MENU_SCREENS.register(modBus);
        ITEM_TINT_SOURCES.register(modBus);
        SPECIAL_MODEL_RENDERERS.register(modBus);
    }

    private static <T> DeferredRegister<T> register(ResourceKey<Registry<T>> key) {
        return DeferredRegister.create(key, AdvancedTechnology.MOD_ID);
    }

    private static <T> DeferredMapCodecRegister<T> mapCodecRegister(ResourceKey<Registry<MapCodec<? extends T>>> key) {
        return DeferredMapCodecRegister.createMapCodecs(key, AdvancedTechnology.MOD_ID);
    }

    private ATClientContent() { }
}
