package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.tool.Tool;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public final class ATItemTagsProvider extends ATTagsProvider<Item> {
    public ATItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, BuiltInRegistries.ITEM, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addMaterial(ATContent.BLOCKS_ORE, Block::asItem);
        addMaterial(ATContent.BLOCKS_DEEPSLATE_ORE, Block::asItem);
        addMaterial(ATContent.BLOCKS_RAW_ORE, Block::asItem);
        addMaterial(ATContent.BLOCKS_STORAGE, Block::asItem);

        addMaterial(ATContent.ITEMS_RAW_ORE_CHUNK);
        addMaterial(ATContent.ITEMS_POWDERED);
        addMaterial(ATContent.ITEMS_INGOT);
        addMaterial(ATContent.ITEMS_NUGGET);
        addMaterial(ATContent.ITEMS_GEAR);
        addMaterial(ATContent.ITEMS_PLATE);

        for (Tool tool : Tool.values()) {
            Utils.ifPresent(tool.getItemTag(), tag -> tag(tag).add(ATContent.ITEMS_TOOL.getValue(tool)));
        }
    }
}
