package io.github.xfacthd.advtech.common.data.machine;

import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementConfigs;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfigSpec;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfigSpecs;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpec;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpecs;
import io.github.xfacthd.advtech.common.util.Utils;
import io.github.xfacthd.advtech.common.util.factory.BlockFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public enum Machine implements StringRepresentable {
    // region Producers
    // endregion

    // region Generators
    // endregion

    // region Utility
    // endregion

    // region Storage
    // endregion
    ;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final boolean activeState;
    private final boolean emitsLightWhileActive;
    private final boolean rotatable;
    private final boolean leveled;
    private final boolean multiblock;
    private final BlockFactory blockFactory;
    private final BlockEntityType.BlockEntitySupplier<BlockEntity> blockEntityFactory;
    private final BlockEntityType.BlockEntitySupplier<MachineBlockEntity> blockEntityFactory;
    private final Map<MachineAttribute, MachineAttribute.BaseValue> attributes;
    private final Set<Enhancement> supportedEnhancements;
    private final InterfaceSpec<? extends MachineBlockEntity> interfaceSpec;

    <T extends MachineBlockEntity> Machine(
            boolean activeState,
            boolean emitsLightWhileActive,
            boolean rotatable,
            boolean leveled,
            boolean multiblock,
            MachineBlockFactory blockFactory,
            BlockEntityFactory<T> blockEntityFactory,
            List<MachineAttribute.BaseValue> attributes,
            Set<Enhancement> supportedEnhancements,
            InterfaceSpec<T> interfaceSpec
    ) {
        this.activeState = activeState;
        this.emitsLightWhileActive = emitsLightWhileActive;
        this.rotatable = rotatable;
        this.leveled = leveled;
        this.multiblock = multiblock;
        this.blockFactory = blockFactory.bind(this);
        this.blockEntityFactory = blockEntityFactory.bind(this, sideConfigSpec);
        this.blockEntityFactory = blockEntityFactory.bind(this);
        this.attributes = Utils.asEnumMap(attributes, MachineAttribute.BaseValue::attribute);
        this.supportedEnhancements = EnumSet.copyOf(supportedEnhancements);
        this.interfaceSpec = interfaceSpec;

        if (!activeState && emitsLightWhileActive) {
            throw new IllegalArgumentException("Cannot emit light while working without having an active state");
        }
        if (!supportedEnhancements.isEmpty() && !this.attributes.containsKey(MachineAttribute.ENHANCEMENT_SLOTS)) {
            throw new IllegalArgumentException("Machine " + this + " specifies supported enhancements but does not have any enhancement slots");
        }
    }

    public boolean hasActiveState() {
        return activeState;
    }

    public boolean hasLightEmissionWhileActive() {
        return emitsLightWhileActive;
    }

    public boolean isRotatable() {
        return rotatable;
    }

    public boolean hasLevels() {
        return leveled;
    }

    public boolean isMultiblock() {
        return multiblock;
    }

    public boolean isUpgradeable() {
        return attributes.containsKey(MachineAttribute.ENHANCEMENT_SLOTS);
    }

    public BlockFactory getBlockFactory() {
        return blockFactory;
    }

    public BlockEntityType.BlockEntitySupplier<BlockEntity> getBlockEntityFactory() {
        return blockEntityFactory;
    @SuppressWarnings("unchecked")
    public <B extends MachineBlockEntity> BlockEntityType.BlockEntitySupplier<B> getBlockEntityFactory() {
        return (BlockEntityType.BlockEntitySupplier<B>) blockEntityFactory;
    }
    }

    public Map<MachineAttribute, MachineAttribute.BaseValue> getAttributes() {
        return attributes;
    }

    public float getAttributeBaseValue(MachineAttribute attribute) {
        return attributes.get(attribute).value();
    }

    public boolean supportsEnhancement(Enhancement type) {
        return supportedEnhancements.contains(type);
    }

    @SuppressWarnings("unchecked")
    public <B extends MachineBlockEntity> InterfaceSpec<B> getInterfaceSpec() {
        return (InterfaceSpec<B>) interfaceSpec;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @FunctionalInterface
    private interface MachineBlockFactory {
        Block create(Machine machine, BlockBehaviour.Properties properties);

        default BlockFactory bind(Machine machine) {
            return props -> create(machine, props);
        }
    }

    @FunctionalInterface
    private interface BlockEntityFactory<T extends MachineBlockEntity> {
        T create(Machine machine, BlockPos pos, BlockState state);

        default BlockEntityType.BlockEntitySupplier<MachineBlockEntity> bind(Machine machine) {
            return (pos, state) -> create(machine, pos, state);
        }
    }
}
