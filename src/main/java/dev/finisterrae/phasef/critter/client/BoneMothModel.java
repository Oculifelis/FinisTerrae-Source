package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Bone moth (layer gen/BoneMothLayer). The wings beat together; the body rises a little on each down stroke. */
public class BoneMothModel extends EntityModel<CritterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("bone_moth"), "main");
    private final ModelPart body, wingL, wingR;

    public BoneMothModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.wingL = this.body.getChild("wing_l");
        this.wingR = this.body.getChild("wing_r");
    }

    @Override
    public void setupAnim(CritterState s) {
        super.setupAnim(s);
        float flap = Mth.sin(s.ageInTicks * 0.7F) * 0.45F;
        this.wingL.zRot += flap;
        this.wingR.zRot -= flap;
        this.body.y -= Math.max(0.0F, flap) * 0.8F;
    }
}
