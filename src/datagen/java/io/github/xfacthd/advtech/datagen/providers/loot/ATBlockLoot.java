package io.github.xfacthd.advtech.datagen.providers.loot;

import com.google.common.collect.Iterables;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.Set;

public final class ATBlockLoot extends BlockLootSubProvider {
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
    }

    private void addOreDrop(Material material, Block block) {
        add(block, innerBlock -> createOreDrop(innerBlock, ATContent.ITEMS_RAW_ORE_CHUNK.get(material).value()));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Iterables.transform(ATContent.getRegisteredBlocks(), Holder::value);
    }
}
