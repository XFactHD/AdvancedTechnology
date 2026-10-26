package io.github.xfacthd.advtech.common.recipe.cache;

import net.minecraft.Optionull;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Map;

public abstract sealed class RecipeResolver<I extends RecipeInput, R extends Recipe<I>> implements ValueIOSerializable {
    private final RecipeType<R> type;
    private final Runnable changeListener;
    private Map<ResourceKey<Recipe<?>>, RecipeHolder<R>> recipes = Map.of();
    @Nullable
    private ResourceKey<Recipe<?>> lastRecipeKey = null;
    @Nullable
    private R lastRecipe = null;
    private int lastRefreshToken = -1;

    private RecipeResolver(RecipeType<R> type, Runnable changeListener) {
        this.type = type;
        this.changeListener = changeListener;
    }

    public @Nullable R getRecipeFor(Level level, I input) {
        return getRecipeFor(level, input, false);
    }

    public boolean checkActiveRecipe(Level level, I input) {
        if (lastRecipeKey == null) {
            return false;
        }
        ResourceKey<Recipe<?>> prevRecipeKey = lastRecipeKey;
        getRecipeFor(level, input, true);
        return prevRecipeKey != lastRecipeKey;
    }

    private @Nullable R getRecipeFor(Level level, I input, boolean verify) {
        int refreshToken = RecipeCacheManager.getServerRefreshToken();
        if (lastRefreshToken != refreshToken) {
            lastRecipe = null;
            lastRefreshToken = refreshToken;
            recipes = RecipeCacheManager.getRecipeMap(type);
            verify = true;
        }

        ResourceKey<Recipe<?>> prevLastRecipeKey = lastRecipeKey;

        if (lastRecipe == null && lastRecipeKey != null) {
            lastRecipe = Optionull.map(recipes.get(lastRecipeKey), RecipeHolder::value);
            if (lastRecipe == null) {
                lastRecipeKey = null;
            }
            verify = true;
        }
        if (lastRecipe != null && (!verify || lastRecipe.matches(input, level))) {
            return lastRecipe;
        }

        RecipeHolder<R> recipe = findRecipe(recipes.values(), level, input);
        lastRecipeKey = Optionull.map(recipe, RecipeHolder::id);
        lastRecipe = Optionull.map(recipe, RecipeHolder::value);

        if (lastRecipeKey != prevLastRecipeKey) {
            changeListener.run();
        }
        return lastRecipe;
    }

    abstract @Nullable RecipeHolder<R> findRecipe(Collection<RecipeHolder<R>> recipes, Level level, I input);

    public void reset() {
        lastRecipeKey = null;
        lastRecipe = null;
    }

    @Override
    public void serialize(ValueOutput output) {
        if (lastRecipeKey != null) {
            output.putString("last_recipe", lastRecipeKey.identifier().toString());
        }
    }

    @Override
    public void deserialize(ValueInput input) {
        input.getString("last_recipe").ifPresent(id -> lastRecipeKey = ResourceKey.create(Registries.RECIPE, Identifier.parse(id)));
    }

    public static final class Vanilla<I extends RecipeInput, R extends Recipe<I>> extends RecipeResolver<I, R> {
        public Vanilla(RecipeType<R> type, Runnable changeListener) {
            super(type, changeListener);
        }

        @Override
        @Nullable RecipeHolder<R> findRecipe(Collection<RecipeHolder<R>> recipes, Level level, I input) {
            for (RecipeHolder<R> holder : recipes) {
                R recipe = holder.value();
                if (recipe.matches(input, level)) {
                    return holder;
                }
            }
            return null;
        }
    }
}
