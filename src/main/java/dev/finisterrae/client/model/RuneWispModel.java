package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class RuneWispModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("rune_wisp"), "main");
    private static final int SEGMENTS = 12;

    private final ModelPart core;
    private final ModelPart[] tabs = new ModelPart[4];
    private final ModelPart[] ring = new ModelPart[SEGMENTS];
    private final float[] tabX = new float[4], tabZ = new float[4], tabYaw = new float[4], ringZ = new float[SEGMENTS];

    public RuneWispModel(ModelPart root) {
        super(root);
        this.core = root.getChild("root").getChild("core");
        ModelPart orbit = this.core.getChild("orbit");
        for (int i = 0; i < 4; i++) {
            this.tabs[i] = orbit.getChild("tab" + i);
            this.tabX[i] = this.tabs[i].x;
            this.tabZ[i] = this.tabs[i].z;
            this.tabYaw[i] = this.tabs[i].yRot;
        }
        ModelPart r = orbit.getChild("orbit_ring");
        for (int i = 0; i < SEGMENTS; i++) {
            this.ring[i] = r.getChild("orbit_ring_s" + i);
            this.ringZ[i] = this.ring[i].zRot;
        }
    }

    @Override
    public void setupAnim(LivingEntityRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        this.core.y += Mth.sin(age * 0.08F) * 1.2F;
        this.core.yRot += Mth.sin(age * 0.03F) * 0.08F;
        float spin = age * 0.035F;
        float c = Mth.cos(spin), sn = Mth.sin(spin);
        for (int i = 0; i < 4; i++) {
            // circle each tablet round the orbit's y axis, keeping its face turned outward
            this.tabs[i].x = this.tabX[i] * c + this.tabZ[i] * sn;
            this.tabs[i].z = -this.tabX[i] * sn + this.tabZ[i] * c;
            this.tabs[i].yRot = this.tabYaw[i] + spin;
            this.tabs[i].y += Mth.sin(age * 0.1F + i * 1.57F) * 0.6F;
        }
        float turn = -age * 0.02F;
        for (int i = 0; i < SEGMENTS; i++) {
            this.ring[i].zRot = this.ringZ[i] + turn;
        }
    }
}
