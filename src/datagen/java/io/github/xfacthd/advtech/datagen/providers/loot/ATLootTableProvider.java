package io.github.xfacthd.advtech.datagen.providers.loot;

import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;

public final class ATLootTableProvider {
    public static LootTableProvider create() {
        return new LootTableProvider(Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ATBlockLoot::new, LootContextParamSets.BLOCK)
        ));
    }

    private ATLootTableProvider() { }
}
