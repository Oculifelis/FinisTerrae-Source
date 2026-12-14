package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Bell jelly (layer gen/BellJellyLayer). The bell bobs slowly and the four tentacles sway out of step. */
public class BellJellyModel extends EntityModel<CritterState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("bell_jelly"), "main");
    private static final String[] TENTS = {"tent_lf", "tent_rf", "tent_rb", "tent_lb"};
    private final ModelPart bell;
    private final ModelPart[] tents = new ModelPart[4];

    public BellJellyModel(ModelPart root) {
        super(root);
        this.bell = root.getChild("bell");
        for (int i = 0; i < 4; i++) {
            this.tents[i] = this.bell.getChild(TENTS[i]);
        }
    }

    @Override
    public void setupAnim(CritterState s) {
        super.setupAnim(s);
        float t = s.ageInTicks * 0.08F;
        this.bell.y += Mth.sin(t) * 0.6F;
        for (int i = 0; i < 4; i++) {
            float ph = t * 1.3F + i * Mth.HALF_PI;
            this.tents[i].xRot += Mth.sin(ph) * 0.12F;
            this.tents[i].zRot += Mth.cos(ph) * 0.1F;
        }
    }
}
