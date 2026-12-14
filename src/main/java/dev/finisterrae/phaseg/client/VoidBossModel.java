package dev.finisterrae.phaseg.client;

import dev.finisterrae.entity.VoidBodyData;
import dev.finisterrae.entity.VoidBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * A void creature's posed model: the layer's chain root, then seg0, seg1 and so on, with the head on seg0 and the jaws
 * on the head. Each segment takes the bend the server uses for its hitboxes, plus a slow sway; the jaws open while it
 * strikes, holds or warns.
 */
public class VoidBossModel extends EntityModel<VoidBossState> {
    private static final float OPEN = 28.0F * Mth.DEG_TO_RAD;
    private final ModelPart chain;
    private final ModelPart[] segs;
    private final ModelPart[] jaws;
    private final String[] jawNames;

    public VoidBossModel(ModelPart root, VoidBodyData.Body body) {
        super(root, RenderTypes::entityTranslucent);
        this.chain = root.getChild("root");
        this.segs = new ModelPart[body.segments()];
        ModelPart p = this.chain;
        for (int i = 0; i < this.segs.length; i++) {
            p = p.getChild("seg" + i);
            this.segs[i] = p;
        }
        ModelPart head = this.segs[0].getChild("head");
        this.jawNames = body.jaws();
        this.jaws = new ModelPart[this.jawNames.length];
        for (int i = 0; i < this.jaws.length; i++) {
            this.jaws[i] = head.getChild(this.jawNames[i]);
        }
    }

    @Override
    public void setupAnim(VoidBossState s) {
        super.setupAnim(s);
        this.chain.xRot += s.xRot * Mth.DEG_TO_RAD;
        for (int i = 1; i < this.segs.length && i < s.yaw.length; i++) {
            this.segs[i].yRot += s.yaw[i] * Mth.DEG_TO_RAD;
            this.segs[i].xRot += s.pitch[i] * Mth.DEG_TO_RAD;
        }
        boolean open = s.action == VoidBoss.ATTACK || s.action == VoidBoss.HOLD || s.action == VoidBoss.WARN || s.action == VoidBoss.DIVE;
        float a = open ? OPEN : OPEN * 0.1F * (0.5F + 0.5F * Mth.sin(s.ageInTicks * 0.05F));
        if (s.action == VoidBoss.HOLD) {
            a *= 0.35F;
        }
        for (int i = 0; i < this.jaws.length; i++) {
            String n = this.jawNames[i];
            if (n.endsWith("_l")) {
                this.jaws[i].yRot -= a;
            } else if (n.endsWith("_r")) {
                this.jaws[i].yRot += a;
            } else {
                this.jaws[i].xRot += a;
            }
        }
    }
}
