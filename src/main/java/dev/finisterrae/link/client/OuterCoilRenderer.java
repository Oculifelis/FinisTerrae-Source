package dev.finisterrae.link.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.link.OuterCoil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import dev.finisterrae.port.client.SubmitNodeCollector;
import dev.finisterrae.port.client.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import dev.finisterrae.port.client.EntityRenderState;
import net.minecraft.client.renderer.RenderType;
import dev.finisterrae.port.client.RenderTypes;
import dev.finisterrae.port.client.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws the Outer Coil: a face ring with teeth around a dark maw, then fourteen bone rings that follow the head's exact
 * swim line, each holding one eye that turns to the nearest player. Between the rings hangs the miasma shroud: soft
 * see-through lumps of violet haze kept clear of the eyes, small stars inside, wisps rising off the back and a tail that
 * frays into loose haze. Particles add drifting dust and rising wisps. The haze colour, thickness, pulse and drift, the
 * ring spacing and the particle counts come from {@link CoilFx}. Angry, the eyes and core burn hot orange.
 * <p>
 * Every piece is a textured box emitted as custom geometry, so the body bends along any path without a skeleton.
 * Texture layout (64x64, 16 px tiles): row 0 bone, dark bone, maw, eye lid; row 1 eye, haze, tooth, core; row 2 gum, tooth tip, star.
 */
public class OuterCoilRenderer extends EntityRenderer<OuterCoil, OuterCoilRenderer.State> {
    public static final int SEGMENTS = 15;
    private static final ResourceLocation TEX = FinisTerrae.id("textures/entity/outer_coil/outer_coil.png");
    private static final ResourceLocation GLOW = FinisTerrae.id("textures/entity/outer_coil/outer_coil_glow.png");
    private static final ResourceLocation GLOW_HOT = FinisTerrae.id("textures/entity/outer_coil/outer_coil_glow_hot.png");
    private static final RenderType SOLID = RenderTypes.entityCutout(TEX);
    private static final RenderType HAZE = RenderTypes.entityTranslucent(TEX);
    private static final RenderType SHINE = RenderTypes.eyes(GLOW);
    private static final RenderType SHINE_HOT = RenderTypes.eyes(GLOW_HOT);

    private static final int BONE = 0, BONE_D = 1, MAW = 2, LID = 3, EYE = 4, HAZE_T = 5, TOOTH = 6, CORE = 7, GUM = 8, TIP = 9, STAR = 10;

    public OuterCoilRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0F;
    }

    public static class State extends EntityRenderState {
        public final Vector3f[] pos = new Vector3f[SEGMENTS];
        public final Vector3f[] dir = new Vector3f[SEGMENTS];
        public Vector3f viewer;
        public boolean angry;
        public boolean hurt;
        public float spin;

        public State() {
            for (int i = 0; i < SEGMENTS; i++) {
                this.pos[i] = new Vector3f();
                this.dir[i] = new Vector3f(0, 0, 1);
            }
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(OuterCoil e) {
        return e.getBoundingBox().inflate(52.0);
    }

    @Override
    public void extractRenderState(OuterCoil e, State s, float pt) {
        super.extractRenderState(e, s, pt);
        s.angry = e.angry();
        s.hurt = e.hurtTime > 0;
        float h = e.getBbHeight() * 0.5F;
        Vec3 head = new Vec3(s.x, s.y + h, s.z);
        e.path.record(head, e.getYRot());
        Vec3[] p = new Vec3[SEGMENTS];
        Vec3[] d = new Vec3[SEGMENTS];
        double spacing = CoilFx.spacing * CoilFx.scale;
        e.path.sample(head, spacing, p, d);
        if (e.fxTick != e.tickCount) {
            // once a tick: the rings spin up on a big move and wind down while coasting; the slink wave runs faster with speed
            float speed = (float) Math.sqrt(Mth.square(e.getX() - e.xo) + Mth.square(e.getY() - e.yo) + Mth.square(e.getZ() - e.zo));
            e.spinRate += (CoilFx.targetSpin(speed) - e.spinRate) * CoilFx.spinEase;
            e.spinO = e.spin;
            e.spin += e.spinRate;
            e.slinkO = e.slink;
            e.slink += CoilFx.slinkStep(speed);
        }
        s.spin = Mth.lerp(pt, e.spinO, e.spin);
        slink(p, Mth.lerp(pt, e.slinkO, e.slink));
        for (int i = 0; i < SEGMENTS; i++) {
            s.pos[i].set((float) (p[i].x - s.x), (float) (p[i].y - s.y), (float) (p[i].z - s.z));
            Vec3 f = i == 0 ? d[0] : p[i - 1].subtract(p[i]);
            f = f.lengthSqr() < 1.0E-6 ? d[i] : f.normalize();
            s.dir[i].set((float) f.x, (float) f.y, (float) f.z);
        }
        Player me = Minecraft.getInstance().player;
        s.viewer = me == null ? null : new Vector3f((float) (me.getEyePosition(pt).x - s.x), (float) (me.getEyePosition(pt).y - s.y),
            (float) (me.getEyePosition(pt).z - s.z));
        if (e.fxTick != e.tickCount) {
            e.fxTick = e.tickCount;
            shed(e.level(), e.getRandom(), p, s.angry);
        }
    }

    /**
     * Bends the body into a travelling S-wave so it slinks through the air like a worm. The face stays on the head; the
     * swing grows over the first rings and is widest toward the tail. Sideways mostly, with a little rise and fall.
     */
    private static void slink(Vec3[] p, float phase) {
        float amp = CoilFx.slinkAmplitude * CoilFx.scale;
        if (amp <= 0.0F) {
            return;
        }
        float k = (float) (Math.PI * 2.0 / Math.max(1.0F, CoilFx.slinkWavelength));
        Vec3[] base = p.clone();
        for (int i = 1; i < SEGMENTS; i++) {
            Vec3 f = base[i - 1].subtract(base[i]);
            if (f.lengthSqr() < 1.0E-6) {
                continue;
            }
            f = f.normalize();
            Vec3 side = Math.abs(f.y) > 0.97 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).cross(f).normalize();
            Vec3 up = f.cross(side);
            float t = i / (float) (SEGMENTS - 1);
            float w = Math.min(1.0F, i / 3.0F) * (0.7F + 0.5F * t);
            float a = phase - i * k;
            p[i] = base[i].add(side.scale(amp * w * Mth.sin(a))).add(up.scale(amp * 0.3F * w * Mth.cos(a)));
        }
    }

    /** Miasma dust drifting off the shroud, wisps rising from the back, and now and then a star. */
    private static void shed(Level level, RandomSource r, Vec3[] p, boolean angry) {
        float want = CoilFx.particlesPerTick;
        int n = (int) want + (r.nextFloat() < want - (int) want ? 1 : 0);
        int color = angry ? CoilFx.hazeColorAngry : CoilFx.particleColor;
        for (int k = 0; k < n; k++) {
            int i = 1 + r.nextInt(SEGMENTS - 1);
            float t = i / (float) (SEGMENTS - 1);
            double rad = (2.0 - 1.3 * t) * CoilFx.scale;
            Vec3 c = p[i - 1].lerp(p[i], r.nextDouble());
            double a = r.nextDouble() * Math.PI * 2.0, dist = rad * (0.5 + 0.6 * r.nextDouble()) * (t > 0.8F ? 1.6 : 1.0);
            Vec3 at = c.add(Math.cos(a) * dist, Math.sin(a) * dist, Math.sin(a * 1.7) * dist * 0.5);
            level.addParticle(new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(color).toVector3f(), CoilFx.particleSize), at.x, at.y, at.z, 0.0, 0.01, 0.0);
        }
        if (r.nextFloat() < CoilFx.wispChance) {
            int i = 3 * (1 + r.nextInt((SEGMENTS - 1) / 3));
            float t = i / (float) (SEGMENTS - 1);
            Vec3 at = p[Math.min(i, SEGMENTS - 1)].add(0.0, (2.0 - 1.3 * t) * CoilFx.scale, 0.0);
            level.addParticle(ParticleTypes.REVERSE_PORTAL, at.x + r.nextGaussian() * 0.4, at.y, at.z + r.nextGaussian() * 0.4, 0.0, 0.04, 0.0);
        }
        if (r.nextFloat() < CoilFx.starChance) {
            int i = 1 + r.nextInt(SEGMENTS - 1);
            Vec3 at = p[i].add(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
            level.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, 0.0, 0.0, 0.0);
        }
    }

    private record Box(Matrix4f m, int side, int front, int argb, boolean frontOnly) {}

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        List<Box> solid = new ArrayList<>(), haze = new ArrayList<>(), shine = new ArrayList<>();
        float age = s.ageInTicks;
        float sc = CoilFx.scale;
        float gap = CoilFx.spacing * sc;
        for (int i = 0; i < SEGMENTS; i++) {
            float t = i / (float) (SEGMENTS - 1);
            Matrix4f base = frame(s.pos[i], s.dir[i]).scale(sc);
            if (i == 0) {
                face(base, s, age, solid, shine);
                continue;
            }
            float tilt = 0.18F * Mth.sin(1.7F * i), turn = 0.14F * Mth.cos(1.3F * i);
            Matrix4f ring = new Matrix4f(base).rotateX(tilt).rotateY(turn).rotateZ(s.spin * (i % 2 == 0 ? 1 : -1) + i * 0.4F);
            float r = 2.5F - 1.6F * t, th = 0.5F - 0.25F * t;
            ring(ring, r, th, 14, i % 2 == 0 ? BONE : BONE_D, i % 2 == 0 ? BONE_D : BONE, solid);
            eye(base, s, i, Math.min(1.05F, 1.2F - 0.6F * t), solid, shine);
            shroud(s, i, t, sc, gap, age, haze, shine);
        }
        int light = lit(s.lightCoords);
        int overlay = OverlayTexture.pack(0.0F, s.hurt);
        submitBoxes(out, pose, SOLID, solid, light, overlay);
        submitBoxes(out, pose, HAZE, haze, light, OverlayTexture.NO_OVERLAY);
        submitBoxes(out, pose, s.angry ? SHINE_HOT : SHINE, shine, 0xF000F0, OverlayTexture.NO_OVERLAY);
        super.submit(s, pose, out, camera);
    }

    /**
     * The face, built like a lamprey's mouth. A heavy outer ring with a lip of sixteen hooked fangs that jut forward and
     * curl in, long and short in turn; four great jaw fangs at the corners that gape and close; a smaller inner ring set
     * back with a second row of twelve teeth; a third row of needles deep in the throat; then the dark maw and the core.
     * The outer lip turns with the spin, the inner rows grind the other way.
     */
    private static void face(Matrix4f base, State s, float age, List<Box> solid, List<Box> shine) {
        float r = 3.0F, ts = CoilFx.teethScale;
        float spin = s.spin;
        Matrix4f outer = new Matrix4f(base).rotateZ(spin * 0.5F);
        Matrix4f inner = new Matrix4f(base).translate(0, 0, -0.7F).rotateZ(-spin * 0.8F + 0.2F);
        ring(outer, r, 0.8F, 16, BONE, BONE_D, solid);
        ring(inner, 0.72F * r, 0.55F, 12, BONE_D, BONE, solid);
        solid.add(new Box(new Matrix4f(base).translate(0, 0, -1.25F).scale(1.6F * r, 1.6F * r, 0.2F), MAW, MAW, -1, false));
        for (int k = 0; k < 16; k++) {
            boolean big = k % 2 == 0;
            float a = (float) (Math.PI * 2.0 * k / 16.0) + 0.1F;
            fang(new Matrix4f(outer).rotateZ(a).translate(0, 0.86F * r, 0.3F).rotateX(-0.5F),
                (big ? 0.62F : 0.42F) * r * ts, (big ? 0.34F : 0.26F) * ts, 0.65F, solid);
        }
        float gape = (s.angry ? 0.25F : 0.12F) * Mth.sin(age * (s.angry ? 0.25F : 0.08F));
        for (int k = 0; k < 4; k++) {
            float a = (float) (Math.PI * 0.25 + Math.PI * 0.5 * k);
            fang(new Matrix4f(base).rotateZ(a).translate(0, 1.04F * r, 0.4F).rotateX(-0.95F - gape),
                1.05F * r * ts, 0.5F * ts, 0.95F, solid);
        }
        for (int k = 0; k < 12; k++) {
            float a = (float) (Math.PI * 2.0 * (k + 0.5) / 12.0);
            fang(new Matrix4f(inner).rotateZ(a).translate(0, 0.66F * r, 0.1F).rotateX(0.2F),
                (k % 3 == 0 ? 0.46F : 0.36F) * r * ts, 0.26F * ts, 0.45F, solid);
        }
        Matrix4f throat = new Matrix4f(base).translate(0, 0, -1.0F).rotateZ(spin * 1.3F);
        for (int k = 0; k < 14; k++) {
            float a = (float) (Math.PI * 2.0 * k / 14.0);
            fang(new Matrix4f(throat).rotateZ(a).translate(0, 0.46F * r, 0).rotateX(0.45F), 0.3F * r * ts, 0.16F * ts, 0.3F, solid);
        }
        float pulse = 0.85F + 0.15F * Mth.sin(age * 0.12F);
        shine.add(new Box(new Matrix4f(base).translate(0, 0, -1.05F).rotateZ(age * 0.02F).scale(1.1F * pulse), CORE, CORE, -1, false));
    }

    /**
     * One fang pointing down local -Y from m: a gum collar, a thick root, then a thinner tip bent by bend radians and turned
     * on edge so it reads sharp. Tapers from angled boxes, never stair steps.
     */
    private static void fang(Matrix4f m, float len, float w, float bend, List<Box> out) {
        out.add(new Box(new Matrix4f(m).translate(0, -len * 0.04F, 0).scale(w * 1.35F, len * 0.12F, w * 1.35F), GUM, GUM, -1, false));
        out.add(new Box(new Matrix4f(m).translate(0, -len * 0.3F, 0).rotateY(0.785F).scale(w, len * 0.6F, w), TOOTH, TOOTH, -1, false));
        out.add(new Box(new Matrix4f(m).translate(0, -len * 0.58F, 0).rotateX(bend).translate(0, -len * 0.22F, 0).rotateY(0.785F)
            .scale(w * 0.55F, len * 0.46F, w * 0.55F), TIP, TIP, -1, false));
    }

    /** A ring of n bone rods of radius r and thickness th; every third rod uses the accent tile. */
    private static void ring(Matrix4f m, float r, float th, int n, int tile, int accent, List<Box> out) {
        float len = 2.0F * r * (float) Math.tan(Math.PI / n) + th * 0.35F;
        for (int k = 0; k < n; k++) {
            float a = (float) (Math.PI * 2.0 * k / n);
            out.add(new Box(new Matrix4f(m).rotateZ(a).translate(0, r, 0).scale(len, th, th), k % 3 == 2 ? accent : tile, k % 3 == 2 ? accent : tile, -1, false));
        }
    }

    /** One lidded eye in the ring's middle, turned toward the viewer. Its iris also goes in the glow pass. */
    private static void eye(Matrix4f base, State s, int i, float size, List<Box> solid, List<Box> shine) {
        Vector3f at = s.pos[i];
        Vector3f look = s.viewer == null ? new Vector3f(s.dir[i]) : new Vector3f(s.viewer).sub(at);
        if (look.lengthSquared() < 1.0E-4F) {
            look.set(s.dir[i]);
        }
        Matrix4f m = frame(at, look.normalize()).scale(CoilFx.scale).scale(size * 0.9F, size * 0.9F, size * 0.75F);
        solid.add(new Box(m, LID, EYE, -1, false));
        shine.add(new Box(new Matrix4f(m).scale(1.02F), EYE, EYE, -1, true));
    }

    /**
     * The shroud between ring i-1 and ring i: thick lumps of haze around the axis but clear of the eyes, a star in most gaps,
     * a rising wisp off every third segment, and toward the tail fewer lumps drifting farther out.
     */
    private static void shroud(State s, int i, float t, float sc, float gap, float age, List<Box> haze, List<Box> shine) {
        float rad = 2.0F - 1.3F * t;
        boolean tail = t > 0.8F;
        int count = Math.max(1, Math.round((tail ? 3 : 6) * CoilFx.hazeDensity));
        int rgb = s.angry ? CoilFx.hazeColorAngry : CoilFx.hazeColor;
        float pulse = 1.0F + CoilFx.hazePulse * Mth.sin(age * CoilFx.hazePulseSpeed + i * 0.9F);
        int alpha = Mth.clamp((int) (255 * CoilFx.hazeAlpha * pulse), 0, 255);
        for (float j : new float[] {1.0F / 3.0F, 2.0F / 3.0F}) {
            Vector3f c = new Vector3f(s.pos[i - 1]).lerp(s.pos[i], j);
            Vector3f d = new Vector3f(s.dir[i - 1]).lerp(s.dir[i], j);
            if (d.lengthSquared() < 1.0E-4F) {
                d.set(s.dir[i]);
            }
            Matrix4f base = frame(c, d.normalize()).scale(sc);
            for (int k = 0; k < count; k++) {
                float h1 = hash(i, k, j, 1), h2 = hash(i, k, j, 2), h3 = hash(i, k, j, 3);
                float a = (float) (Math.PI * 2.0 * k / count) + h1 * 1.2F + age * 0.002F;
                float dist = (0.55F + 0.45F * h2) * rad + (tail ? 0.5F + 1.3F * h3 : 0.0F);
                float size = (0.5F + 0.3F * h3) * rad * (tail ? 0.8F : 1.0F);
                float bob = Mth.sin(age * 0.05F + h1 * 6.28F) * CoilFx.hazeDrift;
                haze.add(new Box(new Matrix4f(base).rotateZ(a).translate(0, dist, bob).rotateXYZ(h1 * 3, h2 * 3, h3 * 3)
                    .scale(size, size, size * Math.min(1.0F, gap / 3.1F) * 0.8F), HAZE_T, HAZE_T, (alpha << 24) | rgb, false));
            }
            if (hash(i, 9, j, 4) < 0.7F) {
                float a = hash(i, 9, j, 5) * 6.28F, dist = rad * (0.6F + 0.3F * hash(i, 9, j, 6));
                float tw = 0.1F + 0.06F * Mth.sin(age * 0.3F + a * 4.0F);
                shine.add(new Box(new Matrix4f(base).rotateZ(a).translate(0, dist, 0).rotateZ(0.785F).scale(tw), STAR, STAR, -1, false));
            }
        }
        if (i % 3 == 0) {
            // a wisp: six puffs rising off the back and trailing, shrinking and fading as they climb
            Matrix4f up = new Matrix4f().translate(s.pos[i]);
            Vector3f back = new Vector3f(s.dir[i]).negate();
            float rise = (age * 0.02F + i * 0.37F) % 1.0F;
            for (int m = 0; m < 6; m++) {
                float u = m + rise;
                float size = 0.75F * sc * (1.0F - u / 7.0F);
                int a = Mth.clamp((int) (255 * CoilFx.hazeAlpha * (1.0F - u / 6.5F)), 0, 255);
                haze.add(new Box(new Matrix4f(up).translate(back.x * u * 0.5F * sc, rad * sc + u * 0.65F * sc, back.z * u * 0.5F * sc)
                    .rotateY(u * 0.7F).scale(size), HAZE_T, HAZE_T, (a << 24) | rgb, false));
            }
        }
    }

    private static float hash(int i, int k, float j, int salt) {
        int h = i * 73856093 ^ k * 19349663 ^ Float.floatToIntBits(j) * 83492791 ^ salt * 2654435;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    /** A frame at p whose +Z is f, +Y as close to world up as it can be. */
    private static Matrix4f frame(Vector3f p, Vector3f f) {
        Vector3f z = new Vector3f(f).normalize();
        Vector3f up = Math.abs(z.y) > 0.97F ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Vector3f x = new Vector3f(up).cross(z).normalize();
        Vector3f y = new Vector3f(z).cross(x);
        return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1);
    }

    private static int lit(int coords) {
        int block = (coords & 0xFFFF) >> 4;
        return (Math.max(6, block) << 4) | (coords & 0xFFFF0000);
    }

    private static final float[][] CORNERS = {
        // +Z front, -Z back, +X, -X, +Y, -Y; each four corners counter-clockwise seen from outside
        {-1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1},
        {1, -1, -1, -1, -1, -1, -1, 1, -1, 1, 1, -1},
        {1, -1, 1, 1, -1, -1, 1, 1, -1, 1, 1, 1},
        {-1, -1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1},
        {-1, 1, 1, 1, 1, 1, 1, 1, -1, -1, 1, -1},
        {-1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1}};
    private static final float[][] NORMALS = {{0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}};

    private static void submitBoxes(SubmitNodeCollector out, PoseStack pose, RenderType type, List<Box> boxes, int light, int overlay) {
        if (boxes.isEmpty()) {
            return;
        }
        out.submitCustomGeometry(pose, type, (p, b) -> {
            Vector3f v = new Vector3f(), n = new Vector3f();
            for (Box box : boxes) {
                for (int f = 0; f < (box.frontOnly ? 1 : 6); f++) {
                    int tile = f == 0 ? box.front : box.side;
                    float u0 = (tile % 4) * 0.25F, v0 = (tile / 4) * 0.25F;
                    float[] c = CORNERS[f];
                    box.m.transformDirection(n.set(NORMALS[f][0], NORMALS[f][1], NORMALS[f][2])).normalize();
                    for (int q = 0; q < 4; q++) {
                        box.m.transformPosition(v.set(c[q * 3] * 0.5F, c[q * 3 + 1] * 0.5F, c[q * 3 + 2] * 0.5F));
                        float u = u0 + (q == 1 || q == 2 ? 0.25F : 0.0F) - (q == 1 || q == 2 ? 0.004F : -0.004F);
                        float w = v0 + (q < 2 ? 0.25F : 0.0F) - (q < 2 ? 0.004F : -0.004F);
                        vertex(b, p, v, u, w, box.argb, overlay, light, n);
                    }
                }
            }
        });
    }

    private static void vertex(VertexConsumer b, PoseStack.Pose p, Vector3f v, float u, float w, int argb, int overlay, int light, Vector3f n) {
        b.vertex(p.pose(), v.x, v.y, v.z).color((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, argb >>> 24).uv(u, w).overlayCoords(overlay).uv2(light).normal(p.normal(), n.x, n.y, n.z).endVertex();
    }
}
