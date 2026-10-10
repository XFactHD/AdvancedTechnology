package io.github.xfacthd.advtech.common.menu.machine;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.capability.item.MachineItemResourceHandler;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementAccess;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotSpec;
import io.github.xfacthd.advtech.common.menu.slot.SimpleToggleableSlot;
import io.github.xfacthd.advtech.common.menu.sync.EnergyStorageSynchronizer;
import io.github.xfacthd.advtech.common.menu.sync.EnhancementSynchronizer;
import io.github.xfacthd.advtech.common.menu.sync.FluidStorageSynchronizer;
import io.github.xfacthd.advtech.common.menu.MenuUtils;
import io.github.xfacthd.advtech.common.menu.slot.MachineSlot;
import io.github.xfacthd.advtech.common.menu.sync.ReadOnlyDataSlot;
import io.github.xfacthd.advtech.common.menu.sync.SideConfigSynchronizer;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import net.minecraft.Optionull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public abstract class AbstractMachineMenu<B extends MachineBlockEntity> extends AbstractContainerMenu {
    public static final int ENHANCEMENT_INSTALL_TICKS = 20;

    private final Block block;
    private final MachineMenuDefinition<B, ?> definition;
    private final SlotSpec itemSlotSpec;
    private final ContainerLevelAccess levelAccess;
    @Nullable
    private final IntIntPair enhancementSlots;
    private final int firstInventorySlot;
    @Nullable
    private final EnhancementSynchronizer enhancements;
    @Nullable
    private final FluidStorageSynchronizer fluidStorage;
    @Nullable
    private final EnergyStorageSynchronizer energyStorage;
    @Nullable
    private final SideConfigSynchronizer sideConfig;
    private final DataSlot totalProgressSlot;
    private final DataSlot elapsedProgressSlot;
    private boolean removingEnhancement = false;

    protected AbstractMachineMenu(Machine machine, int containerId, Inventory inventory, @Nullable B blockEntity, @Nullable RegistryFriendlyByteBuf buffer) {
        super(ATContent.MENU_TYPES_MACHINE.getValue(machine), containerId);
        this.block = ATContent.BLOCKS_MACHINE.getValue(machine);
        this.definition = Objects.requireNonNull(machine.getMenuDefinition());
        this.itemSlotSpec = machine.getInterfaceSpec().getSlotSpec(InterfaceType.ITEM);
        this.levelAccess = blockEntity != null ? ContainerLevelAccess.create(inventory.player.level(), blockEntity.getBlockPos()) : ContainerLevelAccess.NULL;

        this.enhancements = EnhancementSynchronizer.create(this, machine, blockEntity, inventory.player, this::addDataSlot);
        if (itemSlotSpec.isPresent()) {
            addMachineSlots(blockEntity, machine, Optionull.map(enhancements, EnhancementSynchronizer::asAccess));
        }
        this.enhancementSlots = enhancements != null ? addEnhancementSlots() : null;
        this.firstInventorySlot = slots.size();
        addStandardInventorySlots(inventory, definition.invOffX, definition.getHeight() - definition.invOffY - MenuUtils.INVENTORY_HEIGHT);
        this.fluidStorage = FluidStorageSynchronizer.create(this, machine, blockEntity, inventory.player);
        this.energyStorage = EnergyStorageSynchronizer.create(machine, blockEntity, this::addDataSlot);
        this.sideConfig = SideConfigSynchronizer.create(this, blockEntity, this::addDataSlot);
        this.totalProgressSlot = addDataSlot(blockEntity != null ? new ReadOnlyDataSlot(blockEntity::getTotalProgress) : DataSlot.standalone());
        this.elapsedProgressSlot = addDataSlot(blockEntity != null ? new ReadOnlyDataSlot(blockEntity::getElapsedProgress) : DataSlot.standalone());
    }

    private void addMachineSlots(@Nullable B blockEntity, Machine machine, @Nullable EnhancementAccess enhancements) {
        MachineItemResourceHandler inventory;
        if (blockEntity != null) {
            inventory = Objects.requireNonNull(blockEntity.getItemHandler());
        } else {
            inventory = new MachineItemResourceHandler(machine);
        }
        addMachineSlots(enhancements, (slot, x, y, mayPlace, active) ->
                addSlot(new MachineSlot(inventory, slot, x, y, mayPlace, active))
        );
    }

    protected abstract void addMachineSlots(@Nullable EnhancementAccess enhancements, SlotAppender appender);

    private IntIntPair addEnhancementSlots() {
        int firstSlot = slots.size();
        Container enhancementContainer = new SimpleContainer(2);
        addSlot(new SimpleToggleableSlot(enhancementContainer, 0, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.has(ATContent.DC_TYPE_ENHANCEMENT);
            }
        });
        addSlot(new SimpleToggleableSlot(enhancementContainer, 1, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return removingEnhancement;
            }
        });
        return IntIntPair.of(firstSlot, firstSlot + 1);
    }

    protected void writeClientboundData(RegistryFriendlyByteBuf buffer) { }

    public void tick() {
        handleEnhancementInstallation();
    }

    private void handleEnhancementInstallation() {
        if (enhancements == null || enhancementSlots == null) {
            return;
        }

        Slot slot = getSlot(enhancementSlots.firstInt());
        DataSlot progressSlot = enhancements.getInstallProgress();
        ItemStack stack = slot.getItem();
        Enhancement enhancement;
        if (stack.isEmpty() || (enhancement = stack.get(ATContent.DC_TYPE_ENHANCEMENT)) == null) {
            progressSlot.set(0);
            return;
        }

        EnhancementAccess access = enhancements.asAccess();
        if (access.canAdd(enhancement)) {
            int progress = progressSlot.get();
            if (progress >= ENHANCEMENT_INSTALL_TICKS) {
                access.add(enhancement);
                slot.remove(1);
                progressSlot.set(0);
            } else {
                progressSlot.set(progress + 1);
            }
        } else {
            progressSlot.set(EnhancementSynchronizer.INSTALL_PROGRESS_ERROR);
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (enhancements != null) {
            enhancements.sendChanges();
        }
        if (fluidStorage != null) {
            fluidStorage.sendChanges();
        }
    }

    @Override
    public void broadcastFullState() {
        super.broadcastFullState();
        if (enhancements != null) {
            enhancements.sendChanges();

        }
        if (fluidStorage != null) {
            fluidStorage.sendChanges();
        }
    }

    @Override
    public final ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.isActive()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (!quickMoveStack(stack, slotIndex)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return original;
    }

    protected boolean quickMoveStack(ItemStack stack, int slotIndex) {
        if (slotIndex < firstInventorySlot) {
            return moveItemStackTo(stack, firstInventorySlot, slots.size(), true);
        }
        if (enhancementSlots != null && stack.has(ATContent.DC_TYPE_ENHANCEMENT)) {
            return moveItemStackToChecked(stack, enhancementSlots.firstInt());
        }
        return moveItemStackToChecked(stack, 0, itemSlotSpec.inputs());
    }

    protected final boolean moveItemStackToChecked(ItemStack stack, int slot) {
        return moveItemStackToChecked(stack, slot, slot + 1);
    }

    protected final boolean moveItemStackToChecked(ItemStack stack, int startSlot, int endSlot) {
        boolean changed = false;
        for (int index = startSlot; index < endSlot; index++) {
            Slot slot = getSlot(index);
            if (!slot.isActive() || !slot.mayPlace(stack)) {
                continue;
            }
            if (!moveItemStackTo(stack, index, index + 1, false)) {
                continue;
            }
            if (stack.isEmpty()) {
                break;
            }
        }
        return changed;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, block);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (enhancementSlots != null && player instanceof ServerPlayer) {
            ItemStack stackOne = getSlot(enhancementSlots.firstInt()).getItem();
            if (!stackOne.isEmpty()) {
                dropOrPlaceInInventory(player, stackOne);
            }
            ItemStack stackTwo = getSlot(enhancementSlots.secondInt()).getItem();
            if (!stackTwo.isEmpty()) {
                dropOrPlaceInInventory(player, stackTwo);
            }
        }
    }

    public final MachineMenuDefinition<B, ?> getDefinition() {
        return definition;
    }

    public final @Nullable EnhancementSynchronizer getEnhancements() {
        return enhancements;
    }

    public final @Nullable IntIntPair getEnhancementSlots() {
        return enhancementSlots;
    }

    public final @Nullable FluidStorageSynchronizer getFluidStorage() {
        return fluidStorage;
    }

    public final @Nullable EnergyStorageSynchronizer getEnergyStorage() {
        return energyStorage;
    }

    public final @Nullable SideConfigSynchronizer getSideConfig() {
        return sideConfig;
    }

    public final float getProgress() {
        int total = totalProgressSlot.get();
        return total > 0 ? (elapsedProgressSlot.get() / (float) total) : 0F;
    }

    public final void removeEnhancement(Enhancement enhancement) {
        if (enhancements == null || enhancementSlots == null) {
            return;
        }

        EnhancementAccess access = enhancements.asAccess();
        if (!access.contains(enhancement)) {
            return;
        }

        Slot slot = getSlot(enhancementSlots.secondInt());
        ItemStack stack = enhancement.toStack(1);
        if (slot.hasItem() && !ItemStack.isSameItemSameComponents(stack, slot.getItem())) {
            return;
        }
        removingEnhancement = true;
        if (slot.safeInsert(stack).isEmpty()) {
            access.remove(enhancement);
        }
        removingEnhancement = false;
    }

    protected static RecipePropertySet getRecipePropertySet(Inventory inventory, ResourceKey<RecipePropertySet> key) {
        return inventory.player.level().recipeAccess().propertySet(key);
    }

    @FunctionalInterface
    protected interface SlotAppender {
        void addSlot(int slot, int x, int y, Predicate<ItemStack> mayPlace, BooleanSupplier active);

        default void addSlot(int slot, int x, int y, Predicate<ItemStack> mayPlace) {
            addSlot(slot, x, y, mayPlace, () -> true);
        }
    }
}
