package io.github.xfacthd.advtech.common.menu.slot;

import io.github.xfacthd.advtech.common.capability.item.MachineItemResourceHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class MachineSlot extends ResourceHandlerSlot {
    private final Predicate<ItemStack> mayPlace;
    private final BooleanSupplier active;

    public MachineSlot(MachineItemResourceHandler handler, int slot, int x, int y, Section section, Predicate<ItemStack> mayPlace, BooleanSupplier active) {
        super(handler, handler::set, slot, x, y, section);
        this.mayPlace = mayPlace;
        this.active = active;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return mayPlace.test(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }

    @Override
    public boolean isActive() {
        return active.getAsBoolean();
    }
}
