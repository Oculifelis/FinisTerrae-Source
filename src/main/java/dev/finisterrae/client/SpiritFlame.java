package dev.finisterrae.client;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import dev.finisterrae.FinisTerrae;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.BindGroupLayouts;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SpiritFlame {
    private SpiritFlame() {}

    /**
     * @param texture       strand sheet (see-through colour)
     * @param glow          core sheet (added on top)
     * @param strands       strands drawn, one sheet row each
     * @param frames        sheet columns
     * @param ticksPerFrame how long each frame shows
     * @param widthPx       strand width in model pixels (a sheet cell's width)
     * @param segments      quads per spine bone
     * @param swayPx        how far the tip swings, in model pixels
     * @param swaySpeed     sway speed, radians per tick
     * @param spreadPx      how far apart the strand roots sit round the spine, in model pixels
     * @param glowAlpha     strength of the additive core, 0..1
     */
    public record Spec(Identifier texture, Identifier glow, int strands, int frames, float ticksPerFrame, float widthPx,
                       int segments, float swayPx, float swaySpeed, float spreadPx, float glowAlpha) {}

    public static final RenderPipeline STRAND_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(FinisTerrae.id("pipeline/spirit_flame_strand"))
        .withVertexShader("core/entity")
        .withFragmentShader("core/entity")
        .withShaderDefine("EMISSIVE")
        .withShaderDefine("NO_OVERLAY")
        .withShaderDefine("NO_CARDINAL_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .build();

    public static final RenderPipeline CORE_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(FinisTerrae.id("pipeline/spirit_flame_core"))
        .withVertexShader("core/entity")
        .withFragmentShader("core/entity")
        .withShaderDefine("EMISSIVE")
        .withShaderDefine("NO_OVERLAY")
        .withShaderDefine("NO_CARDINAL_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
        .build();

    static {
        com.fundamentum.client.Emissive.glow(STRAND_PIPELINE, false);
        com.fundamentum.client.Emissive.glow(CORE_PIPELINE, false);
    }

    private static final Function<Identifier, RenderType> STRAND = Util.memoize(tex -> RenderType.create("finisterrae_spirit_strand",
        RenderSetup.builder(STRAND_PIPELINE).withTexture("Sampler0", tex).sortOnUpload().createRenderSetup()));
    private static final Function<Identifier, RenderType> CORE = Util.memoize(tex -> RenderType.create("finisterrae_spirit_core",
        RenderSetup.builder(CORE_PIPELINE).withTexture("Sampler0", tex).sortOnUpload().createRenderSetup()));

    private static final int FULL_BRIGHT = 0xF000F0;

    /** The additive core pass (lightning blend, emissive, no depth write) for any texture; {@link BeamLinkLayer} uses it too. */
    public static RenderType core(Identifier texture) {
        return CORE.apply(texture);
    }

    /**
     * Draws the flame. {@code poseStack} must already be posed at the first spine bone's parent (model space, the bone
     * chain above the spine applied); {@code spine} are the flame's bones root to tip, each a child of the one before,
     * with the flame running down each bone's +y for {@code lengthsPx[i]} pixels.
     *
     * @param seed varies sway phase and frame offsets between flames on one mob
     */
    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, Spec spec, List<ModelPart> spine,
                              float[] lengthsPx, float ageInTicks, int seed) {
        int bones = spine.size();
        Matrix4f[] mats = new Matrix4f[bones];
        poseStack.pushPose();
        for (int b = 0; b < bones; b++) {
            spine.get(b).translateAndRotate(poseStack);
            mats[b] = new Matrix4f(poseStack.last().pose());
        }
        poseStack.popPose();

        float total = 0.0F;
        for (float l : lengthsPx) {
            total += l;
        }
        int segs = spec.segments();
        int points = bones * segs + 1;
        float halfW = spec.widthPx() * 0.5F / 16.0F;
        float[][] strandPos = new float[spec.strands()][];
        float[][] strandSide = new float[spec.strands()][];
        float[] vAt = new float[points];
        Vector3f p = new Vector3f();
        Vector3f w = new Vector3f();
        for (int k = 0; k < spec.strands(); k++) {
            float phase = seed * 1.7F + k * 2.1F;
            float ang = k * Mth.TWO_PI / spec.strands() + seed;
            float ox = Mth.cos(ang) * spec.spreadPx(), oz = Mth.sin(ang) * spec.spreadPx();
            float[] pos = new float[points * 3];
            float[] wid = new float[points];
            int i = 0;
            float run = 0.0F;
            for (int b = 0; b < bones; b++) {
                int from = b == 0 ? 0 : 1;
                for (int j = from; j <= segs; j++) {
                    float y = lengthsPx[b] * j / segs;
                    float s = (run + y) / total;
                    float sw = spec.swayPx() * (float) Math.pow(s, 1.3);
                    float a = ageInTicks * spec.swaySpeed() - s * 4.0F + phase;
                    float lx = ox * (1.0F - 0.5F * s) + sw * Mth.sin(a);
                    float lz = oz * (1.0F - 0.5F * s) + sw * 0.6F * Mth.cos(a * 0.8F);
                    mats[b].transformPosition(p.set(lx / 16.0F, y / 16.0F, lz / 16.0F));
                    pos[i * 3] = p.x;
                    pos[i * 3 + 1] = p.y;
                    pos[i * 3 + 2] = p.z;
                    // the model's scale, so the strand keeps its sheet's proportions on a scaled mob
                    wid[i] = mats[b].transformDirection(w.set(halfW, 0.0F, 0.0F)).length();
                    vAt[i] = s;
                    i++;
                }
                run += lengthsPx[b];
            }
            strandPos[k] = pos;
            strandSide[k] = sides(pos, wid, points);
        }

        int frame0 = (int) (ageInTicks / spec.ticksPerFrame());
        int[] frames = new int[spec.strands()];
        for (int k = 0; k < spec.strands(); k++) {
            frames[k] = Math.floorMod(frame0 + k * 3 + seed * 5, spec.frames());
        }
        PoseStack identity = new PoseStack();
        collector.submitCustomGeometry(identity, STRAND.apply(spec.texture()),
            (pose, buf) -> ribbons(pose, buf, spec, strandPos, strandSide, vAt, frames, points, 255));
        int ga = Mth.clamp((int) (spec.glowAlpha() * 255.0F), 0, 255);
        if (ga > 0) {
            collector.submitCustomGeometry(identity, CORE.apply(spec.glow()),
                (pose, buf) -> ribbons(pose, buf, spec, strandPos, strandSide, vAt, frames, points, ga));
        }
    }

    /** Half-width side vectors facing the camera (the camera sits at the origin of these positions). */
    private static float[] sides(float[] pos, float[] wid, int n) {
        float[] out = new float[n * 3];
        Vector3f t = new Vector3f(), v = new Vector3f(), s = new Vector3f();
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            t.set(pos[b * 3] - pos[a * 3], pos[b * 3 + 1] - pos[a * 3 + 1], pos[b * 3 + 2] - pos[a * 3 + 2]);
            v.set(pos[i * 3], pos[i * 3 + 1], pos[i * 3 + 2]);
            t.cross(v, s);
            if (s.lengthSquared() < 1.0E-10F) {
                t.cross(0.0F, 1.0F, 0.0F, s);
                if (s.lengthSquared() < 1.0E-10F) {
                    s.set(1.0F, 0.0F, 0.0F);
                }
            }
            s.normalize(wid[i]);
            out[i * 3] = s.x;
            out[i * 3 + 1] = s.y;
            out[i * 3 + 2] = s.z;
        }
        return out;
    }

    private static void ribbons(PoseStack.Pose pose, VertexConsumer buf, Spec spec, float[][] pos, float[][] side, float[] vAt,
                                int[] frames, int n, int alpha) {
        float cw = 1.0F / spec.frames(), ch = 1.0F / spec.strands();
        for (int k = 0; k < spec.strands(); k++) {
            float u0 = frames[k] * cw, u1 = u0 + cw, v0 = k * ch;
            float[] p = pos[k], s = side[k];
            for (int i = 0; i < n - 1; i++) {
                int a = i * 3, b = (i + 1) * 3;
                float va = v0 + vAt[i] * ch, vb = v0 + vAt[i + 1] * ch;
                vertex(pose, buf, p[a] - s[a], p[a + 1] - s[a + 1], p[a + 2] - s[a + 2], u0, va, alpha);
                vertex(pose, buf, p[a] + s[a], p[a + 1] + s[a + 1], p[a + 2] + s[a + 2], u1, va, alpha);
                vertex(pose, buf, p[b] + s[b], p[b + 1] + s[b + 1], p[b + 2] + s[b + 2], u1, vb, alpha);
                vertex(pose, buf, p[b] - s[b], p[b + 1] - s[b + 1], p[b + 2] - s[b + 2], u0, vb, alpha);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buf, float x, float y, float z, float u, float v, int alpha) {
        buf.addVertex(pose, x, y, z).setColor(255, 255, 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
