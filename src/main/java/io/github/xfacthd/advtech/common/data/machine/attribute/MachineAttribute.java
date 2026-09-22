package io.github.xfacthd.advtech.common.data.machine.attribute;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum MachineAttribute implements StringRepresentable {
    SPEED,
    ENERGY_FACTOR,
    ENERGY_STORAGE,
    FLUID_STORAGE,
    RANGE,
    ENHANCEMENT_SLOTS,
    ITEM_AUTO_TRANSFER_SIZE,
    FLUID_AUTO_TRANSFER_SIZE,
    SECONDARY_OUTPUT_CHANCE,
    ;

    public static final Codec<MachineAttribute> CODEC = StringRepresentable.fromEnum(MachineAttribute::values);

    private final String name = toString().toLowerCase(Locale.ROOT);

    @Override
    public String getSerializedName() {
        return name;
    }

    public enum Operation implements StringRepresentable {
        SET_VALUE(true, (_, _, mod) -> Math.round(mod), (_, _, mod) -> mod),
        SET_MULTIPLIED_BASE(true, (base, _, mod) -> Math.round(base * mod), (base, _, mod) -> base * mod),
        ADD_VALUE(false, (_, acc, mod) -> acc + Math.round(mod), (_, acc, mod) -> acc + mod),
        ADD_MULTIPIED_BASE(false, (base, acc, mod) -> acc + Math.round(base * mod), (base, acc, mod) -> acc + base * mod),
        ;

        private final String name = toString().toLowerCase(Locale.ROOT);
        private final boolean overwrites;
        private final IntOperator intOperator;
        private final FloatOperator floatOperator;

        Operation(boolean overwrites, IntOperator intOperator, FloatOperator floatOperator) {
            this.overwrites = overwrites;
            this.intOperator = intOperator;
            this.floatOperator = floatOperator;
        }

        public boolean overwrites() {
            return overwrites;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @FunctionalInterface
        private interface IntOperator {
            int apply(int baseValue, int accValue, float modifier);
        }

        @FunctionalInterface
        private interface FloatOperator {
            float apply(float baseValue, float accValue, float modifier);
        }
    }

    public record BaseValue(MachineAttribute attribute, float value) {
        public BaseValue(MachineAttribute attribute) {
            this(attribute, 0F);
        }
    }

    public record Modifier(MachineAttribute attribute, Operation operation, float value) {
        public int apply(int baseValue, int accValue) {
            return operation.intOperator.apply(baseValue, accValue, value);
        }

        public float apply(float baseValue, float accValue) {
            return operation.floatOperator.apply(baseValue, accValue, value);
        }
    }
}
