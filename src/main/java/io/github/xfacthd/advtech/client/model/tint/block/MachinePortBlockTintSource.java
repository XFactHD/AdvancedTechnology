package io.github.xfacthd.advtech.client.model.tint.block;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public record MachinePortBlockTintSource(Side side) implements BlockTintSource {
    private static final Map<Side, BlockTintSource> SOURCES = Util.makeEnumMap(Side.class, MachinePortBlockTintSource::new);

    public static BlockTintSource get(Side side) {
        return SOURCES.get(side);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof MachineBlockEntity machine) {
            return machine.getSideConfig().get(side).getTintColor();
        }
        return color(state);
    }

    @Override
    public int color(BlockState state) {
        return SideAccess.NONE.getTintColor();
    }
}
