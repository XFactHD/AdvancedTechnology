package io.github.xfacthd.advtech.common.recipe.cache;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;

public abstract sealed class RecipeInputFilter<K, T> {
    protected final ResourceKey<K> key;
    private int lastRefreshToken = -1;

    private RecipeInputFilter(ResourceKey<K> key) {
        this.key = key;
    }

    public final boolean test(Level level, T input) {
        int refreshToken = RecipeCacheManager.getRefreshToken(level);
        if (refreshToken != lastRefreshToken) {
            refresh(level);
            lastRefreshToken = refreshToken;
        }
        return test(input);
    }

    abstract boolean test(T input);

    abstract void refresh(Level level);

    public static final class Item extends RecipeInputFilter<RecipePropertySet, ItemResource> {
        private RecipePropertySet propertySet = RecipePropertySet.EMPTY;

        public Item(ResourceKey<RecipePropertySet> key) {
            super(key);
        }

        @Override
        boolean test(ItemResource input) {
            return propertySet.test(input);
        }

        @Override
        void refresh(Level level) {
            propertySet = level.recipeAccess().propertySet(key);
        }
    }
}
