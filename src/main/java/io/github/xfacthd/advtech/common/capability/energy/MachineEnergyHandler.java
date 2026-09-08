package io.github.xfacthd.advtech.common.capability.energy;

import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class MachineEnergyHandler extends SimpleEnergyHandler {
    private final boolean canInsert;
    private final boolean canExtract;
    private final Runnable changeListener;

    public MachineEnergyHandler(Machine machine, Runnable changeListener) {
        int capacity = (int) machine.getAttributeBaseValue(MachineAttribute.ENERGY_STORAGE);
        super(capacity, capacity / 10);
        // TODO: get I/O flags from interface spec once renamed and adjusted
        this.canInsert = true;
        this.canExtract = true;
        this.changeListener = changeListener;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        return canInsert ? super.insert(amount, transaction) : 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return canExtract ? super.extract(amount, transaction) : 0;
    }

    public int insertInternal(int amount, TransactionContext transaction) {
        return super.insert(amount, transaction);
    }

    public int extractInternal(int amount, TransactionContext transaction) {
        return super.extract(amount, transaction);
    }

    @Override
    protected void onEnergyChanged(int previousAmount) {
        changeListener.run();
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        maxInsert = maxExtract = capacity / 10;
        energy = Math.min(energy, capacity);
    }

    @Override
    public void serialize(ValueOutput output) {
        ValueOutput childOutput = output.child("energy");
        childOutput.putInt("capacity", capacity);
        childOutput.putInt("stored", energy);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.child("energy").ifPresent(childInput -> {
            capacity = childInput.getIntOr("capacity", capacity);
            energy = childInput.getIntOr("stored", 0);
        });
    }
}
