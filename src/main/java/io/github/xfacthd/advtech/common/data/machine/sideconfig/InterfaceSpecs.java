package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;

import java.util.function.UnaryOperator;

public final class InterfaceSpecs {
    // region Producers
    public static final InterfaceSpec<ElectricFurnaceBlockEntity> ELECTRIC_FURNACE = spec(
            builder -> builder
                    .withAllSidesExceptFront()
                    .withSingleInput()
                    .withSingleOutput()
                    .withSlots(InterfaceType.ITEM, 1, 1, SlotRangeFunction.simple(0, 1))
                    .withEnergyInput()
    );
    // endregion

    // region Generators
    // endregion

    // region Utility
    // endregion

    // region Storage
    // endregion

    // region Transport
    // endregion

    // region Weapons
    // endregion

    private static <T extends MachineInstance> InterfaceSpec<T> spec(UnaryOperator<InterfaceSpec.Builder<T>> builderOperator) {
        return builderOperator.apply(InterfaceSpec.builder()).build();
    }

    private InterfaceSpecs() { }
}
