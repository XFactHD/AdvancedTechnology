package io.github.xfacthd.advtech;

import io.github.xfacthd.advtech.common.ATContent;
import io.github.xfacthd.advtech.common.capability.CapabilitySetup;
import io.github.xfacthd.advtech.common.data.ATTags;
import io.github.xfacthd.advtech.common.data.Tooltips;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(AdvancedTechnology.MOD_ID)
@SuppressWarnings("UtilityClassWithPublicConstructor")
public final class AdvancedTechnology {
    public static final String MOD_ID = "advtech";

    public AdvancedTechnology(IEventBus modBus) {
        ATContent.init(modBus);
        ATTags.init();

        modBus.addListener(CapabilitySetup::onRegisterCapabilities);
        modBus.addListener(Tooltips::onRegisterTooltipAppenders);
    }
}
