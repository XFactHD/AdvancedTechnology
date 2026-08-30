package io.github.xfacthd.advtech.common.data.material;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.util.Utils;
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
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class MaterialCollection<V> implements Iterable<V> {
    public static final Predicate<Holder<?>> NAMESPACE_FILTER = holder -> Utils.getKeyOrThrow(holder).identifier().getNamespace().equals(AdvancedTechnology.MOD_ID);
    private static final Material[] MATERIALS = Material.values();

    private final MaterialShape shape;
    private final Map<Material, V> entries;

    private MaterialCollection(MaterialShape shape, Map<Material, V> entries) {
        this.shape = shape;
        this.entries = entries;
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

    public Stream<V> stream() {
        return entries.values().stream();
    }

    public static <V> void forEachKeyFiltered(MaterialCollection<Holder<V>> collection, Consumer<Material> action) {
        forEachEntryFiltered(collection, (material, _) -> action.accept(material));
    }

    public static <V> void forEachValueFiltered(MaterialCollection<Holder<V>> collection, Consumer<? super V> action) {
        collection.stream().filter(NAMESPACE_FILTER).map(Holder::value).forEach(action);
    }

    public static <V> void forEachEntryFiltered(MaterialCollection<Holder<V>> collection, BiConsumer<Material, ? super V> action) {
        collection.entries.entrySet()
                .stream()
                .filter(entry -> NAMESPACE_FILTER.test(entry.getValue()))
                .forEach(entry -> action.accept(entry.getKey(), entry.getValue().value()));
    }

    public static MaterialCollection<Holder<Block>> createBlocks(MaterialShape shape, DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
        return new MaterialCollection<>(shape, buildMap(shape, MaterialShape.Type.BLOCK, (material, spec) -> {
            Holder<Block> block = spec.resolveBlock(material, blockRegister);
            spec.resolveItem(material, itemRegister);
            return block;
        }));
    }

    public static MaterialCollection<Holder<Item>> createItems(MaterialShape shape, DeferredRegister.Items itemRegister) {
        return new MaterialCollection<>(shape, buildMap(shape, MaterialShape.Type.ITEM, (material, spec) -> spec.resolveItem(material, itemRegister)));
    }

    public static <T> MaterialCollection<TagKey<T>> createTags(MaterialShape shape, ResourceKey<? extends Registry<T>> registry) {
        return new MaterialCollection<>(shape, buildMap(shape, shape.getType(), (material, _) -> shape.buildMaterialTagKey(registry, material)));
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

    @FunctionalInterface
    private interface Resolver<T> {
        T apply(Material material, MaterialSpecs.ResolvableSpec spec);
    }
}
