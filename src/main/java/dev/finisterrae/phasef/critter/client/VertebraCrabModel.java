package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Vertebra crab (layer gen/VertebraCrabLayer). Four legs a side; alternate legs lift and swing as it walks. */
public class VertebraCrabModel extends EntityModel<CritterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("vertebra_crab"), "main");
    private final ModelPart body;
    private final ModelPart[][] legs = new ModelPart[4][2];

    public VertebraCrabModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        for (int k = 0; k < 4; k++) {
            this.legs[k][0] = root.getChild("leg" + k + "l");
            this.legs[k][1] = root.getChild("leg" + k + "r");
        }
    }

    @Override
    public void setupAnim(CritterState s) {
        super.setupAnim(s);
        float p = s.walkAnimationPos * 1.6F;
        float amt = Math.min(1.0F, s.walkAnimationSpeed * 1.5F);
        for (int k = 0; k < 4; k++) {
            for (int side = 0; side < 2; side++) {
                float sgn = side == 0 ? 1.0F : -1.0F;
                float ph = p + ((k + side) % 2 == 0 ? 0.0F : Mth.PI);
                float lift = Math.max(0.0F, Mth.sin(ph));
                this.legs[k][side].zRot -= sgn * lift * 0.3F * amt;
                this.legs[k][side].yRot += sgn * Mth.cos(ph) * 0.3F * amt;
            }
        }
        this.body.y -= Math.abs(Mth.sin(p)) * 0.4F * amt;
    }
}
