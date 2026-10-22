package io.github.xfacthd.advtech.common.capability.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.RangedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class BasicResourceHandler<T extends Resource> implements ResourceHandler<T>, ValueIOSerializable {
    public static final String NBT_KEY = "stacks";

    private final Codec<List<ResourceStack<T>>> listCodec;
    private final ResourceStack<T> emptyStack;
    protected final List<ResourceStack<T>> stacks;
    private final List<StackJournal> journals;

    protected BasicResourceHandler(Codec<List<ResourceStack<T>>> listCodec, T emptyResource, int size) {
        if (!emptyResource.isEmpty()) {
            throw new IllegalArgumentException("Non-empty resource: " + emptyResource);
        }
        this.listCodec = listCodec;
        this.emptyStack = new ResourceStack<>(emptyResource, 0);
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
        return stacks.get(index).resource();
    }

    @Override
    public long getAmountAsLong(int index) {
        Objects.checkIndex(index, size());
        return stacks.get(index).amount();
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

        ResourceStack<T> currentStack = stacks.get(index);
        int currentAmount = currentStack.amount();
        if ((currentAmount != 0 && !currentStack.resource().equals(resource)) || !isValid(index, resource)) {
            return 0;
        }

        int inserted = Math.min(amount, getCapacity(index, resource) - currentAmount);
        if (inserted > 0) {
            journals.get(index).updateSnapshots(transaction);
            stacks.set(index, new ResourceStack<>(resource, currentAmount + inserted));
        }
        return inserted;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);

        ResourceStack<T> currentStack = stacks.get(index);
        if (!currentStack.resource().equals(resource)) {
            return 0;
        }

        int currentAmount = currentStack.amount();
        int extracted = Math.min(amount, currentAmount);
        if (extracted > 0) {
            journals.get(index).updateSnapshots(transaction);
            if (extracted == currentAmount) {
                stacks.set(index, emptyStack);
            } else {
                stacks.set(index, new ResourceStack<>(resource, currentAmount - extracted));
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

        ResourceStack<T> newStack;
        if (amount > 0) {
            newStack = new ResourceStack<>(resource, amount);
        } else {
            newStack = emptyStack;
        }
        ResourceStack<T> oldContents = stacks.set(index, newStack);
        onContentsChanged(index, oldContents);
    }

    protected void onContentsChanged(int index, ResourceStack<T> previous) { }

    public ResourceHandler<T> range(int startInclusive, int endExclusive) {
        return RangedResourceHandler.of(this, startInclusive, endExclusive);
    }

    public final boolean isEmpty() {
        for (ResourceStack<T> stack : stacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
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

    protected static <T extends Resource> Codec<ResourceStack<T>> stackCodec(Codec<T> resourceCodec) {
        return RecordCodecBuilder.create(inst -> inst.group(
                resourceCodec.fieldOf("resource").forGetter(ResourceStack::resource),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("count").forGetter(ResourceStack::amount)
        ).apply(inst, ResourceStack::new));
    }

    protected static <T extends Resource> StreamCodec<RegistryFriendlyByteBuf, ResourceStack<T>> stackStreamCodec(StreamCodec<RegistryFriendlyByteBuf, T> resourceStreamCodec) {
        return StreamCodec.composite(
                resourceStreamCodec,
                ResourceStack::resource,
                ByteBufCodecs.VAR_INT,
                ResourceStack::amount,
                ResourceStack::new
        );
    }

    private final class StackJournal extends SnapshotJournal<ResourceStack<T>> {
        private final int index;

        private StackJournal(int index) {
            this.index = index;
        }

        @Override
        protected ResourceStack<T> createSnapshot() {
            return stacks.get(index);
        }

        @Override
        protected void revertToSnapshot(ResourceStack<T> snapshot) {
            stacks.set(index, snapshot);
        }

        @Override
        protected void onRootCommit(ResourceStack<T> originalState) {
            onContentsChanged(index, originalState);
        }
    }
}
