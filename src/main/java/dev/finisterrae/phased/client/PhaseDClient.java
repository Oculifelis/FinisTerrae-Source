package dev.finisterrae.phased.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.gen.DriftRayLayer;
import dev.finisterrae.phased.FTPhaseD;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client hookup for the Phase D content: Drift Ray model and renderer, lighthouse wick beam. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class PhaseDClient {
    private PhaseDClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DriftRayModel.LAYER, DriftRayLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseD.DRIFT_RAY.get(), DriftRayRenderer::new);
        event.registerBlockEntityRenderer(FTPhaseD.WICK_ENTITY.get(), ctx -> new BeaconRenderer<>());
    }
}
