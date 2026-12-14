package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.gen.BellJellyLayer;
import dev.finisterrae.client.model.gen.BoneMothLayer;
import dev.finisterrae.client.model.gen.MarrowMiteLayer;
import dev.finisterrae.client.model.gen.NacreCrabLayer;
import dev.finisterrae.client.model.gen.VertebraCrabLayer;
import dev.finisterrae.phasef.critter.FTCritters;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the critters: model layers and renderers. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CritterClient {
    private CritterClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VertebraCrabModel.LAYER, VertebraCrabLayer::create);
        event.registerLayerDefinition(NacreCrabModel.LAYER, NacreCrabLayer::create);
        event.registerLayerDefinition(BellJellyModel.LAYER, BellJellyLayer::create);
        event.registerLayerDefinition(BoneMothModel.LAYER, BoneMothLayer::create);
        event.registerLayerDefinition(MarrowMiteModel.LAYER, MarrowMiteLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTCritters.VERTEBRA_CRAB.get(),
            ctx -> new CritterRenderer<>(ctx, new VertebraCrabModel(ctx.bakeLayer(VertebraCrabModel.LAYER)), "vertebra_crab", 0.4F));
        event.registerEntityRenderer(FTCritters.NACRE_CRAB.get(),
            ctx -> new CritterRenderer<>(ctx, new NacreCrabModel(ctx.bakeLayer(NacreCrabModel.LAYER)), "nacre_crab", 0.6F));
        event.registerEntityRenderer(FTCritters.BELL_JELLY.get(),
            ctx -> new CritterRenderer<>(ctx, new BellJellyModel(ctx.bakeLayer(BellJellyModel.LAYER)), "bell_jelly", 0.0F));
        event.registerEntityRenderer(FTCritters.BONE_MOTH.get(),
            ctx -> new CritterRenderer<>(ctx, new BoneMothModel(ctx.bakeLayer(BoneMothModel.LAYER)), "bone_moth", 0.3F));
        event.registerEntityRenderer(FTCritters.MARROW_MITE.get(),
            ctx -> new CritterRenderer<>(ctx, new MarrowMiteModel(ctx.bakeLayer(MarrowMiteModel.LAYER)), "marrow_mite", 0.35F));
        event.registerEntityRenderer(FTCritters.GLOW_INK_SQUID.get(), GlowInkSquidRenderer::new);
    }
}
