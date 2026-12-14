package dev.finisterrae.phased.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.gen.DriftRayLayer;
import dev.finisterrae.phased.FTPhaseD;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the Phase D content: Drift Ray model and renderer, lighthouse wick beam. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseDClient {
    private PhaseDClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DriftRayModel.LAYER, DriftRayLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseD.DRIFT_RAY.get(), DriftRayRenderer::new);
        event.registerBlockEntityRenderer(FTPhaseD.WICK_ENTITY.get(), WickBeamRenderer::new);
    }
}
