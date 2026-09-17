package io.github.xfacthd.advtech.datagen;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.datagen.dummy.DummyObjects;
import io.github.xfacthd.advtech.datagen.providers.ATLanguageProvider;
import io.github.xfacthd.advtech.datagen.providers.ATSpriteProvider;
import io.github.xfacthd.advtech.datagen.providers.ATSpriteSourceProvider;
import io.github.xfacthd.advtech.datagen.providers.loot.ATLootTableProvider;
import io.github.xfacthd.advtech.datagen.providers.models.ATBlockModelProvider;
import io.github.xfacthd.advtech.datagen.providers.models.ATItemModelProvider;
import io.github.xfacthd.advtech.datagen.providers.recipes.*;
import io.github.xfacthd.advtech.datagen.providers.tags.*;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

@Mod(value = AdvancedTechnology.MOD_ID, dist = Dist.CLIENT)
public final class GeneratorHandler {
    public GeneratorHandler(IEventBus modBus) {
        if (DatagenModLoader.isRunningDataGen()) {
            DummyObjects.init(modBus);
            modBus.addListener(GeneratorHandler::onGatherData);
        }
    }

    private static void onGatherData(GatherDataEvent.Client event) {
        event.createReloadableRegistryObjects(
                new RegistrySetBuilder()
                        .add(RecipeProvider.asBootstrap(ATCraftingRecipeProvider::new))
                        .add(RecipeProvider.asBootstrap(ATFurnaceRecipeProvider::new))
                        .add(Registries.LOOT_TABLE, ATLootTableProvider.create())
        );

        event.createProvider(ATSpriteSourceProvider::new);
        event.createProvider(ATBlockModelProvider::new);
        event.createProvider(ATItemModelProvider::new);
        event.createProvider(ATLanguageProvider::new);
        event.createProvider(output -> new ATSpriteProvider(output, event.getResourceManager(PackType.CLIENT_RESOURCES)));

        event.createProvider(ATBlockTagsProvider::new);
        event.createProvider(ATItemTagsProvider::new);
    }
}
