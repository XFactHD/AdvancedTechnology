package io.github.xfacthd.advtech.client.model.tint.block;

import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class MachineLevelBlockTintSource implements BlockTintSource {
    public static final BlockTintSource INSTANCE = new MachineLevelBlockTintSource();

    private MachineLevelBlockTintSource() {}

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MachineInstance machine) {
            return machine.getMachineLevel().getTintColor();
        }
        return color(state);
    }

    @Override
    public int color(BlockState state) {
        return MachineLevel.BASIC.getTintColor();
    }
}
