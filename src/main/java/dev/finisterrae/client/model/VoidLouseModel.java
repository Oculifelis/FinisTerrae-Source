package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.VoidLouseState;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class VoidLouseModel extends EntityModel<VoidLouseState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("void_louse"), "main");
    private static final int N = 7;
    private static final float CURL = (float) (2.0 * Math.PI / (N + 2));
    private static final float HEAD_TIP = 3.0F;
    /** drop in px at roll 0, 1/8 .. 1 (drop_table in the spec) */
    private static final float[] DROP = {0.0F, 0.201F, 0.277F, 0.393F, 0.669F, 0.944F, 1.426F, 2.31F, 3.641F};

    private final ModelPart[] seg = new ModelPart[N];
    private final ModelPart[][] legs = new ModelPart[6][2];
    private final ModelPart head, tail, feelerL, feelerR;

    public VoidLouseModel(ModelPart root) {
        super(root);
        this.seg[0] = root.getChild("root").getChild("seg0");
        for (int i = 1; i < N; i++) {
            this.seg[i] = this.seg[i - 1].getChild("seg" + i);
        }
        for (int i = 0; i < 6; i++) {
            this.legs[i][0] = this.seg[i].getChild("leg" + i + "l");
            this.legs[i][1] = this.seg[i].getChild("leg" + i + "r");
        }
        this.head = this.seg[0].getChild("head");
        this.feelerL = this.head.getChild("feeler_l");
        this.feelerR = this.head.getChild("feeler_r");
        this.tail = this.seg[N - 1].getChild("tail");
    }

    private static float drop(float k) {
        float f = Mth.clamp(k, 0.0F, 1.0F) * (DROP.length - 1);
        int i = Math.min((int) f, DROP.length - 2);
        return Mth.lerp(f - i, DROP[i], DROP[i + 1]);
    }

    @Override
    public void setupAnim(VoidLouseState s) {
        super.setupAnim(s);
        float k = s.roll;
        float a = CURL * k;
        this.seg[0].xRot += HEAD_TIP * a;
        for (int i = 1; i < N; i++) {
            this.seg[i].xRot -= a;
        }
        this.head.xRot += a;
        this.tail.xRot -= a;
        this.seg[0].y += drop(k);

        boolean legsOn = k < 0.5F;
        float p = s.walkAnimationPos * 1.8F;
        float amt = Math.min(1.0F, s.walkAnimationSpeed) * (1.0F - k);
        for (int i = 0; i < 6; i++) {
            for (int side = 0; side < 2; side++) {
                ModelPart leg = this.legs[i][side];
                leg.visible = legsOn;
                float sgn = side == 0 ? 1.0F : -1.0F;
                // tripod gait: even legs on one side step with odd legs on the other
                float ph = p + ((i + side) % 2 == 0 ? 0.0F : Mth.PI);
                leg.zRot -= sgn * Math.max(0.0F, Mth.sin(ph)) * 0.35F * amt;
                leg.yRot += sgn * Mth.cos(ph) * 0.3F * amt;
            }
        }
        boolean feelersOn = k < 0.75F;
        this.feelerL.visible = feelersOn;
        this.feelerR.visible = feelersOn;
        float twitch = Mth.sin(s.ageInTicks * 0.2F) * 0.08F;
        this.feelerL.yRot += twitch;
        this.feelerR.yRot -= twitch;
    }
}
