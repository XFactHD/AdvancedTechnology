package io.github.xfacthd.advtech.common.block.debug;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public final class CreativeResourceSourceBlock<T extends Resource> extends Block implements EntityBlock {
    private final Supplier<BlockEntityType<CreativeResourceSourceBlockEntity<T>>> blockEntityType;
    private final Function<ItemStack, @Nullable T> resourceExtractor;
    private final boolean clearWithEmptyHand;

    private CreativeResourceSourceBlock(
            Supplier<BlockEntityType<CreativeResourceSourceBlockEntity<T>>> blockEntityType,
            Function<ItemStack, @Nullable T> resourceExtractor,
            boolean clearWithEmptyHand,
            Properties properties
    ) {
        super(properties.noLootTable().noOcclusion());
        this.blockEntityType = blockEntityType;
        this.resourceExtractor = resourceExtractor;
        this.clearWithEmptyHand = clearWithEmptyHand;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        T resource;
        if (stack.isEmpty() || (resource = resourceExtractor.apply(stack)) == null) {
            return InteractionResult.FAIL;
        }

        CreativeResourceSourceBlockEntity<T> blockEntity;
        if (!level.isClientSide() && (blockEntity = blockEntityType.get().getBlockEntity(level, pos)) != null) {
            blockEntity.setResource(resource);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        CreativeResourceSourceBlockEntity<T> blockEntity;
        if (clearWithEmptyHand && (blockEntity = blockEntityType.get().getBlockEntity(level, pos)) != null && !blockEntity.getResource().isEmpty()) {
            if (!level.isClientSide()) {
                blockEntity.clearResource();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityType.get().create(pos, state);
    }

    public static CreativeResourceSourceBlock<ItemResource> item(Properties properties) {
        return new CreativeResourceSourceBlock<>(ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE, ItemResource::of, true, properties);
    }

    public static CreativeResourceSourceBlock<FluidResource> fluid(Properties properties) {
        Function<ItemStack, @Nullable FluidResource> extractor = stack -> {
            ResourceHandler<FluidResource> fluidHandler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
            if (fluidHandler != null && fluidHandler.size() > 0) {
                return fluidHandler.getResource(0);
            }
            return null;
        };
        return new CreativeResourceSourceBlock<>(ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE, extractor, false, properties);
    }
}
