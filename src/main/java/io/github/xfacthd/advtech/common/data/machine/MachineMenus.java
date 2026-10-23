package io.github.xfacthd.advtech.common.data.machine;

import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.menu.machine.MachineMenuDefinition;
import io.github.xfacthd.advtech.common.menu.machine.producer.ElectricFurnaceMenu;

public final class MachineMenus {
    // region Producers
    public static final MachineMenuDefinition.Builder<ElectricFurnaceBlockEntity, ElectricFurnaceMenu> ELECTRIC_FURNACE =
            MachineMenuDefinition.builder(ElectricFurnaceMenu::new).size(176, 187);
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

    private MachineMenus() { }
}
