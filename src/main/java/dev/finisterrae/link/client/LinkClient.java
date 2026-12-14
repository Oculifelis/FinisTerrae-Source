package dev.finisterrae.link.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.link.FTLink;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Glimmerdeep link; every handler does nothing when Glimmerdeep is absent. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class LinkClient {
    private LinkClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        if (FTLink.ON) {
            event.registerEntityRenderer(FTLink.OUTER_COIL.get(), OuterCoilRenderer::new);
        }
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        if (FTLink.ON) {
            event.registerReloadListener((ResourceManagerReloadListener) CoilFx::reload);
        }
    }
}
