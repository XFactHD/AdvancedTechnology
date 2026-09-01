package io.github.xfacthd.advtech.common.util.factory;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

@FunctionalInterface
public interface BlockFactory extends Function<BlockBehaviour.Properties, Block> {
    @Override
    Block apply(BlockBehaviour.Properties properties);
}
