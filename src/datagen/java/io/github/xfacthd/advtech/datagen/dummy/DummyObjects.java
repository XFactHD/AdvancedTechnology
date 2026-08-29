package io.github.xfacthd.advtech.datagen.dummy;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;

public final class DummyObjects {
    private static final io.github.xfacthd.advtech.datagen.dummy.DummyDeferredRegister<Block> BLOCKS = io.github.xfacthd.advtech.datagen.dummy.DummyDeferredRegister.blocks();
    private static final io.github.xfacthd.advtech.datagen.dummy.DummyDeferredRegister<Item> ITEMS = io.github.xfacthd.advtech.datagen.dummy.DummyDeferredRegister.items();

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    private DummyObjects() { }
}
