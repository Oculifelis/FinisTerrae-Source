package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class MarrowMiteModel extends EntityModel<CritterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("marrow_mite"), "main");

    /** dip, contraction, tube length, foot reach, milliseconds to the next frame */
    private static final float[][] ATTACK = {
        {0, 0, 0, 5.5F, 400}, {0.5F, 0, 0, 6, 220}, {1, 0, 0, 6, 260}, {1, 0.5F, 1, 6, 90},
        {1, 1, 3, 6, 600}, {1, 0.5F, 1, 6, 180}, {0.5F, 0, 0, 6, 220}, {0, 0, 0, 5.5F, 300}};
    private static final float[][] IDLE = {{0, 400}, {0.5F, 250}, {1, 400}, {0.5F, 250}};
    private static final float A = 3.0F, B = 4.0F, R0 = 1.2F;

    private final ModelPart body, tube, sheath, ring0, ring1, head;
    private final ModelPart[][] legs = new ModelPart[6][3];

    public MarrowMiteModel(ModelPart root) {
        super(root);
        ModelPart r = root.getChild("root");
        this.body = r.getChild("body");
        this.tube = this.body.getChild("tube");
        this.sheath = this.body.getChild("sheath");
        this.ring0 = this.body.getChild("ring0");
        this.ring1 = this.body.getChild("ring1");
        this.head = this.body.getChild("head");
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 3; j++) {
                this.legs[i][j] = r.getChild("leg" + i + "_" + j);
            }
        }
    }

    @Override
    public void setupAnim(CritterState s) {
        super.setupAnim(s);
        float dip, con = 0, tubeLen = 0, rf = 5.5F;
        if (s.drill >= 0) {
            float total = 0;
            for (float[] f : ATTACK) {
                total += f[4];
            }
            float t = s.drill * total;
            int i = 0;
            while (i < ATTACK.length - 1 && t > ATTACK[i][4]) {
                t -= ATTACK[i][4];
                i++;
            }
            float[] a = ATTACK[i];
            float[] b = ATTACK[Math.min(i + 1, ATTACK.length - 1)];
            float k = i == ATTACK.length - 1 ? 0 : Mth.clamp(t / a[4], 0, 1);
            dip = Mth.lerp(k, a[0], b[0]);
            con = Mth.lerp(k, a[1], b[1]);
            tubeLen = Mth.lerp(k, a[2], b[2]);
            rf = Mth.lerp(k, a[3], b[3]);
        } else {
            float t = (s.ageInTicks * 50.0F) % 1300.0F;
            int i = 0;
            while (i < IDLE.length - 1 && t > IDLE[i][1]) {
                t -= IDLE[i][1];
                i++;
            }
            float k = Mth.clamp(t / IDLE[i][1], 0, 1);
            dip = Mth.lerp(k, IDLE[i][0], IDLE[(i + 1) % IDLE.length][0]);
        }

        this.body.y += dip;
        this.tube.visible = tubeLen > 0.01F;
        this.tube.yScale = Math.max(0.01F, tubeLen / 3.0F);
        this.sheath.yScale = (3.0F - 2.0F * con) / 3.0F;
        float rs = (2.0F + con) / 2.0F;
        this.ring0.xScale = this.ring0.zScale = rs;
        this.ring1.xScale = this.ring1.zScale = rs;
        this.ring1.y += 2.0F * con;
        this.head.y += 2.0F * con;

        // legs: hip on the baseplate, knee from the two-bone fit, foot on the ground
        float h0 = 1.5F - dip;
        float dx = rf - R0, dy = -h0;
        float d = Mth.sqrt(dx * dx + dy * dy);
        float knee = (float) (Mth.atan2(dy, dx) + Math.acos(Mth.clamp((A * A + d * d - B * B) / (2 * A * d), -1, 1)));
        float kr = R0 + A * Mth.cos(knee), kh = h0 + A * Mth.sin(knee);
        float walk = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        for (int i = 0; i < 6; i++) {
            float ang = Mth.PI / 6 + i * Mth.PI / 3 + Mth.sin(s.walkAnimationPos * 1.5F + (i % 2) * Mth.PI) * 0.25F * walk;
            float ca = Mth.cos(ang), sa = Mth.sin(ang);
            float[] p0 = {ca * R0, h0, sa * R0};
            float[] pk = {ca * kr, kh, sa * kr};
            float[] pf = {ca * rf, 0, sa * rf};
            float[] pm = {pk[0] + 0.75F * (pf[0] - pk[0]), pk[1] + 0.75F * (pf[1] - pk[1]), pk[2] + 0.75F * (pf[2] - pk[2])};
            rod(this.legs[i][0], p0, pk);
            rod(this.legs[i][1], pk, pm);
            rod(this.legs[i][2], pm, pf);
        }
    }

    /** Points a rod part (box along +z from its pivot) from a to b; points are (x, height, z) in pixels. */
    private static void rod(ModelPart part, float[] a, float[] b) {
        float dx = b[0] - a[0], dh = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dh * dh + dz * dz);
        part.x = a[0];
        part.y = -a[1];
        part.z = a[2];
        part.xRot = (float) Math.asin(Mth.clamp(dh / Math.max(1.0E-4F, len), -1, 1));
        part.yRot = (float) Mth.atan2(dx, dz);
        part.zRot = 0;
    }
}
