package io.github.xfacthd.advtech.common;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.block.WrenchableBlock;
import io.github.xfacthd.advtech.common.block.debug.CreativeEnergySourceBlock;
import io.github.xfacthd.advtech.common.block.debug.CreativeResourceSourceBlock;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeEnergySourceBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.capability.energy.MachineEnergyHandler;
import io.github.xfacthd.advtech.common.capability.fluid.MachineFluidResourceHandler;
import io.github.xfacthd.advtech.common.data.ATCreativeModeTabs;
import io.github.xfacthd.advtech.common.data.PropertyHolder;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import io.github.xfacthd.advtech.common.data.tool.Tool;
import io.github.xfacthd.advtech.common.item.ToolItem;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.machine.MachineMenuDefinition;
import io.github.xfacthd.advtech.common.menu.machine.producer.ElectricFurnaceMenu;
import io.github.xfacthd.advtech.common.util.factory.BlockFactory;
import io.github.xfacthd.advtech.common.util.factory.BlockItemFactory;
import io.github.xfacthd.advtech.common.util.holder.DeferredBlockEntity;
import io.github.xfacthd.advtech.common.util.holder.DeferredDataComponentType;
import io.github.xfacthd.advtech.common.util.holder.DeferredMenuType;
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
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Collection;
import java.util.Set;
import java.util.function.BiFunction;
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

    public static final Holder<Block> BLOCK_CREATIVE_ITEM_SOURCE = registerBlock("creative_item_source", CreativeResourceSourceBlock::item);
    public static final Holder<Block> BLOCK_CREATIVE_FLUID_SOURCE = registerBlock("creative_fluid_source", CreativeResourceSourceBlock::fluid);
    public static final Holder<Block> BLOCK_CREATIVE_ENERGY_SOURCE = registerBlock("creative_energy_source", CreativeEnergySourceBlock::new);

    public static final Holder<Block> BLOCK_MACHINE_CASING = registerBlock("machine_casing", WrenchableBlock::new, machineProperties(false));

    public static final ObjectCollection<Machine, Block> BLOCKS_MACHINE = new ObjectCollection<>(Machine.class);
    public static final Holder<Block> BLOCK_ELECTRIC_FURNACE = registerMachineBlock(Machine.ELECTRIC_FURNACE);
    // endregion

    // region DataComponents
    public static final DeferredDataComponentType<MachineLevel> DC_TYPE_UPGRADE_LEVEL = DATA_COMPONENTS.registerSimpleComponentType(
            "upgrade_level", MachineLevel.CODEC, MachineLevel.STREAM_CODEC
    );
    public static final DeferredDataComponentType<Enhancement> DC_TYPE_ENHANCEMENT = DATA_COMPONENTS.registerSimpleComponentType(
            "enhancement", Enhancement.CODEC, Enhancement.STREAM_CODEC
    );
    public static final DeferredDataComponentType<MachineLevel> DC_TYPE_MACHINE_LEVEL = DATA_COMPONENTS.registerSimpleComponentType(
            "machine_level", MachineLevel.CODEC, MachineLevel.STREAM_CODEC
    );
    public static final DeferredDataComponentType<SideConfig.Immutable> DC_TYPE_SIDE_CONFIG = DATA_COMPONENTS.registerSimpleComponentType(
            "side_config", SideConfig.Immutable.CODEC, SideConfig.Immutable.STREAM_CODEC
    );
    public static final DeferredDataComponentType<EnhancementStorage.Immutable> DC_TYPE_ENHANCEMENT_MAP = DATA_COMPONENTS.registerSimpleComponentType(
            "enhancement_map", EnhancementStorage.Immutable.CODEC, EnhancementStorage.Immutable.STREAM_CODEC
    );
    public static final DeferredDataComponentType<ItemResource> DC_TYPE_ITEM_RESOURCE = DATA_COMPONENTS.registerSimpleComponentType(
            "item_resource", ItemResource.CODEC, ItemResource.STREAM_CODEC
    );
    public static final DeferredDataComponentType<FluidResource> DC_TYPE_FLUID_RESOURCE = DATA_COMPONENTS.registerSimpleComponentType(
            "fluid_resource", FluidResource.CODEC, FluidResource.STREAM_CODEC
    );
    public static final DeferredDataComponentType<MachineFluidResourceHandler.Immutable> DC_TYPE_IMMUTABLE_FLUID_STORAGE = DATA_COMPONENTS.registerSimpleComponentType(
            "immutable_fluid_storage", MachineFluidResourceHandler.Immutable.CODEC, MachineFluidResourceHandler.Immutable.STREAM_CODEC
    );
    public static final DeferredDataComponentType<MachineEnergyHandler.Immutable> DC_TYPE_IMMUTABLE_ENERGY_STORAGE = DATA_COMPONENTS.registerSimpleComponentType(
            "immutable_energy_storage", MachineEnergyHandler.Immutable.CODEC, MachineEnergyHandler.Immutable.STREAM_CODEC
    );
    // endregion

    // region Items
    public static final MaterialCollection<Holder<Item>> ITEMS_RAW_ORE_CHUNK = MaterialCollection.createItems(MaterialShape.RAW_ORE_CHUNK, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_POWDERED = MaterialCollection.createItems(MaterialShape.POWDERED, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_INGOT = MaterialCollection.createItems(MaterialShape.INGOT, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_NUGGET = MaterialCollection.createItems(MaterialShape.NUGGET, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_GEAR = MaterialCollection.createItems(MaterialShape.GEAR, ITEMS);
    public static final MaterialCollection<Holder<Item>> ITEMS_PLATE = MaterialCollection.createItems(MaterialShape.PLATE, ITEMS);

    public static final ObjectCollection<Tool, Item> ITEMS_TOOL = new ObjectCollection<>(Tool.class);
    public static final Holder<Item> ITEM_WRENCH = registerToolItem(Tool.WRENCH, ToolItem::new);

    public static final ObjectCollection<MachineLevel, Item> ITEMS_MACHINE_UPGRADE = registerMachineUpgradeItems();
    public static final ObjectCollection<Enhancement, Item> ITEMS_ENHANCEMENT = registerEnhancementItems();
    // endregion

    // region BlockEntityTypes
    public static final DeferredBlockEntity<CreativeResourceSourceBlockEntity<ItemResource>> BE_TYPE_CREATIVE_ITEM_SOURCE = BE_TYPES.registerBlockEntity(
            "creative_item_source", CreativeResourceSourceBlockEntity::item, () -> Set.of(BLOCK_CREATIVE_ITEM_SOURCE.value())
    );
    public static final DeferredBlockEntity<CreativeResourceSourceBlockEntity<FluidResource>> BE_TYPE_CREATIVE_FLUID_SOURCE = BE_TYPES.registerBlockEntity(
            "creative_fluid_source", CreativeResourceSourceBlockEntity::fluid, () -> Set.of(BLOCK_CREATIVE_FLUID_SOURCE.value())
    );
    public static final DeferredBlockEntity<CreativeEnergySourceBlockEntity> BE_TYPE_CREATIVE_ENERGY_SOURCE = BE_TYPES.registerBlockEntity(
            "creative_energy_source", CreativeEnergySourceBlockEntity::new, () -> Set.of(BLOCK_CREATIVE_ENERGY_SOURCE.value())
    );

    public static final ObjectCollection<Machine, BlockEntityType<?>> BE_TYPES_MACHINE = new ObjectCollection<>(Machine.class);
    public static final DeferredBlockEntity<ElectricFurnaceBlockEntity> BE_TYPE_ELECTRIC_FURNACE = registerMachineBlockEntity(Machine.ELECTRIC_FURNACE);
    // endregion

    // region MenuTypes
    public static final ObjectCollection<Machine, MenuType<?>> MENU_TYPES_MACHINE = new ObjectCollection<>(Machine.class);
    public static final DeferredMenuType<ElectricFurnaceMenu> MENU_TYPE_ELECTRIC_FURNACE = registerMachineMenu(Machine.ELECTRIC_FURNACE);
    // endregion

    // region RecipeTypes
    // endregion

    // region RecipeSerializers
    // endregion

    // region CreativeTabs
    public static final Holder<CreativeModeTab> CREATIVE_TAB_MATERIALS = CREATIVE_TABS.register("materials", ATCreativeModeTabs::buildMaterialsTab);
    public static final Holder<CreativeModeTab> CREATIVE_TAB_MACHINES = CREATIVE_TABS.register("machines", ATCreativeModeTabs::buildMachinesTab);
    public static final Holder<CreativeModeTab> CREATIVE_TAB_TOOLS = CREATIVE_TABS.register("tools", ATCreativeModeTabs::buildToolsTab);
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
        ITEMS.registerItem(name, itemFactory.bind(block), Item.Properties::useBlockDescriptionPrefix);
        return block;
    }

    private static Holder<Block> registerMachineBlock(Machine machine) {
        return registerMachineBlock(machine, BlockItem::new);
    }

    private static Holder<Block> registerMachineBlock(Machine machine, BlockItemFactory itemFactory) {
        UnaryOperator<BlockBehaviour.Properties> properties = machineProperties(machine.hasLightEmissionWhileActive());
        itemFactory = itemFactory.withPropertyModifier(props -> {
            if (machine.isUpgradeable()) {
                props.component(DC_TYPE_MACHINE_LEVEL, MachineLevel.BASIC);
            }
            return props.component(DC_TYPE_ENHANCEMENT_MAP, EnhancementStorage.Immutable.EMPTY);
        });
        Holder<Block> block = registerBlock(machine.getSerializedName(), machine.getBlockFactory(), properties, itemFactory);
        BLOCKS_MACHINE.put(machine, block);
        return block;
    }

    private static UnaryOperator<BlockBehaviour.Properties> machineProperties(boolean emitsLightWhileActive) {
        return props -> {
            props = props
                    .strength(5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.METAL)
                    .mapColor(MapColor.METAL);
            if (emitsLightWhileActive) {
                props = props.lightLevel(state -> state.getValue(PropertyHolder.ACTIVE) ? 13 : 0);
            }
            return props;
        };
    }

    private static Holder<Item> registerToolItem(Tool tool, BiFunction<Tool, Item.Properties, ToolItem> itemFactory) {
        Holder<Item> item = ITEMS.registerItem(tool.getSerializedName(), props -> itemFactory.apply(tool, props));
        ITEMS_TOOL.put(tool, item);
        return item;
    }

    private static ObjectCollection<MachineLevel, Item> registerMachineUpgradeItems() {
        ObjectCollection<MachineLevel, Item> collection = new ObjectCollection<>(MachineLevel.class);
        for (MachineLevel level : MachineLevel.values()) {
            if (level == MachineLevel.BASIC) {
                continue;
            }
            collection.put(level, ITEMS.registerSimpleItem("machine_upgrade_" + level.getSerializedName(), props -> props.component(DC_TYPE_UPGRADE_LEVEL, level)));
        }
        return collection;
    }

    private static ObjectCollection<Enhancement, Item> registerEnhancementItems() {
        ObjectCollection<Enhancement, Item> collection = new ObjectCollection<>(Enhancement.class);
        for (Enhancement enhancement : Enhancement.values()) {
            collection.put(enhancement, ITEMS.registerSimpleItem("enhancement_" + enhancement.getSerializedName(), props -> props.component(DC_TYPE_ENHANCEMENT, enhancement)));
        }
        return collection;
    }

    private static <T extends MachineBlockEntity> DeferredBlockEntity<T> registerMachineBlockEntity(Machine machine) {
        DeferredBlockEntity<T> blockEntity = BE_TYPES.registerBlockEntity(
                machine.getSerializedName(),
                machine.getBlockEntityFactory(),
                () -> Set.of(BLOCKS_MACHINE.getValue(machine))
        );
        BE_TYPES_MACHINE.put(machine, blockEntity);
        return blockEntity;
    }

    private static <B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> DeferredMenuType<M> registerMachineMenu(Machine machine) {
        MachineMenuDefinition<B, M> definition = machine.getMenuDefinition();
        if (definition == null) {
            throw new IllegalArgumentException("Machine " + machine + " does not have a menu definition");
        }
        DeferredMenuType<M> menuType = MENU_TYPES.registerAdvancedMenuType(machine.getSerializedName(), definition);
        MENU_TYPES_MACHINE.put(machine, menuType);
        return menuType;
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
