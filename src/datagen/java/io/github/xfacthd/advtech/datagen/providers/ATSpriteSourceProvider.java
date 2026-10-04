package io.github.xfacthd.advtech.datagen.providers;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.util.Utils;
import io.github.xfacthd.spritesourcelib.shadow.ShadowMetadata;
import io.github.xfacthd.spritesourcelib.source.impl.OreTextureSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class ATSpriteSourceProvider extends SpriteSourceProvider {
    public ATSpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, AdvancedTechnology.MOD_ID);
    }

    @Override
    protected void gather() {
        SourceList blockAtlas = atlas(AtlasIds.BLOCKS);
        MaterialCollection.forEachKeyFiltered(ATContent.BLOCKS_ORE, material ->
                blockAtlas.addSource(new OreTextureSource(
                        Utils.id("block/material/" + material.getSerializedName() + "_ore"),
                        Optional.empty(),
                        Optional.of(ShadowMetadata.DEFAULT),
                        Optional.empty()
                ))
        );
        MaterialCollection.forEachKeyFiltered(ATContent.BLOCKS_ORE, material ->
                blockAtlas.addSource(new OreTextureSource(
                        Utils.id("block/material/" + material.getSerializedName() + "_ore"),
                        Optional.of(Utils.id("minecraft", "block/deepslate")),
                        Optional.of(ShadowMetadata.DEFAULT),
                        Optional.of(Utils.id("block/material/deepslate_" + material.getSerializedName() + "_ore"))
                ))
        );
    }
}
