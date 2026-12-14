package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.CitadelMob;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * Draws a Citadel mob: its body texture with the glow sheet on top. The Orrery adds its spike flames, the Beam Sentinel
 * its arm links.
 */
public class CitadelRenderer<M extends EntityModel<CitadelState>> extends MobRenderer<CitadelMob, CitadelState, M> {
    private final Identifier body;

    public CitadelRenderer(EntityRendererProvider.Context ctx, String id, ModelLayerLocation layer, Function<ModelPart, M> model, float shadow) {
        super(ctx, model.apply(ctx.bakeLayer(layer)), shadow);
        this.body = FinisTerrae.id("textures/entity/" + id + ".png");
        Identifier glow = FinisTerrae.id("textures/entity/" + id + "_glow.png");
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glow, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(CitadelState s) {
        return this.body;
    }

    @Override
    public CitadelState createRenderState() {
        return new CitadelState();
    }

    @Override
    public void extractRenderState(CitadelMob e, CitadelState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.attack = e.getSwingAnimation(pt);
        s.firing = e.firing();
        s.capeX = Mth.lerp(pt, e.capeXO, e.capeX);
        s.capeZ = Mth.lerp(pt, e.capeZO, e.capeZ);
    }

    @Override
    protected AABB getBoundingBoxForCulling(CitadelMob e, float partialTicks) {
        AABB box = super.getBoundingBoxForCulling(e, partialTicks);
        // the Chain Warden's head and tail reach past its hitbox as it turns; keep it drawn while any of it is in view
        return e.kind == CitadelMob.CHAIN_WARDEN ? box.inflate(4.5, 3.0, 4.5) : box;
    }

    /** The Voidslate Beam Sentinel: while it charges a shot, a see-through beam links each shoulder to its fist. */
    public static CitadelRenderer<CitadelModels.BeamSentinel> beamSentinel(EntityRendererProvider.Context ctx) {
        CitadelRenderer<CitadelModels.BeamSentinel> r = new CitadelRenderer<>(ctx, "voidslate_beam_sentinel",
            CitadelModels.BeamSentinel.LAYER, CitadelModels.BeamSentinel::new, 1.0F);
        r.addLayer(new BeamLinkLayer(r));
        return r;
    }

    /** The Orrery: every spike on its four rings carries a spirit flame, one sheet per ring. */
    public static CitadelRenderer<CitadelModels.Orrery> orrery(EntityRendererProvider.Context ctx) {
        CitadelRenderer<CitadelModels.Orrery> r = new CitadelRenderer<>(ctx, "orrery", CitadelModels.Orrery.LAYER, CitadelModels.Orrery::new, 0.0F);
        String[] rings = {"inner", "mid", "outer", "grand"};
        int[] spikes = {8, 8, 10, 12};
        float[] heights = {12.0F, 15.0F, 17.0F, 20.0F};
        int seed = 0;
        for (int i = 0; i < rings.length; i++) {
            String ring = "ring_" + rings[i];
            SpiritFlame.Spec spec = new SpiritFlame.Spec(
                FinisTerrae.id("textures/entity/orrery_flame_" + rings[i] + ".png"),
                FinisTerrae.id("textures/entity/orrery_flame_" + rings[i] + "_glow.png"),
                2, 8, 2.0F, 11.0F, 2, 1.2F, 0.12F, 0.5F, 0.85F);
            for (int k = 0; k < spikes[i]; k++) {
                String spike = ring + "_x" + k;
                r.addLayer(new SpiritFlameLayer<>(r,
                    m -> SpiritFlameLayer.path(m.root(), "root", "core", ring, spike),
                    m -> SpiritFlameLayer.path(m.root(), "root", "core", ring, spike, spike + "_f0").subList(5, 6),
                    new float[] {heights[i]}, spec, seed++));
            }
        }
        return r;
    }
}
