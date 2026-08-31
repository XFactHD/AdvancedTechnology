package io.github.xfacthd.advtech.common.data.machine.enhancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

import java.util.EnumMap;
import java.util.Map;

public final class EnhancementMap implements ValueIOSerializable {
    private static final Codec<Map<Enhancement, Entry>> MAP_CODEC = Codec.unboundedMap(Enhancement.CODEC, Entry.CODEC);

    private final Map<Enhancement, Entry> enhancements = new EnumMap<>(Enhancement.class);

    public float applyModifiers(MachineAttribute attribute, float baseValue) {
        float accValue = baseValue;
        for (Map.Entry<Enhancement, Entry> entry : enhancements.entrySet()) {
            MachineAttribute.Modifier modifier = entry.getKey().getAttributeModifier(attribute, entry.getValue().level, entry.getValue().count);
            if (modifier != null) {
                accValue = modifier.apply(baseValue, accValue);
            }
        }
        return accValue;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store("enhancements", MAP_CODEC, enhancements);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read("enhancements", MAP_CODEC).ifPresent(enhancements::putAll);
    }

    private record Entry(int level, int count) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("level").forGetter(Entry::level),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(Entry::count)
        ).apply(inst, Entry::new));
    }
}
