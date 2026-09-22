package io.github.xfacthd.advtech.common.network.payload;

import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.ApiStatus;

public interface MachineMenuPayload extends CustomPacketPayload {
    int containerId();

    @ApiStatus.NonExtendable
    default void handle(IPayloadContext context) {
        if (context.player().containerMenu instanceof AbstractMachineMenu<?> menu && menu.containerId == containerId()) {
            handle(context, menu);
        }
    }

    void handle(IPayloadContext context, AbstractMachineMenu<?> menu);
}
