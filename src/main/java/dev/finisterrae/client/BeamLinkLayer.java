package dev.finisterrae.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.finisterrae.FinisTerrae;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BeamLinkLayer extends RenderLayer<CitadelState, CitadelModels.BeamSentinel> {
    private static final Identifier TEXTURE = FinisTerrae.id("textures/entity/beam_link.png");
    private static final float SHEET_W = 21.0F, SHEET_H = 21.0F;
    private static final int FULL_BRIGHT = 0xF000F0;
    /** pulse scroll speed, model px per tick */
    private static final float SCROLL = 0.45F;
    private static final float END_FADE = 2.0F;
    private static final float[] FLICKER = {0.3F, 0.6F, 1.0F, 0.75F};
    private static final float HALO_FLOOR = 0.3F;

    public BeamLinkLayer(RenderLayerParent<CitadelState, CitadelModels.BeamSentinel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CitadelState state, float yRot, float xRot) {
        if (state.isInvisible || !state.firing) {
            return;
        }
        CitadelModels.BeamSentinel model = this.getParentModel();
        Matrix4f toCam = new Matrix4f(poseStack.last().pose());
        float age = state.ageInTicks;
        Link[] links = {
            link(model, "l", toCam, age, 17),
            link(model, "r", toCam, age, 29),
        };
        RenderType type = SpiritFlame.core(TEXTURE);
        collector.submitCustomGeometry(new PoseStack(), type, (pose, buf) -> {
            for (Link l : links) {
                l.draw(pose, buf, age);
            }
        });
    }

    /** One link's ends in model px (model space) and the matrix that takes model blocks to camera space. */
    private static Link link(CitadelModels.BeamSentinel model, String side, Matrix4f toCam, float age, int seed) {
        Vector3f a = point(model.part("sh_" + side), 0.0F, 6.0F, 0.0F, model);
        Vector3f b = point(model.part("fist_" + side), 0.0F, -10.0F, 1.0F, model);
        return new Link(a, b, toCam, seed);
    }

    /** A point given in a body child's own pixels, in model pixels: root, body, then the part's pose. */
    private static Vector3f point(ModelPart part, float x, float y, float z, CitadelModels.BeamSentinel model) {
        PoseStack ps = new PoseStack();
        for (ModelPart p : model.bodyPath()) {
            p.translateAndRotate(ps);
        }
        part.translateAndRotate(ps);
        Vector3f v = ps.last().pose().transformPosition(new Vector3f(x / 16.0F, y / 16.0F, z / 16.0F));
        return v.mul(16.0F);
    }

    private static int hash(int... k) {
        int h = 0x9E3779B9;
        for (int v : k) {
            h ^= v * 0x85EBCA6B;
            h = Integer.rotateLeft(h, 13) * 5 + 0xE6546B64;
        }
        h ^= h >>> 16;
        h *= 0x7FEB352D;
        h ^= h >>> 15;
        return h & 0x7FFFFFFF;
    }

    private static float rnd(int... k) {
        return (hash(k) % 10007) / 10007.0F;
    }

    private record Link(Vector3f a, Vector3f b, Matrix4f toCam, int seed) {
        void draw(PoseStack.Pose pose, VertexConsumer buf, float age) {
            float len = this.a.distance(this.b);
            if (len < 1.0E-3F) {
                return;
            }
            float scroll = age * SCROLL + (this.seed == 17 ? 2.0F : 5.0F);
            int flick = (int) (age / 2.0F);
            // main beam: halo at its floor, core with the pulse, scrolling shoulder to fist
            strip(pose, buf, this.a, this.b, 4.5F, 0.0F, 9.0F, scroll, s -> 1.0F);
            // the flickering part of the halo, one level per 3 px patch, re-rolled every 2 ticks
            strip(pose, buf, this.a, this.b, 4.5F, 9.0F, 18.0F, 0.0F, s -> {
                float level = FLICKER[hash((int) (s / 3.0F), this.seed, flick) % 4];
                return (level - HALO_FLOOR) / (1.0F - HALO_FLOOR);
            });
            // zigzag lightning: three bends off the straight line, re-rolled every 4 ticks; a stroke drops out now and then
            int roll = (int) (age / 4.0F);
            Vector3f d = new Vector3f(this.b).sub(this.a).normalize();
            Vector3f sideV = Math.abs(d.z) < 0.9F ? d.cross(0.0F, 0.0F, 1.0F, new Vector3f()) : d.cross(1.0F, 0.0F, 0.0F, new Vector3f());
            sideV.normalize();
            Vector3f other = d.cross(sideV, new Vector3f());
            Vector3f[] pts = new Vector3f[5];
            pts[0] = this.a;
            pts[4] = this.b;
            for (int k = 1; k <= 3; k++) {
                float sign = k % 2 == 1 ? 1.0F : -1.0F;
                float u = sign * (0.8F + 0.9F * rnd(this.seed, roll, k, 1));
                float v = (rnd(this.seed, roll, k, 2) - 0.5F) * 2.0F;
                float t = (k + (rnd(this.seed, roll, k, 3) - 0.5F) * 0.4F) / 4.0F;
                pts[k] = new Vector3f(this.b).sub(this.a).mul(t).add(this.a)
                    .add(new Vector3f(sideV).mul(u)).add(new Vector3f(other).mul(v));
            }
            for (int k = 0; k < 4; k++) {
                if (hash(this.seed, roll, k, 9) % 4 == 1) {
                    continue;
                }
                strip(pose, buf, pts[k], pts[k + 1], 1.5F, 18.0F, 21.0F, k * 1.0F, s -> 1.0F);
            }
        }

        /**
         * A camera-facing strip from p to q (model px), {@code halfPx} wide each side, using sheet columns u0..u1. It is
         * cut where the sheet's rows fall, so the pattern scrolls smoothly while staying one model px per texel.
         */
        void strip(PoseStack.Pose pose, VertexConsumer buf, Vector3f p, Vector3f q, float halfPx, float u0, float u1,
                   float scroll, Alpha alpha) {
            float len = p.distance(q);
            if (len < 1.0E-3F) {
                return;
            }
            Vector3f wp = cam(p), wq = cam(q);
            Vector3f mid = new Vector3f(wp).add(wq).mul(0.5F);
            Vector3f dir = new Vector3f(wq).sub(wp);
            Vector3f side = dir.cross(mid, new Vector3f());
            if (side.lengthSquared() < 1.0E-12F) {
                return;
            }
            float pxWorld = this.toCam.transformDirection(new Vector3f(1.0F / 16.0F, 0.0F, 0.0F)).length();
            side.normalize(halfPx * pxWorld);
            float uA = u0 / SHEET_W, uB = u1 / SHEET_W;
            int n0 = Mth.floor(-scroll), n1 = Mth.ceil(len - scroll);
            Vector3f a = new Vector3f(), b = new Vector3f();
            for (int n = n0; n <= n1; n++) {
                float s0 = Math.max(0.0F, n + scroll), s1 = Math.min(len, n + 1 + scroll);
                if (s1 <= s0) {
                    continue;
                }
                float m = (s0 + s1) * 0.5F;
                float fade = Math.min(1.0F, Math.min(m / END_FADE, (len - m) / END_FADE));
                int al = Mth.clamp((int) (255.0F * fade * alpha.at(m)), 0, 255);
                if (al <= 0) {
                    continue;
                }
                int row = Math.floorMod(n, (int) SHEET_H);
                float v0 = (row + (s0 - (n + scroll))) / SHEET_H, v1 = (row + (s1 - (n + scroll))) / SHEET_H;
                wp.lerp(wq, s0 / len, a);
                new Vector3f(wp).lerp(wq, s1 / len, b);
                vertex(pose, buf, a.x - side.x, a.y - side.y, a.z - side.z, uA, v0, al);
                vertex(pose, buf, a.x + side.x, a.y + side.y, a.z + side.z, uB, v0, al);
                vertex(pose, buf, b.x + side.x, b.y + side.y, b.z + side.z, uB, v1, al);
                vertex(pose, buf, b.x - side.x, b.y - side.y, b.z - side.z, uA, v1, al);
            }
        }

        Vector3f cam(Vector3f modelPx) {
            return this.toCam.transformPosition(new Vector3f(modelPx).div(16.0F));
        }
    }

    @FunctionalInterface
    private interface Alpha {
        float at(float s);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buf, float x, float y, float z, float u, float v, int alpha) {
        buf.addVertex(pose, x, y, z).setColor(255, 255, 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
