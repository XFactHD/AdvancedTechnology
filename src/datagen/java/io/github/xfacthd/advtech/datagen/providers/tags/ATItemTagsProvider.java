package io.github.xfacthd.advtech.datagen.providers.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public final class ATItemTagsProvider extends ATTagsProvider<Item> {
    public ATItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, BuiltInRegistries.ITEM, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
    }
}
