package dev.finisterrae.phaseg.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.gen.VoidHunterLayer;
import dev.finisterrae.client.model.gen.VoidLeviathanLayer;
import dev.finisterrae.client.model.gen.VoidShellLayer;
import dev.finisterrae.entity.VoidBodyData;
import dev.finisterrae.phaseg.FTPhaseG;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for Phase G: the three void creatures' models and renderers, and the Void Diving Suit layer. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseGClient {
    public static final ModelLayerLocation LEVIATHAN = new ModelLayerLocation(FinisTerrae.id("void_leviathan"), "main");
    public static final ModelLayerLocation HUNTER = new ModelLayerLocation(FinisTerrae.id("void_hunter"), "main");
    public static final ModelLayerLocation SHELL = new ModelLayerLocation(FinisTerrae.id("void_shell"), "main");

    private PhaseGClient() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LEVIATHAN, VoidLeviathanLayer::create);
        event.registerLayerDefinition(HUNTER, VoidHunterLayer::create);
        event.registerLayerDefinition(SHELL, VoidShellLayer::create);
        event.registerLayerDefinition(DivingSuitModel.LAYER, () -> DivingSuitModel.createLayer(false));
        event.registerLayerDefinition(DivingSuitModel.LAYER_STAND, () -> DivingSuitModel.createLayer(true));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseG.VOID_LEVIATHAN.get(), ctx -> new VoidBossRenderer<>(ctx, LEVIATHAN, VoidBodyData.LEVIATHAN));
        event.registerEntityRenderer(FTPhaseG.VOID_HUNTER.get(), ctx -> new VoidBossRenderer<>(ctx, HUNTER, VoidBodyData.HUNTER));
        event.registerEntityRenderer(FTPhaseG.VOID_SHELL.get(), ctx -> new VoidBossRenderer<>(ctx, SHELL, VoidBodyData.SHELL));
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        DivingSuitModel worn = new DivingSuitModel(event.getEntityModels().bakeLayer(DivingSuitModel.LAYER));
        DivingSuitModel stand = new DivingSuitModel(event.getEntityModels().bakeLayer(DivingSuitModel.LAYER_STAND));
        for (String skin : event.getSkins()) {
            net.minecraft.client.renderer.entity.LivingEntityRenderer player = event.getSkin(skin);
            if (player != null) {
                add(player, worn);
            }
        }
        ArmorStandRenderer standRenderer = event.getRenderer(EntityType.ARMOR_STAND);
        if (standRenderer != null) {
            add(standRenderer, stand);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void add(net.minecraft.client.renderer.entity.LivingEntityRenderer renderer, DivingSuitModel model) {
        renderer.addLayer(new DivingSuitLayer(renderer, model));
    }
}
