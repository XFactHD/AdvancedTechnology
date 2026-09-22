package io.github.xfacthd.advtech.common.data.machine.attribute;

import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;
import io.github.xfacthd.advtech.common.data.machine.Machine;
import io.github.xfacthd.advtech.common.data.machine.MachineLevel;
import it.unimi.dsi.fastutil.objects.Reference2FloatMap;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class MachineAttributeMap implements ValueIOSerializable {
    private static final Codec<Map<MachineAttribute, Float>> MAP_CODEC = Codec.unboundedMap(MachineAttribute.CODEC, Codec.FLOAT);
    public static final String NBT_KEY = "attributes";

    private final Machine machine;
    private final Reference2FloatMap<MachineAttribute> attributes = new Reference2FloatOpenHashMap<>();

    public MachineAttributeMap(Machine machine) {
        this.machine = machine;
        machine.getAttributes().forEach((attrib, value) -> attributes.put(attrib, value.value()));
    }

    public float getValue(MachineAttribute attribute) {
        return attributes.getOrDefault(attribute, 0F);
    }

    public Set<MachineAttribute> update(MachineLevel level, EnhancementStorage enhancements) {
        Set<MachineAttribute> modifiedAttributes = EnumSet.noneOf(MachineAttribute.class);
        for (MachineAttribute.BaseValue entry : machine.getAttributes().values()) {
            MachineAttribute attribute = entry.attribute();

            float value = entry.value();
            MachineAttribute.Modifier levelMod = level.getAttributeModifier(attribute);
            if (levelMod != null) {
                value = levelMod.apply(value, value);
            }
            value = enhancements.applyModifiers(attribute, value);

            float prevValue = attributes.put(attribute, value);
            if (prevValue != value) {
                modifiedAttributes.add(attribute);
            }
        }
        return modifiedAttributes;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(NBT_KEY, MAP_CODEC, attributes);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read(NBT_KEY, MAP_CODEC).ifPresent(attributes::putAll);
    }
}
