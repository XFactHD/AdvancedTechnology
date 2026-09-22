package io.github.xfacthd.advtech.common.data.machine;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntFunction;

public enum MachineLevel implements StringRepresentable {
    BASIC   (0xFFFFFF, AttributeConfigs.Levels.BASIC),
    ADVANCED(0x00FF00, AttributeConfigs.Levels.ADVANCED),
    ELITE   (0xFF0000, AttributeConfigs.Levels.ELITE),
    ULTIMATE(0x0000FF, AttributeConfigs.Levels.ULTIMATE),
    ;

    public static final Codec<MachineLevel> CODEC = StringRepresentable.fromEnum(MachineLevel::values);
    private static final IntFunction<MachineLevel> BY_ID = ByIdMap.continuous(MachineLevel::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final StreamCodec<ByteBuf, MachineLevel> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, MachineLevel::ordinal);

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

    public @Nullable MachineLevel getPrevious() {
        return switch (this) {
            case BASIC -> null;
            case ADVANCED -> BASIC;
            case ELITE -> ADVANCED;
            case ULTIMATE -> ELITE;
        };
    }

    public MachineAttribute.@Nullable Modifier getAttributeModifier(MachineAttribute attribute) {
        return modifiers.get(attribute);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
