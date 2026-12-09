package io.github.xfacthd.advtech.common.menu.machine.producer;

import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementAccess;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipePropertySet;
import org.jspecify.annotations.Nullable;

public final class ElectricFurnaceMenu extends AbstractMachineMenu<ElectricFurnaceBlockEntity> {
    private final RecipePropertySet furnaceRecipes;

    public ElectricFurnaceMenu(Machine machine, int containerId, Inventory inventory, @Nullable ElectricFurnaceBlockEntity blockEntity, @Nullable RegistryFriendlyByteBuf buffer) {
        this.furnaceRecipes = getRecipePropertySet(inventory, RecipePropertySet.FURNACE_INPUT);
        super(machine, containerId, inventory, blockEntity, buffer);
    }

    @Override
    protected void addMachineSlots(@Nullable EnhancementAccess enhancements, SlotAppender appender) {
        appender.addSlot(0,  53, 45, Slot.Section.INPUT, furnaceRecipes::test);
        appender.addSlot(1, 107, 45, Slot.Section.RESULT, _ -> false);
    }
}
