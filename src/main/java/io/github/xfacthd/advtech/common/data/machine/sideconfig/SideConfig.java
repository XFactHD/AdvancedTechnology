package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.blockentity.NetworkValueInput;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttributeMap;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import io.github.xfacthd.advtech.common.network.ATByteBufCodecs;
import io.github.xfacthd.advtech.common.util.ATCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

public final class SideConfig<T extends MachineInstance> implements ValueIOSerializable {
    private static final Side[] SIDES = Side.values();
    private static final Codec<SideAccess[]> CODEC = ATCodecs.makeEnumArrayCodec(Side.CODEC, SideAccess.CODEC, Side.values(), SideAccess[]::new);
    public static final String NBT_KEY = "side_config";

    private final SideAccess[] accessBySide = new SideAccess[SIDES.length];
    private final SideAccess[] accessByDirection = new SideAccess[SIDES.length];
    private final SlotRange[] slotRanges = new SlotRange[InterfaceType.COUNT * SideAccess.COUNT];
    private final T machine;
    private final InterfaceSpec<T> spec;
    private Direction facing;

    public SideConfig(T machine, InterfaceSpec<T> spec, Direction facing) {
        this.machine = machine;
        this.spec = spec;
        this.facing = facing;
        Arrays.fill(accessBySide, SideAccess.NONE);
        Arrays.fill(accessByDirection, SideAccess.NONE);
    }

    public Direction getFacing() {
        return facing;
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

    public void reset(@Nullable Side side) {
        if (side != null) {
            reset0(side);
        } else {
            for (Side itSide : SIDES) {
                reset0(itSide);
            }
        }
    }

    private void reset0(Side side) {
        if (spec.isValid(machine, side, SideAccess.NONE)) {
            set(side, SideAccess.NONE);
        }
    }

    public void cycleForward(Side side) {
        set(side, spec.next(machine, side, get(side)));
    }

    public void cycleBackward(Side side) {
        set(side, spec.previous(machine, side, get(side)));
    }

    public void updateFacing(Direction facing) {
        updateFacing(facing, false);
    }

    private void updateFacing(Direction facing, boolean loading) {
        if (!loading && this.facing == facing) {
            return;
        }

        this.facing = facing;
        for (Side side : SIDES) {
            set(side, get(side));
        }
        if (!loading) {
            machine.onSideConfigChanged();
        }
    }

    public SlotRange getSlotRange(InterfaceType type, SideAccess access) {
        return slotRanges[InterfaceSpec.slotRangeIndex(type, access)];
    }

    public void updateSlotRanges(EnhancementStorage enhancements, MachineAttributeMap attributes) {
        spec.computeSlotRanges(slotRanges, enhancements, attributes);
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

    public boolean isDefault() {
        for (SideAccess access : accessBySide) {
            if (access != SideAccess.NONE) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(NBT_KEY, CODEC, accessBySide);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read(NBT_KEY, CODEC).ifPresent(arr -> {
            System.arraycopy(arr, 0, accessBySide, 0, arr.length);
            updateFacing(facing, true);
        });
    }

    public void deserializeFromNetwork(NetworkValueInput input) {
        input.read(NBT_KEY, CODEC).ifPresent(arr -> {
            if (!Arrays.equals(arr, accessBySide)) {
                System.arraycopy(arr, 0, accessBySide, 0, arr.length);
                updateFacing(facing, true);
                input.requestRenderUpdate();
            }
        });
    }

    public static final class Immutable {
        public static final Codec<Immutable> CODEC = SideConfig.CODEC.xmap(Immutable::new, Immutable::accessBySide);
        public static final StreamCodec<ByteBuf, Immutable> STREAM_CODEC = ATByteBufCodecs.fixedSizeArray(SideAccess.STREAM_CODEC, Side.COUNT, SideAccess[]::new)
                .map(Immutable::new, Immutable::accessBySide);
        public static final Immutable DEFAULT = Util.make(() -> {
            SideAccess[] accessBySide = new SideAccess[SIDES.length];
            Arrays.fill(accessBySide, SideAccess.NONE);
            return new Immutable(accessBySide);
        });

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

        @Override
        public int hashCode() {
            return Arrays.hashCode(accessBySide);
        }
    }
}
