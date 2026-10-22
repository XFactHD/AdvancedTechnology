package io.github.xfacthd.advtech.common.capability.fluid;

import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotSpec;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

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

    @FunctionalInterface
    public interface InputPredicate {
        boolean test(int slot, FluidResource resource);
    }
}
