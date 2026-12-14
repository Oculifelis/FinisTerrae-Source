package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.RimhookModel;
import dev.finisterrae.client.model.RiftNarwhalModel;
import dev.finisterrae.client.model.RuneWispModel;
import dev.finisterrae.client.model.ShulkerGolemModel;
import dev.finisterrae.client.model.ShoreSkitterModel;
import dev.finisterrae.client.model.VoidLouseModel;
import dev.finisterrae.client.model.VeilwingModel;
import dev.finisterrae.client.model.VoidSerpentModel;
import dev.finisterrae.client.model.gen.RimhookLayer;
import dev.finisterrae.client.model.gen.RiftNarwhalLayer;
import dev.finisterrae.client.model.gen.RuneWispLayer;
import dev.finisterrae.client.model.gen.ShoreSkitterLayer;
import dev.finisterrae.client.model.gen.VoidLouseLayer;
import dev.finisterrae.client.model.gen.VeilwingLayer;
import dev.finisterrae.client.model.gen.VoidSerpentLayer;
import dev.finisterrae.registry.FTBlocks;
import dev.finisterrae.registry.FTEntities;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void tints(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register(new FallowBarkTint(), dev.finisterrae.phasef.FTPhaseF.FALLOW_WOOD.get());
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VoidSerpentModel.LAYER, VoidSerpentLayer::create);
        event.registerLayerDefinition(VeilwingModel.LAYER, VeilwingLayer::create);
        event.registerLayerDefinition(dev.finisterrae.phasee.client.VoidMerchantModel.LAYER, dev.finisterrae.client.model.gen.VoidMerchantLayer::create);
        event.registerLayerDefinition(ShulkerGolemModel.LAYER, ShulkerGolemModel::create);
        event.registerLayerDefinition(VoidLouseModel.LAYER, VoidLouseLayer::create);
        event.registerLayerDefinition(ShoreSkitterModel.LAYER, ShoreSkitterLayer::create);
        event.registerLayerDefinition(RimhookModel.LAYER, RimhookLayer::create);
        event.registerLayerDefinition(RiftNarwhalModel.LAYER, RiftNarwhalLayer::create);
        event.registerLayerDefinition(RuneWispModel.LAYER, RuneWispLayer::create);
        event.registerLayerDefinition(CitadelModels.Sentinel.LAYER, dev.finisterrae.client.model.gen.VoidslateSentinelLayer::create);
        event.registerLayerDefinition(CitadelModels.BeamSentinel.LAYER, dev.finisterrae.client.model.gen.VoidslateBeamSentinelLayer::create);
        event.registerLayerDefinition(CitadelModels.ChainWarden.LAYER, dev.finisterrae.client.model.gen.ChainWardenLayer::create);
        event.registerLayerDefinition(CitadelModels.Reliquary.LAYER, dev.finisterrae.client.model.gen.ReliquaryWardenLayer::create);
        event.registerLayerDefinition(CitadelModels.HuskKnight.LAYER, dev.finisterrae.client.model.gen.HuskKnightLayer::create);
        event.registerLayerDefinition(CitadelModels.Thrall.LAYER, dev.finisterrae.client.model.gen.ChainedThrallLayer::create);
        event.registerLayerDefinition(CitadelModels.Gloomshell.LAYER, dev.finisterrae.client.model.gen.GloomshellLayer::create);
        event.registerLayerDefinition(CitadelModels.Orrery.LAYER, dev.finisterrae.client.model.gen.OrreryLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTEntities.VOID_SERPENT.get(), VoidSerpentRenderer::new);
        event.registerEntityRenderer(FTEntities.VEILWING.get(), VeilwingRenderer::new);
        event.registerEntityRenderer(FTEntities.SHULKER_GOLEM.get(), ShulkerGolemRenderer::new);
        event.registerEntityRenderer(FTEntities.VOID_BOBBER.get(), VoidBobberRenderer::new);
        event.registerEntityRenderer(FTEntities.VOID_LOUSE.get(), VoidLouseRenderer::new);
        event.registerEntityRenderer(FTEntities.SHORE_SKITTER.get(), ShoreSkitterRenderer::new);
        event.registerEntityRenderer(FTEntities.RIMHOOK.get(), RimhookRenderer::new);
        event.registerEntityRenderer(FTEntities.RIFT_NARWHAL.get(), RiftNarwhalRenderer::new);
        event.registerEntityRenderer(FTEntities.VOID_FISH.get(), VoidFishRenderer::new);
        event.registerEntityRenderer(FTEntities.RUNE_WISP.get(), RuneWispRenderer::new);
        event.registerEntityRenderer(FTEntities.VOIDSLATE_SENTINEL.get(),
            ctx -> new CitadelRenderer<>(ctx, "voidslate_sentinel", CitadelModels.Sentinel.LAYER, CitadelModels.Sentinel::new, 1.0F));
        event.registerEntityRenderer(FTEntities.VOIDSLATE_BEAM_SENTINEL.get(),
            CitadelRenderer::beamSentinel);
        event.registerEntityRenderer(FTEntities.CHAIN_WARDEN.get(),
            ctx -> new CitadelRenderer<>(ctx, "chain_warden", CitadelModels.ChainWarden.LAYER, CitadelModels.ChainWarden::new, 1.6F));
        event.registerEntityRenderer(FTEntities.RELIQUARY_WARDEN.get(),
            ctx -> new CitadelRenderer<>(ctx, "reliquary_warden", CitadelModels.Reliquary.LAYER, CitadelModels.Reliquary::new, 0.0F));
        event.registerEntityRenderer(FTEntities.HUSK_KNIGHT.get(),
            ctx -> new CitadelRenderer<>(ctx, "husk_knight", CitadelModels.HuskKnight.LAYER, CitadelModels.HuskKnight::new, 0.7F));
        event.registerEntityRenderer(FTEntities.CHAINED_THRALL.get(),
            ctx -> new CitadelRenderer<>(ctx, "chained_thrall", CitadelModels.Thrall.LAYER, CitadelModels.Thrall::new, 0.6F));
        event.registerEntityRenderer(FTEntities.GLOOMSHELL.get(),
            ctx -> new CitadelRenderer<>(ctx, "gloomshell", CitadelModels.Gloomshell.LAYER, CitadelModels.Gloomshell::new, 1.0F));
        event.registerEntityRenderer(FTEntities.ORRERY.get(), CitadelRenderer::orrery);
    }

    @SubscribeEvent
    public static void shaders(RegisterShadersEvent event) {
        dev.finisterrae.client.sky.EndSkyRenderer.registerShader(event);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            FTBlocks.WOOD_SETS.forEach(w -> Sheets.addWoodType(w.woodType));
            net.minecraft.client.renderer.item.ItemProperties.register(dev.finisterrae.registry.FTItems.VOID_ROD.get(),
                FinisTerrae.id("void_rod_cast"), VoidRodCast.INSTANCE);
            itemProperties();
        });
    }

    /** Model predicates the item models use: bow draw, shield block, compass needles and the lodestone switch. */
    private static void itemProperties() {
        net.minecraft.world.item.Item bow = dev.finisterrae.gear.FTRareGear.FALLOW_LONGBOW.get();
        net.minecraft.client.renderer.item.ItemProperties.register(bow, net.minecraft.resources.ResourceLocation.withDefaultNamespace("pulling"),
            (stack, level, e, seed) -> e != null && e.isUsingItem() && e.getUseItem() == stack ? 1F : 0F);
        net.minecraft.client.renderer.item.ItemProperties.register(bow, net.minecraft.resources.ResourceLocation.withDefaultNamespace("pull"),
            (stack, level, e, seed) -> e == null || e.getUseItem() != stack ? 0F
                : (stack.getUseDuration(e) - e.getUseItemRemainingTicks()) / 20F);
        net.minecraft.client.renderer.item.ItemProperties.register(dev.finisterrae.gear.FTGear.SHELL_SHIELD.get(),
            net.minecraft.resources.ResourceLocation.withDefaultNamespace("blocking"),
            (stack, level, e, seed) -> e != null && e.isUsingItem() && e.getUseItem() == stack ? 1F : 0F);
        net.minecraft.client.renderer.item.CompassItemPropertyFunction needle = new net.minecraft.client.renderer.item.CompassItemPropertyFunction(
            (level, stack, e) -> {
                net.minecraft.world.item.component.LodestoneTracker t = stack.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
                return t == null ? null : t.target().orElse(null);
            });
        net.minecraft.client.renderer.item.ClampedItemPropertyFunction lodestone =
            (stack, level, e, seed) -> stack.has(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER) ? 1F : 0F;
        for (net.minecraft.world.item.Item compass : new net.minecraft.world.item.Item[] {
                dev.finisterrae.phasee.FTPhaseE.SHARD_COMPASS.get(), dev.finisterrae.gear.FTGear.VOID_ASTROLABE.get() }) {
            net.minecraft.client.renderer.item.ItemProperties.register(compass, net.minecraft.resources.ResourceLocation.withDefaultNamespace("angle"), needle);
            net.minecraft.client.renderer.item.ItemProperties.register(compass, FinisTerrae.id("lodestone"), lodestone);
        }
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) rm -> Motion.clear());
        event.registerReloadListener((ResourceManagerReloadListener) dev.finisterrae.client.sky.SkyData::reload);
    }
}
