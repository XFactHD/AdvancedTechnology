package io.github.xfacthd.advtech.common.data;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.data.material.Material;
import io.github.xfacthd.advtech.common.data.material.MaterialCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public final class ATCreativeModeTabs {
    public static CreativeModeTab buildMaterialsTab() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.advtech.materials"))
                .icon(() -> new ItemStack(ATContent.BLOCKS_ORE.get(Material.ZIRCONIUM).value()))
                .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                .displayItems((_, output) -> {
                    MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_ORE, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_DEEPSLATE_ORE, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_RAW_ORE, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.BLOCKS_STORAGE, output::accept);

                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_RAW_ORE_CHUNK, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_POWDERED, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_INGOT, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_NUGGET, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_GEAR, output::accept);
                    MaterialCollection.forEachValueFiltered(ATContent.ITEMS_PLATE, output::accept);
                })
                .build();
    }

    private ATCreativeModeTabs() { }
}
