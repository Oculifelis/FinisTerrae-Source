package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.ShulkerGolemModel;
import dev.finisterrae.entity.ShulkerGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * Draws the Shulker Golem: the painted shell and legs, plus a fullbright glow layer (core and leg joints) that rests
 * low, brightens while the core is bare and pulses hard while it charges. The client counts its own ticks from each
 * state change, so wind-ups and the shell drop play in time with the server.
 */
public class ShulkerGolemRenderer extends MobRenderer<ShulkerGolem, ShulkerGolemState, ShulkerGolemModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/shulker_golem/shulker_golem.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/shulker_golem/shulker_golem_glow.png");

    /** the vanilla guardian beam texture, tinted lavender and drawn fullbright */
    private static final RenderType BEAM = RenderTypes.entityCutout(Identifier.withDefaultNamespace("textures/entity/guardian/guardian_beam.png"));

    private final Map<ShulkerGolem, int[]> since = new WeakHashMap<>();

    public ShulkerGolemRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ShulkerGolemModel(ctx.bakeLayer(ShulkerGolemModel.LAYER)), 2.0F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, ShulkerGolemRenderer::glowAlpha, this.getModel(), RenderTypes::eyes, false));
    }

    static float glowAlpha(ShulkerGolemState s, float age) {
        if (s.state == ShulkerGolem.CHARGE) {
            float f = Mth.clamp(s.stateTime / Math.max(1.0F, s.stateLength), 0.0F, 1.0F);
            return 0.6F + 0.4F * f * (0.5F + 0.5F * Mth.sin(age * (0.3F + f)));
        }
        if (s.state == ShulkerGolem.SWEEP) {
            return 1.0F;
        }
        float rest = 0.45F + 0.15F * (0.5F + 0.5F * Mth.sin(age * 0.07F));
        return s.coreBare ? Math.max(rest, 0.8F) : rest;
    }

    @Override
    public Identifier getTextureLocation(ShulkerGolemState s) {
        return BODY;
    }

    @Override
    public ShulkerGolemState createRenderState() {
        return new ShulkerGolemState();
    }

    @Override
    public void extractRenderState(ShulkerGolem e, ShulkerGolemState s, float pt) {
        super.extractRenderState(e, s, pt);
        int state = e.state();
        int[] at = this.since.computeIfAbsent(e, k -> new int[] {-1, 0});
        if (at[0] != state) {
            at[0] = state;
            at[1] = e.tickCount;
        }
        s.state = state;
        s.stateTime = e.tickCount - at[1] + pt;
        s.stateLength = e.stateLength();
        s.stabLeg = e.stabLeg();
        s.arms = e.arms();
        s.coreBare = e.coreBare();
        s.beamYaw = e.beamYaw();
        s.beamPitch = e.beamPitch();
        s.beamLength = e.beamLength();
        s.age = e.tickCount + pt;
    }

    @Override
    public boolean shouldRender(ShulkerGolem e, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
        if (super.shouldRender(e, culler, camX, camY, camZ, partialTicks)) {
            return true;
        }
        // the beam reaches far past the golem's own box
        return e.state() == ShulkerGolem.SWEEP && culler.isVisible(new AABB(e.blockPosition()).inflate(e.beamLength() + 1.0));
    }

    @Override
    public void submit(ShulkerGolemState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        super.submit(s, pose, out, camera);
        if (s.state != ShulkerGolem.SWEEP || s.beamLength <= 0.5F) {
            return;
        }
        pose.pushPose();
        pose.translate(0.0, ShulkerGolem.CORE_Y, 0.0);
        // point local +Y along the beam: turn to the yaw, then tip forward by 90 degrees plus the pitch
        pose.rotate(Axis.YP.rotationDegrees(-s.beamYaw));
        pose.rotate(Axis.XP.rotationDegrees(90.0F + s.beamPitch));
        // swells in over the first ticks, then a slight shimmer
        float grow = Mth.clamp(s.stateTime / 4.0F, 0.0F, 1.0F);
        float width = grow * (1.0F + 0.06F * Mth.sin(s.age * 1.7F));
        beam(pose, out, s.beamLength, s.age, 0.55F * width, 236, 200, 255);
        beam(pose, out, s.beamLength, s.age * 1.6F, 0.28F * width, 255, 250, 255);
        pose.popPose();
    }

    /** A guardian-style square beam of the given half width along local +Y, scrolling and turning with time. */
    private static void beam(PoseStack pose, SubmitNodeCollector out, float length, float time, float r, int red, int green, int blue) {
        float rot = time * -0.15F;
        float[] c = new float[8];
        for (int i = 0; i < 4; i++) {
            float a = rot + i * Mth.HALF_PI;
            c[i * 2] = Mth.cos(a) * r;
            c[i * 2 + 1] = Mth.sin(a) * r;
        }
        float minV = -1.0F + time * 0.5F % 1.0F;
        float maxV = minV + length * 2.5F;
        out.submitCustomGeometry(pose, BEAM, (p, buf) -> {
            for (int i = 0; i < 2; i++) {
                int a = i, b = i + 2;
                vertex(buf, p, c[a * 2], length, c[a * 2 + 1], red, green, blue, 0.4999F, maxV);
                vertex(buf, p, c[a * 2], 0.0F, c[a * 2 + 1], red, green, blue, 0.4999F, minV);
                vertex(buf, p, c[b * 2], 0.0F, c[b * 2 + 1], red, green, blue, 0.0F, minV);
                vertex(buf, p, c[b * 2], length, c[b * 2 + 1], red, green, blue, 0.0F, maxV);
            }
        });
    }

    private static void vertex(VertexConsumer buf, PoseStack.Pose p, float x, float y, float z, int red, int green, int blue, float u, float v) {
        buf.addVertex(p, x, y, z).setColor(red, green, blue, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728880).setNormal(p, 0.0F, 1.0F, 0.0F);
    }

    @Override
    protected int getBlockLightLevel(ShulkerGolem e, BlockPos pos) {
        return Math.max(e.coreBare() ? 12 : 4, super.getBlockLightLevel(e, pos));
    }
}
