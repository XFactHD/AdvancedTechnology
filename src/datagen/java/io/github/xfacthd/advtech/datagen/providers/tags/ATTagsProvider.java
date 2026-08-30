package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

abstract class ATTagsProvider<T> extends TagsProvider<T> {
    private final Registry<T> registry;

    protected ATTagsProvider(PackOutput output, Registry<T> registry, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registry.key(), registries, AdvancedTechnology.MOD_ID);
        this.registry = registry;
    }

    protected final void addMaterial(MaterialCollection<Holder<T>> collection) {
        addMaterial(collection, Function.identity());
    }

    protected final <V> void addMaterial(MaterialCollection<Holder<V>> collection, Function<V, T> converter) {
        MaterialShape shape = collection.getShape();
        TagKey<T> groupKey = shape.buildGroupTagKey(registryKey);
        TagAppender<T> groupAppender = tag(groupKey);
        MaterialCollection.forEachEntryFiltered(collection, (material, value) -> {
            TagKey<T> materialKey = shape.buildMaterialTagKey(registryKey, material);
            if (materialKey.location().getPath().startsWith(groupKey.location().getPath())) {
                groupAppender.addTag(materialKey);
            }
            tag(materialKey).add(converter.apply(value));
        });
    }

    @Override
    protected final ObjectTagAppender<T> tag(TagKey<T> tag) {
        return new ObjectTagAppender<>(super.tag(tag), registry);
    }
}
