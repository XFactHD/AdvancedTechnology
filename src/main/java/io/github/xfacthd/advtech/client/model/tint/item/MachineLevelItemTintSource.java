package io.github.xfacthd.advtech.client.model.tint.item;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class MachineLevelItemTintSource implements ItemTintSource {
    public static final MachineLevelItemTintSource INSTANCE = new MachineLevelItemTintSource();
    public static final MapCodec<MachineLevelItemTintSource> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return itemStack.getOrDefault(ATContent.DC_TYPE_MACHINE_LEVEL, MachineLevel.BASIC).getTintColor();
    }

    @Override
    public MapCodec<MachineLevelItemTintSource> type() {
        return CODEC;
    }
}
