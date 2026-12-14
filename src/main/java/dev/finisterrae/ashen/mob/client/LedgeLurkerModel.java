package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Ledge lurker (layer gen/LedgeLurkerLayer). At rest it lies dead flat with only the mandibles twitching. A lunge
 * throws the hooked arms forward and open and lifts the front of the shell; walking scuttles the four legs.
 */
public class LedgeLurkerModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("ledge_lurker"), "main");
    private final ModelPart body, mandL, mandR, armL, armR, foreL, foreR;
    private final ModelPart[] legs = new ModelPart[4];

    public LedgeLurkerModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.mandL = this.body.getChild("mand_l");
        this.mandR = this.body.getChild("mand_r");
        this.armL = this.body.getChild("arm_l");
        this.armR = this.body.getChild("arm_r");
        this.foreL = this.armL.getChild("fore_l");
        this.foreR = this.armR.getChild("fore_r");
        this.legs[0] = this.body.getChild("leg0l");
        this.legs[1] = this.body.getChild("leg1l");
        this.legs[2] = this.body.getChild("leg0r");
        this.legs[3] = this.body.getChild("leg1r");
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        float l = s.pose;
        float twitch = Mth.sin(s.ageInTicks * 0.3F) * 0.05F + l * 0.35F;
        this.mandL.yRot -= twitch;
        this.mandR.yRot += twitch;
        this.body.xRot -= l * 0.25F;
        this.body.y -= l * 1.5F;
        this.armL.yRot -= l * 1.1F;
        this.armR.yRot += l * 1.1F;
        this.armL.zRot -= l * 0.3F;
        this.armR.zRot += l * 0.3F;
        this.foreL.yRot -= l * 1.4F;
        this.foreR.yRot += l * 1.4F;
        float walk = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? 1.0F : -1.0F;
            float swing = Mth.sin(s.walkAnimationPos * 1.6F + i * Mth.PI * 0.5F) * 0.45F * walk;
            this.legs[i].yRot += swing * side;
            this.legs[i].zRot -= Math.max(0.0F, Mth.cos(s.walkAnimationPos * 1.6F + i * Mth.PI * 0.5F)) * 0.25F * walk * side;
        }
    }
}
