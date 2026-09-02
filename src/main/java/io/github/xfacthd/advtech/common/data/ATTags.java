package io.github.xfacthd.advtech.common.data;

import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.data.material.MaterialShape;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ATTags {
    public static final class Blocks {
        public static final MaterialCollection<TagKey<Block>> ORE_BLOCKS = MaterialCollection.createTags(MaterialShape.ORE_BLOCK, Registries.BLOCK);
        public static final MaterialCollection<TagKey<Block>> RAW_ORE_BLOCKS = MaterialCollection.createTags(MaterialShape.RAW_ORE_BLOCK, Registries.BLOCK);
        public static final MaterialCollection<TagKey<Block>> STORAGE_BLOCKS = MaterialCollection.createTags(MaterialShape.STORAGE_BLOCK, Registries.BLOCK);

        private static void init() { }

        private Blocks() { }
    }

    public static final class Items {
        public static final MaterialCollection<TagKey<Item>> ORE_BLOCKS = MaterialCollection.createTags(MaterialShape.ORE_BLOCK, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> RAW_ORE_BLOCKS = MaterialCollection.createTags(MaterialShape.RAW_ORE_BLOCK, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> STORAGE_BLOCKS = MaterialCollection.createTags(MaterialShape.STORAGE_BLOCK, Registries.ITEM);

        public static final MaterialCollection<TagKey<Item>> RAW_ORE_CHUNKS = MaterialCollection.createTags(MaterialShape.RAW_ORE_CHUNK, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> DUSTS = MaterialCollection.createTags(MaterialShape.POWDERED, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> INGOTS = MaterialCollection.createTags(MaterialShape.INGOT, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> NUGGETS = MaterialCollection.createTags(MaterialShape.NUGGET, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> GEARS = MaterialCollection.createTags(MaterialShape.GEAR, Registries.ITEM);
        public static final MaterialCollection<TagKey<Item>> PLATES = MaterialCollection.createTags(MaterialShape.PLATE, Registries.ITEM);

        public static final TagKey<Item> WRENCH = ItemTags.create(Utils.id("c", "tools/wrench"));

        private static void init() { }

        private Items() { }
    }

    public static void init() {
        Blocks.init();
        Items.init();
    }

    private ATTags() { }
}
