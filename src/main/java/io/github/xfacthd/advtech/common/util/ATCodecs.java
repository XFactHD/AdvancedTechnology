package io.github.xfacthd.advtech.common.util;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

import java.util.Map;
import java.util.function.IntFunction;

public final class ATCodecs {
    public static <K extends Enum<K>, V> Codec<V[]> makeEnumArrayCodec(Codec<K> keyCodec, Codec<V> valueCodec, K[] enumValues, IntFunction<V[]> valueArrayFactory) {
        return Codec.unboundedMap(keyCodec, valueCodec).xmap(
                map -> {
                    V[] array = valueArrayFactory.apply(enumValues.length);
                    for (K key : enumValues) {
                        array[key.ordinal()] = map.get(key);
                    }
                    return array;
                },
                array -> {
                    Map<K, V> map = new Reference2ObjectOpenHashMap<>();
                    for (K key : enumValues) {
                        map.put(key, array[key.ordinal()]);
                    }
                    return map;
                }
        );
    }

    private ATCodecs() { }
}
