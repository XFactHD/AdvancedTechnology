package io.github.xfacthd.advtech.common.capability.fluid;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotSpec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

public final class MachineFluidResourceHandler extends FluidResourceHandler {
    private final InputPredicate inputFilter;
    private final IntConsumer changeListener;
    private final int inputSlots;

    public MachineFluidResourceHandler(Machine machine, InputPredicate inputFilter, IntConsumer changeListener) {
        SlotSpec slotSpec = machine.getInterfaceSpec().getSlotSpec(InterfaceType.FLUID);
        super(slotSpec.total(), (int) machine.getAttributeBaseValue(MachineAttribute.FLUID_STORAGE));
        this.inputFilter = inputFilter;
        this.changeListener = changeListener;
        this.inputSlots = slotSpec.inputs();
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        Objects.checkIndex(index, size());
        return index >= inputSlots || inputFilter.test(index, resource);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (index >= inputSlots || !inputFilter.test(index, resource)) {
            return 0;
        }
        return super.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (index < inputSlots) {
            return 0;
        }
        return super.extract(index, resource, amount, transaction);
    }

    public int insertInternal(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return super.insert(index, resource, amount, transaction);
    }

    public int extractInternal(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return super.extract(index, resource, amount, transaction);
    }

    @Override
    protected void onContentsChanged(int index, ResourceStack<FluidResource> previous) {
        changeListener.accept(index);
    }

    public Immutable immutable() {
        return new Immutable(List.copyOf(stacks));
    }

    public void apply(Immutable immutable) {
        for (int i = 0; i < size() && i < immutable.stacks.size(); i++) {
            ResourceStack<FluidResource> stack = immutable.stacks.get(i);
            set(i, stack.resource(), stack.amount());
        }
    }

    @FunctionalInterface
    public interface InputPredicate {
        boolean test(int slot, FluidResource resource);
    }

    public record Immutable(List<ResourceStack<FluidResource>> stacks) {
        public static final Codec<Immutable> CODEC = LIST_CODEC.fieldOf("stacks").xmap(Immutable::new, Immutable::stacks).codec();
        public static final StreamCodec<RegistryFriendlyByteBuf, Immutable> STREAM_CODEC = stackStreamCodec(FluidResource.STREAM_CODEC)
                .apply(ByteBufCodecs.list())
                .map(Immutable::new, Immutable::stacks);

        public Immutable {
            stacks = List.copyOf(stacks);
        }
    }
}
