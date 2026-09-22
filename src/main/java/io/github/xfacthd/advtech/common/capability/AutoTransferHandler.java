package io.github.xfacthd.advtech.common.capability;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;

public final class AutoTransferHandler {
    private final MachineBlockEntity blockEntity;
    private final long packedPos;

    public AutoTransferHandler(MachineBlockEntity blockEntity, BlockPos pos) {
        this.blockEntity = blockEntity;
        this.packedPos = pos.asLong();
    }

    public void tick(long gameTime, boolean reducedSpeed) {
        // TODO: implement auto-transfer
    }
}
