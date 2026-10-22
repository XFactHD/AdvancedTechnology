package io.github.xfacthd.advtech.common.blockentity.machine;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.blockentity.BaseNetworkedBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.ConfigurableBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.NetworkValueInput;
import io.github.xfacthd.advtech.common.capability.AutoTransferHandler;
import io.github.xfacthd.advtech.common.capability.energy.MachineEnergyHandler;
import io.github.xfacthd.advtech.common.capability.fluid.MachineFluidResourceHandler;
import io.github.xfacthd.advtech.common.capability.item.MachineItemResourceHandler;
import io.github.xfacthd.advtech.common.capability.resource.BasicResourceHandler;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.MachineInstance;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeListener;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttributeMap;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpec;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceType;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SlotRange;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class MachineBlockEntity extends BaseNetworkedBlockEntity implements MachineInstance, ConfigurableBlockEntity {
    private static final String LEVEL_NBT_KEY = "level";

    private final Machine machine;
    private final MachineAttributeMap attributes;
    private final List<AttributeListener> attributeListeners = new ArrayList<>();
    private final EnhancementStorage enhancements;
    private final SideConfig<MachineBlockEntity> sideConfig;
    @Nullable
    protected final MachineItemResourceHandler itemHandler;
    @Nullable
    protected final MachineFluidResourceHandler fluidHandler;
    @Nullable
    protected final MachineEnergyHandler energyHandler;
    private final AutoTransferHandler autoTransferHandler;
    private MachineLevel machineLevel = MachineLevel.BASIC;
    private int enhancementSlotCount = 0;

    protected MachineBlockEntity(Machine machine, BlockPos pos, BlockState state) {
        super(ATContent.BE_TYPES_MACHINE.getValue(machine), pos, state);
        this.machine = machine;
        this.attributes = new MachineAttributeMap(machine);
        this.enhancements = new EnhancementStorage(this);
        InterfaceSpec<MachineBlockEntity> interfaceSpec = machine.getInterfaceSpec();
        this.sideConfig = interfaceSpec.instantiate(this, getFacing(state));
        boolean hasItems = interfaceSpec.getSlotSpec(InterfaceType.ITEM).isPresent();
        boolean hasFluids = interfaceSpec.getSlotSpec(InterfaceType.FLUID).isPresent();
        boolean hasEnergy = interfaceSpec.hasEnergy();
        this.itemHandler = hasItems ? new MachineItemResourceHandler(machine, this::isValidInput, this::onItemSlotChanged) : null;
        this.fluidHandler = hasFluids ? new MachineFluidResourceHandler(machine, this::isValidInput, this::onFluidSlotChanged) : null;
        this.energyHandler = hasEnergy ? new MachineEnergyHandler(machine, this::onEnergyChanged) : null;
        this.autoTransferHandler = new AutoTransferHandler(this, pos);
        this.sideConfig.updateSlotRanges(enhancements, attributes);
    }

    protected abstract boolean isValidInput(int slot, ItemResource resource);

    protected abstract boolean isValidInput(int slot, FluidResource resource);

    protected void onItemSlotChanged(int slot) {
        setChangedWithoutSignalUpdate();
    }

    protected void onFluidSlotChanged(int slot) {
        setChangedWithoutSignalUpdate();
    }

    protected void onEnergyChanged() {
        setChangedWithoutSignalUpdate();
    }

    @Override
    public final MachineLevel getMachineLevel() {
        return machineLevel;
    }

    @Override
    public final float getAttribute(MachineAttribute attribute) {
        return attributes.getValue(attribute);
    }

    public final void addAttributeListener(AttributeListener listener) {
        attributeListeners.add(listener);
    }

    @Override
    public final int getEnhancementSlotCount() {
        return enhancementSlotCount;
    }

    public final boolean canUpgradeTo(MachineLevel level) {
        return machineLevel == level.getPrevious();
    }

    public final void setMachineLevel(MachineLevel level) {
        if (!machine.hasLevels() && level != MachineLevel.BASIC) {
            throw new IllegalArgumentException("Machine " + machine + " does not support levels");
        }

        this.machineLevel = level;
        updateAttributes();
        setChangedWithoutSignalUpdate();
        syncToClient();
    }

    public final EnhancementStorage getEnhancements() {
        return enhancements;
    }

    public final boolean canApplyEnhancement(Enhancement enhancement) {
        return enhancements.canAdd(enhancement);
    }

    public final void applyEnhancement(Enhancement enhancement) {
        enhancements.add(enhancement);
    }

    @Override
    public void onSideConfigChanged() {
        invalidateCapabilities();
        setChangedWithoutSignalUpdate();
        syncToClient();
    }

    @Override
    public void onEnhancementsChanged() {
        updateAttributes();
        sideConfig.updateSlotRanges(enhancements, attributes);
        setChangedWithoutSignalUpdate();
    }

    private void updateAttributes() {
        Set<MachineAttribute> changed = attributes.update(machineLevel, enhancements);
        if (!changed.isEmpty()) {
            onAttributesChanged(changed);
        }
    }

    protected void onAttributesChanged(Set<MachineAttribute> changed) {
        if (machine.isUpgradeable() && changed.contains(MachineAttribute.ENHANCEMENT_SLOTS)) {
            enhancementSlotCount = (int) getAttribute(MachineAttribute.ENHANCEMENT_SLOTS);
        }
        if (fluidHandler != null && changed.contains(MachineAttribute.FLUID_STORAGE)) {
            fluidHandler.setCapacity((int) getAttribute(MachineAttribute.FLUID_STORAGE));
        }
        if (energyHandler != null && changed.contains(MachineAttribute.ENERGY_STORAGE)) {
            energyHandler.setCapacity((int) getAttribute(MachineAttribute.ENERGY_STORAGE));
        }
        for (AttributeListener listener : attributeListeners) {
            listener.onAttributesChanged(changed);
        }
    }

    @Override
    public final Machine type() {
        return machine;
    }

    public final SideConfig<?> getSideConfig() {
        return sideConfig;
    }

    public final @Nullable MachineItemResourceHandler getItemHandler() {
        return itemHandler;
    }

    public final @Nullable ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        if (side != null && itemHandler != null) {
            return gateHandler(itemHandler, side, InterfaceType.ITEM);
        }
        return itemHandler;
    }

    public final @Nullable MachineFluidResourceHandler getFluidHandler() {
        return fluidHandler;
    }

    public final @Nullable ResourceHandler<FluidResource> getFluidHandler(@Nullable Direction side) {
        MachineFluidResourceHandler handler = getFluidHandler();
        if (side != null && handler != null) {
            return gateHandler(handler, side, InterfaceType.FLUID);
        }
        return handler;
    }

    public final @Nullable MachineEnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
        return getEnergyHandler();
    }

    protected final <T extends Resource> @Nullable ResourceHandler<T> gateHandler(BasicResourceHandler<T> handler, Direction side, InterfaceType type) {
        SideAccess access = sideConfig.get(side);
        if (access.isDisabled()) {
            return null;
        }
        SlotRange range = sideConfig.getSlotRange(type, access);
        if (range.isValid()) {
            return handler.range(range.startInclusive(), range.endExclusive());
        }
        return null;
    }

    public final AutoTransferHandler getAutoTransferHandler() {
        return autoTransferHandler;
    }

    public final void initializeConfiguration() {
        onAttributesChanged(machine.getAttributeKeys());
        sideConfig.updateSlotRanges(enhancements, attributes);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        sideConfig.updateFacing(getFacing(state));
    }

    @Override
    protected void readFromNetworkPacket(NetworkValueInput input) {
        MachineLevel level = input.read(LEVEL_NBT_KEY, MachineLevel.CODEC).orElse(MachineLevel.BASIC);
        if (level != machineLevel) {
            machineLevel = level;
            input.requestRenderUpdate();
        }
        sideConfig.deserializeFromNetwork(input);
    }

    @Override
    protected void writeToNetworkPacket(ValueOutput output) {
        output.store(LEVEL_NBT_KEY, MachineLevel.CODEC, machineLevel);
        sideConfig.serialize(output);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && itemHandler != null) {
            Utils.dropItemResourceHandlerContents(level, pos, itemHandler);
        }
    }

    @Override
    protected final void collectImplicitComponents(DataComponentMap.Builder builder) {
        collectDataComponents(builder, Collector.VANILLA);
    }

    @Override
    public void collectDataComponents(DataComponentMap.Builder builder, Collector collector) {
        if (machine.isUpgradeable()) {
            builder.set(ATContent.DC_TYPE_MACHINE_LEVEL, machineLevel);
        }
        builder.set(ATContent.DC_TYPE_ENHANCEMENT_MAP, enhancements.immutable());
        if (!sideConfig.isDefault()) {
            builder.set(ATContent.DC_TYPE_SIDE_CONFIG, sideConfig.immutable());
        }
        if (collector != Collector.REDPRINT) {
            if (fluidHandler != null && !fluidHandler.isEmpty()) {
                builder.set(ATContent.DC_TYPE_IMMUTABLE_FLUID_STORAGE, fluidHandler.immutable());
            }
            if (energyHandler != null && !energyHandler.isEmpty()) {
                builder.set(ATContent.DC_TYPE_IMMUTABLE_ENERGY_STORAGE, energyHandler.immutable());
            }
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        applyDataComponents(components, Applicator.VANILLA);
    }

    @Override
    public void applyDataComponents(DataComponentGetter components, Applicator applicator) {
        Utils.ifPresent(components.get(ATContent.DC_TYPE_MACHINE_LEVEL), this::setMachineLevel);
        Utils.ifPresent(components.get(ATContent.DC_TYPE_ENHANCEMENT_MAP), enhancements::apply);
        Utils.ifPresent(components.get(ATContent.DC_TYPE_SIDE_CONFIG), sideConfig::apply);
        if (applicator != Applicator.REDPRINT) {
            if (fluidHandler != null) {
                Utils.ifPresent(components.get(ATContent.DC_TYPE_IMMUTABLE_FLUID_STORAGE), fluidHandler::apply);
            }
            if (energyHandler != null) {
                Utils.ifPresent(components.get(ATContent.DC_TYPE_IMMUTABLE_ENERGY_STORAGE), energyHandler::apply);
            }
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard(LEVEL_NBT_KEY);
        output.discard(EnhancementStorage.NBT_KEY);
        output.discard(MachineAttributeMap.NBT_KEY);
        output.discard(SideConfig.NBT_KEY);
        output.discard(MachineItemResourceHandler.NBT_KEY);
        output.discard(MachineFluidResourceHandler.NBT_KEY);
        output.discard(MachineEnergyHandler.NBT_KEY);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        machineLevel = input.read(LEVEL_NBT_KEY, MachineLevel.CODEC).orElse(MachineLevel.BASIC);
        attributes.deserialize(input);
        enhancements.deserialize(input);
        sideConfig.deserialize(input);
        if (itemHandler != null) {
            itemHandler.deserialize(input);
        }
        if (fluidHandler != null) {
            fluidHandler.deserialize(input);
        }
        if (energyHandler != null) {
            energyHandler.deserialize(input);
        }
        initializeConfiguration();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(LEVEL_NBT_KEY, MachineLevel.CODEC, machineLevel);
        attributes.serialize(output);
        enhancements.serialize(output);
        sideConfig.serialize(output);
        if (itemHandler != null) {
            itemHandler.serialize(output);
        }
        if (fluidHandler != null) {
            fluidHandler.serialize(output);
        }
        if (energyHandler != null) {
            energyHandler.serialize(output);
        }
    }

    private static Direction getFacing(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        return Direction.NORTH;
    }
}
