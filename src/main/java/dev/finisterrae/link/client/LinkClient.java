package dev.finisterrae.link.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.link.FTLink;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client side of the Glimmerdeep link; every handler does nothing when Glimmerdeep is absent. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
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
