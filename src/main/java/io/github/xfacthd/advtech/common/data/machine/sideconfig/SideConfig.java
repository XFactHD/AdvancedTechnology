package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.network.ATByteBufCodecs;
import io.github.xfacthd.advtech.common.util.ATCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

public final class SideConfig<T extends MachineInstance> implements ValueIOSerializable {
    private static final Side[] SIDES = Side.values();
    private static final Codec<SideAccess[]> CODEC = ATCodecs.makeEnumArrayCodec(Side.CODEC, SideAccess.CODEC, Side.values(), SideAccess[]::new);

    private final SideAccess[] accessBySide = new SideAccess[6];
    private final SideAccess[] accessByDirection = new SideAccess[6];
    private final T machine;
    private final SideConfigSpec<T> spec;
    private Direction facing;

    public SideConfig(T machine, SideConfigSpec<T> spec, Direction facing) {
        this.machine = machine;
        this.spec = spec;
        this.facing = facing;
        Arrays.fill(accessBySide, SideAccess.NONE);
        Arrays.fill(accessByDirection, SideAccess.NONE);
    }

    public SideAccess get(Side side) {
        return accessBySide[side.ordinal()];
    }

    public SideAccess get(Direction direction) {
        return accessByDirection[direction.ordinal()];
    }

    public void set(Side side, SideAccess access) {
        if (!spec.isValid(machine, side, access)) {
            throw new IllegalArgumentException("Cannot set side " + side + " to access " + access);
        }
        accessBySide[side.ordinal()] = access;
        accessByDirection[side.map(facing).ordinal()] = access;
    }

    public void updateFacing(Direction facing) {
        this.facing = facing;
        for (Side side : SIDES) {
            set(side, get(side));
        }
    }

    public Immutable immutable() {
        return new Immutable(accessBySide.clone());
    }

    public void apply(Immutable immutable) {
        boolean changed = false;
        for (Side side : SIDES) {
            SideAccess access = immutable.get(side);
            if (access != get(side)) {
                set(side, access);
                changed = true;
            }
        }
        if (changed) {
            machine.onSideConfigChanged();
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store("side_config", CODEC, accessBySide);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read("side_config", CODEC).ifPresent(arr -> {
            System.arraycopy(arr, 0, accessBySide, 0, arr.length);
            updateFacing(facing);
        });
    }

    public static final class Immutable {
        public static final Codec<Immutable> CODEC = SideConfig.CODEC.xmap(Immutable::new, Immutable::accessBySide);
        public static final StreamCodec<ByteBuf, Immutable> STREAM_CODEC = ATByteBufCodecs.fixedSizeArray(SideAccess.STREAM_CODEC, Side.COUNT, SideAccess[]::new)
                .map(Immutable::new, Immutable::accessBySide);

        private final SideAccess[] accessBySide;

        private Immutable(SideAccess[] accessBySide) {
            this.accessBySide = accessBySide;
        }

        public SideAccess get(Side side) {
            return accessBySide[side.ordinal()];
        }

        private SideAccess[] accessBySide() {
            return accessBySide;
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            return obj == this || (obj instanceof Immutable other && Arrays.equals(accessBySide, other.accessBySide));
        }
    }
}
