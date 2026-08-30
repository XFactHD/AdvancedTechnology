package io.github.xfacthd.advtech.datagen.providers.models;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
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
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_RAW_ORE, blockModels()::createTrivialCube);
        MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_STORAGE, blockModels()::createTrivialCube);
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(item -> item.value() instanceof BlockItem);
    }
}
