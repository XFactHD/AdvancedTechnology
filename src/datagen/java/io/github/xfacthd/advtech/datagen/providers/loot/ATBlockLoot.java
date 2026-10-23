package io.github.xfacthd.advtech.datagen.providers.loot;

import com.google.common.collect.Iterables;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class ATBlockLoot extends BlockLootSubProvider {
    private static final List<DataComponentType<?>> DEFAULT_MACHINE_COMPONENTS = List.of(
            ATContent.DC_TYPE_MACHINE_LEVEL.value(),
            ATContent.DC_TYPE_ENHANCEMENT_MAP.value(),
            ATContent.DC_TYPE_SIDE_CONFIG.value(),
            ATContent.DC_TYPE_IMMUTABLE_FLUID_STORAGE.value(),
            ATContent.DC_TYPE_IMMUTABLE_ENERGY_STORAGE.value()
    );

    public static LootTableProvider.SubProviderEntry create() {
        return new LootTableProvider.SubProviderEntry(ATBlockLoot::new, LootContextParamSets.BLOCK);
    }

    private ATBlockLoot(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.VANILLA_SET, context);
    }

    @Override
    protected void generate() {
        ATContent.BLOCKS_ORE.forEachCustom(Holder::value, this::addOreDrop);
        ATContent.BLOCKS_DEEPSLATE_ORE.forEachCustom(Holder::value, this::addOreDrop);
        ATContent.BLOCKS_RAW_ORE.forEachCustomValue(Holder::value, this::dropSelf);
        ATContent.BLOCKS_STORAGE.forEachCustomValue(Holder::value, this::dropSelf);

        dropSelf(ATContent.BLOCK_MACHINE_CASING.value());
        dropMachine(ATContent.BLOCK_ELECTRIC_FURNACE.value());
    }

    private void addOreDrop(Material material, Block block) {
        add(block, innerBlock -> createOreDrop(innerBlock, ATContent.ITEMS_RAW_ORE_CHUNK.get(material).value()));
    }

    private void dropMachine(Block block, DataComponentType<?>... copiedComponents) {
        CopyComponentsFunction.Builder componentsFunction = CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY);
        for (DataComponentType<?> type : Iterables.concat(DEFAULT_MACHINE_COMPONENTS, Arrays.asList(copiedComponents))) {
            componentsFunction.include(type);
        }
        LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(applyExplosionDecay(block, LootItem.lootTableItem(block).apply(componentsFunction)));
        add(block, LootTable.lootTable().withPool(applyExplosionCondition(block, pool)));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Iterables.transform(ATContent.getRegisteredBlocks(), Holder::value);
    }
}
