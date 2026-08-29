package io.github.xfacthd.advtech.datagen.providers.models;

import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.stream.Stream;

public final class ATBlockModelProvider extends ATModelProvider {
    public ATBlockModelProvider(PackOutput output) {
        super(output, "Block");
    }

    @Override
    protected void registerModels() {
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> item.value() instanceof BlockItem);
    }
}
