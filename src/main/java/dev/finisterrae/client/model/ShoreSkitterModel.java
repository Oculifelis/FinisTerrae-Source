package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.ShoreSkitterState;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class ShoreSkitterModel extends EntityModel<ShoreSkitterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("shore_skitter"), "main");

    private final ModelPart body, sucker, suckerTip, cup, stalkL, stalkR;
    private final ModelPart[][] hips = new ModelPart[3][2];
    private final ModelPart[][] femurs = new ModelPart[3][2];

    public ShoreSkitterModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.sucker = this.body.getChild("sucker");
        this.suckerTip = this.sucker.getChild("sucker_tip");
        this.cup = this.suckerTip.getChild("cup");
        this.stalkL = this.body.getChild("stalk_l");
        this.stalkR = this.body.getChild("stalk_r");
        for (int i = 0; i < 3; i++) {
            for (int side = 0; side < 2; side++) {
                String n = i + (side == 0 ? "l" : "r");
                this.hips[i][side] = this.body.getChild("hip" + n);
                this.femurs[i][side] = this.hips[i][side].getChild("femur" + n);
            }
        }
    }

    @Override
    public void setupAnim(ShoreSkitterState s) {
        super.setupAnim(s);
        float p = s.walkAnimationPos * 1.4F;
        float amt = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        for (int i = 0; i < 3; i++) {
            for (int side = 0; side < 2; side++) {
                float sgn = side == 0 ? 1.0F : -1.0F;
                float ph = p + ((i + side) % 2 == 0 ? 0.0F : Mth.PI);
                float lift = Math.max(0.0F, Mth.sin(ph));
                this.femurs[i][side].zRot -= sgn * lift * 0.25F * amt;
                this.hips[i][side].yRot += sgn * Mth.cos(ph) * 0.3F * amt;
            }
        }
        // a slight bob of the shell as the tripods change over
        this.body.y += Math.abs(Mth.sin(p)) * 0.5F * amt;

        float k = s.feed;
        this.sucker.xRot += 0.3F * k;
        this.suckerTip.xRot += 0.25F * k;
        this.cup.xRot -= 0.55F * k;
        this.stalkL.xRot += 0.25F * k;
        this.stalkR.xRot += 0.25F * k;
        // the eye stalks sway a little at rest
        float sway = Mth.sin(s.ageInTicks * 0.09F) * 0.06F;
        this.stalkL.zRot += sway;
        this.stalkR.zRot -= sway;
    }
}
