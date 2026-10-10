package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.common.ATContent;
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
        ATContent.ITEMS_RAW_ORE_CHUNK.forEachCustomValue(this::generateFlatMaterialItem);
        ATContent.ITEMS_POWDERED.forEachCustomValue(this::generateFlatMaterialItem);
        ATContent.ITEMS_INGOT.forEachCustomValue(this::generateFlatMaterialItem);
        ATContent.ITEMS_NUGGET.forEachCustomValue(this::generateFlatMaterialItem);
        ATContent.ITEMS_GEAR.forEachCustomValue(this::generateFlatMaterialItem);
        ATContent.ITEMS_PLATE.forEachCustomValue(this::generateFlatMaterialItem);

        generateFlatItem(ATContent.ITEM_WRENCH.value(), "tool/");

        for (Item item : ATContent.ITEMS_MACHINE_UPGRADE.values()) {
            generateFlatItem(item, "tool/");
        }
        for (Item item : ATContent.ITEMS_ENHANCEMENT.values()) {
            generateFlatItem(item, "tool/");
        }
    }

    private void generateFlatMaterialItem(Holder<Item> item) {
        generateFlatItem(item.value(), "material/");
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
