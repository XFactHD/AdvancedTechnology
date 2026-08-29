package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.AdvancedTechnology;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.data.PackOutput;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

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

    @Override
    public String getName() {
        return type + " " + super.getName();
    }
}
