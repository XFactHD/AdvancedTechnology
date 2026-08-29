package io.github.xfacthd.advtech.datagen.providers;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.concurrent.CompletableFuture;

public final class ATSpriteSourceProvider extends SpriteSourceProvider {
    public ATSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, AdvancedTechnology.MOD_ID);
    }

    @Override
    protected void gather() {
    }
}
