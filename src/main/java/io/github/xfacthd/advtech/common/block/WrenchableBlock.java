package io.github.xfacthd.advtech.common.block;

import io.github.xfacthd.advtech.common.blockentity.ConfigurableBlockEntity;
import io.github.xfacthd.advtech.common.data.tool.ATItemAbilities;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;

public class WrenchableBlock extends Block {
    public WrenchableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        boolean sneaking = player.isShiftKeyDown();
        if (!sneaking && stack.canPerformAction(ATItemAbilities.WRENCH_ROTATE)) {
            return rotateWithWrench(level, pos, state, hitResult);
        } else if (sneaking && stack.canPerformAction(ATItemAbilities.WRENCH_DISMANTLE)) {
            return dismantleWithWrench(level, pos, state, player);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    protected InteractionResult rotateWithWrench(Level level, BlockPos pos, BlockState state, BlockHitResult hitResult) {
        if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (!level.isClientSide()) {
            Direction side = hitResult.getDirection();
            Direction newDir;
            if (Utils.isY(side)) {
                newDir = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise();
            } else {
                newDir = side;
            }
            level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.HORIZONTAL_FACING, newDir));
        }
        return InteractionResult.SUCCESS;
    }

    protected InteractionResult dismantleWithWrench(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            ItemStack stack = new ItemStack(state.getBlock());
            if (level.getBlockEntity(pos) instanceof ConfigurableBlockEntity be) {
                DataComponentMap.Builder builder = DataComponentMap.builder();
                be.collectDataComponents(builder, ConfigurableBlockEntity.Collector.WRENCH);
                stack.applyComponents(builder.build());
            }
            if (!player.hasInfiniteMaterials() || !player.getInventory().contains(stack)) {
                if (!player.addItem(stack)) {
                    player.drop(stack, false, Prediction.SERVER_ONLY);
                }
            }

            FluidState fluidState = level.getFluidState(pos);
            boolean destroyed = level.setBlockAndUpdate(pos, fluidState.createLegacyBlock());
            if (destroyed) {
                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
            }
            level.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 1F, 1.1F);
        }
        return InteractionResult.SUCCESS;
    }
}
