package dev.finisterrae.phased.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class DriftRayModel extends EntityModel<DriftRayState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("drift_ray"), "main");
    private static final float AMP = 0.32F;

    private final ModelPart body, head;
    private final ModelPart[] wingL = new ModelPart[3], wingR = new ModelPart[3];
    private final ModelPart tail, tail2, tail3;

    public DriftRayModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.head = this.body.getChild("head");
        this.wingL[0] = this.body.getChild("wing_l");
        this.wingL[1] = this.wingL[0].getChild("wing_l2");
        this.wingL[2] = this.wingL[1].getChild("wing_l3");
        this.wingR[0] = this.body.getChild("wing_r");
        this.wingR[1] = this.wingR[0].getChild("wing_r2");
        this.wingR[2] = this.wingR[1].getChild("wing_r3");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    @Override
    public void setupAnim(DriftRayState s) {
        super.setupAnim(s);
        float t = s.flap;
        for (int k = 0; k < 3; k++) {
            float a = AMP * (1.0F + 0.35F * k) * (k == 0 ? 1.0F : 0.5F) * Mth.sin(t - k * 0.6F);
            this.wingL[k].zRot += -a;
            this.wingR[k].zRot += a;
        }
        this.tail.xRot += 0.08F * Mth.sin(t - 1.2F);
        this.tail2.xRot += 0.12F + 0.12F * Mth.sin(t - 1.8F);
        this.tail3.xRot += 0.18F + 0.2F * Mth.sin(t - 2.4F);
        this.tail2.yRot += 0.1F * Mth.sin(t * 0.5F - 1.8F);
        this.tail3.yRot += 0.16F * Mth.sin(t * 0.5F - 2.4F);
        this.head.xRot += 0.04F * Mth.sin(t + 0.6F);
        this.body.y += -1.2F * Mth.sin(t - 0.3F);
        this.body.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F;
    }
}
