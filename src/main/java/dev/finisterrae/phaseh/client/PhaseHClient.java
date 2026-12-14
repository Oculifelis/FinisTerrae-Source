package dev.finisterrae.phaseh.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.gen.BoneDeckhandALayer;
import dev.finisterrae.client.model.gen.BoneDeckhandBLayer;
import dev.finisterrae.client.model.gen.BoneDeckhandCLayer;
import dev.finisterrae.client.model.gen.BoneDeckhandDLayer;
import dev.finisterrae.client.model.gen.BoneDeckhandELayer;
import dev.finisterrae.client.model.gen.BoneDeckhandFLayer;
import dev.finisterrae.client.model.gen.DeckhandShadeLayer;
import dev.finisterrae.client.model.gen.LanternWispLayer;
import dev.finisterrae.client.model.gen.PaleWraithCaptainLayer;
import dev.finisterrae.phaseh.FTPhaseH;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client hookup for the ghost ship: crew and captain models and renderers, and the ship's moving block renderer. */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PhaseHClient {
    public static final ModelLayerLocation CAPTAIN = layer("pale_wraith_captain");
    public static final ModelLayerLocation SHADE = layer("deckhand_shade");
    public static final ModelLayerLocation WISP = layer("lantern_wisp");
    public static final ModelLayerLocation[] BONES = {layer("bone_deckhand_a"), layer("bone_deckhand_b"), layer("bone_deckhand_c"),
        layer("bone_deckhand_d"), layer("bone_deckhand_e"), layer("bone_deckhand_f")};
    private static final String[] BONE_NAMES = {"bone_deckhand_a", "bone_deckhand_b", "bone_deckhand_c", "bone_deckhand_d",
        "bone_deckhand_e", "bone_deckhand_f"};

    private PhaseHClient() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(FinisTerrae.id(name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CAPTAIN, PaleWraithCaptainLayer::create);
        event.registerLayerDefinition(SHADE, DeckhandShadeLayer::create);
        event.registerLayerDefinition(WISP, LanternWispLayer::create);
        event.registerLayerDefinition(BONES[0], BoneDeckhandALayer::create);
        event.registerLayerDefinition(BONES[1], BoneDeckhandBLayer::create);
        event.registerLayerDefinition(BONES[2], BoneDeckhandCLayer::create);
        event.registerLayerDefinition(BONES[3], BoneDeckhandDLayer::create);
        event.registerLayerDefinition(BONES[4], BoneDeckhandELayer::create);
        event.registerLayerDefinition(BONES[5], BoneDeckhandFLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FTPhaseH.GHOST_SHIP.get(), GhostShipRenderer::new);
        event.registerEntityRenderer(FTPhaseH.PALE_WRAITH_CAPTAIN.get(), ctx -> new ShipMobRenderer<>(ctx,
            new ModelLayerLocation[] {CAPTAIN}, new String[] {"pale_wraith_captain"}, ShipCrewModel.Style.CAPTAIN, 0.0F)
            .flames(PaleWraithCaptainLayer.FLAME_PARENT, PaleWraithCaptainLayer.FLAME_LEN, PaleWraithCaptainLayer.FLAME_WIDTH,
                PaleWraithCaptainLayer.FLAME_STRANDS, PaleWraithCaptainLayer.FLAME_SEED, new String[] {"pale_wraith_captain_flame"}));
        event.registerEntityRenderer(FTPhaseH.DECKHAND_SHADE.get(), ctx -> new ShipMobRenderer<>(ctx,
            new ModelLayerLocation[] {SHADE}, new String[] {"deckhand_shade"}, ShipCrewModel.Style.WALKER, 0.4F)
            .flames(DeckhandShadeLayer.FLAME_PARENT, DeckhandShadeLayer.FLAME_LEN, DeckhandShadeLayer.FLAME_WIDTH,
                DeckhandShadeLayer.FLAME_STRANDS, DeckhandShadeLayer.FLAME_SEED,
                new String[] {"deckhand_shade_flame_body", "deckhand_shade_flame_head", "deckhand_shade_flame_arm"}));
        event.registerEntityRenderer(FTPhaseH.LANTERN_WISP.get(), ctx -> new ShipMobRenderer<>(ctx,
            new ModelLayerLocation[] {WISP}, new String[] {"lantern_wisp"}, ShipCrewModel.Style.CANDLE_SKULL, 0.0F)
            .flames(LanternWispLayer.FLAME_PARENT, LanternWispLayer.FLAME_LEN, LanternWispLayer.FLAME_WIDTH,
                LanternWispLayer.FLAME_STRANDS, LanternWispLayer.FLAME_SEED, LanternWispLayer.FLAME_SHEET));
        event.registerEntityRenderer(FTPhaseH.BONE_DECKHAND.get(), ctx -> new ShipMobRenderer<>(ctx, BONES, BONE_NAMES,
            ShipCrewModel.Style.WALKER, 0.5F));
    }
}
