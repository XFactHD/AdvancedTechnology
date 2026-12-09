package io.github.xfacthd.advtech.common.menu;

import io.github.xfacthd.advtech.common.menu.slot.SlotFactory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.function.Consumer;

public final class MenuUtils {
    private static final int SLOT_INTERVAL = AbstractContainerMenu.SLOT_SIZE;
    private static final int HOTBAR_SEPARATOR_HEIGHT = 4;
    private static final int SLOTS_PER_ROW = AbstractContainerMenu.SLOTS_PER_ROW;
    private static final int INVENTORY_ROWS = 3;
    public static final int INVENTORY_HEIGHT = INVENTORY_ROWS * SLOT_INTERVAL + HOTBAR_SEPARATOR_HEIGHT + SLOT_INTERVAL - 2;

    public static void addPlayerInvSlots(Consumer<Slot> slotConsumer, Inventory playerInv, int x, int y) {
        addPlayerInvSlots(slotConsumer, playerInv, x, y, Slot::new);
    }

    public static void addPlayerInvSlots(Consumer<Slot> slotConsumer, Inventory playerInv, int x, int y, SlotFactory factory) {
        for (int row = 0; row < INVENTORY_ROWS; ++row) {
            for (int col = 0; col < SLOTS_PER_ROW; ++col) {
                int index = SLOTS_PER_ROW + row * SLOTS_PER_ROW + col;
                slotConsumer.accept(factory.create(playerInv, index, x + col * SLOT_INTERVAL, y, Slot.Section.INVENTORY));
            }
            y += SLOT_INTERVAL;
        }

        for (int col = 0; col < 9; ++col) {
            slotConsumer.accept(factory.create(playerInv, col, x + col * SLOT_INTERVAL, y + HOTBAR_SEPARATOR_HEIGHT, Slot.Section.HOTBAR));
        }
    }

    private MenuUtils() { }
}
