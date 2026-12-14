package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.Motion;
import dev.finisterrae.client.VeilwingState;
import dev.finisterrae.entity.Veilwing;
import java.util.HashMap;
import java.util.Map;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Veilwing's posed model (bones from art/veilwing/veilwing.geo.json, layer gen/VeilwingLayer). Each frame it
 * blends the idle and fly clips by speed, then pitches the body with its climb and rolls it into turns.
 */
public class VeilwingModel extends EntityModel<VeilwingState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("veilwing"), "main");

    private final ModelPart body;
    private final Map<String, ModelPart> bones = new HashMap<>();

    public VeilwingModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.bones.put("body", this.body);
        ModelPart head = this.put(this.body, "head");
        for (String side : new String[] {"l", "r"}) {
            ModelPart stalk = this.put(head, "eyestalk_" + side);
            ModelPart stalk2 = this.put(stalk, "eyestalk_" + side + "2");
            this.put(stalk2, "eye_" + side);
            for (int i = 1; i <= 3; i++) {
                this.put(this.body, "fin" + i + "_" + side);
            }
        }
        this.put(head, "jaw");
        ModelPart tail1 = this.put(this.body, "tail1");
        ModelPart tail2 = this.put(tail1, "tail2");
        for (String side : new String[] {"l", "r"}) {
            ModelPart s1 = this.put(tail2, "streamer_" + side + "1");
            this.put(s1, "streamer_" + side + "2");
        }
    }

    private ModelPart put(ModelPart parent, String name) {
        ModelPart p = parent.getChild(name);
        this.bones.put(name, p);
        return p;
    }

    @Override
    public void setupAnim(VeilwingState s) {
        super.setupAnim(s);
        float sec = s.ageInTicks / 20.0F;
        Motion.get(Veilwing.KEY, "idle").apply(this.bones, sec, 1.0F - s.fly);
        Motion.get(Veilwing.KEY, "fly").apply(this.bones, sec, s.fly);
        this.body.xRot += s.pitch * Mth.DEG_TO_RAD;
        this.body.zRot += s.bank * Mth.DEG_TO_RAD;
    }
}
