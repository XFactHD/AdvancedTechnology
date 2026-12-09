package io.github.xfacthd.advtech.client;

import io.github.xfacthd.advtech.AdvancedTechnology;
import io.github.xfacthd.advtech.client.model.tint.BlockAndItemTintSources;
import io.github.xfacthd.advtech.client.render.util.ATRenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = AdvancedTechnology.MOD_ID, dist = Dist.CLIENT)
public final class ATClient {
    public ATClient(IEventBus modBus) {
        ATClientContent.init(modBus);

        modBus.addListener(ATRenderPipelines::onRegisterRenderPipelines);
        modBus.addListener(BlockAndItemTintSources::onRegisterBlockTintSources);
    }
}
