package io.github.xfacthd.advtech.common.capability.energy;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class MachineEnergyHandler extends SimpleEnergyHandler {
    public static final String NBT_KEY = "energy";

    private final boolean canInsert;
    private final boolean canExtract;
    private final Runnable changeListener;

    public MachineEnergyHandler(Machine machine, Runnable changeListener) {
        int capacity = (int) machine.getAttributeBaseValue(MachineAttribute.ENERGY_STORAGE);
        super(capacity, capacity / 10);
        InterfaceSpec<?> spec = machine.getInterfaceSpec();
        this.canInsert = spec.hasEnergyInput();
        this.canExtract = spec.hasEnergyOutput();
        this.changeListener = changeListener;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        return canInsert ? super.insert(amount, transaction) : 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return canExtract ? super.extract(amount, transaction) : 0;
    }

    public int insertInternal(int amount, TransactionContext transaction) {
        return super.insert(amount, transaction);
    }

    public int extractInternal(int amount, TransactionContext transaction) {
        return super.extract(amount, transaction);
    }

    public boolean isEmpty() {
        return energy == 0;
    }

    @Override
    protected void onEnergyChanged(int previousAmount) {
        changeListener.run();
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        maxInsert = maxExtract = capacity / 10;
        energy = Math.min(energy, capacity);
    }

    @Override
    public void serialize(ValueOutput output) {
        ValueOutput childOutput = output.child(NBT_KEY);
        childOutput.putInt("capacity", capacity);
        childOutput.putInt("stored", energy);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.child(NBT_KEY).ifPresent(childInput -> {
            capacity = childInput.getIntOr("capacity", capacity);
            energy = childInput.getIntOr("stored", 0);
        });
    }

    public Immutable immutable() {
        return new Immutable(energy);
    }

    public void apply(Immutable immutable) {
        set(immutable.stored);
    }

    public record Immutable(int stored) {
        public static final Codec<Immutable> CODEC = ExtraCodecs.NON_NEGATIVE_INT.fieldOf("stored")
                .xmap(Immutable::new, Immutable::stored)
                .codec();
        public static final StreamCodec<ByteBuf, Immutable> STREAM_CODEC = ByteBufCodecs.VAR_INT
                .map(Immutable::new, Immutable::stored);
    }
}
