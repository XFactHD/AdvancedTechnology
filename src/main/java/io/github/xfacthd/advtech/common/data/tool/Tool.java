package io.github.xfacthd.advtech.common.data.tool;

import io.github.xfacthd.advtech.common.data.ATTags;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.ItemAbility;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Set;

public enum Tool implements StringRepresentable {
    WRENCH(ATTags.Items.WRENCH, true, ATItemAbilities.WRENCH_ROTATE, ATItemAbilities.WRENCH_DISMANTLE),
    ;

    private final String name = toString().toLowerCase(Locale.ROOT);
    @Nullable
    private final TagKey<Item> itemTag;
    private final boolean sneakBypassesUse;
    private final Set<ItemAbility> abilities;

    Tool(@Nullable TagKey<Item> itemTag, boolean sneakBypassesUse, ItemAbility... abilities) {
        this.itemTag = itemTag;
        this.sneakBypassesUse = sneakBypassesUse;
        this.abilities = new ReferenceOpenHashSet<>(abilities);
    }

    public @Nullable TagKey<Item> getItemTag() {
        return itemTag;
    }

    public boolean doesSneakBypassUse() {
        return sneakBypassesUse;
    }

    public boolean hasAbility(ItemAbility ability) {
        return abilities.contains(ability);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
