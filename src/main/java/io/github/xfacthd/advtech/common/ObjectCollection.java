package io.github.xfacthd.advtech.common;

import com.google.common.collect.Iterables;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

import java.util.EnumMap;
import java.util.function.BiConsumer;

public final class ObjectCollection<K extends Enum<K>, V> {
    private final EnumMap<K, Holder<V>> entries;

    ObjectCollection(Class<K> keyClass) {
        this.entries = new EnumMap<>(keyClass);
    }

    void put(K key, Holder<V> value) {
        entries.put(key, value);
    }

    public ResourceKey<V> getId(K key) {
        return getHolder(key).key();
    }

    public V getValue(K key) {
        return getHolder(key).value();
    }

    @SuppressWarnings("unchecked")
    public <T extends V> T getTyped(K key) {
        return (T) getValue(key);
    }

    public Holder<V> getHolder(K key) {
        Holder<V> holder = entries.get(key);
        if (holder == null) {
            throw new IllegalArgumentException("No value registered for " + key);
        }
        return holder;
    }

    public Iterable<V> values() {
        return Iterables.transform(entries.values(), Holder::value);
    }

    public void forEachId(BiConsumer<K, ResourceKey<V>> action) {
        entries.forEach((k, v) -> action.accept(k, v.key()));
    }

    public void forEachValue(BiConsumer<K, V> action) {
        entries.forEach((k, v) -> action.accept(k, v.value()));
    }

    public void forEachHolder(BiConsumer<K, Holder<V>> action) {
        entries.forEach(action);
    }
}
