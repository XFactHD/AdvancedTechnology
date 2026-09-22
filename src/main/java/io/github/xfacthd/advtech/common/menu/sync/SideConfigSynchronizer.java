package io.github.xfacthd.advtech.common.menu.sync;

import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import net.minecraft.Optionull;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.DataSlot;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public final class SideConfigSynchronizer {
    private static final Side[] SIDES = Side.values();
    private static final SideAccess[] ACCESSES = SideAccess.values();

    @Nullable
    private final SideConfig<?> sideConfig;
    private final Map<Side, DataSlot> slotsBySide;
    private final DataSlot facingSlot;

    private SideConfigSynchronizer(@Nullable SideConfig<?> sideConfig, Map<Side, DataSlot> slotsBySide, DataSlot facingSlot) {
        this.sideConfig = sideConfig;
        this.slotsBySide = slotsBySide;
        this.facingSlot = facingSlot;
    }

    public Direction getFacing() {
        return Direction.from2DDataValue(facingSlot.get());
    }

    public SideAccess get(Side side) {
        return ACCESSES[slotsBySide.get(side).get()];
    }

    public @Nullable SideAccess findCompatibleConfig(SideAccess type) {
        SideAccess result = null;
        for (Side side : SIDES) {
            SideAccess access = get(side);
            if (type.isHandledBy(access) && (result == null || access.isMoreSpecificThan(result))) {
                result = access;
            }
        }
        return result;
    }

    public SideConfig<?> unwrap() {
        return Objects.requireNonNull(sideConfig, "Cannot unwrap on the client");
    }

    public static @Nullable SideConfigSynchronizer create(AbstractMachineMenu<?> menu, @Nullable MachineBlockEntity blockEntity, Consumer<DataSlot> slotRegistrar) {
        if (!menu.getDefinition().getSideConfig().isSync()) {
            return null;
        }

        SideConfig<?> sideConfig = Optionull.map(blockEntity, MachineBlockEntity::getSideConfig);
        Map<Side, DataSlot> slotsBySide = new EnumMap<>(Side.class);
        for (Side side : SIDES) {
            DataSlot slot = createSlot(side, sideConfig);
            slotRegistrar.accept(slot);
            slotsBySide.put(side, slot);
        }
        DataSlot facingSlot;
        if (sideConfig != null) {
            facingSlot = new ReadOnlyDataSlot(() -> sideConfig.getFacing().get2DDataValue());
        } else {
            facingSlot = DataSlot.standalone();
        }
        slotRegistrar.accept(facingSlot);
        return new SideConfigSynchronizer(sideConfig, slotsBySide, facingSlot);
    }

    private static DataSlot createSlot(Side side, @Nullable SideConfig<?> sideConfig) {
        if (sideConfig != null) {
            return new ReadOnlyDataSlot(() -> sideConfig.get(side).ordinal());
        } else {
            return DataSlot.standalone();
        }
    }
}
