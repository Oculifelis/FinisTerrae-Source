package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Ash heron (layer gen/AshHeronLayer). Stalks with slow high steps and a bobbing neck; in flight the wings open wide and
 * beat, the legs trail back. The head looks where the base state says.
 */
public class AshHeronModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("ash_heron"), "main");
    private final ModelPart body, wingL, wingR, neck, neck2, head, thighL, thighR, shankL, shankR;

    public AshHeronModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.wingL = this.body.getChild("wing_l");
        this.wingR = this.body.getChild("wing_r");
        this.neck = this.body.getChild("neck");
        this.neck2 = this.neck.getChild("neck2");
        this.head = this.neck2.getChild("head");
        this.thighL = this.body.getChild("thigh_l");
        this.thighR = this.body.getChild("thigh_r");
        this.shankL = this.thighL.getChild("shank_l");
        this.shankR = this.thighR.getChild("shank_r");
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.6F;
        this.neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.4F;
        float fly = s.pose;
        if (fly > 0) {
            float beat = Mth.sin(s.ageInTicks * 0.6F) * 0.5F;
            this.wingL.zRot -= 1.35F + beat;
            this.wingR.zRot += 1.35F + beat;
            this.thighL.xRot += 0.85F;
            this.thighR.xRot += 0.85F;
            this.neck.xRot += 0.5F;
            this.neck2.xRot += 0.5F;
            return;
        }
        float walk = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        float step = Mth.sin(s.walkAnimationPos * 0.7F) * 0.6F * walk;
        this.thighL.xRot += step;
        this.thighR.xRot -= step;
        this.shankL.xRot += Math.max(0.0F, -step) * 0.8F;
        this.shankR.xRot += Math.max(0.0F, step) * 0.8F;
        float bob = Mth.sin(s.walkAnimationPos * 1.4F) * 0.12F * walk + Mth.sin(s.ageInTicks * 0.05F) * 0.03F;
        this.neck.xRot += bob;
        this.head.xRot -= bob;
    }
}
