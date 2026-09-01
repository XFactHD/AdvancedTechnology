package io.github.xfacthd.advtech.common;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.data.ATCreativeModeTabs;
import io.github.xfacthd.advtech.common.data.PropertyHolder;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import io.github.xfacthd.advtech.common.util.factory.BlockFactory;
import io.github.xfacthd.advtech.common.util.factory.BlockItemFactory;
import io.github.xfacthd.advtech.common.util.holder.DeferredDataComponentType;
import io.github.xfacthd.advtech.common.util.register.DeferredBlockEntityRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredDataComponentTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredMenuTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredParticleTypeRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredRecipeSerializerRegister;
import io.github.xfacthd.advtech.common.util.register.DeferredRecipeTypeRegister;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.UnaryOperator;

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
    public static final MaterialCollection<Holder<Block>> BLOCKS_ORE = MaterialCollection.createBlocks(MaterialShape.ORE_BLOCK, BLOCKS, ITEMS);
    public static final MaterialCollection<Holder<Block>> BLOCKS_DEEPSLATE_ORE = MaterialCollection.createBlocks(MaterialShape.DEEPSLATE_ORE_BLOCK, BLOCKS, ITEMS);
    public static final MaterialCollection<Holder<Block>> BLOCKS_RAW_ORE = MaterialCollection.createBlocks(MaterialShape.RAW_ORE_BLOCK, BLOCKS, ITEMS);
    public static final MaterialCollection<Holder<Block>> BLOCKS_STORAGE = MaterialCollection.createBlocks(MaterialShape.STORAGE_BLOCK, BLOCKS, ITEMS);
    // endregion

    // region DataComponents
    public static final DeferredDataComponentType<SideConfig.Immutable> DC_TYPE_SIDE_CONFIG = DATA_COMPONENTS.registerSimpleComponentType(
            "side_config", SideConfig.Immutable.CODEC, SideConfig.Immutable.STREAM_CODEC
    );
    // endregion

    // region Items
    public static final MaterialCollection<Holder<Item>> ITEMS_RAW_ORE_CHUNK = MaterialCollection.createItems(MaterialShape.RAW_ORE_CHUNK, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_POWDERED = MaterialCollection.createItems(MaterialShape.POWDERED, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_INGOT = MaterialCollection.createItems(MaterialShape.INGOT, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_NUGGET = MaterialCollection.createItems(MaterialShape.NUGGET, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_GEAR = MaterialCollection.createItems(MaterialShape.GEAR, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_PLATE = MaterialCollection.createItems(MaterialShape.PLATE, ITEMS);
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
    public static final Holder<CreativeModeTab> CREATIVE_TAB_MATERIALS = CREATIVE_TABS.register("materials", ATCreativeModeTabs::buildMaterialsTab);
    // endregion

    // region ParticleTypes
    // endregion

    private static Holder<Block> registerBlock(String name, BlockFactory blockFactory) {
        return registerBlock(name, blockFactory, UnaryOperator.identity());
    }

    private static Holder<Block> registerBlock(String name, BlockFactory blockFactory, UnaryOperator<BlockBehaviour.Properties> propertiesModifier) {
        return registerBlock(name, blockFactory, propertiesModifier, BlockItem::new);
    }

    private static Holder<Block> registerBlock(String name, BlockFactory blockFactory, BlockItemFactory itemFactory) {
        return registerBlock(name, blockFactory, UnaryOperator.identity(), itemFactory);
    }

    private static Holder<Block> registerBlock(String name, BlockFactory blockFactory, UnaryOperator<BlockBehaviour.Properties> propertiesModifier, BlockItemFactory itemFactory) {
        Holder<Block> block = BLOCKS.registerBlock(name, blockFactory, propertiesModifier);
        ITEMS.registerItem(name, itemFactory.bind(block));
        return block;
    }

    private static Holder<Block> registerMachineBlock(Machine machine) {
        return registerMachineBlock(machine, BlockItem::new);
    }

    private static Holder<Block> registerMachineBlock(Machine machine, BlockItemFactory itemFactory) {
        UnaryOperator<BlockBehaviour.Properties> properties = machineProperties(machine.hasLightEmissionWhileActive());
        return registerBlock(machine.getSerializedName(), machine.getBlockFactory(), properties, itemFactory);
    }

    private static UnaryOperator<BlockBehaviour.Properties> machineProperties(boolean emitsLightWhileActive) {
        return props -> {
            props = props
                    .strength(5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .mapColor(MapColor.METAL);
            if (emitsLightWhileActive) {
                props = props.lightLevel(state -> state.getValue(PropertyHolder.ACTIVE) ? 13 : 0);
            }
            return props;
        };
    }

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
