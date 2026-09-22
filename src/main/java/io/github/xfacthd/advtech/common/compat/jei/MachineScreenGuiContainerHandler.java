package io.github.xfacthd.advtech.common.compat.jei;

import io.github.xfacthd.advtech.client.screen.machine.AbstractMachineMenuScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

import java.util.ArrayList;
import java.util.List;

public final class MachineScreenGuiContainerHandler implements IGuiContainerHandler<AbstractMachineMenuScreen<?, ?>> {
    @Override
    public List<Rect2i> getGuiExtraAreas(AbstractMachineMenuScreen<?, ?> screen) {
        List<Rect2i> areas = new ArrayList<>();
        screen.collectExtraAreas(areas::add);
        return areas;
    }
}
