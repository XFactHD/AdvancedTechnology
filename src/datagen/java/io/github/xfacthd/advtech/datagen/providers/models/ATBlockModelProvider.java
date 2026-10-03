package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.client.render.item.debug.CreativeFluidSourceBlockItemRenderer;
import io.github.xfacthd.advtech.client.render.item.debug.CreativeItemSourceBlockItemRenderer;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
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
    private static final Material TEX_MACHINE_BOTTOM = new Material(Utils.id("block/machine/casing_bottom"));
    private static final Material TEX_MACHINE_TOP = new Material(Utils.id("block/machine/casing_top"));
    private static final Material TEX_MACHINE_SIDE = new Material(Utils.id("block/machine/casing_side"));

    public ATBlockModelProvider(PackOutput output) {
        super(output, "Block");
    }

    @Override
    protected void registerModels() {
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_RAW_ORE, block -> createTrivialCube(block, "material/"));
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_STORAGE, block -> createTrivialCube(block, "material/"));

        createTrivialBlock(ATContent.BLOCK_CREATIVE_ITEM_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeItemSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_FLUID_SOURCE.value(), "debug/", CUBE_DEBUG_HOLLOW, modelId -> {
            ItemModel.Unbaked renderer = ItemModelUtils.specialModel(modelId, CreativeFluidSourceBlockItemRenderer.Unbaked.INSTANCE);
            return ItemModelUtils.composite(ItemModelUtils.plainModel(modelId), renderer);
        });
        createTrivialBlock(ATContent.BLOCK_CREATIVE_ENERGY_SOURCE.value(), "debug/", CUBE_DEBUG);

        createTrivialBlock(ATContent.BLOCK_MACHINE_CASING.value(), "machine/", _ -> {
            TextureMapping mapping = new TextureMapping()
                    .put(TextureSlot.BOTTOM, TEX_MACHINE_BOTTOM)
                    .put(TextureSlot.TOP, TEX_MACHINE_TOP)
                    .put(TextureSlot.SIDE, TEX_MACHINE_SIDE);
            return new TexturedModel(mapping, ModelTemplates.CUBE_BOTTOM_TOP);
        });
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> item.value() instanceof BlockItem);
    }
}
