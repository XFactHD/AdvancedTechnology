package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

public final class ATItemTagsProvider extends ItemTagsProvider {
    public ATItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, AdvancedTechnology.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
    }

    @Override
    @SuppressWarnings("ClassEscapesDefinedScope")
    protected ObjectTagAppender<Item> tag(TagKey<Item> tag) {
        return new ObjectTagAppender<>(super.tag(tag), BuiltInRegistries.ITEM);
    }
}
