package io.github.xfacthd.advtech.common.util.factory;

import net.minecraft.world.item.Item;

import java.util.function.Function;

@FunctionalInterface
public interface ItemFactory extends Function<Item.Properties, Item> {
    @Override
    Item apply(Item.Properties properties);
}
