package dev.finisterrae.client.model;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.Motion;
import dev.finisterrae.client.VoidSerpentState;
import dev.finisterrae.entity.VoidSerpent;
import java.util.HashMap;
import java.util.Map;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Void Serpent's posed model (bones from art/void_serpent/void_serpent.geo.json, layer gen/VoidSerpentLayer): a
 * head with a hinged jaw and 26 spine bones chained behind it. Each frame it blends the idle and swim clips by speed,
 * bends the spine along the path the head took (from the renderer), pitches the whole body with its climb, and opens
 * the jaw while it warns and lunges.
 */
public class VoidSerpentModel extends EntityModel<VoidSerpentState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("void_serpent"), "main");
    public static final int SPINES = 26;
    /** The jaw's last angle in degrees (read by the test harness). */
    public static volatile float lastJawDeg;

    private final ModelPart body;
    private final ModelPart jaw;
    private final ModelPart[] spine = new ModelPart[SPINES];
    private final Map<String, ModelPart> bones = new HashMap<>();

    public VoidSerpentModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        ModelPart head = this.body.getChild("head");
        this.jaw = head.getChild("jaw");
        this.bones.put("body", this.body);
        this.bones.put("head", head);
        this.bones.put("jaw", this.jaw);
        ModelPart p = head;
        for (int i = 0; i < SPINES; i++) {
            p = p.getChild("spine" + (i + 1));
            this.spine[i] = p;
            this.bones.put("spine" + (i + 1), p);
        }
    }

    @Override
    public void setupAnim(VoidSerpentState s) {
        super.setupAnim(s);
        float sec = s.ageInTicks / 20.0F;
        Motion.get(VoidSerpent.KEY, "idle").apply(this.bones, sec, 1.0F - s.swim);
        Motion.get(VoidSerpent.KEY, "swim").apply(this.bones, sec, s.swim);
        this.body.xRot += s.xRot * Mth.DEG_TO_RAD;
        for (int i = 0; i < SPINES; i++) {
            this.spine[i].yRot += s.spineYaw[i] * Mth.DEG_TO_RAD;
            this.spine[i].xRot += s.spinePitch[i] * Mth.DEG_TO_RAD;
        }
        if (s.phase == VoidSerpent.WARN) {
            this.jaw.xRot += 30.0F * Mth.DEG_TO_RAD;
        } else if (s.phase == VoidSerpent.LUNGE) {
            this.jaw.xRot += 45.0F * Mth.DEG_TO_RAD;
        }
        lastJawDeg = this.jaw.xRot * Mth.RAD_TO_DEG;
    }
}
