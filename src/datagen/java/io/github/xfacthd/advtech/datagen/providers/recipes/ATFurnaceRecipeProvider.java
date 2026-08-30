package io.github.xfacthd.advtech.datagen.providers.recipes;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

@SuppressWarnings("SameParameterValue")
public final class ATFurnaceRecipeProvider extends RecipeProvider {
    private ATFurnaceRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        BiConsumer<Material, ItemLike> oreToIngot = (material, block) -> {
            Item ingot = ATContent.ITEMS_INGOT.get(material).value();
            smelting(block, ingot, 1F, 200);
            blasting(block, ingot, 1F, 100);
        };
        MaterialCollection.forEachEntryFiltered(ATContent.BLOCKS_ORE, oreToIngot);
        MaterialCollection.forEachEntryFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, oreToIngot);
        MaterialCollection.forEachEntryFiltered(ATContent.ITEMS_RAW_ORE_CHUNK, oreToIngot);

        MaterialCollection.forEachEntryFiltered(ATContent.ITEMS_POWDERED, (material, item) -> {
            if (material.isMetal()) {
                Item ingot = ATContent.ITEMS_INGOT.get(material).value();
                smelting(item, ingot, 0F, 200);
                blasting(item, ingot, 0F, 100);
            }
        });
    }

    private void smelting(ItemLike ingredient, ItemLike result, float experience, int cookingTime) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ingredient), RecipeCategory.MISC, CookingBookCategory.MISC, result, experience, cookingTime)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(output, id("smelting/" + getItemName(ingredient)));
    }

    private void blasting(ItemLike ingredient, ItemLike result, float experience, int cookingTime) {
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ingredient), RecipeCategory.MISC, CookingBookCategory.MISC, result, experience, cookingTime)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(output, id("blasting/" + getItemName(ingredient)));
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
            return new ATFurnaceRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "AdvancedTechnology - Furnace Recipes";
        }
    }
}
