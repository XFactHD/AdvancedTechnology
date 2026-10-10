package io.github.xfacthd.advtech.common.data;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import net.minecraft.core.Holder;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ATObjectIds {
    public static final class BlockItems {
        public static final MaterialCollection<BlockItemId> BLOCKS_ORE = ATContent.BLOCKS_ORE.map(BlockItems::extractId);
        public static final MaterialCollection<BlockItemId> BLOCKS_DEEPSLATE_ORE = ATContent.BLOCKS_DEEPSLATE_ORE.map(BlockItems::extractId);
        public static final MaterialCollection<BlockItemId> BLOCKS_RAW_ORE = ATContent.BLOCKS_RAW_ORE.map(BlockItems::extractId);
        public static final MaterialCollection<BlockItemId> BLOCKS_STORAGE = ATContent.BLOCKS_STORAGE.map(BlockItems::extractId);

        private static BlockItemId extractId(Holder<Block> block) {
            return BlockItemId.create(block.key().identifier(), block.key().identifier());
        }

        private BlockItems() {}
    }

    public static final class Items {
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_RAW_ORE_CHUNK = ATContent.ITEMS_RAW_ORE_CHUNK.map(Holder::key);
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_POWDERED = ATContent.ITEMS_POWDERED.map(Holder::key);
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_INGOT = ATContent.ITEMS_INGOT.map(Holder::key);
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_NUGGET = ATContent.ITEMS_NUGGET.map(Holder::key);
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_GEAR = ATContent.ITEMS_GEAR.map(Holder::key);
        public static final MaterialCollection<ResourceKey<Item>> ITEMS_PLATE = ATContent.ITEMS_PLATE.map(Holder::key);

        private Items() {}
    }

    private ATObjectIds() { }
}
