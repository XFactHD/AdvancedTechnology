package io.github.xfacthd.advtech.common.capability.fluid;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.capability.resource.BasicResourceHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;

import java.util.List;

public class FluidResourceHandler extends BasicResourceHandler<FluidResource> {
    public static final String NBT_KEY = "fluids";
    protected static final Codec<List<ResourceStack<FluidResource>>> LIST_CODEC = stackCodec(FluidResource.OPTIONAL_CODEC).listOf();

    private int capacity;

    public FluidResourceHandler(int size, int capacity) {
        super(LIST_CODEC, FluidResource.EMPTY, size);
        this.capacity = capacity;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        return isValid(index, resource) ? getCapacity(index) : 0;
    }

    protected int getCapacity(int index) {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        for (int i = 0; i < size(); i++) {
            FluidResource resource = getResource(i);
            if (!resource.isEmpty()) {
                set(i, resource, Math.min(capacity, getAmountAsInt(i)));
            }
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        ValueOutput childOutput = output.child(NBT_KEY);
        super.serialize(childOutput);
        childOutput.putInt("capacity", capacity);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.child(NBT_KEY).ifPresent(childInput -> {
            super.deserialize(input);
            capacity = childInput.getIntOr("capacity", capacity);
        });
    }
}
