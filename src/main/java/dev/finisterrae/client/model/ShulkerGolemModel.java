package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.ShulkerGolemState;
import dev.finisterrae.entity.ShulkerGolem;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ShulkerGolemModel extends EntityModel<ShulkerGolemState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("shulker_golem"), "main");
    public static final int TEX_W = 512, TEX_H = 256;

    static final float BODY_Y = 122.0F;
    /** angle from the front (deg), knee (r, y), joint (r, y), tip r, spike width */
    static final float[][] LEGS = {
        {38, 40, 156, 78, 74, 58, 7},
        {72, 46, 162, 92, 70, 70, 8},
        {108, 46, 162, 92, 70, 70, 8},
        {142, 40, 156, 78, 74, 58, 7},
    };
    static final float HIP_R = 13.0F, HIP_Y = BODY_Y + 4.0F;
    static final float[] SPIKE_STEPS = {0.0F, 0.3F, 0.55F, 0.8F, 1.0F};

    private final ModelPart body;
    private final ModelPart lowerShell;
    private final ModelPart[] legs = new ModelPart[8];
    private final float[] legYaw = new float[8];
    private final ModelPart armLeft, armRight;

    public ShulkerGolemModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.lowerShell = this.body.getChild("lower_shell");
        this.armLeft = this.body.getChild("arm_left");
        this.armRight = this.body.getChild("arm_right");
        for (int i = 0; i < 8; i++) {
            this.legs[i] = root.getChild("leg" + i);
            this.legYaw[i] = this.legs[i].yRot;
        }
    }

    /** Hands out texture space shelf by shelf; mirrored legs reuse the same spots. */
    private static final class Uv {
        int x, y, row;

        int[] take(int w, int h, int d) {
            int uw = 2 * (w + d), uh = h + d;
            if (this.x + uw > TEX_W) {
                this.x = 0;
                this.y += this.row;
                this.row = 0;
            }
            int[] at = {this.x, this.y};
            this.x += uw;
            this.row = Math.max(this.row, uh);
            return at;
        }
    }

    /** A box from a to b in the parent's frame (y down), square in section, as a child part pivoting at a. */
    private static void rod(PartDefinition parent, String name, float[] a, float[] b, int w, int[] uv) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float h = Mth.sqrt(dx * dx + dz * dz);
        int len = len(a, b);
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(uv[0], uv[1]).addBox(-w / 2.0F, 0.0F, -w / 2.0F, w, len, w),
            PartPose.offsetAndRotation(a[0], a[1], a[2], (float) Mth.atan2(h, dy), (float) Mth.atan2(dx, dz), 0.0F));
    }

    /** a rod's box length: the a-to-b distance, rounded; UV spots are reserved with the same number */
    static int len(float[] a, float[] b) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        return Math.max(1, Math.round(Mth.sqrt(dx * dx + dy * dy + dz * dz)));
    }

    private static float[] p(float x, float yUp, float z) {
        return new float[] {x, HIP_Y - yUp, z};
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        Uv uv = new Uv();

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(uv.take(32, 16, 32)[0], uv.y).addBox(-16, -16, -16, 32, 16, 32)
                .texOffs(uv.take(34, 3, 34)[0], uv.y).addBox(-17, -15, -17, 34, 3, 34),
            PartPose.offset(0, 24 - BODY_Y, 0));
        int[] c = uv.take(10, 8, 10);
        body.addOrReplaceChild("core", CubeListBuilder.create().texOffs(c[0], c[1]).addBox(-5, -4, -19, 10, 8, 10), PartPose.ZERO);
        int[] ci = uv.take(16, 14, 16);
        body.addOrReplaceChild("core_inner", CubeListBuilder.create().texOffs(ci[0], ci[1]).addBox(-8, -2, -8, 16, 14, 16), PartPose.ZERO);
        int[] ls = uv.take(30, 12, 30);
        body.addOrReplaceChild("lower_shell", CubeListBuilder.create().texOffs(ls[0], ls[1]).addBox(-15, 0, -15, 30, 12, 30), PartPose.ZERO);

        // uv spots per leg type: 0 = front/back legs, 1 = middle legs
        int[][][] legUv = new int[2][][];
        for (int type = 0; type < 2; type++) {
            float[] L = LEGS[type];
            int w = (int) L[6];
            float[] hip = p(0, HIP_Y, 0), knee = p(0, L[2], -(L[1] - HIP_R)), joint = p(0, L[4], -(L[3] - HIP_R)), tip = p(0, 0, -(L[5] - HIP_R));
            int[] sl = new int[4];
            for (int k = 0; k < 4; k++) {
                sl[k] = len(lerp(joint, tip, SPIKE_STEPS[k]), lerp(joint, tip, SPIKE_STEPS[k + 1]));
            }
            int w1 = w * 78 / 100, w2 = Math.max(1, w * 55 / 100);
            legUv[type] = new int[][] {
                uv.take(4, len(hip, knee), 4), uv.take(3, len(knee, joint), 3), uv.take(5, 5, 5), uv.take(6, 6, 6),
                uv.take(w, sl[0], w), uv.take(w1, sl[1], w1), uv.take(w2, sl[2], w2), uv.take(2, sl[3], 2),
            };
        }
        for (int side = 0; side < 2; side++) {
            float sgn = side == 0 ? 1.0F : -1.0F;
            for (int i = 0; i < 4; i++) {
                float[] L = LEGS[i];
                double th = Math.toRadians(L[0]);
                int[][] u = legUv[i == 1 || i == 2 ? 1 : 0];
                // leg frame: pivot at the hip, outward along -z
                PartDefinition leg = root.addOrReplaceChild("leg" + (side * 4 + i), CubeListBuilder.create(),
                    PartPose.offsetAndRotation((float) (sgn * HIP_R * Math.sin(th)), 24 - HIP_Y, (float) (-HIP_R * Math.cos(th)),
                        0.0F, (float) Math.atan2(-sgn * Math.sin(th), Math.cos(th)), 0.0F));
                float[] hip = p(0, HIP_Y, 0);
                float[] knee = p(0, L[2], -(L[1] - HIP_R));
                float[] joint = p(0, L[4], -(L[3] - HIP_R));
                float[] tip = p(0, 0, -(L[5] - HIP_R));
                rod(leg, "upper", hip, knee, 4, u[0]);
                rod(leg, "lower", knee, joint, 3, u[1]);
                leg.addOrReplaceChild("knee", CubeListBuilder.create().texOffs(u[2][0], u[2][1]).addBox(-2.5F, -2.5F, -2.5F, 5, 5, 5),
                    PartPose.offset(knee[0], knee[1], knee[2]));
                leg.addOrReplaceChild("joint", CubeListBuilder.create().texOffs(u[3][0], u[3][1]).addBox(-3, -3, -3, 6, 6, 6),
                    PartPose.offset(joint[0], joint[1], joint[2]));
                spike(leg, joint, tip, (int) L[6], u);
            }
        }
        // phase 2 arm spikes: limb out of the front of the shell, then a spike down and forward
        float[] armA = {0, 0, 0}, armJ = {5, 16, -16}, armT = {-4, 66, -30};
        // the arm spike tapers to a point in four pieces like a leg spike; the elbow uses the leg joint's glowing box
        int[][] armUv = new int[8][];
        armUv[0] = uv.take(4, len(armA, armJ), 4);
        armUv[3] = legUv[0][3];
        int[] aw = {6, 6 * 78 / 100, 6 * 55 / 100, 2};
        for (int k = 0; k < 4; k++) {
            armUv[4 + k] = uv.take(aw[k], len(lerp(armJ, armT, SPIKE_STEPS[k]), lerp(armJ, armT, SPIKE_STEPS[k + 1])), aw[k]);
        }
        for (int side = 0; side < 2; side++) {
            float sgn = side == 0 ? 1.0F : -1.0F;
            PartDefinition arm = body.addOrReplaceChild(side == 0 ? "arm_right" : "arm_left", CubeListBuilder.create(),
                PartPose.offset(sgn * 9, 4, -14));
            float[] a = armA, j = {sgn * armJ[0], armJ[1], armJ[2]}, t = {sgn * armT[0], armT[1], armT[2]};
            rod(arm, "limb", a, j, 4, armUv[0]);
            arm.addOrReplaceChild("elbow", CubeListBuilder.create().texOffs(armUv[3][0], armUv[3][1]).addBox(-3, -3, -3, 6, 6, 6),
                PartPose.offset(j[0], j[1], j[2]));
            spike(arm, j, t, 6, armUv);
        }
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }

    /** Four boxes along the joint-to-tip line, each narrower than the last. */
    private static void spike(PartDefinition leg, float[] j, float[] t, int w, int[][] u) {
        int[] widths = {w, w * 78 / 100, w * 55 / 100, 2};
        for (int k = 0; k < 4; k++) {
            float[] a = lerp(j, t, SPIKE_STEPS[k]), b = lerp(j, t, SPIKE_STEPS[k + 1]);
            rod(leg, "spike" + k, a, b, Math.max(1, widths[k]), u[4 + k]);
        }
    }

    private static float[] lerp(float[] a, float[] b, float f) {
        return new float[] {a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f};
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    public void setupAnim(ShulkerGolemState s) {
        super.setupAnim(s);
        // walk: two alternating groups of four legs, each swinging about its hip
        float pos = s.walkAnimationPos, speed = Mth.clamp(s.walkAnimationSpeed, 0.0F, 1.0F);
        for (int i = 0; i < 8; i++) {
            int group = (i % 2) ^ (i / 4);
            float ph = pos * 0.5F + group * Mth.PI;
            this.legs[i].yRot = this.legYaw[i] + Mth.sin(ph) * 0.22F * speed;
            this.legs[i].xRot = Math.max(0.0F, Mth.cos(ph)) * -0.18F * speed;
        }
        this.body.y += Mth.sin(s.ageInTicks * 0.06F) * 1.0F + Mth.abs(Mth.sin(pos * 0.5F)) * -1.5F * speed;

        float len = Math.max(1.0F, s.stateLength), t = s.stateTime;
        if (s.state == ShulkerGolem.STAB) {
            ModelPart leg = this.legs[Mth.clamp(s.stabLeg, 0, 7)];
            // wind-up lifts the spike outward and up, then it drives down past where it stood
            float lift = t < len ? ease(t / len) : 1.0F - ease((t - len) / 3.0F);
            leg.xRot = -0.95F * lift + (t >= len ? 0.12F * (1.0F - ease((t - len - 3.0F) / 9.0F)) : 0.0F);
        }
        this.armLeft.visible = this.armRight.visible = s.arms;
        if (s.arms) {
            float swing = 0.0F;
            if (s.state == ShulkerGolem.THRUST) {
                swing = t < len ? -0.7F * ease(t / len) : -0.7F + 1.1F * ease((t - len) / 3.0F) - 0.4F * ease((t - len - 3.0F) / 9.0F);
            }
            this.armLeft.xRot = this.armRight.xRot = swing + Mth.sin(s.ageInTicks * 0.08F) * 0.04F;
        }
        // lower shell: falls to the floor on the drop, stays down through the beam, lifts back on recovery
        float down = BODY_Y - 12.0F;
        float drop = switch (s.state) {
            case ShulkerGolem.DROP -> ease(t / len);
            case ShulkerGolem.CHARGE, ShulkerGolem.SWEEP, ShulkerGolem.EXPOSED -> 1.0F;
            case ShulkerGolem.RECOVER -> 1.0F - ease(t / len);
            default -> 0.0F;
        };
        this.lowerShell.y += down * drop * drop;
        if (s.state == ShulkerGolem.CHARGE) {
            this.body.y += Mth.sin(s.ageInTicks * 1.7F) * 0.4F;
        }
    }
}
