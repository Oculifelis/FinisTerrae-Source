package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Ash grazer, both builds (layers gen/AshGrazerALayer and gen/AshGrazerBLayer share part names). A slow six-legged walk
 * with the middle pair out of step, the tail swinging, and the head bowing to crop the ground while grazing (the pose
 * number), jaw chewing. The back grass tufts hide once sheared.
 */
public class AshGrazerModel extends EntityModel<AshenState> {
    public static final ModelLayerLocation LAYER_A = new ModelLayerLocation(FinisTerrae.id("ash_grazer_a"), "main");
    public static final ModelLayerLocation LAYER_B = new ModelLayerLocation(FinisTerrae.id("ash_grazer_b"), "main");
    private final ModelPart body, neck, head, jaw, tail;
    private final ModelPart[] tufts, hipsL, hipsR;
    private final float neckBow, headBow;

    /** neckBow and headBow are how far each build lowers its neck and head to graze (the long-necked B bows more). */
    public AshGrazerModel(ModelPart root, int tufts, float neckBow, float headBow) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.body.getChild("tail");
        this.tufts = new ModelPart[tufts];
        for (int i = 0; i < tufts; i++) {
            this.tufts[i] = this.body.getChild("tuft" + i);
        }
        this.hipsL = new ModelPart[3];
        this.hipsR = new ModelPart[3];
        for (int i = 0; i < 3; i++) {
            this.hipsL[i] = this.body.getChild("hip" + i + "l");
            this.hipsR[i] = this.body.getChild("hip" + i + "r");
        }
        this.neckBow = neckBow;
        this.headBow = headBow;
    }

    public static AshGrazerModel a(ModelPart root) {
        return new AshGrazerModel(root, 5, 0.45F, 0.35F);
    }

    public static AshGrazerModel b(ModelPart root) {
        return new AshGrazerModel(root, 3, 1.25F, 0.2F);
    }

    @Override
    public void setupAnim(AshenState s) {
        super.setupAnim(s);
        for (ModelPart t : this.tufts) {
            t.visible = s.part;
        }
        float g = s.pose;
        this.neck.xRot += g * this.neckBow;
        this.head.xRot += g * this.headBow + s.xRot * Mth.DEG_TO_RAD * 0.5F * (1.0F - g);
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F * (1.0F - g);
        this.jaw.xRot += g * (0.3F + Mth.sin(s.ageInTicks * 0.7F) * 0.15F);
        float pos = s.walkAnimationPos * 0.55F;
        float amp = Math.min(1.0F, s.walkAnimationSpeed) * 0.6F;
        for (int i = 0; i < 3; i++) {
            float phase = i == 1 ? Mth.PI : 0.0F;
            float swing = Mth.cos(pos + phase) * amp;
            this.hipsL[i].xRot += swing;
            this.hipsR[i].xRot -= swing;
        }
        this.body.y += Math.abs(Mth.sin(pos)) * amp * -0.6F;
        this.tail.yRot += Mth.sin(s.ageInTicks * 0.08F) * 0.25F + Mth.sin(pos) * amp * 0.4F;
    }
}
