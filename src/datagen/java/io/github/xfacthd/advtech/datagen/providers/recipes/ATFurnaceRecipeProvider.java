package io.github.xfacthd.advtech.datagen.providers.recipes;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

@SuppressWarnings("SameParameterValue")
public final class ATFurnaceRecipeProvider extends RecipeProvider {
    public ATFurnaceRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {
        ATContent.BLOCKS_ORE.forEachCustom(Holder::value, (material, block) -> itemToIngot(material, block, 1F));
        ATContent.BLOCKS_DEEPSLATE_ORE.forEachCustom(Holder::value, (material, block) -> itemToIngot(material, block, 1F));
        ATContent.ITEMS_RAW_ORE_CHUNK.forEachCustom(Holder::value, (material, block) -> itemToIngot(material, block, 1F));

        ATContent.ITEMS_POWDERED.forEachCustom(Holder::value, (material, item) -> {
            if (material.isMetal()) {
                itemToIngot(material, item, 0F);
            }
        });
    }

    private void itemToIngot(Material material, ItemLike ingredient, float experience) {
        Item ingot = ATContent.ITEMS_INGOT.get(material).value();
        smelting(ingredient, ingot, experience, 200);
        blasting(ingredient, ingot, experience, 100);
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
}
