package io.github.xfacthd.advtech.common.capability.item;

import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotSpec;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Objects;
import java.util.function.IntConsumer;

public final class MachineItemResourceHandler extends ItemResourceHandler {
    private final int inputSlots;
    private final InputPredicate inputFilter;
    private final IntConsumer changeListener;

    public MachineItemResourceHandler(Machine machine) {
        this(machine, (_, _) -> true, _ -> {});
    }

    public MachineItemResourceHandler(Machine machine, InputPredicate inputFilter, IntConsumer changeListener) {
        SlotSpec slotSpec = machine.getInterfaceSpec().getSlotSpec(InterfaceType.ITEM);
        super(slotSpec.total());
        this.inputSlots = slotSpec.inputs();
        this.inputFilter = inputFilter;
        this.changeListener = changeListener;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        Objects.checkIndex(index, size());
        return index >= inputSlots || inputFilter.test(index, resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (index >= inputSlots || !inputFilter.test(index, resource)) {
            return 0;
        }
        return super.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (index < inputSlots) {
            return 0;
        }
        return super.extract(index, resource, amount, transaction);
    }

    public int insertInternal(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return super.insert(index, resource, amount, transaction);
    }

    public int extractInternal(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return super.extract(index, resource, amount, transaction);
    }

    @Override
    protected void onContentsChanged(int index, ResourceStack<ItemResource> previous) {
        changeListener.accept(index);
    }

    @FunctionalInterface
    public interface InputPredicate {
        boolean test(int slot, ItemResource resource);
    }
}
