package io.github.xfacthd.advtech.common.item;

import io.github.xfacthd.advtech.common.data.machine.enhancement.Enhancement;
import net.minecraft.world.item.Item;

public final class EnhancementItem extends Item {
    private final Enhancement enhancement;
    private final int level;

    public EnhancementItem(Enhancement enhancement, int level, Properties properties) {
        super(properties);
        this.enhancement = enhancement;
        this.level = level;
    }

    public Enhancement getEnhancement() {
        return enhancement;
    }

    public int getLevel() {
        return level;
    }
}
