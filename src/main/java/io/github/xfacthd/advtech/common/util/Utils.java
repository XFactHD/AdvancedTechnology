package io.github.xfacthd.advtech.common.util;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Utils {
    private static final Identifier ID_TEMPLATE = Utils.id(AdvancedTechnology.MOD_ID, "");
    private static final Component[] DIRECTION_TRANSLATIONS = Util.make(() -> {
        Component[] arr = new Component[6];
        for (Direction dir : Direction.values()) {
            arr[dir.ordinal()] = Utils.translate("value", "dir." + dir.getSerializedName());
        }
        return arr;
    });

    public static Identifier id(String path) {
        return ID_TEMPLATE.withPath(path);
    }

    public static Identifier defaultId(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    public static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(Utils.id(path));
    }

    public static <T> ResourceKey<T> getKeyOrThrow(Holder<T> holder) {
        return holder.unwrapKey().orElseThrow(
                () -> new IllegalArgumentException("Direct holders and unbound reference holders are not supported")
        );
    }

    public static <K extends Enum<K>, V> Map<K, V> asEnumMap(Collection<V> values, Function<V, K> keyExtractor) {
        return new EnumMap<>(values.stream().collect(Collectors.toMap(keyExtractor, Function.identity())));
    }

    public static <E extends BlockEntity, A extends BlockEntity> @Nullable BlockEntityTicker<A> createTicker(
            BlockEntityType<E> exceptedType,
            BlockEntityType<A> actualType,
            Consumer<E> ticker
    ) {
        return BaseEntityBlock.createTickerHelper(actualType, exceptedType, (_, _, _, blockEntity) -> ticker.accept(blockEntity));
    }

    public static <T> void ifPresent(@Nullable T value, Consumer<T> action) {
        if (value != null) {
            action.accept(value);
        }
    }

    public static MutableComponent translate(@Nullable String prefix, @Nullable String postfix, Object... arguments) {
        return Component.translatable(translationKey(prefix, postfix), arguments);
    }

    public static MutableComponent translate(@Nullable String prefix, @Nullable String postfix) {
        return Component.translatable(translationKey(prefix, postfix));
    }

    public static String translationKey(@Nullable String prefix, @Nullable String postfix) {
        String key = "";
        if (prefix != null) {
            key = prefix + ".";
        }
        key += AdvancedTechnology.MOD_ID;
        if (postfix != null) {
            key += "." + postfix;
        }
        return key;
    }

    public static String translateConfig(String type, String key) {
        return translationKey("config", type + "." + key);
    }

    public static Component translateDirection(Direction dir) {
        return DIRECTION_TRANSLATIONS[dir.ordinal()];
    }

    public static boolean isY(Direction dir) {
        return dir.getAxis() == Direction.Axis.Y;
    }

    public static void dropItemResourceHandlerContents(Level level, BlockPos pos, ResourceHandler<ItemResource> itemHandler) {
        for (int i = 0; i < itemHandler.size(); i++) {
            int count = itemHandler.getAmountAsInt(i);
            if (count > 0) {
                ItemResource resource = itemHandler.getResource(i);
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), resource.toStack(count));
            }
        }
    }

    private Utils() { }
}
