package io.github.xfacthd.advtech.common.menu.sync;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.capability.fluid.MachineFluidResourceHandler;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotSpec;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.network.payload.clientbound.ClientboundMenuUpdateFluidStoragePayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public abstract sealed class FluidStorageSynchronizer {
    protected final SlotContent[] contents;

    protected FluidStorageSynchronizer(SlotSpec fluidSlots) {
        this.contents = new SlotContent[fluidSlots.total()];
        Arrays.fill(contents, SlotContent.EMPTY);
    }

    public static @Nullable FluidStorageSynchronizer create(AbstractMachineMenu<?> menu, Machine machine, @Nullable MachineBlockEntity blockEntity, Player player) {
        SlotSpec fluidSlots = machine.getInterfaceSpec().getSlotSpec(InterfaceType.FLUID);
        if (!fluidSlots.isPresent()) {
            return null;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            return new Server(fluidSlots, Objects.requireNonNull(blockEntity), serverPlayer, menu);
        } else {
            return new Client(fluidSlots);
        }
    }

    public final SlotContent getSlot(int idx) {
        return contents[idx];
    }

    public final int size() {
        return contents.length;
    }

    public abstract void sendChanges();

    public abstract void receiveChanges(List<ChangedSlot> changed);

    private static final class Server extends FluidStorageSynchronizer {
        private final MachineFluidResourceHandler fluidHandler;
        private final ServerPlayer player;
        private final AbstractMachineMenu<?> menu;

        private Server(SlotSpec fluidSlots, MachineBlockEntity blockEntity, ServerPlayer player, AbstractMachineMenu<?> menu) {
            super(fluidSlots);
            this.fluidHandler = Objects.requireNonNull(blockEntity.getFluidHandler());
            this.player = player;
            this.menu = menu;
        }

        @Override
        public void sendChanges() {
            List<ChangedSlot> changed = null;
            for (int i = 0; i < size(); i++) {
                SlotContent newContent = contents[i].update(fluidHandler, i);
                if (newContent != null) {
                    contents[i] = newContent;
                    if (changed == null) {
                        changed = new ArrayList<>();
                    }
                    changed.add(new ChangedSlot(i, newContent));
                }
            }
            if (changed != null) {
                PacketDistributor.sendToPlayer(player, new ClientboundMenuUpdateFluidStoragePayload(menu.containerId, changed));
            }
        }

        @Override
        public void receiveChanges(List<ChangedSlot> changed) {
            throw new UnsupportedOperationException("Cannot receive changes on the server");
        }
    }

    private static final class Client extends FluidStorageSynchronizer {
        private Client(SlotSpec fluidSlots) {
            super(fluidSlots);
        }

        @Override
        public void sendChanges() { }

        @Override
        public void receiveChanges(List<ChangedSlot> changed) {
            for (ChangedSlot slot : changed) {
                contents[slot.idx] = new SlotContent(slot.resource, slot.amount, slot.capacity);
            }
        }
    }

    public record SlotContent(FluidResource resource, int amount, int capacity) {
        private static final SlotContent EMPTY = new SlotContent(FluidResource.EMPTY, 0, 0);

        private @Nullable SlotContent update(MachineFluidResourceHandler fluidHandler, int slot) {
            FluidResource resource = fluidHandler.getResource(slot);
            int amount = fluidHandler.getAmountAsInt(slot);
            int capacity = fluidHandler.getCapacityAsInt(slot, resource);
            if (amount != this.amount || capacity != this.capacity || !resource.equals(this.resource)) {
                return new SlotContent(resource, amount, capacity);
            }
            return null;
        }
    }

    public record ChangedSlot(int idx, FluidResource resource, int amount, int capacity) {
        public static final StreamCodec<RegistryFriendlyByteBuf, ChangedSlot> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT,
                ChangedSlot::idx,
                FluidResource.STREAM_CODEC,
                ChangedSlot::resource,
                ByteBufCodecs.VAR_INT,
                ChangedSlot::amount,
                ByteBufCodecs.VAR_INT,
                ChangedSlot::capacity,
                ChangedSlot::new
        );

        private ChangedSlot(int idx, SlotContent content) {
            this(idx, content.resource, content.amount, content.capacity);
        }
    }
}
