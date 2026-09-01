package io.github.xfacthd.advtech.common.capability;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.debug.CreativeResourceSourceBlockEntity;
import io.github.xfacthd.advtech.common.capability.energy.CreativeEnergyHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Function;

public final class CapabilitySetup {
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ATContent.BE_TYPE_CREATIVE_ITEM_SOURCE.value(), eraseContext(CreativeResourceSourceBlockEntity::getResourceHandler));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ATContent.BE_TYPE_CREATIVE_FLUID_SOURCE.value(), eraseContext(CreativeResourceSourceBlockEntity::getResourceHandler));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ATContent.BE_TYPE_CREATIVE_ENERGY_SOURCE.value(), singleton(CreativeEnergyHandler.INSTANCE));
    }

    private static <O, C, T> ICapabilityProvider<O, C, T> singleton(T value) {
        return (_, _) -> value;
    }

    private static <O, C, T> ICapabilityProvider<O, C, T> eraseContext(Function<O, T> getter) {
        return (be, _) -> getter.apply(be);
    }

    private CapabilitySetup() { }
}
