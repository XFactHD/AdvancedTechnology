package io.github.xfacthd.advtech;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.capability.CapabilitySetup;
import io.github.xfacthd.advtech.common.data.ATTags;
import io.github.xfacthd.advtech.common.data.Tooltips;
import io.github.xfacthd.advtech.common.network.NetworkHandler;
import io.github.xfacthd.advtech.common.recipe.cache.RecipeCacheManager;
import io.github.xfacthd.advtech.common.tickgroup.TickGroupManager;
import io.github.xfacthd.advtech.common.util.EventHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(AdvancedTechnology.MOD_ID)
@SuppressWarnings("UtilityClassWithPublicConstructor")
public final class AdvancedTechnology {
    public static final String MOD_ID = "advtech";

    public AdvancedTechnology(IEventBus modBus) {
        ATContent.init(modBus);
        ATTags.init();

        modBus.addListener(CapabilitySetup::onRegisterCapabilities);
        modBus.addListener(Tooltips::onRegisterTooltipAppenders);
        modBus.addListener(NetworkHandler::onRegisterPayloads);

        NeoForge.EVENT_BUS.addListener(TickGroupManager::onLevelTick);
        NeoForge.EVENT_BUS.addListener(TickGroupManager::onLevelLoad);
        NeoForge.EVENT_BUS.addListener(TickGroupManager::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(EventHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RecipeCacheManager::onAddServerReloadListeners);
        NeoForge.EVENT_BUS.addListener(RecipeCacheManager::onSyncDatapacks);
        NeoForge.EVENT_BUS.addListener(RecipeCacheManager::onRecipesReceived);
    }
}
