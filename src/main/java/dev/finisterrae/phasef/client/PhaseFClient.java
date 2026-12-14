package dev.finisterrae.phasef.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.FTPhaseF;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client hookup for the wild End blocks: the giant clam's moving parts. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PhaseFClient {
    private PhaseFClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FTPhaseF.CLAM_CORE.get(), ctx -> new ClamCoreRenderer());
        event.registerBlockEntityRenderer(dev.finisterrae.phasef.shore.FTShore.TALLOW_THRIFT_BE.get(), ctx -> new TallowThriftGlowRenderer());
    }
}
