package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.ashen.mob.FTAshenMobs;
import dev.finisterrae.client.model.gen.AshGrazerALayer;
import dev.finisterrae.client.model.gen.AshGrazerBLayer;
import dev.finisterrae.client.model.gen.AshHeronLayer;
import dev.finisterrae.client.model.gen.AshMothLayer;
import dev.finisterrae.client.model.gen.CraterToadLayer;
import dev.finisterrae.client.model.gen.EmberBeetleLayer;
import dev.finisterrae.client.model.gen.LedgeLurkerLayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the ashen biome mobs: model layers and renderers. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class AshenMobClient {
    private AshenMobClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AshMothModel.LAYER, AshMothLayer::create);
        event.registerLayerDefinition(LedgeLurkerModel.LAYER, LedgeLurkerLayer::create);
        event.registerLayerDefinition(CraterToadModel.LAYER, CraterToadLayer::create);
        event.registerLayerDefinition(AshHeronModel.LAYER, AshHeronLayer::create);
        event.registerLayerDefinition(AshGrazerModel.LAYER_A, AshGrazerALayer::create);
        event.registerLayerDefinition(AshGrazerModel.LAYER_B, AshGrazerBLayer::create);
        event.registerLayerDefinition(EmberBeetleModel.LAYER, EmberBeetleLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTAshenMobs.ASH_MOTH.get(),
            ctx -> new AshenRenderer<>(ctx, new AshMothModel(ctx.bakeLayer(AshMothModel.LAYER)), "ash_moth", 0.35F));
        event.registerEntityRenderer(FTAshenMobs.LEDGE_LURKER.get(),
            ctx -> new AshenRenderer<>(ctx, new LedgeLurkerModel(ctx.bakeLayer(LedgeLurkerModel.LAYER)), "ledge_lurker", 0.8F));
        event.registerEntityRenderer(FTAshenMobs.CRATER_TOAD.get(),
            ctx -> new AshenRenderer<>(ctx, new CraterToadModel(ctx.bakeLayer(CraterToadModel.LAYER)), "crater_toad", 0.5F));
        event.registerEntityRenderer(FTAshenMobs.ASH_HERON.get(),
            ctx -> new AshenRenderer<>(ctx, new AshHeronModel(ctx.bakeLayer(AshHeronModel.LAYER)), "ash_heron", 0.45F));
        event.registerEntityRenderer(FTAshenMobs.ASH_GRAZER.get(), AshGrazerRenderer::new);
        event.registerEntityRenderer(FTAshenMobs.EMBER_BEETLE.get(),
            ctx -> new AshenRenderer<>(ctx, new EmberBeetleModel(ctx.bakeLayer(EmberBeetleModel.LAYER)), "ember_beetle", 0.6F));
    }
}
