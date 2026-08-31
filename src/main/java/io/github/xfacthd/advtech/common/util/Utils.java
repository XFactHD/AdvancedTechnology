package io.github.xfacthd.advtech.common.util;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Utils {
    private static final Identifier ID_TEMPLATE = Utils.id(AdvancedTechnology.MOD_ID, "");

    public static Identifier id(String path) {
        return ID_TEMPLATE.withPath(path);
    }

    public static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static <T> ResourceKey<T> getKeyOrThrow(Holder<T> holder) {
        return holder.unwrapKey().orElseThrow(
                () -> new IllegalArgumentException("Direct holders and unbound reference holders are not supported")
        );
    }

    public static <K extends Enum<K>, V> Map<K, V> asEnumMap(Collection<V> values, Function<V, K> keyExtractor) {
        return new EnumMap<>(values.stream().collect(Collectors.toMap(keyExtractor, Function.identity())));
    }

    private Utils() { }
}
