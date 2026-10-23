package io.github.xfacthd.advtech.client.screen.machine.producer;

import io.github.xfacthd.advtech.client.screen.machine.AbstractMachineMenuScreen;
import io.github.xfacthd.advtech.client.screen.widget.EnergyStorageWidget;
import io.github.xfacthd.advtech.client.screen.widget.ProgressBarWidget;
import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import io.github.xfacthd.advtech.common.menu.machine.producer.ElectricFurnaceMenu;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.Objects;

public final class ElectricFurnaceScreen extends AbstractMachineMenuScreen<ElectricFurnaceBlockEntity, ElectricFurnaceMenu> {
    private static final Identifier BACKGROUND = Utils.id("textures/gui/machine/electric_furnace.png");
    private static final int ENERGY_X = 9;
    private static final int ENERGY_Y = 23;
    private static final int PROGRESS_X = 77;
    private static final int PROGRESS_Y = 45;

    private final EnergyStorageWidget energyStorage;
    private final ProgressBarWidget progressBar;

    public ElectricFurnaceScreen(ElectricFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, BACKGROUND, title);
        this.energyStorage = new EnergyStorageWidget(0, 0, Objects.requireNonNull(menu.getEnergyStorage()));
        this.progressBar = new ProgressBarWidget(0, 0, menu);
    }

    @Override
    protected void registerElements() {
        super.registerElements();
        addRenderableOnly(energyStorage);
        addRenderableOnly(progressBar);
        addMachineSlot(menu.getSlot(ElectricFurnaceBlockEntity.SLOT_INPUT), SideAccess.INPUT_MAIN);
        addMachineSlot(menu.getSlot(ElectricFurnaceBlockEntity.SLOT_OUTPUT), SideAccess.OUTPUT_MAIN);
    }

    @Override
    protected void repositionElements() {
        super.repositionElements();
        energyStorage.setPosition(getLeftPos() + ENERGY_X, getTopPos() + ENERGY_Y);
        progressBar.setPosition(getLeftPos() + PROGRESS_X, getTopPos() + PROGRESS_Y);
    }
}
