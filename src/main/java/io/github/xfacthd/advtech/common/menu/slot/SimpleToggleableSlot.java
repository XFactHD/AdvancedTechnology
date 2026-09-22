package io.github.xfacthd.advtech.common.menu.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class SimpleToggleableSlot extends Slot implements ToggleableSlot {
    private boolean active = true;

    public SimpleToggleableSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean isActive() {
        return active;
    }
}
