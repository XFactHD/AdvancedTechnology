package io.github.xfacthd.advtech.datagen.providers;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.client.screen.widget.EnergyStorageWidget;
import io.github.xfacthd.advtech.client.screen.widget.FluidTankWidget;
import io.github.xfacthd.advtech.client.screen.widget.tab.EnhancementTabWidget;
import io.github.xfacthd.advtech.client.screen.widget.tab.SideConfigTabWidget;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.Tooltips;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideAccess;
import io.github.xfacthd.advtech.common.data.material.Material;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.UnknownNullability;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public final class ATLanguageProvider extends LanguageProvider {
    public ATLanguageProvider(PackOutput output) {
        super(output, AdvancedTechnology.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addBlockTranslations();
        addItemTranslations();
        addCreativeTabTranslations();
        addScreenTranslations();
        addTooltipTranslations();
        addSpecialTranslations();
    }

    private void addBlockTranslations() {
        addMaterialTranslation(ATContent.BLOCKS_ORE, this::add, (material, name) -> Material.getOreNameOverride(material, name) + " Ore");
        addMaterialTranslation(ATContent.BLOCKS_DEEPSLATE_ORE, this::add, (material, name) -> "Deepslate " + Material.getOreNameOverride(material, name) + " Ore");
        addMaterialTranslation(ATContent.BLOCKS_RAW_ORE, this::add, (material, name) -> "Block of Raw " + Material.getOreNameOverride(material, name));
        addMaterialTranslation(ATContent.BLOCKS_STORAGE, this::add, (_, name) -> "Block of " + name);

        add(ATContent.BLOCK_CREATIVE_ITEM_SOURCE.value(), "Creative Item Source");
        add(ATContent.BLOCK_CREATIVE_FLUID_SOURCE.value(), "Creative Fluid Source");
        add(ATContent.BLOCK_CREATIVE_ENERGY_SOURCE.value(), "Creative Energy Source");

        add(ATContent.BLOCK_MACHINE_CASING.value(), "Machine Casing");
    }

    private void addItemTranslations() {
        addMaterialTranslation(ATContent.ITEMS_RAW_ORE_CHUNK, this::add, (material, name) -> "Raw " + Material.getOreNameOverride(material, name));
        addMaterialTranslation(ATContent.ITEMS_POWDERED, this::add, (_, name) -> "Powdered " + name);
        addMaterialTranslation(ATContent.ITEMS_INGOT, this::add, (material, name) -> Material.getIngotNameOverride(material, name + " Ingot"));
        addMaterialTranslation(ATContent.ITEMS_NUGGET, this::add, (_, name) -> name + " Nugget");
        addMaterialTranslation(ATContent.ITEMS_GEAR, this::add, (_, name) -> name + " Gear");
        addMaterialTranslation(ATContent.ITEMS_PLATE, this::add, (_, name) -> name + " Plate");

        add(ATContent.ITEM_WRENCH.value(), "Wrench");

        ATContent.ITEMS_MACHINE_UPGRADE.forEach((level, item) ->
                add(item.value(), "Machine Upgrade (" + StringUtils.capitalize(level.getSerializedName()) + ")")
        );

        addEnhancement(Enhancement.SPEED, "Processing Speed", "Increases the processing speed");
        addEnhancement(Enhancement.ENERGY_STORAGE, "Energy Storage", "Increases the energy capacity");
        addEnhancement(Enhancement.RANGE, "Range", "Increases the range");
        addEnhancement(Enhancement.SECONDARY_CHANCE, "Secondary Chance", "Increases the chance of secondary results");
        addEnhancement(Enhancement.SECONDARY_VOID, "Secondary Void", "Voids all secondary results");
        addEnhancement(Enhancement.FLUID_CRAFTING, "Fluid Crafting", "Enables the Crafter to use fluids as replacement for fluid containers");
        addEnhancement(Enhancement.FUEL_EFFICIENY, "Fuel Efficiency", "Improves fuel efficiency in generators");
    }

    private void addCreativeTabTranslations() {
        add(ATContent.CREATIVE_TAB_MATERIALS.value().getDisplayName(), "AdvancedTechnology - Materials");
        add(ATContent.CREATIVE_TAB_MACHINES.value().getDisplayName(), "AdvancedTechnology - Machines");
        add(ATContent.CREATIVE_TAB_TOOLS.value().getDisplayName(), "AdvancedTechnology - Tools");
    }

    private void addScreenTranslations() {
        add(EnhancementTabWidget.TITLE, "Enhancements");
        add(EnhancementTabWidget.INSTALLED_COUNT, "Installed: %s/%s");
        add(SideConfigTabWidget.TITLE, "Side Config");
        add(SideConfigTabWidget.SIDE_TOOLTIP, "%s (%s): %s");
        add(SideConfigTabWidget.SIDE_TOOLTIP_FRONT, "%s (%s)");

        add(EnergyStorageWidget.TOOLTIP_AMOUNT, "%s/%s FE");
        add(FluidTankWidget.TOOLTIP_AMOUNT, "%s/%s mB");
    }

    private void addTooltipTranslations() {
        add(Tooltips.LABEL_ITEM_RESOURCE, "Item: %s");
        add(Tooltips.LABEL_FLUID_RESOURCE, "Fluid: %s");
    }

    private void addSpecialTranslations() {
        for (Direction direction : Direction.values()) {
            add(Utils.translateDirection(direction), StringUtils.capitalize(direction.getSerializedName()));
        }
        for (Side side : Side.values()) {
            add(side.getDisplayName(), StringUtils.capitalize(side.getSerializedName()));
        }
        add(SideAccess.NONE.getDisplayName(), "Disabled");
        add(SideAccess.INPUT_ALL.getDisplayName(), "Input");
        add(SideAccess.INPUT_MAIN.getDisplayName(), "Main Input");
        add(SideAccess.INPUT_SECOND.getDisplayName(), "Secondary Input");
        add(SideAccess.OUTPUT_ALL.getDisplayName(), "Output");
        add(SideAccess.OUTPUT_MAIN.getDisplayName(), "Main Output");
        add(SideAccess.OUTPUT_SECOND.getDisplayName(), "Secondary Output");
    }

    private static  <T extends ItemLike> void addMaterialTranslation(MaterialCollection<Holder<T>> collection, BiConsumer<T, String> registrar, BiFunction<Material, String, String> nameBuilder) {
        MaterialCollection.forEachEntryFiltered(collection, (material, object) -> {
            String materialName = Arrays.stream(material.getSerializedName().split("_"))
                    .map(StringUtils::capitalize)
                    .collect(Collectors.joining(" "));
            String name = nameBuilder.apply(material, materialName);
            registrar.accept(object, name);
        });
    }

    private void add(Component key, String value) {
        ComponentContents contents = key.getContents();
        if (contents instanceof TranslatableContents translatable) {
            add(translatable.getKey(), value);
        } else {
            add(key.getString(), value);
        }
    }

    private void addEnhancement(Enhancement enhancement, String name, String description) {
        add(ATContent.getEnhancementItem(enhancement), "Enhancement (" + name + ")");
        add(enhancement.getDisplayName(), name);
        add(enhancement.getDescription(), description);
    }

    private void addMachineMenu(Machine machine, String value) {
        add(Objects.requireNonNull(machine.getMenuDefinition()).getDisplayName(), value);
    }

    private void addConfigCategory(String key, String catValue, String catButtonValue, String catTooltipValue) {
        add(key, catValue);
        add(key + ".button", catButtonValue);
        add(key + ".tooltip", catTooltipValue);
    }

    private void addConfigValue(ModConfigSpec.@UnknownNullability ConfigValue<?> configValue, String value) {
        Objects.requireNonNull(configValue);
        String translationKey = Objects.requireNonNull(configValue.getSpec().getTranslationKey());
        add(translationKey, value);
        add(translationKey + ".tooltip", Objects.requireNonNull(configValue.getSpec().getComment()));
    }
}
