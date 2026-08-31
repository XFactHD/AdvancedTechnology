package io.github.xfacthd.advtech.common.data.machine;

import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.github.xfacthd.advtech.common.util.Utils;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public enum MachineLevel implements StringRepresentable {
    BASIC   (0xFFFFFF, AttributeConfigs.Levels.BASIC),
    ADVANCED(0x00FF00, AttributeConfigs.Levels.ADVANCED),
    ELITE   (0xFF0000, AttributeConfigs.Levels.ELITE),
    ULTIMATE(0x0000FF, AttributeConfigs.Levels.ULTIMATE),
    ;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final int tintColor;
    private final Map<MachineAttribute, MachineAttribute.Modifier> modifiers;

    MachineLevel(int tintColor, List<MachineAttribute.Modifier> modifiers) {
        this.tintColor = ARGB.opaque(tintColor);
        this.modifiers = Utils.asEnumMap(modifiers, MachineAttribute.Modifier::attribute);
    }

    public int getTintColor() {
        return tintColor;
    }

    public MachineAttribute.@Nullable Modifier getAttributeModifier(MachineAttribute attribute) {
        return modifiers.get(attribute);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
