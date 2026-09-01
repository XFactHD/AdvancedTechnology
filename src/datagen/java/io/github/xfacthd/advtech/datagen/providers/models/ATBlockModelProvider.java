package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.client.render.item.debug.CreativeFluidSourceBlockItemRenderer;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeItemSourceBlockItemRenderer;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.stream.Stream;

public final class ATBlockModelProvider extends ATModelProvider {
    private static final TexturedModel.Provider CUBE_DEBUG = TexturedModel.createDefault(block -> createCubeMapping(block, "debug/"), ModelTemplates.CUBE_ALL);
    private static final TexturedModel.Provider CUBE_DEBUG_HOLLOW = CUBE_DEBUG.updateTemplate(
            template -> template.extend().parent(Utils.id("block/debug/cube_hollow")).build()
    );

    public ATBlockModelProvider(PackOutput output) {
        super(output, "Block");
    }

    @Override
    protected void registerModels() {
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_RAW_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_STORAGE, blockModels()::createTrivialCube);

        createTrivialBlock(ATContent.BLOCK_CREATIVE_ITEM_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeItemSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_FLUID_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeFluidSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_ENERGY_SOURCE.value(), "debug/", CUBE_DEBUG);
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> item.value() instanceof BlockItem);
    }
}
