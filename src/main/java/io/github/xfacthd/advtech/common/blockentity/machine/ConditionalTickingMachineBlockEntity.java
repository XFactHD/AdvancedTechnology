package io.github.xfacthd.advtech.common.blockentity.machine;

import io.github.xfacthd.advtech.common.data.PropertyHolder;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class ConditionalTickingMachineBlockEntity extends ParkableTickingMachineBlockEntity {
    private static final long MIN_ACTIVE_TIME = 50L;

    private boolean active = false;
    private long lastStateChange = 0L;
    private boolean stateChangeDeferred;

    protected ConditionalTickingMachineBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(machine, pos, state);
    }

    public final void setActive(boolean active) {
        if (this.active == active && !stateChangeDeferred) {
            return;
        }

        long gameTime = level().getGameTime();
        if (!active && gameTime - lastStateChange < MIN_ACTIVE_TIME) {
            stateChangeDeferred = true;
        } else if (stateChangeDeferred) {
            stateChangeDeferred = false;
        } else if (this.active != active) {
            setActiveInternal(active);
        }
        lastStateChange = gameTime;
    }

    @Override
    final void onParked() {
        handleDeferredStateChange();
    }

    private void handleDeferredStateChange() {
        if (stateChangeDeferred) {
            setActiveInternal(false);
            stateChangeDeferred = false;
        }
    }

    private void setActiveInternal(boolean active) {
        Level level = getLevel();
        if (level != null) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(PropertyHolder.ACTIVE, active));
            this.active = active;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!level().isClientSide()) {
            handleDeferredStateChange();
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("active");
        output.discard("deferred");
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        active = input.getBooleanOr("active", false);
        stateChangeDeferred = input.getBooleanOr("deferred", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (active) {
            output.putBoolean("active", true);
        }
        if (stateChangeDeferred) {
            output.putBoolean("deferred", true);
        }
    }
}
