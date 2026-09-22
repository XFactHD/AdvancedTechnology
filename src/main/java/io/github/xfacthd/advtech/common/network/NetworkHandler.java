package io.github.xfacthd.advtech.common.network;

import io.github.xfacthd.advtech.common.network.payload.clientbound.ClientboundMenuUpdateEnhancementsPayload;
import io.github.xfacthd.advtech.common.network.payload.clientbound.ClientboundMenuUpdateFluidStoragePayload;
import io.github.xfacthd.advtech.common.network.payload.serverbound.ServerboundMenuRemoveEnhancementPayload;
import io.github.xfacthd.advtech.common.network.payload.serverbound.ServerboundMenuSwitchSideAccessPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(PROTOCOL_VERSION)
                .playToClient(
                        ClientboundMenuUpdateFluidStoragePayload.TYPE,
                        ClientboundMenuUpdateFluidStoragePayload.STREAM_CODEC,
                        ClientboundMenuUpdateFluidStoragePayload::handle
                )
                .playToClient(
                        ClientboundMenuUpdateEnhancementsPayload.TYPE,
                        ClientboundMenuUpdateEnhancementsPayload.STREAM_CODEC,
                        ClientboundMenuUpdateEnhancementsPayload::handle
                )
                .playToServer(
                        ServerboundMenuRemoveEnhancementPayload.TYPE,
                        ServerboundMenuRemoveEnhancementPayload.STREAM_CODEC,
                        ServerboundMenuRemoveEnhancementPayload::handle
                )
                .playToServer(
                        ServerboundMenuSwitchSideAccessPayload.TYPE,
                        ServerboundMenuSwitchSideAccessPayload.STREAM_CODEC,
                        ServerboundMenuSwitchSideAccessPayload::handle
                );
    }

    private NetworkHandler() { }
}
