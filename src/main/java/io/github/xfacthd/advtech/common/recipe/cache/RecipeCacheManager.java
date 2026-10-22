package io.github.xfacthd.advtech.common.recipe.cache;

import io.github.xfacthd.advtech.common.util.Utils;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.IdentityHashMap;
import java.util.Map;

public final class RecipeCacheManager {
    private static final Identifier LISTENER_ID = Utils.id("recipe_cache_manager");
    private static final Map<RecipeType<?>, RecipeMapHolder<?>> RECIPE_CACHE = new IdentityHashMap<>();
    private static RecipeMap activeRecipeMap = RecipeMap.EMPTY;
    private static int serverRefreshToken = 0;
    private static int clientRefreshToken = 0;

    static int getServerRefreshToken() {
        return serverRefreshToken;
    }

    static int getRefreshToken(Level level) {
        return level.isClientSide() ? clientRefreshToken : serverRefreshToken;
    }

    @SuppressWarnings("unchecked")
    static <I extends RecipeInput, R extends Recipe<I>> Map<ResourceKey<Recipe<?>>, RecipeHolder<R>> getRecipeMap(RecipeType<R> type) {
        RecipeMapHolder<R> recipeMapHolder = (RecipeMapHolder<R>) RECIPE_CACHE.get(type);
        if (recipeMapHolder == null) {
            recipeMapHolder = computeRecipeMap(type);
            RECIPE_CACHE.put(type, recipeMapHolder);
        }
        return recipeMapHolder.recipes;
    }

    private static <I extends RecipeInput, R extends Recipe<I>> RecipeMapHolder<R> computeRecipeMap(RecipeType<R> type) {
        Map<ResourceKey<Recipe<?>>, RecipeHolder<R>> recipes = new Reference2ObjectOpenHashMap<>();
        for (RecipeHolder<R> holder : activeRecipeMap.byType(type)) {
            recipes.put(holder.id(), holder);
        }
        return new RecipeMapHolder<>(recipes);
    }

    public static void onAddServerReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(LISTENER_ID, new ServerReloadListener(event.getServerResources()));
    }

    public static void onSyncDatapacks(OnDatapackSyncEvent event) {
        // TODO: sync custom recipes for JEI compat
    }

    public static void onRecipesReceived(RecipesReceivedEvent event) {
        clientRefreshToken++;
        // TODO: capture synced custom recipes
    }

    private record ServerReloadListener(ReloadableServerResources resources) implements ResourceManagerReloadListener {
        @Override
        public void onResourceManagerReload(ResourceManager resourceManager) {
            RECIPE_CACHE.clear();
            activeRecipeMap = resources.getRecipeManager().recipeMap();
            serverRefreshToken++;
        }
    }

    private record RecipeMapHolder<R extends Recipe<?>>(Map<ResourceKey<Recipe<?>>, RecipeHolder<R>> recipes) {}

    private RecipeCacheManager() { }
}
