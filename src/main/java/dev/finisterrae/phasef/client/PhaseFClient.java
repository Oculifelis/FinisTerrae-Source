package dev.finisterrae.phasef.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.FTPhaseF;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the wild End blocks: the giant clam's moving parts. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseFClient {
    private PhaseFClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FTPhaseF.CLAM_CORE.get(), ctx -> new ClamCoreRenderer());
        event.registerBlockEntityRenderer(dev.finisterrae.phasef.shore.FTShore.TALLOW_THRIFT_BE.get(), ctx -> new TallowThriftGlowRenderer());
    }
}
