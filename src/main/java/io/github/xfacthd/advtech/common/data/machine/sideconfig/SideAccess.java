package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.IntFunction;

public enum SideAccess implements StringRepresentable {
    NONE            (0x7C7E7E, false, false),
    INPUT_ALL       (0x0000FF,  true, false),
    INPUT_MAIN      (0xA700FF,  true, false),
    INPUT_SECOND    (0x00A900,  true, false),
    OUTPUT_ALL      (0xFF7700, false,  true),
    OUTPUT_MAIN     (0xFF0000, false,  true),
    OUTPUT_SECOND   (0xFFFF00, false,  true);

    public static final Codec<SideAccess> CODEC = StringRepresentable.fromEnum(SideAccess::values);
    private static final IntFunction<SideAccess> BY_ID = ByIdMap.continuous(SideAccess::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, SideAccess> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, SideAccess::ordinal);
    public static final int COUNT = values().length;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final Component displayName = Utils.translate("desc", "side_access." + name);
    private final int tintColor;
    private final boolean disabled;
    private final boolean input;
    private final boolean output;

    SideAccess(int tintColor, boolean input, boolean output) {
        this.tintColor = ARGB.opaque(tintColor);
        this.disabled = !input && !output;
        this.input = input;
        this.output = output;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public boolean isInput() {
        return input;
    }

    public boolean isOutput() {
        return output;
    }

    public boolean isHandledBy(SideAccess other) {
        return switch (this) {
            case NONE -> false;
            case INPUT_ALL, OUTPUT_ALL -> other == this;
            case INPUT_MAIN, INPUT_SECOND -> other == this || other == INPUT_ALL;
            case OUTPUT_MAIN, OUTPUT_SECOND -> other == this || other == OUTPUT_ALL;
        };
    }

    public boolean isMoreSpecificThan(SideAccess other) {
        return switch (this) {
            case NONE, INPUT_ALL, OUTPUT_ALL -> false;
            case INPUT_MAIN, INPUT_SECOND -> other == INPUT_ALL;
            case OUTPUT_MAIN, OUTPUT_SECOND -> other == OUTPUT_ALL;
        };
    }

    public Component getDisplayName() {
        return displayName;
    }

    public int getTintColor() {
        return tintColor;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
