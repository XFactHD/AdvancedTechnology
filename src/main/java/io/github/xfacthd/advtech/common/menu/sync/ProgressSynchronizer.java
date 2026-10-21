package io.github.xfacthd.advtech.common.menu.sync;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import net.minecraft.world.inventory.DataSlot;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

public final class ProgressSynchronizer {
    private final DataSlot totalSlot;
    private final DataSlot elapsedSlot;

    private ProgressSynchronizer(DataSlot totalSlot, DataSlot elapsedSlot) {
        this.totalSlot = totalSlot;
        this.elapsedSlot = elapsedSlot;
    }

    public float getProgress() {
        int total = totalSlot.get();
        return total > 0 ? (elapsedSlot.get() / (float) total) : 0F;
    }

    public static @Nullable ProgressSynchronizer create(Machine machine, @Nullable MachineBlockEntity blockEntity, UnaryOperator<DataSlot> slotRegistrar) {
        if (!machine.hasProgress()) {
            return null;
        }

        DataSlot totalSlot;
        DataSlot elapsedSlot;
        if (blockEntity != null) {
            Provider provider = (Provider) blockEntity;
            totalSlot = new ReadOnlyDataSlot(provider::getTotalProgress);
            elapsedSlot = new ReadOnlyDataSlot(provider::getElapsedProgress);
        } else {
            totalSlot = DataSlot.standalone();
            elapsedSlot = DataSlot.standalone();
        }
        return new ProgressSynchronizer(slotRegistrar.apply(totalSlot), slotRegistrar.apply(elapsedSlot));
    }

    public interface Provider {
        int getTotalProgress();

        int getElapsedProgress();
    }
}
