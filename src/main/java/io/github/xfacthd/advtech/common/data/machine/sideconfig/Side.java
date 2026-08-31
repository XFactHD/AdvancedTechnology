package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.function.UnaryOperator;

public enum Side implements StringRepresentable {
    BOTTOM  ( true, _ -> Direction.DOWN),
    TOP     ( true, _ -> Direction.UP),
    FRONT   (false, UnaryOperator.identity()),
    BACK    (false, Direction::getOpposite),
    LEFT    (false, Direction::getCounterClockWise),
    RIGHT   (false, Direction::getClockWise);

    public static final Codec<Side> CODEC = StringRepresentable.fromEnum(Side::values);
    public static final int COUNT = values().length;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final boolean vertical;
    private final UnaryOperator<Direction> faceMapper;

    Side(boolean vertical, UnaryOperator<Direction> faceMapper) {
        this.vertical = vertical;
        this.faceMapper = faceMapper;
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
}
