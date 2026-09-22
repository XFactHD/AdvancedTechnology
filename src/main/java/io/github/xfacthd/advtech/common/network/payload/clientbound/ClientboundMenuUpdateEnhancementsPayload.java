package io.github.xfacthd.advtech.common.network.payload.clientbound;

import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.sync.EnhancementSynchronizer;
import io.github.xfacthd.advtech.common.network.payload.MachineMenuPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record ClientboundMenuUpdateEnhancementsPayload(int containerId, List<EnhancementSynchronizer.ChangedEnhancement> changes) implements MachineMenuPayload {
    public static final Type<ClientboundMenuUpdateEnhancementsPayload> TYPE = Utils.payloadType("menu_update_enhancements");
    public static final StreamCodec<ByteBuf, ClientboundMenuUpdateEnhancementsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.CONTAINER_ID,
            ClientboundMenuUpdateEnhancementsPayload::containerId,
            EnhancementSynchronizer.ChangedEnhancement.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundMenuUpdateEnhancementsPayload::changes,
            ClientboundMenuUpdateEnhancementsPayload::new
    );

    @Override
    public void handle(IPayloadContext context, AbstractMachineMenu<?> menu) {
        if (menu.getEnhancements() instanceof EnhancementSynchronizer.Client enhancements) {
            enhancements.receiveChanges(changes);
        }
    }

    @Override
    public Type<ClientboundMenuUpdateEnhancementsPayload> type() {
        return TYPE;
    }
}
