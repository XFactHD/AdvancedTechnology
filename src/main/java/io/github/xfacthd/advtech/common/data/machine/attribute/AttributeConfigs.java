package io.github.xfacthd.advtech.common.data.machine.attribute;

import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;

import java.util.List;

public final class AttributeConfigs {
    public static final class Machines {
        // region Producers
        // endregion

        // region Generators
        // endregion

        // region Utility
        // endregion

        // region Storage
        // endregion

        private Machines() { }
    }

    public static final class Levels {
        public static final List<MachineAttribute.Modifier> BASIC = List.of(
                new MachineAttribute.Modifier(MachineAttribute.SPEED, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 1F),
                new MachineAttribute.Modifier(MachineAttribute.ENERGY_STORAGE, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 1F),
                new MachineAttribute.Modifier(MachineAttribute.ITEM_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 8),
                new MachineAttribute.Modifier(MachineAttribute.FLUID_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 1000),
                new MachineAttribute.Modifier(MachineAttribute.ENHANCEMENT_SLOTS, MachineAttribute.Operation.SET_VALUE, 0)
        );
        public static final List<MachineAttribute.Modifier> ADVANCED = List.of(
                new MachineAttribute.Modifier(MachineAttribute.SPEED, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 1.5F),
                new MachineAttribute.Modifier(MachineAttribute.ENERGY_STORAGE, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 2F),
                new MachineAttribute.Modifier(MachineAttribute.ITEM_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 16),
                new MachineAttribute.Modifier(MachineAttribute.FLUID_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 2500),
                new MachineAttribute.Modifier(MachineAttribute.ENHANCEMENT_SLOTS, MachineAttribute.Operation.SET_VALUE, 1)
        );
        public static final List<MachineAttribute.Modifier> ELITE = List.of(
                new MachineAttribute.Modifier(MachineAttribute.SPEED, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 2F),
                new MachineAttribute.Modifier(MachineAttribute.ENERGY_STORAGE, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 4F),
                new MachineAttribute.Modifier(MachineAttribute.ITEM_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 32),
                new MachineAttribute.Modifier(MachineAttribute.FLUID_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 5000),
                new MachineAttribute.Modifier(MachineAttribute.ENHANCEMENT_SLOTS, MachineAttribute.Operation.SET_VALUE, 2)
        );
        public static final List<MachineAttribute.Modifier> ULTIMATE = List.of(
                new MachineAttribute.Modifier(MachineAttribute.SPEED, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 3F),
                new MachineAttribute.Modifier(MachineAttribute.ENERGY_STORAGE, MachineAttribute.Operation.SET_MULTIPLIED_BASE, 8F),
                new MachineAttribute.Modifier(MachineAttribute.ITEM_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 64),
                new MachineAttribute.Modifier(MachineAttribute.FLUID_AUTO_TRANSFER_SIZE, MachineAttribute.Operation.SET_VALUE, 10000),
                new MachineAttribute.Modifier(MachineAttribute.ENHANCEMENT_SLOTS, MachineAttribute.Operation.SET_VALUE, 4)
        );

        private Levels() { }
    }

    public static final class Enhancements {
        public static final List<Enhancement.ModifierSpec> SPEED = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.SPEED, MachineAttribute.Operation.ADD_MULTIPIED_BASE, (_, count) -> 1 + count),
                new Enhancement.ModifierSpec(MachineAttribute.ENERGY_FACTOR, MachineAttribute.Operation.ADD_VALUE, (_, count) -> count * .1F)
        );
        public static final List<Enhancement.ModifierSpec> ENERGY_STORAGE = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.ENERGY_STORAGE, MachineAttribute.Operation.ADD_MULTIPIED_BASE, (level, _) -> level + 1)
        );
        public static final List<Enhancement.ModifierSpec> RANGE = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.RANGE, MachineAttribute.Operation.ADD_MULTIPIED_BASE, (level, _) -> level + 1)
        );
        public static final List<Enhancement.ModifierSpec> SECONDARY_CHANCE = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.SECONDARY_OUTPUT_CHANCE, MachineAttribute.Operation.ADD_VALUE, (_, count) -> switch (count) {
                    case 1 -> .5F;
                    case 2 -> .75F;
                    case 3 -> 1.5F;
                    case 4 -> 3F;
                    case 5 -> 5F;
                    default -> throw new IllegalArgumentException("Invalid count: " + count);
                }),
                new Enhancement.ModifierSpec(MachineAttribute.ENERGY_FACTOR, MachineAttribute.Operation.ADD_VALUE, (_, count) -> count * .1F)
        );
        public static final List<Enhancement.ModifierSpec> SECONDARY_VOID = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.SECONDARY_OUTPUT_CHANCE, MachineAttribute.Operation.SET_VALUE, (_, _) -> 0F)
        );
        public static final List<Enhancement.ModifierSpec> FLUID_CRAFTING = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.FLUID_HANDLING, MachineAttribute.Operation.SET_VALUE, (_, _) -> 1F)
        );
        public static final List<Enhancement.ModifierSpec> FUEL_EFFICIENCY = List.of(
                new Enhancement.ModifierSpec(MachineAttribute.ENERGY_FACTOR, MachineAttribute.Operation.ADD_VALUE, (_, count) -> count * .2F)
        );

        private Enhancements() { }
    }

    private AttributeConfigs() { }
}
