package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Ember beetle (layer gen/EmberBeetleLayer). A tripod walk (front and back legs of one side with the middle leg of the
 * other), antennae twitching. While it has its ember ball (the pose number) it leans into it as it walks and the ball
 * rolls ahead of it; once cracked the ball is gone until it packs a new one.
 */
public class EmberBeetleModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("ember_beetle"), "main");
    private final ModelPart body, head, antL, antR, ball;
    private final ModelPart[] hipsL, hipsR;

    public EmberBeetleModel(ModelPart root) {
        super(root);
        ModelPart r = root.getChild("root");
        this.body = r.getChild("body");
        this.ball = r.getChild("ball");
        this.head = this.body.getChild("head");
        this.antL = this.head.getChild("ant_l");
        this.antR = this.head.getChild("ant_r");
        this.hipsL = new ModelPart[3];
        this.hipsR = new ModelPart[3];
        for (int i = 0; i < 3; i++) {
            this.hipsL[i] = this.body.getChild("hip" + i + "l");
            this.hipsR[i] = this.body.getChild("hip" + i + "r");
        }
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        this.ball.visible = s.part;
        float pos = s.walkAnimationPos * 1.2F;
        float walk = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        float push = s.pose * walk;
        this.body.xRot -= push * 0.12F;
        this.head.xRot += push * 0.25F;
        this.hipsL[0].xRot -= push * 0.3F;
        this.hipsR[0].xRot -= push * 0.3F;
        this.hipsL[0].zRot -= push * 0.35F;
        this.hipsR[0].zRot += push * 0.35F;
        this.hipsL[2].xRot += push * 0.35F;
        this.hipsR[2].xRot += push * 0.35F;
        for (int i = 0; i < 3; i++) {
            // tripod gait: left front and back step with the right middle leg, then the other three
            float pl = pos + (i == 1 ? Mth.PI : 0.0F);
            float pr = pl + Mth.PI;
            this.hipsL[i].yRot -= Mth.cos(pl) * 0.4F * walk;
            this.hipsL[i].zRot -= Math.max(0.0F, Mth.sin(pl)) * 0.3F * walk;
            this.hipsR[i].yRot += Mth.cos(pr) * 0.4F * walk;
            this.hipsR[i].zRot += Math.max(0.0F, Mth.sin(pr)) * 0.3F * walk;
        }
        this.ball.xRot -= s.walkAnimationPos * 0.5F;
        float tw = Mth.sin(s.ageInTicks * 0.3F) * 0.08F;
        this.antL.yRot += tw;
        this.antR.yRot -= tw;
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3F;
    }
}
