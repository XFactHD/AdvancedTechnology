package io.github.xfacthd.advtech.common.capability.item;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.capability.resource.BasicResourceHandler;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.List;

public class ItemResourceHandler extends BasicResourceHandler<ItemResource> {
    private static final Codec<MutableStack<ItemResource>> CODEC = MutableStack.codec(ItemResource.OPTIONAL_CODEC);
    private static final Codec<List<MutableStack<ItemResource>>> LIST_CODEC = CODEC.listOf();
    private static final MutableStack<ItemResource> EMPTY_STACK = MutableStack.empty(ItemResource.EMPTY);

    public ItemResourceHandler(int size) {
        super(LIST_CODEC, EMPTY_STACK, size);
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        if (resource.isEmpty()) {
            return Item.ABSOLUTE_MAX_STACK_SIZE;
        }
        if (isValid(index, resource)) {
            return Math.min(resource.getMaxStackSize(), Item.ABSOLUTE_MAX_STACK_SIZE);
        }
        return 0;
    }
}
