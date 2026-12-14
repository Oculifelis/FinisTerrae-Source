package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.RimhookState;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class RimhookModel extends EntityModel<RimhookState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("rimhook"), "main");
    private static final int TONGUE = 6;
    /** the spec puts the skirt at y 24 (the feet); turned over it must sit at the hitbox top, 0.8 blocks up */
    private static final float FLIP_Y = 24.0F - 12.8F;

    private final ModelPart body, valveL, valveR, hook;
    private final ModelPart[] tongue = new ModelPart[TONGUE];
    private final ModelPart[] cirri = new ModelPart[4];

    public RimhookModel(ModelPart root) {
        super(root);
        this.body = root.getChild("root").getChild("body");
        this.valveL = this.body.getChild("valve_l");
        this.valveR = this.body.getChild("valve_r");
        this.tongue[0] = this.body.getChild("tongue0");
        for (int i = 1; i < TONGUE; i++) {
            this.tongue[i] = this.tongue[i - 1].getChild("tongue" + i);
        }
        this.hook = this.tongue[TONGUE - 1].getChild("hook");
        for (int i = 0; i < 4; i++) {
            this.cirri[i] = this.body.getChild("cirrus" + i);
        }
    }

    @Override
    public void setupAnim(RimhookState s) {
        super.setupAnim(s);
        // turn over: rotating 180 about z mirrors the cone round its pivot (the skirt), so move the pivot to the hitbox top
        this.body.zRot += Mth.PI;
        this.body.y = FLIP_Y;

        float shut = 1.0F - s.open, g = s.grab;
        this.valveL.zRot += -0.5F * shut + 0.35F * g;
        this.valveR.zRot += 0.5F * shut - 0.35F * g;

        boolean out = s.open > 0.5F;
        this.tongue[0].visible = out;
        for (ModelPart c : this.cirri) {
            c.visible = out;
        }
        float sway = Mth.sin(s.ageInTicks * 0.12F) * 0.06F * (1.0F - g);
        for (int i = 1; i < TONGUE; i++) {
            this.tongue[i].xRot += 0.35F * g + sway;
            this.tongue[i].zRot += sway * 0.5F;
        }
        this.hook.xRot += 0.6F * g;
        float comb = Mth.sin(s.ageInTicks * 0.3F) * 0.12F;
        for (int i = 0; i < 4; i++) {
            this.cirri[i].xRot += i % 2 == 0 ? comb : -comb;
        }
    }
}
