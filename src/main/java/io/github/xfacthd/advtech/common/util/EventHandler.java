package io.github.xfacthd.advtech.common.util;

import io.github.xfacthd.advtech.common.menu.machine.AbstractMachineMenu;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class EventHandler {
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && player.containerMenu instanceof AbstractMachineMenu<?> menu) {
            menu.tick();
        }
    }

    private EventHandler() { }
}
