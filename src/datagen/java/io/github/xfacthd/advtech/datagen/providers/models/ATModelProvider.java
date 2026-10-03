package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

abstract class ATModelProvider extends ModelProvider {
    private final String type;
    @Nullable
    private BlockModelGenerators blockModels;
    @Nullable
    private ItemModelGenerators itemModels;

    protected ATModelProvider(PackOutput output, String type) {
        super(output, AdvancedTechnology.MOD_ID);
        this.type = type;
    }

    @Override
    protected final void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        this.blockModels = blockModels;
        this.itemModels = itemModels;
        registerModels();
    }

    protected abstract void registerModels();

    protected final BlockModelGenerators blockModels() {
        return Objects.requireNonNull(blockModels);
    }

    protected final ItemModelGenerators itemModels() {
        return Objects.requireNonNull(itemModels);
    }

    protected final void generateFlatItem(Item item) {
        itemModels().generateFlatItem(item, ModelTemplates.FLAT_ITEM);
    }

    protected final void generateFlatItem(Item item, String prefix) {
        Identifier model = ModelTemplates.FLAT_ITEM.create(getLocation(item, prefix), createFlatMapping(item, prefix), itemModels().modelOutput);
        itemModels().itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    protected final void createTrivialCube(Block block, String prefix) {
        createTrivialBlock(block, prefix, TexturedModel.createDefault(b -> createCubeMapping(b, prefix), ModelTemplates.CUBE_ALL));
    }

    protected final void createTrivialBlock(Block block, String prefix, TexturedModel.Provider modelProvider) {
        createTrivialBlock(block, prefix, modelProvider, ItemModelUtils::plainModel);
    }

    protected final void createTrivialBlock(Block block, String prefix, TexturedModel.Provider modelProvider, Function<Identifier, ItemModel.Unbaked> itemModel) {
        TexturedModel model = modelProvider.get(block);
        Identifier modelId = model.getTemplate().create(getLocation(block, prefix), model.getMapping(), blockModels().modelOutput);
        blockModels().blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(modelId)));
        itemModels().itemModelOutput.accept(block.asItem(), itemModel.apply(modelId));
    }

    protected static Identifier getLocation(Block block, String prefix) {
        Identifier key = BuiltInRegistries.BLOCK.getKey(block);
        return key.withPath(path -> "block/" + prefix + path);
    }

    protected static Identifier getLocation(Item item, String prefix) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        return key.withPath(path -> "item/" + prefix + path);
    }

    protected static TextureMapping createCubeMapping(Block block, String prefix) {
        return TextureMapping.cube(new Material(getLocation(block, prefix)));
    }

    protected static TextureMapping createFlatMapping(Item item, String prefix) {
        return TextureMapping.layer0(new Material(getLocation(item, prefix)));
    }

    @Override
    public String getName() {
        return type + " " + super.getName();
    }
}
