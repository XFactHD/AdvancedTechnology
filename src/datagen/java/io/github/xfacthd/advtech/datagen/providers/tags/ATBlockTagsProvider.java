package io.github.xfacthd.advtech.datagen.providers.tags;

import io.github.xfacthd.advtech.common.data.ATObjectIds;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagAppender;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public final class ATBlockTagsProvider extends ATTagsProvider<Block> {
    public ATBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.BLOCK, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        addMaterial(ATObjectIds.BlockItems.BLOCKS_ORE, BlockItemId::block);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_DEEPSLATE_ORE, BlockItemId::block);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_RAW_ORE, BlockItemId::block);
        addMaterial(ATObjectIds.BlockItems.BLOCKS_STORAGE, BlockItemId::block);
    }

    @Override
    protected BlockItemTagAppender<Block> tag(TagKey<Block> tag) {
        return new BlockItemTagAppender<>(super.tag(tag)) {
            @Override
            protected ResourceKey<Block> convertElement(BlockItemId element) {
                return element.block();
            }
        };
    }
}
