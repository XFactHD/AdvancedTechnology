package io.github.xfacthd.advtech.common.blockentity.machine.producer;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.capability.energy.MachineEnergyHandler;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeListener;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Set;

public final class RecipeProgressHandler<R extends Recipe<?>> implements AttributeListener, ValueIOSerializable {
    public static final String TOTAL_NBT_KEY = "total_progress";
    public static final String ELAPSED_NBT_KEY = "elapsed_progress";

    private final RecipeProgressHandler.Owner<R> owner;
    private final MachineEnergyHandler energyHandler;
    @Nullable
    private R lastRecipe = null;
    private int speed = 0;
    private int consumption = 0;
    private int totalProgress = -1;
    private int elapsedProgress = -1;

    public <M extends MachineBlockEntity & RecipeProgressHandler.Owner<R>> RecipeProgressHandler(M machine) {
        this.owner = machine;
        this.energyHandler = Objects.requireNonNull(machine.getEnergyHandler());
        machine.addAttributeListener(this);
    }

    public boolean process(@Nullable R recipe, boolean hadRecipe) {
        if (recipe == null || recipe != lastRecipe) {
            lastRecipe = recipe;
            totalProgress = -1;
            elapsedProgress = -1;
            if (recipe == null) {
                if (hadRecipe) {
                    owner.setActive(false);
                }
                return false;
            }
        }
        if (totalProgress == -1) {
            totalProgress = owner.getProcessingTime(recipe);
            elapsedProgress = 0;
            owner.setActive(true);
            return true;
        }
        if (elapsedProgress < totalProgress) {
            try (Transaction tx = Transaction.openRoot()) {
                if (energyHandler.extractInternal(consumption, tx) < consumption) {
                    return false;
                }
                tx.commit();
                elapsedProgress += speed;
            }
        }
        if (elapsedProgress >= totalProgress) {
            if (!owner.finishProcessing(recipe)) {
                return false;
            }
            elapsedProgress = 0;
        }
        return true;
    }

    public int getTotalProgress() {
        return totalProgress;
    }

    public int getElapsedProgress() {
        return elapsedProgress;
    }

    @Override
    public void onAttributesChanged(Set<MachineAttribute> changed) {
        if (changed.contains(MachineAttribute.SPEED)) {
            speed = (int) owner.getAttribute(MachineAttribute.SPEED);
        }
        if (changed.contains(MachineAttribute.ENERGY_FACTOR)) {
            consumption = (int) (speed * owner.getAttribute(MachineAttribute.ENERGY_FACTOR));
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putInt(TOTAL_NBT_KEY, totalProgress);
        output.putInt(ELAPSED_NBT_KEY, elapsedProgress);
    }

    @Override
    public void deserialize(ValueInput input) {
        totalProgress = input.getIntOr(TOTAL_NBT_KEY, -1);
        elapsedProgress = input.getIntOr(ELAPSED_NBT_KEY, -1);
    }

    public interface Owner<R extends Recipe<?>> extends MachineInstance {
        void setActive(boolean active);

        int getProcessingTime(R recipe);

        boolean finishProcessing(R recipe);
    }
}
