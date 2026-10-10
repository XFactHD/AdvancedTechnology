package io.github.xfacthd.advtech.common.data.material;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public final class MaterialCollection<V> implements Iterable<V> {
    private static final Material[] MATERIALS = Material.values();

    private final MaterialShape shape;
    private final Map<Material, V> entries;
    private final Map<Material, V> customEntries;

    private MaterialCollection(MaterialShape shape, Map<Material, V> entries, NamespaceExtractor<V> namespaceExtractor) {
        this(shape, entries, filterMap(entries, namespaceExtractor));
    }

    private MaterialCollection(MaterialShape shape, Map<Material, V> entries, Map<Material, V> customEntries) {
        this.shape = shape;
        this.entries = entries;
        this.customEntries = customEntries;
    }

    public MaterialShape getShape() {
        return shape;
    }

    public V get(Material material) {
        V value = entries.get(material);
        if (value == null) {
            throw new IllegalArgumentException("Material " + material + " does not have a " + shape);
        }
        return value;
    }

    @Override
    public Iterator<V> iterator() {
        return entries.values().iterator();
    }

    public <T> MaterialCollection<T> map(Function<V, T> mapper) {
        return new MaterialCollection<>(shape, mapEntries(entries, mapper), mapEntries(customEntries, mapper));
    }

    public void forEachCustom(BiConsumer<Material, V> action) {
        customEntries.forEach(action);
    }

    public <T> void forEachCustom(Function<V, T> mapper, BiConsumer<Material, T> action) {
        customEntries.forEach((material, value) -> action.accept(material, mapper.apply(value)));
    }

    public void forEachCustomKey(Consumer<Material> action) {
        customEntries.keySet().forEach(action);
    }

    public void forEachCustomValue(Consumer<V> action) {
        customEntries.values().forEach(action);
    }

    public <T> void forEachCustomValue(Function<V, T> mapper, Consumer<T> action) {
        customEntries.values().forEach(value -> action.accept(mapper.apply(value)));
    }

    public static MaterialCollection<Holder<Block>> createBlocks(MaterialShape shape, DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
        return new MaterialCollection<>(shape, buildMap(shape, MaterialShape.Type.BLOCK, (material, spec) -> {
            Holder<Block> block = spec.resolveBlock(material, blockRegister);
            spec.resolveItem(material, itemRegister);
            return block;
        }), NamespaceExtractor.holder());
    }

    public static MaterialCollection<Holder<Item>> createItems(MaterialShape shape, DeferredRegister.Items itemRegister) {
        return new MaterialCollection<>(shape, buildMap(shape, MaterialShape.Type.ITEM, (material, spec) -> spec.resolveItem(material, itemRegister)), NamespaceExtractor.holder());
    }

    public static <T> MaterialCollection<TagKey<T>> createTags(MaterialShape shape, ResourceKey<? extends Registry<T>> registry) {
        return new MaterialCollection<>(shape, buildMap(shape, shape.getType(), (material, _) -> shape.buildMaterialTagKey(registry, material)), NamespaceExtractor.tagKey());
    }

    private static <T> Map<Material, T> buildMap(MaterialShape shape, MaterialShape.Type type, Resolver<T> handler) {
        shape.assertType(type);

        Map<Material, T> entries = new EnumMap<>(Material.class);
        for (Material material : MATERIALS) {
            MaterialSpecs.ResolvableSpec spec = MaterialSpecs.getSpec(material, shape);
            if (spec != null) {
                entries.put(material, handler.apply(material, spec));
            }
        }
        return entries;
    }

    private static <T> Map<Material, T> filterMap(Map<Material, T> entries, NamespaceExtractor<T> namespaceExtractor) {
        Map<Material, T> customEntries = new EnumMap<>(Material.class);
        entries.forEach((material, value) -> {
            if (namespaceExtractor.getNamespace(value).equals(AdvancedTechnology.MOD_ID)) {
                customEntries.put(material, value);
            }
        });
        return customEntries;
    }

    private static <V, T> Map<Material, T> mapEntries(Map<Material, V> entries, Function<V, T> mapper) {
        Map<Material, T> mappedEntries = new EnumMap<>(Material.class);
        entries.forEach((material, value) -> mappedEntries.put(material, mapper.apply(value)));
        return mappedEntries;
    }

    @FunctionalInterface
    private interface Resolver<T> {
        T apply(Material material, MaterialSpecs.ResolvableSpec spec);
    }

    @FunctionalInterface
    private interface NamespaceExtractor<V> {
        String getNamespace(V value);

        static <T> NamespaceExtractor<Holder<T>> holder() {
            return holder -> holder.key().identifier().getNamespace();
        }

        static <T> NamespaceExtractor<TagKey<T>> tagKey() {
            return key -> key.location().getNamespace();
        }
    }
}
