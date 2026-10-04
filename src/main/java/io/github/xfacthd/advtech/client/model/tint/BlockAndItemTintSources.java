package io.github.xfacthd.advtech.client.model.tint;

import io.github.xfacthd.advtech.client.model.tint.block.MachineLevelBlockTintSource;
import io.github.xfacthd.advtech.client.model.tint.block.MachinePortBlockTintSource;
import io.github.xfacthd.advtech.client.model.tint.item.MachineLevelItemTintSource;
import io.github.xfacthd.advtech.client.model.tint.item.MachinePortItemTintSource;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class BlockAndItemTintSources {
    private static final Side[] SIDES = Side.values();
    private static final BlockTintSource WHITE_BLOCK = BlockTintSources.constant(0xFFFFFFFF);
    private static final ItemTintSource WHITE_ITEM = ItemModelUtils.constantTint(0xFFFFFFFF);

    public static void onRegisterBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        for (Machine machine : Machine.values()) {
            List<BlockTintSource> sources = buildMachineSources(machine, WHITE_BLOCK, MachineLevelBlockTintSource.INSTANCE, MachinePortBlockTintSource::get);
            if (!sources.isEmpty()) {
                event.register(sources, ATContent.getMachineBlock(machine));
            }
        }
    }

    public static void onRegisterItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Utils.id("machine_level"), MachineLevelItemTintSource.CODEC);
        event.register(Utils.id("machine_port"), MachinePortItemTintSource.CODEC);
    }

    public static List<ItemTintSource> buildMachineItemSources(Machine machine) {
        return buildMachineSources(machine, WHITE_ITEM, MachineLevelItemTintSource.INSTANCE, MachinePortItemTintSource::get);
    }

    private static <T> List<T> buildMachineSources(Machine machine, T whiteSource, T levelSource, Function<Side, T> portSourceGetter) {
        boolean levelable = machine.hasLevels();
        boolean ports = machine.getInterfaceSpec().hasAnyPort();
        if (!levelable && !ports) {
            return List.of();
        }

        List<T> sources = new ArrayList<>(8);
        sources.add(whiteSource);
        if (ports) {
            for (Side side : SIDES) {
                if (machine.getInterfaceSpec().hasPort(side)) {
                    sources.add(portSourceGetter.apply(side));
                } else {
                    sources.add(whiteSource);
                }
            }
        }
        if (levelable) {
            sources.add(levelSource);
        }
        return sources;
    }

    private BlockAndItemTintSources() { }
}
