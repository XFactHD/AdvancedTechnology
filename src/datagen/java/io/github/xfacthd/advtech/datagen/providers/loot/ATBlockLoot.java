package io.github.xfacthd.advtech.datagen.providers.loot;

import com.google.common.collect.Iterables;
import io.github.xfacthd.advtech.common.ATContent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;

final class ATBlockLoot extends BlockLootSubProvider {
    ATBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Iterables.transform(ATContent.getRegisteredBlocks(), Holder::value);
    }
}
