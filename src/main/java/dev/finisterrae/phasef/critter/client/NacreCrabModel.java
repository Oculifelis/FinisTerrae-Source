package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class NacreCrabModel extends EntityModel<CritterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("nacre_crab"), "main");
    private final ModelPart body;
    private final ModelPart[][] legs = new ModelPart[4][2];
    private final ModelPart[][] shins = new ModelPart[4][2];

    public NacreCrabModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        for (int k = 0; k < 4; k++) {
            for (int side = 0; side < 2; side++) {
                String n = "leg" + k + (side == 0 ? "l" : "r");
                this.legs[k][side] = this.body.getChild(n);
                this.shins[k][side] = this.legs[k][side].getChild(n + "_shin");
            }
        }
    }

    private static boolean groupA(int k, int side) {
        return (side == 0) == (k % 2 == 0);
    }

    @Override
    public void setupAnim(CritterState s) {
        super.setupAnim(s);
        float p = s.walkAnimationPos * 1.3F;
        float amt = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        for (int k = 0; k < 4; k++) {
            for (int side = 0; side < 2; side++) {
                float sgn = side == 0 ? 1.0F : -1.0F;
                float ph = p + (groupA(k, side) ? 0.0F : Mth.PI);
                float lift = Math.max(0.0F, Mth.sin(ph));
                this.legs[k][side].zRot -= sgn * lift * 0.3F * amt;
                this.legs[k][side].yRot += sgn * Mth.cos(ph) * 0.25F * amt;
                this.shins[k][side].zRot += sgn * lift * 0.15F * amt;
            }
        }
        this.body.y -= Math.abs(Mth.sin(p)) * 0.3F * amt;
    }
}
