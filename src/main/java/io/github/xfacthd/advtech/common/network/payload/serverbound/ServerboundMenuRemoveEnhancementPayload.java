package io.github.xfacthd.advtech.common.network.payload.serverbound;

import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.network.payload.MachineMenuPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerboundMenuRemoveEnhancementPayload(int containerId, Enhancement enhancement) implements MachineMenuPayload {
    public static final Type<ServerboundMenuRemoveEnhancementPayload> TYPE = Utils.payloadType("menu_remove_enhancement");
    public static final StreamCodec<ByteBuf, ServerboundMenuRemoveEnhancementPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.CONTAINER_ID,
            ServerboundMenuRemoveEnhancementPayload::containerId,
            Enhancement.STREAM_CODEC,
            ServerboundMenuRemoveEnhancementPayload::enhancement,
            ServerboundMenuRemoveEnhancementPayload::new
    );

    @Override
    public void handle(IPayloadContext context, AbstractMachineMenu<?> menu) {
        menu.removeEnhancement(enhancement);
    }

    @Override
    public Type<ServerboundMenuRemoveEnhancementPayload> type() {
        return TYPE;
    }
}
