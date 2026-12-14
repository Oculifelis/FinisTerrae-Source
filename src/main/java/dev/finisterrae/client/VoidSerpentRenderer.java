package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.VoidSerpentModel;
import dev.finisterrae.entity.VoidSerpent;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Draws the Void Serpent: the painted body, a fullbright glow layer that breathes and flares while it warns, and a
 * body that follows its own path. Each tick the head's yaw and pitch go into a short history; every spine bone takes
 * the heading the head had a moment earlier, so turns and climbs travel down the body like a real eel.
 */
public class VoidSerpentRenderer extends MobRenderer<VoidSerpent, VoidSerpentState, VoidSerpentModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/void_serpent/void_serpent.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/void_serpent/void_serpent_glow.png");
    private static final int HISTORY = 128;
    /** one spine bone is 4 px long */
    private static final float SEGMENT = 0.25F;
    private static final float MAX_BEND = 25.0F;

    private final Map<VoidSerpent, Trail> trails = new WeakHashMap<>();

    public VoidSerpentRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VoidSerpentModel(ctx.bakeLayer(VoidSerpentModel.LAYER)), 0.5F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, VoidSerpentRenderer::glowAlpha, this.getModel(), RenderTypes::eyes, false));
    }

    static float glowAlpha(VoidSerpentState s, float age) {
        float rest = 0.6F + 0.3F * (0.5F + 0.5F * Mth.sin(age * 0.09F));
        if (s.phase == VoidSerpent.WARN || s.phase == VoidSerpent.LUNGE) {
            return Math.max(rest, 0.8F + 0.2F * Mth.sin(age * 0.8F));
        }
        return rest;
    }

    @Override
    public Identifier getTextureLocation(VoidSerpentState s) {
        return BODY;
    }

    @Override
    public VoidSerpentState createRenderState() {
        return new VoidSerpentState();
    }

    @Override
    public void extractRenderState(VoidSerpent e, VoidSerpentState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.phase = e.phase();
        float speed = (float) e.position().subtract(e.xo, e.yo, e.zo).length();
        Trail tr = this.trails.computeIfAbsent(e, k -> new Trail());
        tr.record(e);
        tr.swim += (Mth.clamp(speed / 0.15F, 0.0F, 1.0F) - tr.swim) * 0.1F;
        s.swim = tr.swim;
        float lag = Mth.clamp(SEGMENT / Math.max(speed, 1.0E-3F), 0.5F, 3.0F);
        float now = e.tickCount - 1 + pt;
        float prevYaw = tr.yaw(now), prevPitch = tr.pitch(now);
        for (int i = 0; i < VoidSerpentModel.SPINES; i++) {
            float at = now - lag * (i + 1);
            float y = tr.yaw(at), p = tr.pitch(at);
            s.spineYaw[i] = Mth.clamp(y - prevYaw, -MAX_BEND, MAX_BEND);
            s.spinePitch[i] = Mth.clamp(p - prevPitch, -MAX_BEND, MAX_BEND);
            prevYaw = y;
            prevPitch = p;
        }
    }

    @Override
    protected int getBlockLightLevel(VoidSerpent e, BlockPos pos) {
        return Math.max(6, super.getBlockLightLevel(e, pos));
    }

    /** A per-tick history of the head's heading, yaw kept unwrapped so it never jumps at +-180. */
    private static final class Trail {
        final float[] yaw = new float[HISTORY];
        final float[] pitch = new float[HISTORY];
        int last = Integer.MIN_VALUE;
        float swim;

        void record(VoidSerpent e) {
            int now = e.tickCount;
            if (this.last == Integer.MIN_VALUE || now < this.last || now - this.last > HISTORY) {
                for (int i = 0; i < HISTORY; i++) {
                    this.yaw[i] = e.getYRot();
                    this.pitch[i] = e.getXRot();
                }
                this.last = now;
                return;
            }
            float prev = this.yaw[Math.floorMod(this.last, HISTORY)];
            float cur = prev + Mth.wrapDegrees(e.getYRot() - prev);
            for (int k = this.last + 1; k <= now; k++) {
                this.yaw[Math.floorMod(k, HISTORY)] = cur;
                this.pitch[Math.floorMod(k, HISTORY)] = e.getXRot();
            }
            this.last = now;
        }

        float yaw(float t) {
            return this.sample(this.yaw, t);
        }

        float pitch(float t) {
            return this.sample(this.pitch, t);
        }

        private float sample(float[] a, float t) {
            t = Mth.clamp(t, this.last - HISTORY + 2, this.last);
            int k = Mth.floor(t);
            float f = t - k;
            float lo = a[Math.floorMod(k, HISTORY)];
            float hi = a[Math.floorMod(Math.min(k + 1, this.last), HISTORY)];
            return lo + (hi - lo) * f;
        }
    }
}
