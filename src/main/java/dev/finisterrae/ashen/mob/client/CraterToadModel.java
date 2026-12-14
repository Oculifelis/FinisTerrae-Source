package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Crater toad (layer gen/CraterToadLayer). The throat sac breathes slowly at rest and swells through a puff, the jaw
 * drops open at the end of it as the embers go. Walking is a short hop: haunches kick back and the body lifts.
 */
public class CraterToadModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("crater_toad"), "main");
    private final ModelPart body, head, jaw, sac, armL, armR, haunchL, haunchR;

    public CraterToadModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.sac = this.jaw.getChild("sac");
        this.armL = this.body.getChild("arm_l");
        this.armR = this.body.getChild("arm_r");
        this.haunchL = this.body.getChild("haunch_l");
        this.haunchR = this.body.getChild("haunch_r");
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        float p = s.pose;
        float breath = 1.0F + Mth.sin(s.ageInTicks * 0.12F) * 0.06F;
        float swell = breath + p * 0.7F;
        this.sac.xScale = swell;
        this.sac.yScale = swell;
        this.sac.zScale = swell;
        this.jaw.xRot += Math.max(0.0F, p - 0.8F) * 3.0F;
        this.head.xRot -= p * 0.15F;
        float walk = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        float hop = Math.max(0.0F, Mth.sin(s.walkAnimationPos * 0.8F)) * walk;
        this.body.y -= hop * 2.0F;
        this.haunchL.xRot += hop * 0.7F;
        this.haunchR.xRot += hop * 0.7F;
        this.armL.xRot -= hop * 0.4F;
        this.armR.xRot -= hop * 0.4F;
    }
}
