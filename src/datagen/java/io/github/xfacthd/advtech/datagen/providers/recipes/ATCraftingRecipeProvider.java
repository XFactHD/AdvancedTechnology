package io.github.xfacthd.advtech.datagen.providers.recipes;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.ATTags;
import io.github.xfacthd.advtech.common.data.material.Material;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import io.github.xfacthd.advtech.datagen.builders.recipe.ExtShapedRecipeBuilder;
import io.github.xfacthd.advtech.datagen.builders.recipe.ExtShapelessRecipeBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

@SuppressWarnings("SameParameterValue")
public final class ATCraftingRecipeProvider extends RecipeProvider {
    private ATCraftingRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        MaterialCollection.forEachEntryFiltered(ATContent.BLOCKS_RAW_ORE, (material, block) -> {
            Item rawOre = ATContent.ITEMS_RAW_ORE_CHUNK.get(material).value();
            String packingId = "crafting/storage/pack_raw_" + material.getSerializedName();
            String unpackingId = "crafting/storage/unpack_raw_" + material.getSerializedName();
            nineBlockStorageRecipes(RecipeCategory.MISC, rawOre, RecipeCategory.BUILDING_BLOCKS, block, id(packingId), null, id(unpackingId), null);
        });
        MaterialCollection.forEachEntryFiltered(ATContent.ITEMS_INGOT, (material, item) -> {
            if (!material.isMetal()) {
                return;
            }

            Block block = ATContent.BLOCKS_STORAGE.get(material).value();
            String storagePackingId = "crafting/storage/pack_" + material.getSerializedName() + "_ingots";
            String storageUnpackingId = "crafting/storage/unpack_" + material.getSerializedName() + "_ingots";
            nineBlockStorageRecipes(RecipeCategory.MISC, item, RecipeCategory.BUILDING_BLOCKS, block, id(storagePackingId), null, id(storageUnpackingId), null);

            Item nugget = ATContent.ITEMS_NUGGET.get(material).value();
            String ingotPackingId = "crafting/storage/pack_" + material.getSerializedName() + "_nuggets";
            String ingotUnpackingId = "crafting/storage/unpack_" + material.getSerializedName() + "_nuggets";
            nineBlockStorageRecipes(RecipeCategory.MISC, nugget, RecipeCategory.MISC, item, id(ingotPackingId), null, id(ingotUnpackingId), null);
        });
        MaterialCollection.forEachEntryFiltered(ATContent.BLOCKS_STORAGE, (material, block) -> {
            if (material.isMetal()) {
                return;
            }

            Item item = ATContent.ITEMS_INGOT.get(material).value();
            String packingId = "crafting/storage/pack_" + material.getSerializedName();
            String unpackingId = "crafting/storage/unpack_" + material.getSerializedName();
            nineBlockStorageRecipes(RecipeCategory.MISC, item, RecipeCategory.BUILDING_BLOCKS, block, id(packingId), null, id(unpackingId), null);
        });
        MaterialCollection.forEachEntryFiltered(ATContent.ITEMS_GEAR, (material, item) -> {
            Holder<Item> ingot = ATContent.ITEMS_INGOT.get(material);
            shaped(RecipeCategory.MISC, item)
                    .pattern(" M ")
                    .pattern("MIM")
                    .pattern(" M ")
                    .define('M', materialTag(MaterialShape.INGOT, material))
                    .define('I', Tags.Items.NUGGETS_IRON)
                    .unlockedBy(ingot)
                    .save(output, id("crafting/material/" + getSimpleRecipeName(item)));
        });
        MaterialCollection.forEachEntryFiltered(ATContent.ITEMS_PLATE, (material, item) ->
                shaped(RecipeCategory.MISC, item)
                        .pattern("MM")
                        .pattern("MM")
                        .define('M', materialTag(MaterialShape.INGOT, material))
                        .unlockedBy(ATContent.ITEMS_INGOT.get(material))
                        .save(output, id("crafting/material/" + getSimpleRecipeName(item)))
        );

        alloyPowder(Material.ELECTRUM, Material.SILVER, 1, Material.GOLD, 1);
        alloyPowder(Material.BRONZE, Material.TIN, 1, Material.COPPER, 3);
        alloyPowder(Material.CONSTANTAN, Material.NICKEL, 1, Material.COPPER, 1);

        shaped(RecipeCategory.TOOLS, ATContent.ITEM_WRENCH.value())
                .pattern("I I")
                .pattern(" T ")
                .pattern(" I ")
                .define('I', ATTags.Items.INGOTS.get(Material.IRON))
                .define('T', ATTags.Items.INGOTS.get(Material.TIN))
                .unlockedBy(ATTags.Items.INGOTS.get(Material.IRON))
                .save(output, id("crafting/tool/wrench"));

        shaped(RecipeCategory.REDSTONE, ATContent.BLOCK_MACHINE_CASING.value())
                .pattern("IPI")
                .pattern("PGP")
                .pattern("IPI")
                .define('I', ATTags.Items.INGOTS.get(Material.IRON))
                .define('P', ATTags.Items.PLATES.get(Material.TIN))
                .define('G', ATTags.Items.GEARS.get(Material.COPPER))
                .unlockedBy(ATTags.Items.GEARS.get(Material.COPPER))
                .save(output, id("crafting/machine/casing"));
    }

    @Override
    protected ExtShapedRecipeBuilder shaped(RecipeCategory category, ItemLike item) {
        return new ExtShapedRecipeBuilder(this, items, category, item, 1);
    }

    @Override
    protected ExtShapedRecipeBuilder shaped(RecipeCategory category, ItemLike item, int count) {
        return new ExtShapedRecipeBuilder(this, items, category, item, count);
    }

    @Override
    protected ExtShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike item) {
        return new ExtShapelessRecipeBuilder(this, items, category, item, 1);
    }

    @Override
    protected ExtShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike item, int count) {
        return new ExtShapelessRecipeBuilder(this, items, category, item, count);
    }

    private void alloyPowder(Material result, Material inputOne, int countOne, Material inputTwo, int countTwo) {
        Holder<Item> resultHolder = ATContent.ITEMS_POWDERED.get(result);
        shapeless(RecipeCategory.MISC, resultHolder.value(), countOne + countTwo)
                .requires(tag(materialTag(MaterialShape.POWDERED, inputOne)), countOne)
                .requires(tag(materialTag(MaterialShape.POWDERED, inputTwo)), countTwo)
                .unlockedBy(resultHolder)
                .save(output, id("crafting/material/" + getSimpleRecipeName(resultHolder.value())));
    }

    private static TagKey<Item> materialTag(MaterialShape shape, Material material) {
        return shape.buildMaterialTagKey(Registries.ITEM, material);
    }

    private static String id(String path) {
        return AdvancedTechnology.MOD_ID + ":" + path;
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ATCraftingRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "AdvancedTechnology - Crafting Recipes";
        }
    }
}
