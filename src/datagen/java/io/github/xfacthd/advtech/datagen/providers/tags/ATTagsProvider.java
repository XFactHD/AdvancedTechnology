package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;

abstract class ATTagsProvider<T> extends TagsProvider<T> {
    protected ATTagsProvider(PackOutput output, ResourceKey<? extends Registry<T>> registry, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registry, registries, AdvancedTechnology.MOD_ID);
    }

    protected final void addMaterial(MaterialCollection<ResourceKey<T>> collection) {
        addMaterial(collection, key -> key);
    }

    protected final <V> void addMaterial(MaterialCollection<V> collection, KeyExtractor<V, T> converter) {
        addMaterial(collection, converter, true);
    }

    protected final <V> void addMaterial(MaterialCollection<V> collection, KeyExtractor<V, T> converter, boolean addToGroup) {
        MaterialShape shape = collection.getShape();
        TagKey<T> groupKey = shape.buildGroupTagKey(registryKey);
        TagAppender<T> groupAppender = tag(groupKey);
        collection.forEachCustom((material, value) -> {
            TagKey<T> materialKey = shape.buildMaterialTagKey(registryKey, material);
            if (addToGroup && materialKey.location().getPath().startsWith(groupKey.location().getPath())) {
                groupAppender.addTag(materialKey);
            }
            tag(materialKey).add(converter.apply(value));
        });
    }

    @FunctionalInterface
    public interface KeyExtractor<V, T> {
        ResourceKey<T> apply(V value);
    }
}
