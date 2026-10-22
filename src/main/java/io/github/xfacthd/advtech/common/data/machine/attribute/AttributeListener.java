package io.github.xfacthd.advtech.common.data.machine.attribute;

import java.util.Set;

public interface AttributeListener {
    void onAttributesChanged(Set<MachineAttribute> changed);
}
