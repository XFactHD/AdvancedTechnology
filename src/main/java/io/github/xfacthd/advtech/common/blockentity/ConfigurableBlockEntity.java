package io.github.xfacthd.advtech.common.blockentity;

import net.minecraft.core.component.DataComponentMap;

public interface ConfigurableBlockEntity {
    void collectConfigData(DataComponentMap.Builder builder);

    void collectFullData(DataComponentMap.Builder builder);
}
