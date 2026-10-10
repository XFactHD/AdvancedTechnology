package io.github.xfacthd.advtech.common.data.machine.enhancement;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;
import io.github.xfacthd.advtech.common.data.machine.attribute.AttributeConfigs;
import io.github.xfacthd.advtech.common.util.Utils;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.CommonColors;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

public enum Enhancement implements StringRepresentable {
    SPEED           (5, AttributeConfigs.Enhancements.SPEED),
    ENERGY_STORAGE  (3, AttributeConfigs.Enhancements.ENERGY_STORAGE),
    RANGE           (4, AttributeConfigs.Enhancements.RANGE),
    SECONDARY_CHANCE(5, AttributeConfigs.Enhancements.SECONDARY_CHANCE),
    SECONDARY_VOID  (1, AttributeConfigs.Enhancements.SECONDARY_VOID),
    FLUID_CRAFTING  (1, List.of()),
    FUEL_EFFICIENY  (5, AttributeConfigs.Enhancements.FUEL_EFFICIENCY),
    ;

    private static final Enhancement[] VALUES = values();
    public static final Codec<Enhancement> CODEC = StringRepresentable.fromEnum(Enhancement::values);
    private static final IntFunction<Enhancement> BY_ID = ByIdMap.continuous(Enhancement::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final StreamCodec<ByteBuf, Enhancement> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enhancement::ordinal);
    public static final int MAX_SLOTS = 4;

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final Identifier itemSprite = Utils.id("item/tool/enhancement_" + name);
    private final Component displayName = Utils.translate("desc", "enhancement." + name + ".name");
    private final Component description = Utils.translate("desc", "enhancement." + name + ".description").withColor(CommonColors.LIGHT_GRAY);
    private final int maxCount;
    private final Map<MachineAttribute, MachineAttribute.Modifier[]> modifiers = new EnumMap<>(MachineAttribute.class);
    private final Set<Enhancement> compatibleEnhancements = new ReferenceOpenHashSet<>();

    Enhancement(int maxCount, List<ModifierSpec> attribSpecs) {
        this.maxCount = maxCount;
        for (ModifierSpec spec : attribSpecs) {
            spec.build(modifiers, maxCount);
        }
    }

    public Identifier getItemSprite() {
        return itemSprite;
    }

    public Component getDisplayName() {
        return displayName;
    }

    public Component getDescription() {
        return description;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public MachineAttribute.@Nullable Modifier getAttributeModifier(MachineAttribute attribute, int count) {
        MachineAttribute.Modifier[] mods = modifiers.get(attribute);
        return mods != null ? mods[count - 1] : null;
    }

    public boolean isCompatibleWith(Enhancement other) {
        return compatibleEnhancements.contains(other);
    }

    public ItemStack toStack(int count) {
        return new ItemStack(ATContent.ITEMS_ENHANCEMENT.getValue(this), count);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    static {
        for (Enhancement value : VALUES) {
            outer: for (Enhancement other : VALUES) {
                if (other == value) {
                    continue;
                }

                @SuppressWarnings("NullableProblems")
                Set<MachineAttribute> sharedAttributes = Sets.intersection(value.modifiers.keySet(), other.modifiers.keySet());
                if (!sharedAttributes.isEmpty()) {
                    for (MachineAttribute attribute : sharedAttributes) {
                        MachineAttribute.Modifier selfMod = value.modifiers.get(attribute)[0];
                        MachineAttribute.Modifier otherMod = other.modifiers.get(attribute)[0];
                        if (selfMod.operation().overwrites() || otherMod.operation().overwrites()) {
                            continue outer;
                        }
                    }
                }
                value.compatibleEnhancements.add(other);
            }
        }
    }

    public record ModifierSpec(MachineAttribute attribute, MachineAttribute.Operation operation, ValueFunction valueFunction) {
        public void build(Map<MachineAttribute, MachineAttribute.Modifier[]> modifiers, int maxCount) {
            MachineAttribute.Modifier[] mods = new MachineAttribute.Modifier[maxCount];
            for (int count = 1; count <= maxCount; count++) {
                float value = valueFunction.apply(count);
                mods[count - 1] = new MachineAttribute.Modifier(attribute, operation, value);
            }
            modifiers.put(attribute, mods);
        }

        @FunctionalInterface
        public interface ValueFunction {
            float apply(int count);
        }
    }
}
