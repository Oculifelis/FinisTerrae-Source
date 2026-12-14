package dev.finisterrae.phasee.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.Motion;
import java.util.HashMap;
import java.util.Map;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The void merchant's model (bones from art/void_merchant/void_merchant.geo.json, layer gen/VoidMerchantLayer): a
 * hooded trader with no legs who floats over the ground, a tail of robe below him and six wares circling his waist.
 * The idle clip runs all the time; the offer clip lays over it while he has a customer, and the head turns to look.
 */
public class VoidMerchantModel extends EntityModel<VoidMerchantState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("void_merchant"), "main");
    public static final String KEY = "void_merchant";
    /** each bone and the bone it hangs from, parents first */
    private static final String[][] TREE = {
        {"neck1", "body"}, {"head", "neck1"}, {"nose", "head"}, {"hood_peak", "head"}, {"eyes", "head"},
        {"hips", "body"}, {"tail1", "hips"}, {"tail2", "tail1"},
        {"arm_l", "body"}, {"forearm_l", "arm_l"}, {"hand_l", "forearm_l"},
        {"arm_r", "body"}, {"forearm_r", "arm_r"}, {"hand_r", "forearm_r"}, {"ware_hold", "hand_r"},
        {"orbit", "body"}, {"ware1", "orbit"}, {"ware2", "orbit"}, {"ware3", "orbit"}, {"ware4", "orbit"},
        {"ware5", "orbit"}, {"ware6", "orbit"}, {"shop_pos", "orbit"}};

    private final ModelPart head;
    private final Map<String, ModelPart> bones = new HashMap<>();

    public VoidMerchantModel(ModelPart root) {
        super(root);
        this.bones.put("body", root.getChild("body"));
        for (String[] b : TREE) {
            this.bones.put(b[0], this.bones.get(b[1]).getChild(b[0]));
        }
        this.head = this.bones.get("head");
    }

    @Override
    public void setupAnim(VoidMerchantState s) {
        super.setupAnim(s);
        Motion.get(KEY, "idle").apply(this.bones, s.ageInTicks / 20.0F, 1.0F);
        if (s.offerSeconds > 0.0F) {
            Motion.get(KEY, "offer").apply(this.bones, s.offerSeconds, 1.0F);
        }
        this.head.yRot += s.yRot * 0.65F * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * 0.65F * Mth.DEG_TO_RAD;
    }
}
