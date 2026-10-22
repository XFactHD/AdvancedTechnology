package io.github.xfacthd.advtech.common.capability.item;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.capability.resource.BasicResourceHandler;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;

import java.util.List;

public class ItemResourceHandler extends BasicResourceHandler<ItemResource> {
    protected static final Codec<List<ResourceStack<ItemResource>>> LIST_CODEC = stackCodec(ItemResource.OPTIONAL_CODEC).listOf();

    public ItemResourceHandler(int size) {
        super(LIST_CODEC, ItemResource.EMPTY, size);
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
