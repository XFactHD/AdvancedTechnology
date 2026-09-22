package io.github.xfacthd.advtech.common.menu.sync;

import net.minecraft.world.inventory.DataSlot;

import java.util.function.IntSupplier;

public final class ReadOnlyDataSlot extends DataSlot {
    private final IntSupplier valueGetter;

    public ReadOnlyDataSlot(IntSupplier valueGetter) {
        this.valueGetter = valueGetter;
    }

    @Override
    public int get() {
        return valueGetter.getAsInt();
    }

    @Override
    public void set(int value) { }
}
