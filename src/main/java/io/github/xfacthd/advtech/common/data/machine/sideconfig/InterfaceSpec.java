package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttributeMap;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class InterfaceSpec<T extends MachineInstance> {
    private static final InterfaceSpec<?> NONE = builder().build();
    private static final InterfaceType[] TYPES = InterfaceType.values();
    private static final SideAccess[] ACCESSES = SideAccess.values();

    private final Set<Side> validSides;
    private final SideAccessPredicate<T> accessPredicate;
    private final SideAccess[] accessCycle;
    private final int[] accessIndices;
    private final SlotSpec[] slotSpecs;
    private final boolean energy;
    private final boolean energyInput;
    private final boolean energyOutput;

    private InterfaceSpec(
            Set<Side> validSides,
            SideAccessPredicate<T> accessPredicate,
            SideAccess[] accessCycle,
            int[] accessIndices,
            SlotSpec[] slotSpecs,
            boolean energyInput,
            boolean energyOutput
    ) {
        this.validSides = validSides;
        this.accessPredicate = accessPredicate;
        this.accessCycle = accessCycle;
        this.accessIndices = accessIndices;
        this.slotSpecs = slotSpecs;
        this.energy = energyInput || energyOutput;
        this.energyInput = energyInput;
        this.energyOutput = energyOutput;
    }

    public SideConfig<T> instantiate(T machine, Direction facing) {
        return new SideConfig<>(machine, this, facing);
    }

    public SlotSpec getSlotSpec(InterfaceType type) {
        return slotSpecs[type.ordinal()];
    }

    public boolean hasEnergy() {
        return energy;
    }

    public boolean hasEnergyInput() {
        return energyInput;
    }

    public boolean hasEnergyOutput() {
        return energyOutput;
    }

    public boolean hasAnyPort() {
        return !validSides.isEmpty();
    }

    public boolean hasPort(Side side) {
        return validSides.contains(side);
    }

    public boolean isValid(T machine, Side side, SideAccess access) {
        if (validSides.contains(side)) {
            return accessPredicate.test(machine, side, access);
        }
        return access == SideAccess.NONE;
    }

    public SideAccess next(T machine, Side side, SideAccess access) {
        return cycle(machine, side, access, 1);
    }

    public SideAccess previous(T machine, Side side, SideAccess access) {
        return cycle(machine, side, access, -1);
    }

    private SideAccess cycle(T machine, Side side, SideAccess access, int direction) {
        int index = accessIndices[access.ordinal()];
        if (index == -1) {
            return SideAccess.NONE;
        }
        do {
            index += direction;
            access = accessCycle[Mth.positiveModulo(index, accessCycle.length)];
        } while (!accessPredicate.test(machine, side, access));
        return access;
    }

    void computeSlotRanges(SlotRange[] target, EnhancementStorage enhancements, MachineAttributeMap attributes) {
        for (InterfaceType type : TYPES) {
            SlotRangeFunction rangeFunction = slotSpecs[type.ordinal()].rangeFunction();
            for (SideAccess access : ACCESSES) {
                target[slotRangeIndex(type, access)] = rangeFunction.get(access, enhancements, attributes);
            }
        }
    }

    static int slotRangeIndex(InterfaceType type, SideAccess access) {
        return type.ordinal() * SideAccess.COUNT + access.ordinal();
    }

    static <T extends MachineInstance> Builder<T> builder() {
        return new Builder<>();
    }

    @SuppressWarnings("unchecked")
    public static <T extends MachineInstance> InterfaceSpec<T> none() {
        return (InterfaceSpec<T>) NONE;
    }

    static final class Builder<T extends MachineInstance> {
        private final Set<Side> ALL = EnumSet.allOf(Side.class);
        private final Set<Side> ALL_EXCEPT_FRONT = EnumSet.complementOf(EnumSet.of(Side.FRONT));
        private final Set<Side> ALL_EXCEPT_TOP = EnumSet.complementOf(EnumSet.of(Side.TOP));

        private final Set<Side> validSides = EnumSet.noneOf(Side.class);
        private SideAccessPredicate<T> inputPredicate = SideAccessPredicate.False.instance();
        private SideAccessPredicate<T> outputPredicate = SideAccessPredicate.False.instance();
        private boolean none = true;
        private boolean input = false;
        private boolean multiInput = false;
        private boolean output = false;
        private boolean multiOutput = false;
        private final SlotSpec[] slotSpecs = new SlotSpec[InterfaceType.COUNT];
        private boolean energyInput = false;
        private boolean energyOutput = false;

        private Builder() {
            Arrays.fill(slotSpecs, SlotSpec.NONE);
        }

        public Builder<T> withAllSides() {
            return withSides(ALL);
        }

        public Builder<T> withAllSidesExceptFront() {
            return withSides(ALL_EXCEPT_FRONT);
        }

        public Builder<T> withAllSidesExceptTop() {
            return withSides(ALL_EXCEPT_TOP);
        }

        public Builder<T> withAllSidesExcept(Side... sides) {
            return withSides(EnumSet.complementOf(EnumSet.copyOf(Set.of(sides))));
        }

        public Builder<T> withSides(Side... sides) {
            return withSides(Set.of(sides));
        }

        public Builder<T> withSides(Set<Side> sides) {
            validSides.addAll(sides);
            return this;
        }

        public Builder<T> withoutNone() {
            none = false;
            return this;
        }

        public Builder<T> withSingleInput() {
            inputPredicate = SideAccessPredicate.MatchesAccess.singleInput();
            input = true;
            return this;
        }

        public Builder<T> withSideSpecificSingleInput(Predicate<Side> condition) {
            inputPredicate = new SideAccessPredicate.SideSpecific<>(condition, SideAccess.INPUT_ALL);
            input = true;
            return this;
        }

        public Builder<T> withMultiInput() {
            outputPredicate = SideAccessPredicate.MatchesAccess.multiInput();
            input = multiInput = true;
            return this;
        }

        public Builder<T> withConditionalMultiInput(Predicate<T> condition) {
            outputPredicate = new SideAccessPredicate.ConditionalMultiInput<>(condition);
            input = multiInput = true;
            return this;
        }

        public Builder<T> withSingleOutput() {
            outputPredicate = SideAccessPredicate.MatchesAccess.singleOutput();
            output = true;
            return this;
        }

        public Builder<T> withSideSpecificSingleOutput(Predicate<Side> condition) {
            outputPredicate = new SideAccessPredicate.SideSpecific<>(condition, SideAccess.OUTPUT_ALL);
            output = true;
            return this;
        }

        public Builder<T> withMultiOutput() {
            outputPredicate = SideAccessPredicate.MatchesAccess.multiOutput();
            output = multiOutput = true;
            return this;
        }

        public Builder<T> withConditionalMultiOutput(Predicate<T> condition) {
            outputPredicate = new SideAccessPredicate.ConditionalMultiOutput<>(condition);
            output = multiOutput = true;
            return this;
        }

        public Builder<T> withSlots(InterfaceType type, int inputs, int outputs, SlotRangeFunction slotRangeFunction) {
            slotSpecs[type.ordinal()] = new SlotSpec(inputs + outputs, inputs, outputs, slotRangeFunction);
            return this;
        }

        public Builder<T> withEnergyInput() {
            this.energyInput = input;
            return this;
        }

        public Builder<T> withEnergyOutput() {
            this.energyOutput = output;
            return this;
        }

        public InterfaceSpec<T> build() {
            List<SideAccess> accessCycle = new ArrayList<>(SideAccess.COUNT);
            if (none) {
                accessCycle.add(SideAccess.NONE);
            }
            if (input) {
                accessCycle.add(SideAccess.INPUT_ALL);
                if (multiInput) {
                    accessCycle.add(SideAccess.INPUT_MAIN);
                    accessCycle.add(SideAccess.INPUT_SECOND);
                }
            }
            if (output) {
                accessCycle.add(SideAccess.OUTPUT_ALL);
                if (multiOutput) {
                    accessCycle.add(SideAccess.OUTPUT_MAIN);
                    accessCycle.add(SideAccess.OUTPUT_SECOND);
                }
            }
            int[] accessIndices = new int[SideAccess.COUNT];
            Arrays.fill(accessIndices, -1);
            for (int i = 0; i < accessCycle.size(); i++) {
                SideAccess access = accessCycle.get(i);
                accessIndices[access.ordinal()] = i;
            }
            return new InterfaceSpec<>(validSides, assemblePredicate(), accessCycle.toArray(SideAccess[]::new), accessIndices, slotSpecs, energyInput, energyOutput);
        }

        private SideAccessPredicate<T> assemblePredicate() {
            if (inputPredicate == SideAccessPredicate.False.instance()) {
                return outputPredicate;
            }
            if (outputPredicate == SideAccessPredicate.False.instance()) {
                return inputPredicate;
            }
            if (inputPredicate instanceof SideAccessPredicate.MatchesAccess<T>(EnumSet<SideAccess> inputAccesses)) {
                if (outputPredicate instanceof SideAccessPredicate.MatchesAccess<T>(EnumSet<SideAccess> outputAccesses)) {
                    EnumSet<SideAccess> accesses = EnumSet.copyOf(inputAccesses);
                    accesses.addAll(outputAccesses);
                    return new SideAccessPredicate.MatchesAccess<>(accesses);
                }
            }
            return new SideAccessPredicate.Compound<>(inputPredicate, outputPredicate);
        }
    }
}
