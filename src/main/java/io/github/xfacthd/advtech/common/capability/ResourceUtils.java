package io.github.xfacthd.advtech.common.capability;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.resource.Resource;

public final class ResourceUtils {
    public static boolean isEmpty(ResourceHandler<?> handler, int slot) {
        return handler.getAmountAsLong(slot) <= 0L;
    }

    public static <T extends Resource> boolean hasSpace(ResourceHandler<T> handler, int slot) {
        return handler.getAmountAsLong(slot) < handler.getCapacityAsLong(slot, handler.getResource(slot));
    }

    public static boolean hasEnergy(EnergyHandler handler, int amount) {
        return handler.getAmountAsLong() >= amount;
    }

    private ResourceUtils() { }
}
