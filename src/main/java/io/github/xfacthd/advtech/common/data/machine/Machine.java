package io.github.xfacthd.advtech.common.data.machine;

import io.github.xfacthd.advtech.common.block.machine.MachineBlock;
import io.github.xfacthd.advtech.common.blockentity.machine.MachineBlockEntity;
import io.github.xfacthd.advtech.common.blockentity.machine.producer.ElectricFurnaceBlockEntity;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementConfigs;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpec;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.InterfaceSpecs;
import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import io.github.xfacthd.advtech.common.menu.machine.MachineMenuDefinition;
import io.github.xfacthd.advtech.common.util.Utils;
import io.github.xfacthd.advtech.common.util.factory.BlockFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public enum Machine implements StringRepresentable {
    // region Producers
    ELECTRIC_FURNACE    ( true,  true,  true,  true, false,  true, MachineBlock::new, ElectricFurnaceBlockEntity::new, MachineMenus.ELECTRIC_FURNACE, AttributeConfigs.Machines.ELECTRIC_FURNACE, EnhancementConfigs.ELECTRIC_FURNACE, InterfaceSpecs.ELECTRIC_FURNACE),
    // endregion

    // region Generators
    // endregion

    // region Utility
    // endregion

    // region Storage
    // endregion

    // region Transport
    // endregion

    // region Weapons
    // endregion
    ;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final Identifier frontTexture;
    private final boolean activeState;
    private final boolean emitsLightWhileActive;
    private final boolean rotatable;
    private final boolean leveled;
    private final boolean multiblock;
    private final boolean progress;
    private final BlockFactory blockFactory;
    private final BlockEntityType.BlockEntitySupplier<MachineBlockEntity> blockEntityFactory;
    @Nullable
    private final MachineMenuDefinition<?, ?> menuDefinition;
    private final Map<MachineAttribute, MachineAttribute.BaseValue> attributes;
    private final Set<Enhancement> supportedEnhancements;
    private final InterfaceSpec<? extends MachineBlockEntity> interfaceSpec;

    <T extends MachineBlockEntity> Machine(
            boolean activeState,
            boolean emitsLightWhileActive,
            boolean rotatable,
            boolean leveled,
            boolean multiblock,
            boolean progress,
            MachineBlockFactory blockFactory,
            BlockEntityFactory<T> blockEntityFactory,
            MachineMenuDefinition.@Nullable Builder<T, ?> menuDefinition,
            List<MachineAttribute.BaseValue> attributes,
            Set<Enhancement> supportedEnhancements,
            InterfaceSpec<T> interfaceSpec
    ) {
        this.frontTexture = Utils.id("block/machine/" + name);
        this.activeState = activeState;
        this.emitsLightWhileActive = emitsLightWhileActive;
        this.rotatable = rotatable;
        this.leveled = leveled;
        this.multiblock = multiblock;
        this.progress = progress;
        this.blockFactory = blockFactory.bind(this);
        this.blockEntityFactory = blockEntityFactory.bind(this);
        this.menuDefinition = menuDefinition != null ? menuDefinition.build(this) : null;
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

    public Identifier getFrontTexture() {
        return frontTexture;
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

    public boolean hasProgress() {
        return progress;
    }

    public boolean isUpgradeable() {
        return attributes.containsKey(MachineAttribute.ENHANCEMENT_SLOTS);
    }

    public BlockFactory getBlockFactory() {
        return blockFactory;
    }

    @SuppressWarnings("unchecked")
    public <B extends MachineBlockEntity> BlockEntityType.BlockEntitySupplier<B> getBlockEntityFactory() {
        return (BlockEntityType.BlockEntitySupplier<B>) blockEntityFactory;
    }

    @SuppressWarnings("unchecked")
    public <B extends MachineBlockEntity, M extends AbstractMachineMenu<B>> @Nullable MachineMenuDefinition<B, M> getMenuDefinition() {
        return (MachineMenuDefinition<B, M>) menuDefinition;
    }

    public Map<MachineAttribute, MachineAttribute.BaseValue> getAttributes() {
        return attributes;
    }

    public Set<MachineAttribute> getAttributeKeys() {
        return attributes.keySet();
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
        MachineBlock create(Machine machine, BlockBehaviour.Properties properties);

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
