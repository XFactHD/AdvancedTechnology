package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.ATObjectIds;
import io.github.xfacthd.advtech.common.data.tool.Tool;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagAppender;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public final class ATItemTagsProvider extends ATTagsProvider<Item> {
    public ATItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.ITEM, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addMaterial(ATObjectIds.BlockItems.BLOCKS_ORE, BlockItemId::item);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_DEEPSLATE_ORE, BlockItemId::item);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_RAW_ORE, BlockItemId::item);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_STORAGE, BlockItemId::item);

        addMaterial(ATObjectIds.Items.ITEMS_RAW_ORE_CHUNK);
        addMaterial(ATObjectIds.Items.ITEMS_POWDERED);
        addMaterial(ATObjectIds.Items.ITEMS_INGOT);
        addMaterial(ATObjectIds.Items.ITEMS_NUGGET);
        addMaterial(ATObjectIds.Items.ITEMS_GEAR);
        addMaterial(ATObjectIds.Items.ITEMS_PLATE);

        for (Tool tool : Tool.values()) {
            Utils.ifPresent(tool.getItemTag(), tag -> tag(tag).add(ATContent.ITEMS_TOOL.getId(tool)));
        }
    }

    @Override
    protected BlockItemTagAppender<Item> tag(TagKey<Item> tag) {
        return new BlockItemTagAppender<>(super.tag(tag)) {
            @Override
            protected ResourceKey<Item> convertElement(BlockItemId element) {
                return element.item();
            }
        };
    }
}
