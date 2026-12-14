package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Ash moth (layer gen/AshMothLayer). Fore and hind wings beat a little out of step; the body bobs on each down stroke. */
public class AshMothModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("ash_moth"), "main");
    private final ModelPart body, abd, fwingL, fwingR, hwingL, hwingR, antL, antR;

    public AshMothModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.abd = this.body.getChild("abd");
        this.fwingL = this.body.getChild("fwing_l");
        this.fwingR = this.body.getChild("fwing_r");
        this.hwingL = this.body.getChild("hwing_l");
        this.hwingR = this.body.getChild("hwing_r");
        ModelPart head = this.body.getChild("head");
        this.antL = head.getChild("ant_l");
        this.antR = head.getChild("ant_r");
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        float t = s.ageInTicks * 0.55F;
        float f = Mth.sin(t) * 0.55F;
        float h = Mth.sin(t - 0.6F) * 0.45F;
        this.fwingL.zRot += f;
        this.fwingR.zRot -= f;
        this.hwingL.zRot += h;
        this.hwingR.zRot -= h;
        this.body.y -= Math.max(0.0F, -f) * 1.2F;
        this.abd.xRot += Mth.sin(t * 0.5F) * 0.06F;
        float a = Mth.sin(s.ageInTicks * 0.13F) * 0.08F;
        this.antL.xRot += a;
        this.antR.xRot += a;
    }
}
