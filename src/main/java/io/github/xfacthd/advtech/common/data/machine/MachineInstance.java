package io.github.xfacthd.advtech.common.data.machine;

import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttribute;

public interface MachineInstance {
    MachineLevel getMachineLevel();

    float getAttribute(MachineAttribute attribute);

    int getEnhancementSlotCount();

    void onSideConfigChanged();

    void onEnhancementsChanged();

    Machine type();
}
