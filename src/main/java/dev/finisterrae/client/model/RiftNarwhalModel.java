package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.RiftNarwhalState;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class RiftNarwhalModel extends EntityModel<RiftNarwhalState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("rift_narwhal"), "main");

    private final ModelPart body, head, tusk, tail, tail2, fluke, finL, finR;

    public RiftNarwhalModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.head = this.body.getChild("head");
        this.tusk = this.head.getChild("tusk");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.fluke = this.tail2.getChild("fluke");
        this.finL = this.body.getChild("fin_l");
        this.finR = this.body.getChild("fin_r");
    }

    @Override
    public void setupAnim(RiftNarwhalState s) {
        super.setupAnim(s);
        float c = s.charge, sw = 1.0F - 0.6F * c;
        float speed = 0.12F + 0.25F * Math.min(1.0F, s.walkAnimationSpeed);
        float t = s.ageInTicks * speed;
        // swim pose amplitudes (spec: tail -0.18, tail2 -0.12, fluke 0.35), each joint lagging the one before
        this.tail.xRot += Mth.sin(t) * 0.18F * sw + 0.2F * c;
        this.tail2.xRot += Mth.sin(t - 0.7F) * 0.12F * sw + 0.22F * c;
        this.fluke.xRot += Mth.sin(t - 1.4F) * 0.35F * sw - 0.3F * c;
        float fin = (0.5F + 0.5F * Mth.sin(t + 0.5F)) * (1.0F - c);
        this.finL.xRot += 0.15F * fin + 0.1F * c;
        this.finR.xRot += 0.15F * fin + 0.1F * c;
        this.finL.zRot += -0.35F * fin - 0.25F * c;
        this.finR.zRot += 0.35F * fin + 0.25F * c;
        this.head.xRot += 0.12F * c + Mth.sin(t + 1.6F) * 0.03F * sw;
        this.tusk.xRot += -0.07F * c;
        this.body.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F;
    }
}
