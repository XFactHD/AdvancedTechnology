package io.github.xfacthd.advtech.datagen.providers.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public final class ATBlockTagsProvider extends ATTagsProvider<Block> {
    public ATBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, BuiltInRegistries.BLOCK, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
    }
}
