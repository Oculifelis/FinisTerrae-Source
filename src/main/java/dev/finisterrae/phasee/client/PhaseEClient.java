package dev.finisterrae.phasee.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasee.FTPhaseE;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the Phase E content: the rift and void merchant renderers. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseEClient {
    private PhaseEClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseE.RIFT.get(), RiftRenderer::new);
        event.registerEntityRenderer(FTPhaseE.VOID_MERCHANT.get(), VoidMerchantRenderer::new);
    }
}
