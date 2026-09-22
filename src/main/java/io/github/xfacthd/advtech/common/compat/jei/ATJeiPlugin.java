package io.github.xfacthd.advtech.common.compat.jei;

import io.github.xfacthd.advtech.client.screen.machine.AbstractMachineMenuScreen;
import io.github.xfacthd.advtech.common.util.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.resources.Identifier;

@JeiPlugin
public final class ATJeiPlugin implements IModPlugin {
    private static final Identifier UID = Utils.id("main");

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(AbstractMachineMenuScreen.class, new MachineScreenGuiContainerHandler());
    }

    @Override
    public Identifier getPluginUid() {
        return UID;
    }
}
