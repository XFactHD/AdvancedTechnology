package io.github.xfacthd.advtech.common.network.payload.serverbound;

import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.network.payload.MachineMenuPayload;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.IntFunction;

public record ServerboundMenuSwitchSideAccessPayload(int containerId, Mode mode, Side side) implements MachineMenuPayload {
    public static final Type<ServerboundMenuSwitchSideAccessPayload> TYPE = Utils.payloadType("menu_switch_side_access");
    public static final StreamCodec<ByteBuf, ServerboundMenuSwitchSideAccessPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.CONTAINER_ID,
            ServerboundMenuSwitchSideAccessPayload::containerId,
            Mode.STREAM_CODEC,
            ServerboundMenuSwitchSideAccessPayload::mode,
            Side.STREAM_CODEC,
            ServerboundMenuSwitchSideAccessPayload::side,
            ServerboundMenuSwitchSideAccessPayload::new
    );

    @Override
    public void handle(IPayloadContext context, AbstractMachineMenu<?> menu) {
        if (menu.getSideConfig() != null) {
            SideConfig<?> sideConfig = menu.getSideConfig().unwrap();
            switch (mode) {
                case RESET_ALL -> sideConfig.reset(null);
                case RESET_SPECIFIC -> sideConfig.reset(side);
                case CYCLE_FORWARD -> sideConfig.cycleForward(side);
                case CYCLE_BACKWARD -> sideConfig.cycleBackward(side);
            }
        }
    }

    @Override
    public Type<ServerboundMenuSwitchSideAccessPayload> type() {
        return TYPE;
    }

    public enum Mode {
        RESET_ALL,
        RESET_SPECIFIC,
        CYCLE_FORWARD,
        CYCLE_BACKWARD,
        ;

        private static final IntFunction<Mode> BY_ID = ByIdMap.continuous(Mode::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        private static final StreamCodec<ByteBuf, Mode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Mode::ordinal);
    }
}
