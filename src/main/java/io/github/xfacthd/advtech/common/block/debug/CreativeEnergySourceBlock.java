package io.github.xfacthd.advtech.common.block.debug;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeEnergySourceBlockEntity;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class CreativeEnergySourceBlock extends Block implements EntityBlock {
    public CreativeEnergySourceBlock(Properties properties) {
        super(properties.noLootTable());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeEnergySourceBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        if (!level.isClientSide()) {
            return Utils.createTicker(ATContent.BE_TYPE_CREATIVE_ENERGY_SOURCE.value(), type, CreativeEnergySourceBlockEntity::tick);
        }
        return null;
    }
}
