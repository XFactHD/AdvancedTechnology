package io.github.xfacthd.advtech.common.capability;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.capability.energy.CreativeEnergyHandler;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpec;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Function;

public final class CapabilitySetup {
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE.value(), eraseContext(CreativeResourceSourceBlockEntity::getResourceHandler));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE.value(), eraseContext(CreativeResourceSourceBlockEntity::getResourceHandler));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ATContent.BE_TYPE_CREATIVE_ENERGY_SOURCE.value(), singleton(CreativeEnergyHandler.INSTANCE));

        for (Machine machine : Machine.values()) {
            BlockEntityType<MachineBlockEntity> blockEntity = ATContent.BE_TYPES_MACHINE.getTyped(machine);
            InterfaceSpec<?> interfaceSpec = machine.getInterfaceSpec();
            if (interfaceSpec.getSlotSpec(InterfaceType.ITEM).isPresent()) {
                event.registerBlockEntity(Capabilities.Item.BLOCK, blockEntity, MachineBlockEntity::getItemHandler);
            }
            if (interfaceSpec.getSlotSpec(InterfaceType.FLUID).isPresent()) {
                event.registerBlockEntity(Capabilities.Fluid.BLOCK, blockEntity, MachineBlockEntity::getFluidHandler);
            }
            if (interfaceSpec.hasEnergy()) {
                event.registerBlockEntity(Capabilities.Energy.BLOCK, blockEntity, MachineBlockEntity::getEnergyHandler);
            }
        }
    }

    private static <O, C, T> ICapabilityProvider<O, C, T> singleton(T value) {
        return (_, _) -> value;
    }

    private static <O, C, T> ICapabilityProvider<O, C, T> eraseContext(Function<O, T> getter) {
        return (be, _) -> getter.apply(be);
    }

    private CapabilitySetup() { }
}
