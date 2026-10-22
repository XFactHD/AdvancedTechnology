package io.github.xfacthd.advtech.common.blockentity;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;

public interface ConfigurableBlockEntity {
    void collectDataComponents(DataComponentMap.Builder builder, Collector collector);

    void applyDataComponents(DataComponentGetter components, Applicator applicator);

    enum Collector {
        VANILLA,
        WRENCH,
        REDPRINT,
    }

    enum Applicator {
        VANILLA,
        REDPRINT,
    }
}
