package io.github.xfacthd.advtech.common.blockentity.machine;

import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.tickgroup.TickGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ParkableTickingMachineBlockEntity extends TickingMachineBlockEntity implements TickGroup.ParkableEntry {
    private long lastSuccessfulTick = 0L;
    private boolean parked = true;

    protected ParkableTickingMachineBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(machine, pos, state);
    }

    protected abstract boolean canWork();

    void onParked() {}

    @Override
    public final boolean isParked() {
        return parked;
    }

    @Override
    public final void parkIfNeeded(boolean success, long gameTime) {
        if (success) {
            lastSuccessfulTick = gameTime;
        } else if (gameTime - lastSuccessfulTick > TickGroup.PARKABLE_MAX_IDLE_TICKS) {
            parked = true;
            onParked();
        }
    }

    @Override
    protected void onItemSlotChanged(int slot) {
        super.onItemSlotChanged(slot);
        tryUnpark();
    }

    @Override
    protected void onFluidSlotChanged(int slot) {
        super.onFluidSlotChanged(slot);
        tryUnpark();
    }

    @Override
    protected void onEnergyChanged() {
        super.onEnergyChanged();
        tryUnpark();
    }

    private void tryUnpark() {
        if (parked && canWork()) {
            parked = false;
        }
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        tryUnpark();
    }

    @Override
    public void setRemoved() {
        parked = true;
        super.setRemoved();
    }
}
