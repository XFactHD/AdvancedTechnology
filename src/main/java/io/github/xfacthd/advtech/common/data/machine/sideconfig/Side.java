package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;

public enum Side implements StringRepresentable {
    BOTTOM  ( true, _ -> Direction.DOWN),
    TOP     ( true, _ -> Direction.UP),
    FRONT   (false, UnaryOperator.identity()),
    BACK    (false, Direction::getOpposite),
    LEFT    (false, Direction::getCounterClockWise),
    RIGHT   (false, Direction::getClockWise);

    public static final Codec<Side> CODEC = StringRepresentable.fromEnum(Side::values);
    private static final IntFunction<Side> BY_ID = ByIdMap.continuous(Side::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final StreamCodec<ByteBuf, Side> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Side::ordinal);
    public static final int COUNT = values().length;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final Component displayName = Utils.translate("desc", "side." + name);
    private final boolean vertical;
    private final UnaryOperator<Direction> faceMapper;

    Side(boolean vertical, UnaryOperator<Direction> faceMapper) {
        this.vertical = vertical;
        this.faceMapper = faceMapper;
    }

    public Component getDisplayName() {
        return displayName;
    }

    public Direction map(Direction facing) {
        return faceMapper.apply(facing);
    }

    public boolean isVertical() {
        return vertical;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public static Side getSideForDefaultOrientation(Direction face) {
        return switch (face) {
            case DOWN -> BOTTOM;
            case UP -> TOP;
            case NORTH -> FRONT;
            case SOUTH -> BACK;
            case WEST -> LEFT;
            case EAST -> RIGHT;
        };
    }

    static {
        for (Direction face : Direction.values()) {
            Side side = getSideForDefaultOrientation(face);
            Direction mapped = side.map(Direction.NORTH);
            if (mapped != face) {
                throw new AssertionError("Default orientation mismatch for side %s: %s -> %s".formatted(side, face, mapped));
            }
        }
    }
}
