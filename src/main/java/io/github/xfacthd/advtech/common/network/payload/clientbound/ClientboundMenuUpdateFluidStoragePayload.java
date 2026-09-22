package io.github.xfacthd.advtech.common.network.payload.clientbound;

import io.github.xfacthd.advtech.common.menu.sync.FluidStorageSynchronizer;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.network.payload.MachineMenuPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record ClientboundMenuUpdateFluidStoragePayload(int containerId, List<FluidStorageSynchronizer.ChangedSlot> slots) implements MachineMenuPayload {
    public static final Type<ClientboundMenuUpdateFluidStoragePayload> TYPE = Utils.payloadType("menu_update_fluid_storage");
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMenuUpdateFluidStoragePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.CONTAINER_ID,
            ClientboundMenuUpdateFluidStoragePayload::containerId,
            FluidStorageSynchronizer.ChangedSlot.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundMenuUpdateFluidStoragePayload::slots,
            ClientboundMenuUpdateFluidStoragePayload::new
    );

    @Override
    public void handle(IPayloadContext context, AbstractMachineMenu<?> menu) {
        if (menu.getFluidStorage() != null) {
            menu.getFluidStorage().receiveChanges(slots);
        }
    }

    @Override
    public Type<ClientboundMenuUpdateFluidStoragePayload> type() {
        return TYPE;
    }
}
