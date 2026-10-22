package io.github.xfacthd.advtech.common.block.machine;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.block.WrenchableBlock;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.PropertyHolder;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.menu.machine.MachineMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

public class MachineBlock extends WrenchableBlock implements EntityBlock {
    private final Machine machine;

    public MachineBlock(Machine machine, Properties properties) {
        this.machine = machine;
        super(properties);
        if (machine.hasActiveState()) {
            registerDefaultState(defaultBlockState().setValue(PropertyHolder.ACTIVE, false));
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        if (machine.isRotatable()) {
            builder.add(BlockStateProperties.HORIZONTAL_FACING);
        }
        if (machine.hasActiveState()) {
            builder.add(PropertyHolder.ACTIVE);
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockState = defaultBlockState();
        if (machine.isRotatable()) {
            Direction facing = context.getHorizontalDirection().getOpposite();
            blockState = blockState.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        }
        return blockState;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack itemStack) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MachineBlockEntity be) {
            be.initializeConfiguration();
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        MachineLevel machineLevel = stack.get(ATContent.DC_TYPE_UPGRADE_LEVEL);
        if (machineLevel != null) {
            return applyItem(level, pos, player, stack, machineLevel, MachineBlockEntity::canUpgradeTo, MachineBlockEntity::setMachineLevel);
        }
        Enhancement enhancement = stack.get(ATContent.DC_TYPE_ENHANCEMENT);
        if (enhancement != null) {
            return applyItem(level, pos, player, stack, enhancement, MachineBlockEntity::canApplyEnhancement, MachineBlockEntity::applyEnhancement);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        MachineMenuProvider menuProvider = machine.getMenuDefinition();
        if (menuProvider != null) {
            if (!level.isClientSide()) {
                player.openMenu(menuProvider.bind(pos));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return machine.getBlockEntityFactory().create(pos, state);
    }

    protected static <T> InteractionResult applyItem(
            Level level,
            BlockPos pos,
            Player player,
            ItemStack stack,
            T argument,
            BiPredicate<MachineBlockEntity, T> condition,
            ItemApplicator<T> applicator
    ) {
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity be) || !condition.test(be, argument)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            applicator.apply(be, argument);
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @FunctionalInterface
    protected interface ItemApplicator<T> {
        void apply(MachineBlockEntity blockEntity, T argument);
    }
}
