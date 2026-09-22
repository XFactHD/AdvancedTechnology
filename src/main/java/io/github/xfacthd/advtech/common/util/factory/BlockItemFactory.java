package io.github.xfacthd.advtech.common.util.factory;

import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

@FunctionalInterface
public interface BlockItemFactory extends BiFunction<Block, Item.Properties, BlockItem> {
    @Override
    BlockItem apply(Block block, Item.Properties properties);

    default BlockItemFactory withPropertyModifier(UnaryOperator<Item.Properties> modifier) {
        return (block, props) -> apply(block, modifier.apply(props));
    }

    default ItemFactory bind(Holder<Block> block) {
        return properties -> apply(block.value(), properties);
    }
}
