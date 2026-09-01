package io.github.xfacthd.advtech.common.capability.resource;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Objects;

public final class CreativeResourceHandler<T extends Resource> implements ResourceHandler<T> {
    private T infiniteResource;

    public CreativeResourceHandler(T emptyResource) {
        this.infiniteResource = emptyResource;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public T getResource(int index) {
        Objects.checkIndex(index, size());
        return infiniteResource;
    }

    @Override
    public long getAmountAsLong(int index) {
        Objects.checkIndex(index, size());
        if (!infiniteResource.isEmpty()) {
            return Long.MAX_VALUE;
        }
        return 0;
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        Objects.checkIndex(index, size());
        return Long.MAX_VALUE;
    }

    @Override
    public boolean isValid(int index, T resource) {
        Objects.checkIndex(index, size());
        return infiniteResource.isEmpty() || resource.equals(infiniteResource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (isValid(index, resource)) {
            return amount;
        }
        return 0;
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, size());
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (resource.equals(infiniteResource)) {
            return amount;
        }
        return 0;
    }

    public void setResource(T resource) {
        this.infiniteResource = resource;
    }
}
