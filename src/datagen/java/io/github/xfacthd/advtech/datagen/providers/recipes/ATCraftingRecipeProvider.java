package io.github.xfacthd.advtech.datagen.providers.recipes;

import io.github.xfacthd.advtech.datagen.builders.recipe.ExtShapedRecipeBuilder;
import io.github.xfacthd.advtech.datagen.builders.recipe.ExtShapelessRecipeBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

public final class ATCraftingRecipeProvider extends RecipeProvider {
    private ATCraftingRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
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
