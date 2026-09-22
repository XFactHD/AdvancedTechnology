package io.github.xfacthd.advtech.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public abstract class BaseBlockEntity extends BlockEntity {
    @Nullable
    private LevelChunk owningChunk = null;

    protected BaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected final Level level() {
        return Objects.requireNonNull(level, "Level not set");
    }

    protected final void setChangedWithoutSignalUpdate() {
        if (owningChunk != null) {
            owningChunk.markUnsaved();
        }
    }

    protected final void syncToClient() {
        level().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public void clearRemoved() {
        owningChunk = level().getChunkAt(worldPosition);
        super.clearRemoved();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        owningChunk = null;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(ValueOutput output) { }
}
