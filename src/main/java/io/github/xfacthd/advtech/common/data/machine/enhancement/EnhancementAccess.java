package io.github.xfacthd.advtech.common.data.machine.enhancement;

import io.github.xfacthd.advtech.common.data.machine.Machine;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;

public abstract class EnhancementAccess {
    protected final Map<Enhancement, Integer> enhancements = new EnumMap<>(Enhancement.class);
    private final Machine machine;
    private final IntSupplier slotCountGetter;

    protected EnhancementAccess(Machine machine, IntSupplier slotCountGetter) {
        this.machine = machine;
        this.slotCountGetter = slotCountGetter;
    }

    public abstract void add(Enhancement enhancement);

    public abstract void remove(Enhancement enhancement);

    public final boolean canAdd(Enhancement enhancement) {
        if (!machine.supportsEnhancement(enhancement)) {
            return false;
        }

        int count = getCount(enhancement);
        if (count >= enhancement.getMaxCount()) {
            return false;
        }
        if (!contains(enhancement) && enhancements.size() >= slotCountGetter.getAsInt()) {
            return false;
        }
        for (Enhancement other : keySet()) {
            if (other != enhancement && !enhancement.isCompatibleWith(other)) {
                return false;
            }
        }
        return true;
    }

    public final boolean contains(Enhancement enhancement) {
        return enhancements.containsKey(enhancement);
    }

    public final int getCount(Enhancement enhancement) {
        Integer count = enhancements.get(enhancement);
        return count != null ? count : 0;
    }

    public final Set<Enhancement> keySet() {
        return enhancements.keySet();
    }

    public final int size() {
        return enhancements.size();
    }

    public final boolean isEmpty() {
        return enhancements.isEmpty();
    }
}
