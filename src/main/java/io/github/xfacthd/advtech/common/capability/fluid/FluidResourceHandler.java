package io.github.xfacthd.advtech.common.capability.fluid;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.capability.resource.BasicResourceHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.List;

public class FluidResourceHandler extends BasicResourceHandler<FluidResource> {
    private static final Codec<MutableStack<FluidResource>> CODEC = MutableStack.codec(FluidResource.CODEC);
    private static final Codec<List<MutableStack<FluidResource>>> LIST_CODEC = CODEC.listOf();
    private static final MutableStack<FluidResource> EMPTY_STACK = MutableStack.empty(FluidResource.EMPTY);

    private int capacity;

    public FluidResourceHandler(int size, int capacity) {
        super(LIST_CODEC, EMPTY_STACK, size);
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
    }

    @Override
    public void serialize(ValueOutput output) {
        ValueOutput childOutput = output.child("fluids");
        super.serialize(childOutput);
        childOutput.putInt("capacity", capacity);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.child("fluids").ifPresent(childInput -> {
            super.deserialize(input);
            capacity = childInput.getIntOr("capacity", capacity);
        });
    }
}
