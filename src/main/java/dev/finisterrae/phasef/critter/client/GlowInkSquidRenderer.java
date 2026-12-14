package dev.finisterrae.phasef.critter.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.critter.GlowInkSquid;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws the glow ink squid on the vanilla squid body with the texture of its variant
 * (textures/entity/glow_ink_squid_&lt;variant&gt;.png) and that texture's _glow layer, posed the way vanilla poses a squid.
 */
public class GlowInkSquidRenderer extends MobRenderer<GlowInkSquid, GlowInkSquidRenderer.State, GlowInkSquidRenderer.Model> {
    private static final Map<String, Identifier> BODY = new HashMap<>();
    private static final Map<String, Identifier> GLOW = new HashMap<>();

    public static class State extends SquidRenderState {
        public String variant = GlowInkSquid.FALLBACK;
    }

    /** The vanilla squid layer (ModelLayers.SQUID), with its eight tentacles raised by tentacleAngle as vanilla does. */
    public static class Model extends EntityModel<State> {
        private final ModelPart[] tentacles = new ModelPart[8];

        public Model(ModelPart root) {
            super(root);
            for (int i = 0; i < 8; i++) {
                this.tentacles[i] = root.getChild("tentacle" + i);
            }
        }

        @Override
        public void setupAnim(State s) {
            super.setupAnim(s);
            for (ModelPart t : this.tentacles) {
                t.xRot = s.tentacleAngle;
            }
        }
    }

    public GlowInkSquidRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model(ctx.bakeLayer(ModelLayers.SQUID)), 0.6F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glow(s.variant), (s, age) -> 1.0F, this.getModel(),
            RenderTypes::eyes, false));
    }

    private static Identifier body(String v) {
        return BODY.computeIfAbsent(v, k -> FinisTerrae.id("textures/entity/glow_ink_squid_" + k + ".png"));
    }

    private static Identifier glow(String v) {
        return GLOW.computeIfAbsent(v, k -> FinisTerrae.id("textures/entity/glow_ink_squid_" + k + "_glow.png"));
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return body(s.variant);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GlowInkSquid e, State s, float pt) {
        super.extractRenderState(e, s, pt);
        s.variant = e.variant();
        float phase = Mth.lerp(pt, e.tentacleO, e.tentacle);
        s.tentacleAngle = (1.0F - Mth.cos(phase)) * 0.3F + 0.05F;
        s.xBodyRot = Mth.lerp(pt, e.xBodyRotO, e.xBodyRot);
        s.zBodyRot = 0.0F;
    }

    @Override
    protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
        pose.translate(0.0F, s.isBaby ? 0.25F : 0.5F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        pose.mulPose(Axis.XP.rotationDegrees(s.xBodyRot));
        pose.mulPose(Axis.YP.rotationDegrees(s.zBodyRot));
        pose.translate(0.0F, s.isBaby ? -0.6F : -1.2F, 0.0F);
    }
}
