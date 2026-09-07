package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.stream.Stream;

public final class ATItemModelProvider extends ATModelProvider {
    public ATItemModelProvider(PackOutput output) {
        super(output, "Item");
    }

    @Override
    protected void registerModels() {
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_RAW_ORE_CHUNK, this::generateFlatItem);
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_POWDERED, this::generateFlatItem);
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_INGOT, this::generateFlatItem);
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_NUGGET, this::generateFlatItem);
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_GEAR, this::generateFlatItem);
        MaterialCollection.forEachValueFiltered(ATContent.ITEMS_PLATE, this::generateFlatItem);

        generateFlatItem(ATContent.ITEM_WRENCH.value(), "tool/");

        for (Holder<Item> item : ATContent.ITEMS_MACHINE_UPGRADE.values()) {
            generateFlatItem(item.value(), "tool/");
        }
        for (Holder<Item> item : ATContent.ITEMS_ENHANCEMENT.values()) {
            generateFlatItem(item.value(), "tool/");
        }
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> !(item.value() instanceof BlockItem));
    }
}
