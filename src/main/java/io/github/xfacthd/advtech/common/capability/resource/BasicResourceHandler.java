package io.github.xfacthd.advtech.common.capability.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class BasicResourceHandler<T extends Resource> implements ResourceHandler<T>, ValueIOSerializable {
    public static final String NBT_KEY = "stacks";

    private final Codec<List<MutableStack<T>>> listCodec;
    private final MutableStack<T> emptyStack;
    private final List<MutableStack<T>> stacks;
    private final List<StackJournal> journals;

    protected BasicResourceHandler(Codec<List<MutableStack<T>>> listCodec, MutableStack<T> emptyStack, int size) {
        this.listCodec = listCodec;
        this.emptyStack = emptyStack;
        this.stacks = new ArrayList<>(size);
        this.journals = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            stacks.add(emptyStack);
            journals.add(new StackJournal(i));
        }
    }

    @Override
    public int size() {
        return stacks.size();
    }

    @Override
    public T getResource(int index) {
        Objects.checkIndex(index, size());
        return stacks.get(index).resource;
    }

    @Override
    public long getAmountAsLong(int index) {
        Objects.checkIndex(index, size());
        return stacks.get(index).count;
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        Objects.checkIndex(index, size());
        return getCapacity(index, resource);
    }

    protected abstract int getCapacity(int index, T resource);

    @Override
    public boolean isValid(int index, T resource) {
        Objects.checkIndex(index, size());
        return true;
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);

        MutableStack<T> currentStack = stacks.get(index);
        int currentAmount = currentStack.count;
        if ((currentAmount != 0 && !currentStack.resource.equals(resource)) || !isValid(index, resource)) {
            return 0;
        }

        int inserted = Math.min(amount, getCapacity(index, resource) - currentAmount);
        if (inserted > 0) {
            journals.get(index).updateSnapshots(transaction);
            if (currentAmount == 0) {
                stacks.set(index, new MutableStack<>(resource, amount));
            } else {
                currentStack.grow(inserted);
            }
        }
        return inserted;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);

        MutableStack<T> currentStack = stacks.get(index);
        if (!currentStack.resource.equals(resource)) {
            return 0;
        }

        int currentAmount = currentStack.count;
        int extracted = Math.min(amount, currentAmount);
        if (extracted > 0) {
            journals.get(index).updateSnapshots(transaction);
            if (extracted == currentAmount) {
                stacks.set(index, emptyStack);
            } else {
                currentStack.shrink(extracted);
            }
        }
        return extracted;
    }

    public void set(int index, T resource, int amount) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonNegative(amount);
        if (resource.isEmpty() && amount > 0) {
            throw new IllegalArgumentException("Resource is empty but the amount is positive: " + amount);
        }

        MutableStack<T> oldContents;
        MutableStack<T> stack = stacks.get(index);
        if (stack.resource.equals(resource) && amount > 0) {
            oldContents = stack.copy();
            stack.setCount(amount);
        } else {
            MutableStack<T> newStack;
            if (amount > 0) {
                newStack = new MutableStack<>(resource, amount);
            } else {
                newStack = emptyStack;
            }
            oldContents = stacks.set(index, newStack);
        }
        onContentsChanged(index, oldContents);
    }

    protected void onContentsChanged(int index, MutableStack<T> previous) { }

    public ResourceHandler<T> range(int startInclusive, int endExclusive) {
        return RangedResourceHandler.of(this, startInclusive, endExclusive);
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(NBT_KEY, listCodec, stacks);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read(NBT_KEY, listCodec).ifPresent(list -> {
            for (int i = 0; i < list.size() && i < stacks.size(); i++) {
                stacks.set(i, list.get(i));
            }
        });
    }

    protected static final class MutableStack<T extends Resource> {
        private final T resource;
        private int count;

        private MutableStack(T resource, int count) {
            this.resource = resource;
            this.count = count;
        }

        public boolean isEmpty() {
            return resource.isEmpty();
        }

        public void grow(int amount) {
            setCount(count + amount);
        }

        public void shrink(int amount) {
            setCount(count - amount);
        }

        public void setCount(int count) {
            if (isEmpty()) {
                throw new IllegalStateException("Cannot change size of empty stack");
            }
            this.count = count;
        }

        public MutableStack<T> copy() {
            return isEmpty() ? this : new MutableStack<>(resource, count);
        }

        public static <T extends Resource> Codec<MutableStack<T>> codec(Codec<T> resourceCodec) {
            return RecordCodecBuilder.create(inst -> inst.group(
                    resourceCodec.fieldOf("resource").forGetter(stack -> stack.resource),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("count").forGetter(stack -> stack.count)
            ).apply(inst, MutableStack::new));
        }

        public static <T extends Resource> MutableStack<T> empty(T emptyResource) {
            if (!emptyResource.isEmpty()) {
                throw new IllegalArgumentException("Non-empty resource: " + emptyResource);
            }
            return new MutableStack<>(emptyResource, 0);
        }
    }

    private final class StackJournal extends SnapshotJournal<MutableStack<T>> {
        private final int index;

        private StackJournal(int index) {
            this.index = index;
        }

        @Override
        protected MutableStack<T> createSnapshot() {
            return stacks.get(index).copy();
        }

        @Override
        protected void revertToSnapshot(MutableStack<T> snapshot) {
            stacks.set(index, snapshot);
        }

        @Override
        protected void onRootCommit(MutableStack<T> originalState) {
            onContentsChanged(index, originalState);
        }
    }
}
