package io.github.xfacthd.advtech.common.blockentity.machine.producer;

import io.github.xfacthd.advtech.common.blockentity.machine.ConditionalTickingMachineBlockEntity;
import io.github.xfacthd.advtech.common.capability.ResourceUtils;
import io.github.xfacthd.advtech.common.capability.item.MachineItemResourceHandler;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.menu.sync.ProgressSynchronizer;
import io.github.xfacthd.advtech.common.recipe.cache.RecipeInputFilter;
import io.github.xfacthd.advtech.common.recipe.cache.RecipeResolver;
import io.github.xfacthd.advtech.common.tickgroup.TickGroup;
import io.github.xfacthd.advtech.common.tickgroup.impl.ElectricFurnaceTickGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Objects;

public final class ElectricFurnaceBlockEntity extends ConditionalTickingMachineBlockEntity implements ProgressSynchronizer.Provider, RecipeProgressHandler.Owner<SmeltingRecipe> {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    private static final int TIME_MULTIPLIER = (int) Machine.ELECTRIC_FURNACE.getAttributeBaseValue(MachineAttribute.SPEED);
    private static final SingleRecipeInput EMPTY_RECIPE_INPUT = new SingleRecipeInput(ItemStack.EMPTY);

    private final RecipeResolver<SingleRecipeInput, SmeltingRecipe> recipeResolver = new RecipeResolver.Vanilla<>(RecipeType.SMELTING, this::setChangedWithoutSignalUpdate);
    private final RecipeInputFilter.Item inputFilter = new RecipeInputFilter.Item(RecipePropertySet.FURNACE_INPUT);
    private final RecipeProgressHandler<SmeltingRecipe> progressHandler = new RecipeProgressHandler<>(this);
    private SingleRecipeInput recipeInput = EMPTY_RECIPE_INPUT;

    public ElectricFurnaceBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(machine, pos, state);
    }

    @Override
    public boolean tick() {
        return progressHandler.process(recipeResolver.getRecipeFor(level(), recipeInput));
    }

    @Override
    public int getProcessingTime(SmeltingRecipe recipe) {
        return recipe.cookingTime() * TIME_MULTIPLIER;
    }

    @Override
    public boolean finishProcessing(SmeltingRecipe recipe) {
        try (Transaction tx = Transaction.openRoot()) {
            MachineItemResourceHandler itemHandler = Objects.requireNonNull(this.itemHandler);

            ItemStack result = recipe.assemble(recipeInput);
            if (result.isEmpty() || itemHandler.insertInternal(SLOT_OUTPUT, ItemResource.of(result), result.count(), tx) < result.count()) {
                return false;
            }

            ItemResource input = itemHandler.getResource(SLOT_INPUT);
            int extracted = itemHandler.extractInternal(SLOT_INPUT, input, 1, tx);
            if (extracted < 1) {
                return false;
            }

            tx.commit();
        }
        return true;
    }

    private void updateRecipeInput() {
        MachineItemResourceHandler itemHandler = Objects.requireNonNull(this.itemHandler);
        ItemResource resource = itemHandler.getResource(SLOT_INPUT);
        if (resource.isEmpty()) {
            recipeInput = EMPTY_RECIPE_INPUT;
            recipeResolver.reset();
            progressHandler.reset();
            return;
        }
        int amount = itemHandler.getAmountAsInt(0);
        if (resource.matches(recipeInput.item())) {
            recipeInput.item().setCount(amount);
            return;
        }
        recipeInput = new SingleRecipeInput(resource.toStack(amount));
        if (level != null && recipeResolver.checkActiveRecipe(level, recipeInput)) {
            progressHandler.reset();
        }
    }

    @Override
    protected boolean canWork() {
        if (!ResourceUtils.hasEnergy(Objects.requireNonNull(energyHandler), progressHandler.getConsumption())) {
            return false;
        }
        MachineItemResourceHandler itemHandler = Objects.requireNonNull(this.itemHandler);
        if (ResourceUtils.isEmpty(itemHandler, SLOT_INPUT)) {
            return false;
        }
        if (!ResourceUtils.hasSpace(itemHandler, SLOT_OUTPUT)) {
            return false;
        }
        return true;
    }

    @Override
    public int getTotalProgress() {
        return progressHandler.getTotalProgress();
    }

    @Override
    public int getElapsedProgress() {
        return progressHandler.getElapsedProgress();
    }

    @Override
    protected boolean isValidInput(int slot, ItemResource resource) {
        return inputFilter.test(level(), resource);
    }

    @Override
    protected boolean isValidInput(int slot, FluidResource resource) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void onItemSlotChanged(int slot) {
        if (slot == 0) {
            updateRecipeInput();
        }
        super.onItemSlotChanged(slot);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(RecipeProgressHandler.TOTAL_NBT_KEY);
        output.discard(RecipeProgressHandler.ELAPSED_NBT_KEY);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        recipeResolver.deserialize(input);
        progressHandler.deserialize(input);
        updateRecipeInput();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        recipeResolver.serialize(output);
        progressHandler.serialize(output);
    }

    @Override
    public TickGroup.Type<?> getGroupType() {
        return ElectricFurnaceTickGroup.TYPE;
    }
}
