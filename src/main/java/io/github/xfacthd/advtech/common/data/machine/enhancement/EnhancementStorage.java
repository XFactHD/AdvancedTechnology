package io.github.xfacthd.advtech.common.data.machine.enhancement;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public final class EnhancementStorage extends EnhancementAccess implements ValueIOSerializable {
    private static final Codec<Map<Enhancement, Integer>> MAP_CODEC = Codec.unboundedMap(Enhancement.CODEC, ExtraCodecs.POSITIVE_INT);
    public static final String NBT_KEY = "enhancements";

    private final MachineInstance machine;

    public EnhancementStorage(MachineInstance machine) {
        super(machine.type(), machine::getEnhancementSlotCount);
        this.machine = machine;
    }

    @Override
    public void add(Enhancement enhancement) {
        if (!canAdd(enhancement)) {
            throw new IllegalArgumentException("Cannot add enhancement " + enhancement);
        }

        Integer prevCount = enhancements.get(enhancement);
        int finalCount;
        if (prevCount != null) {
            finalCount = prevCount + 1;
        } else {
            finalCount = 1;
        }
        enhancements.put(enhancement, Math.min(enhancement.getMaxCount(), finalCount));
        machine.onEnhancementsChanged();
    }

    @Override
    public void remove(Enhancement enhancement) {
        Integer count = enhancements.get(enhancement);
        if (count == null) {
            throw new IllegalArgumentException("Cannot remove non-existent enhancement " + enhancement);
        }

        int finalCount = count - 1;
        if (finalCount > 0) {
            enhancements.put(enhancement, finalCount);
        } else {
            enhancements.remove(enhancement);
        }
        machine.onEnhancementsChanged();
    }

    public float applyModifiers(MachineAttribute attribute, float baseValue) {
        float accValue = baseValue;
        for (Map.Entry<Enhancement, Integer> entry : enhancements.entrySet()) {
            MachineAttribute.Modifier modifier = entry.getKey().getAttributeModifier(attribute, entry.getValue());
            if (modifier != null) {
                accValue = modifier.apply(baseValue, accValue);
            }
        }
        return accValue;
    }

    public Immutable immutable() {
        if (isEmpty()) {
            return Immutable.EMPTY;
        }
        return Immutable.copyOf(enhancements);
    }

    public void apply(Immutable immutable) {
        boolean changed = false;
        for (Map.Entry<Enhancement, Integer> entry : immutable.enhancements.entrySet()) {
            Integer prev = enhancements.put(entry.getKey(), entry.getValue());
            if (prev == null || !prev.equals(entry.getValue())) {
                changed = true;
            }
        }
        if (changed) {
            machine.onEnhancementsChanged();
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(NBT_KEY, MAP_CODEC, enhancements);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read(NBT_KEY, MAP_CODEC).ifPresent(enhancements::putAll);
    }

    public static final class Immutable {
        public static final Codec<Immutable> CODEC = EnhancementStorage.MAP_CODEC
                .xmap(Immutable::copyOf, imm -> imm.enhancements);
        public static final StreamCodec<ByteBuf, Immutable> STREAM_CODEC = ByteBufCodecs.map(
                Immutable::makeEmptyMap,
                Enhancement.STREAM_CODEC,
                ByteBufCodecs.VAR_INT
        ).map(Immutable::new, imm -> imm.enhancements);
        public static final Immutable EMPTY = new Immutable(makeEmptyMap(0));

        private final Map<Enhancement, Integer> enhancements;

        private Immutable(Map<Enhancement, Integer> enhancements) {
            this.enhancements = enhancements;
        }

        private static Immutable copyOf(Map<Enhancement, Integer> enhancements) {
            return new Immutable(new EnumMap<>(enhancements));
        }

        private static Map<Enhancement, Integer> makeEmptyMap(int ignoredSize) {
            return new EnumMap<>(Enhancement.class);
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            return obj == this || (obj instanceof Immutable other && enhancements.equals(other.enhancements));
        }

        @Override
        public int hashCode() {
            return enhancements.hashCode();
        }
    }
}
