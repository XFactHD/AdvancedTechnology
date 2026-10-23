package io.github.xfacthd.advtech.common.tickgroup.impl;

import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.tickgroup.TickGroup;

public final class ElectricFurnaceTickGroup extends TickGroup<ElectricFurnaceBlockEntity> {
    public static final Type<ElectricFurnaceBlockEntity> TYPE = new Type<>(ElectricFurnaceTickGroup::new);

    @Override
    protected void tickChunk(Chunk<ElectricFurnaceBlockEntity> chunk, long gameTime) {
        for (ElectricFurnaceBlockEntity entry : chunk) {
            boolean parked = entry.isParked();
            if (!parked) {
                entry.parkIfNeeded(entry.tick(), gameTime);
            }
            entry.getAutoTransferHandler().tick(gameTime, parked);
        }
    }

    @Override
    protected String getProfilerKey() {
        return "advtech:electric_furnace";
    }

    @Override
    protected Type<ElectricFurnaceBlockEntity> type() {
        return TYPE;
    }
}
