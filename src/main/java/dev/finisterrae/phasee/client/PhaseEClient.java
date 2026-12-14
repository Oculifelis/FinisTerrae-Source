package dev.finisterrae.phasee.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasee.FTPhaseE;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client hookup for the Phase E content: the rift and void merchant renderers. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class PhaseEClient {
    private PhaseEClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseE.RIFT.get(), RiftRenderer::new);
        event.registerEntityRenderer(FTPhaseE.VOID_MERCHANT.get(), VoidMerchantRenderer::new);
    }
}
