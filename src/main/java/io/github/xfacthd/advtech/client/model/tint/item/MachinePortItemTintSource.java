package io.github.xfacthd.advtech.client.model.tint.item;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.Side;
import io.github.xfacthd.advtech.common.data.machine.sideconfig.SideConfig;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public record MachinePortItemTintSource(Side side) implements ItemTintSource {
    private static final Map<Side, MachinePortItemTintSource> SOURCES = Util.makeEnumMap(Side.class, MachinePortItemTintSource::new);
    public static final MapCodec<MachinePortItemTintSource> CODEC = Side.CODEC.fieldOf("side")
            .xmap(SOURCES::get, MachinePortItemTintSource::side);

    public static ItemTintSource get(Side side) {
        return SOURCES.get(side);
    }

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return itemStack.getOrDefault(ATContent.DC_TYPE_SIDE_CONFIG, SideConfig.Immutable.DEFAULT).get(side).getTintColor();
    }

    @Override
    public MapCodec<MachinePortItemTintSource> type() {
        return CODEC;
    }
}
