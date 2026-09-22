package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import io.github.xfacthd.advtech.common.data.machine.MachineInstance;

import java.util.EnumSet;
import java.util.function.Predicate;

sealed interface SideAccessPredicate<T extends MachineInstance> {
    boolean test(T machine, Side side, SideAccess access);

    record False<T extends MachineInstance>() implements SideAccessPredicate<T> {
        private static final False<?> INSTANCE = new False<>();

        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            return false;
        }

        @SuppressWarnings("unchecked")
        static <T extends MachineInstance> False<T> instance() {
            return (False<T>) INSTANCE;
        }
    }

    record MatchesAccess<T extends MachineInstance>(EnumSet<SideAccess> accesses) implements SideAccessPredicate<T> {
        private static final MatchesAccess<?> SINGLE_INPUT = new MatchesAccess<>(EnumSet.of(SideAccess.NONE, SideAccess.INPUT_ALL));
        private static final MatchesAccess<?> MULTI_INPUT = new MatchesAccess<>(EnumSet.of(SideAccess.NONE, SideAccess.INPUT_ALL, SideAccess.INPUT_MAIN, SideAccess.INPUT_SECOND));
        private static final MatchesAccess<?> SINGLE_OUTPUT = new MatchesAccess<>(EnumSet.of(SideAccess.NONE, SideAccess.OUTPUT_ALL));
        private static final MatchesAccess<?> MULTI_OUTPUT = new MatchesAccess<>(EnumSet.of(SideAccess.NONE, SideAccess.OUTPUT_ALL, SideAccess.OUTPUT_MAIN, SideAccess.OUTPUT_SECOND));

        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            return accesses.contains(access);
        }

        @SuppressWarnings("unchecked")
        static <T extends MachineInstance> MatchesAccess<T> singleInput() {
            return (MatchesAccess<T>) SINGLE_INPUT;
        }

        @SuppressWarnings("unchecked")
        static <T extends MachineInstance> MatchesAccess<T> multiInput() {
            return (MatchesAccess<T>) MULTI_INPUT;
        }

        @SuppressWarnings("unchecked")
        static <T extends MachineInstance> MatchesAccess<T> singleOutput() {
            return (MatchesAccess<T>) SINGLE_OUTPUT;
        }

        @SuppressWarnings("unchecked")
        static <T extends MachineInstance> MatchesAccess<T> multiOutput() {
            return (MatchesAccess<T>) MULTI_OUTPUT;
        }
    }

    record SideSpecific<T extends MachineInstance>(Predicate<Side> condition, SideAccess access) implements SideAccessPredicate<T> {
        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            return condition.test(side) && access == this.access;
        }
    }

    record ConditionalMultiInput<T extends MachineInstance>(Predicate<T> condition) implements SideAccessPredicate<T> {
        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            return condition.test(machine) ? access.isInput() : access == SideAccess.INPUT_ALL;
        }
    }

    record ConditionalMultiOutput<T extends MachineInstance>(Predicate<T> condition) implements SideAccessPredicate<T> {
        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            return condition.test(machine) ? access.isOutput() : access == SideAccess.OUTPUT_ALL;
        }
    }

    record Compound<T extends MachineInstance>(SideAccessPredicate<T>... predicates) implements SideAccessPredicate<T> {
        @SafeVarargs
        public Compound { }

        @Override
        public boolean test(T machine, Side side, SideAccess access) {
            for (SideAccessPredicate<T> predicate : predicates) {
                if (predicate.test(machine, side, access)) {
                    return true;
                }
            }
            return false;
        }
    }
}
