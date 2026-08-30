package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;

abstract class ATTagsProvider<T> extends TagsProvider<T> {
    private final Registry<T> registry;

    protected ATTagsProvider(PackOutput output, Registry<T> registry, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registry.key(), registries, AdvancedTechnology.MOD_ID);
        this.registry = registry;
    }

    @Override
    protected final ObjectTagAppender<T> tag(TagKey<T> tag) {
        return new ObjectTagAppender<>(super.tag(tag), registry);
    }
}
