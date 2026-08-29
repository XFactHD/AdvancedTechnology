package io.github.xfacthd.advtech.common;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.util.register.DeferredBlockEntityRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredDataComponentTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredMenuTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredParticleTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredRecipeSerializerRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredRecipeTypeRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;

public final class ATContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AdvancedTechnology.MOD_ID);
    private static final DeferredDataComponentTypeRegister DATA_COMPONENTS = DeferredDataComponentTypeRegister.create(AdvancedTechnology.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdvancedTechnology.MOD_ID);
    private static final DeferredBlockEntityRegister BE_TYPES = DeferredBlockEntityRegister.create(AdvancedTechnology.MOD_ID);
    private static final DeferredMenuTypeRegister MENU_TYPES = DeferredMenuTypeRegister.create(AdvancedTechnology.MOD_ID);
    private static final DeferredRecipeTypeRegister RECIPE_TYPES = DeferredRecipeTypeRegister.create(AdvancedTechnology.MOD_ID);
    private static final DeferredRecipeSerializerRegister RECIPE_SERIALIZERS = DeferredRecipeSerializerRegister.create(AdvancedTechnology.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = register(Registries.CREATIVE_MODE_TAB);
    private static final DeferredParticleTypeRegister PARTICLE_TYPES = DeferredParticleTypeRegister.create(AdvancedTechnology.MOD_ID);

    // region Blocks
    // endregion

    // region DataComponents
    // endregion

    // region Items
    // endregion

    // region BlockEntityTypes
    // endregion

    // region MenuTypes
    // endregion

    // region RecipeTypes
    // endregion

    // region RecipeSerializers
    // endregion

    // region CreativeTabs
    // endregion

    // region ParticleTypes
    // endregion

    public static Collection<DeferredHolder<Block,? extends Block>> getRegisteredBlocks() {
        return BLOCKS.getEntries();
    }

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        DATA_COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        BE_TYPES.register(modBus);
        MENU_TYPES.register(modBus);
        RECIPE_TYPES.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        CREATIVE_TABS.register(modBus);
        PARTICLE_TYPES.register(modBus);
    }

    private static <T> DeferredRegister<T> register(ResourceKey<Registry<T>> key) {
        return DeferredRegister.create(key, AdvancedTechnology.MOD_ID);
    }

    private ATContent() { }
}
