package io.github.xfacthd.advtech.common.menu.sync;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import net.minecraft.world.inventory.DataSlot;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

public final class EnergyStorageSynchronizer {
    private final DataSlot capacitySlot;
    private final DataSlot storedSlot;

    private EnergyStorageSynchronizer(DataSlot capacitySlot, DataSlot storedSlot) {
        this.capacitySlot = capacitySlot;
        this.storedSlot = storedSlot;
    }

    public int getCapacity() {
        return capacitySlot.get();
    }

    public int getStored() {
        return storedSlot.get();
    }

    public static @Nullable EnergyStorageSynchronizer create(Machine machine, @Nullable MachineBlockEntity blockEntity, Consumer<DataSlot> slotRegistrar) {
        if (!machine.getInterfaceSpec().hasEnergy()) {
            return null;
        }

        DataSlot capacity;
        DataSlot stored;
        if (blockEntity != null) {
            EnergyHandler energyHandler = Objects.requireNonNull(blockEntity.getEnergyHandler());
            capacity = new ReadOnlyDataSlot(energyHandler::getCapacityAsInt);
            stored = new ReadOnlyDataSlot(energyHandler::getAmountAsInt);
        } else {
            capacity = DataSlot.standalone();
            stored = DataSlot.standalone();
        }
        slotRegistrar.accept(capacity);
        slotRegistrar.accept(stored);
        return new EnergyStorageSynchronizer(capacity, stored);
    }
}
