package io.github.xfacthd.advtech.common.data.machine.enhancement;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

public enum Enhancement implements StringRepresentable {
    SPEED           (1, 5, AttributeConfigs.Enhancements.SPEED),
    ENERGY_STORAGE  (3, 1, AttributeConfigs.Enhancements.ENERGY_STORAGE),
    RANGE           (4, 1, AttributeConfigs.Enhancements.RANGE),
    SECONDARY_CHANCE(1, 5, AttributeConfigs.Enhancements.SECONDARY_CHANCE),
    SECONDARY_VOID  (1, 1, AttributeConfigs.Enhancements.SECONDARY_VOID),
    FLUID_CRAFTING  (1, 1, AttributeConfigs.Enhancements.FLUID_CRAFTING),
    FUEL_EFFICIENY  (1, 5, AttributeConfigs.Enhancements.FUEL_EFFICIENCY),
    ;

    private static final Enhancement[] VALUES = values();
    public static final Codec<Enhancement> CODEC = StringRepresentable.fromEnum(Enhancement::values);
    private static final IntFunction<Enhancement> BY_ID = ByIdMap.continuous(Enhancement::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final StreamCodec<ByteBuf, Enhancement> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enhancement::ordinal);
    public static final int MAX_SLOTS = 4;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final int levels;
    private final int maxCount;
    private final Map<MachineAttribute, MachineAttribute.Modifier[]> modifiers = new EnumMap<>(MachineAttribute.class);
    private final Set<Enhancement> compatibleEnhancements = new ReferenceOpenHashSet<>();

    Enhancement(int levels, int maxCount, List<ModifierSpec> attribSpecs) {
        this.levels = levels;
        this.maxCount = maxCount;
        for (ModifierSpec spec : attribSpecs) {
            spec.build(modifiers, levels, maxCount);
        }
    }

    public int getLevels() {
        return levels;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public MachineAttribute.@Nullable Modifier getAttributeModifier(MachineAttribute attribute, int level, int count) {
        MachineAttribute.Modifier[] mods = modifiers.get(attribute);
        return mods != null ? mods[modifierIndex(level, count, maxCount)] : null;
    }

    public boolean isCompatibleWith(Enhancement other) {
        return compatibleEnhancements.contains(other);
    }

    public String makeLevelName(int level) {
        String name = "enhancement_" + getSerializedName();
        if (levels > 1) {
            name += "_" + level;
        }
        return name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    private static int modifierIndex(int level, int count, int maxCount) {
        return level * maxCount + (count - 1);
    }

    static {
        for (Enhancement value : VALUES) {
            outer: for (Enhancement other : VALUES) {
                if (other == value) {
                    continue;
                }

                @SuppressWarnings("NullableProblems")
                Set<MachineAttribute> sharedAttributes = Sets.intersection(value.modifiers.keySet(), other.modifiers.keySet());
                if (!sharedAttributes.isEmpty()) {
                    for (MachineAttribute attribute : sharedAttributes) {
                        MachineAttribute.Modifier selfMod = value.modifiers.get(attribute)[0];
                        MachineAttribute.Modifier otherMod = other.modifiers.get(attribute)[0];
                        if (selfMod.operation().overwrites() || otherMod.operation().overwrites()) {
                            continue outer;
                        }
                    }
                }
                value.compatibleEnhancements.add(other);
            }
        }
    }

    public record ModifierSpec(MachineAttribute attribute, MachineAttribute.Operation operation, ValueFunction valueFunction) {
        public void build(Map<MachineAttribute, MachineAttribute.Modifier[]> modifiers, int levels, int maxCount) {
            MachineAttribute.Modifier[] mods = new MachineAttribute.Modifier[levels * maxCount];
            for (int level = 0; level < levels; level++) {
                for (int count = 1; count <= maxCount; count++) {
                    float value = valueFunction.apply(level, count);
                    mods[modifierIndex(level, count, maxCount)] = new MachineAttribute.Modifier(attribute, operation, value);
                }
            }
            modifiers.put(attribute, mods);
        }

        @FunctionalInterface
        public interface ValueFunction {
            float apply(int level, int count);
        }
    }
}
