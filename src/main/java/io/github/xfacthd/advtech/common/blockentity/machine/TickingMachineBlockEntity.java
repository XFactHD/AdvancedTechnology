package io.github.xfacthd.advtech.common.blockentity.machine;

import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.tickgroup.TickGroup;
import io.github.xfacthd.advtech.common.tickgroup.TickGroupManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TickingMachineBlockEntity extends MachineBlockEntity implements TickGroup.Entry {
    protected TickingMachineBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(machine, pos, state);
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        TickGroupManager.add(this);
    }

    @Override
    public void setRemoved() {
        TickGroupManager.remove(this);
        super.setRemoved();
    }

    @Override
    public final Level getHostLevel() {
        return level();
    }
}
