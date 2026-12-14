package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

@SuppressWarnings("unused")
public final class VoidMerchantLayer {
    private VoidMerchantLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(66, 0).addBox(-4F, -12F, -3F, 8F, 12F, 6F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_neck1 = p_body.addOrReplaceChild("neck1", CubeListBuilder.create()
            .texOffs(0, 36).addBox(-5F, 0F, -4F, 10F, 5F, 8F, new CubeDeformation(0F)),
            PartPose.offset(0F, -12F, 0F));
        PartDefinition p_head = p_neck1.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(33, 0).addBox(-4F, -10F, -4F, 8F, 10F, 8F, new CubeDeformation(0.5F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create()
            .texOffs(116, 50).addBox(-1F, -1F, -2F, 2F, 4F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, -2F, -4F));
        PartDefinition p_hood_peak = p_head.addOrReplaceChild("hood_peak", CubeListBuilder.create()
            .texOffs(17, 50).addBox(-2.5F, -1F, -3F, 5F, 2F, 5F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, -10F, 3F, 0.55851F, 0F, 0F));
        PartDefinition p_hips = p_body.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-5F, 0F, -4F, 10F, 8F, 8F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_tail1 = p_hips.addOrReplaceChild("tail1", CubeListBuilder.create()
            .texOffs(37, 19).addBox(-5F, 0F, -4F, 10F, 6F, 8F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 8F, 0F, 0.10472F, 0F, 0F));
        PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
            .texOffs(79, 36).addBox(-4F, 0F, -3.5F, 8F, 4F, 6F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 5F, 0.5F, 0.17453F, 0F, 0F));
        PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(74, 19).addBox(-2F, -1F, -2F, 4F, 10F, 4F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(-6F, -11F, 0F, -0.38397F, 0F, 0.24435F));
        PartDefinition p_forearm_l = p_arm_l.addOrReplaceChild("forearm_l", CubeListBuilder.create()
            .texOffs(37, 36).addBox(-2.5F, 0F, -2.5F, 5F, 7F, 5F, new CubeDeformation(0F))
            .texOffs(13, 59).addBox(-1F, 6F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 9F, 0F, -0.87266F, 0F, -0.17453F));
        PartDefinition p_hand_l = p_forearm_l.addOrReplaceChild("hand_l", CubeListBuilder.create()
            .texOffs(38, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(31, 59).addBox(-1.5F, 3F, -1F, 3F, 3F, 0F, new CubeDeformation(0F))
            .texOffs(45, 59).addBox(1F, 1F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 8F, 0F, -0.43633F, 0F, 0F));
        PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(91, 19).addBox(-2F, -1F, -2F, 4F, 10F, 4F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(6F, -11F, 0F, -0.38397F, 0F, -0.24435F));
        PartDefinition p_forearm_r = p_arm_r.addOrReplaceChild("forearm_r", CubeListBuilder.create()
            .texOffs(58, 36).addBox(-2.5F, 0F, -2.5F, 5F, 7F, 5F, new CubeDeformation(0F))
            .texOffs(22, 59).addBox(-1F, 6F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 9F, 0F, -0.66323F, 0F, 0.17453F));
        PartDefinition p_hand_r = p_forearm_r.addOrReplaceChild("hand_r", CubeListBuilder.create()
            .texOffs(51, 50).addBox(-1.5F, 0F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(38, 59).addBox(-1.5F, 3F, -1F, 3F, 3F, 0F, new CubeDeformation(0F))
            .texOffs(50, 59).addBox(-2F, 1F, -2.5F, 1F, 2F, 1F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 8F, 0F, -0.43633F, 0F, 0F));
        PartDefinition p_orbit = p_body.addOrReplaceChild("orbit", CubeListBuilder.create(),
            PartPose.offset(0F, 5F, 0F));
        PartDefinition p_ware1 = p_orbit.addOrReplaceChild("ware1", CubeListBuilder.create()
            .texOffs(64, 50).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(55, 59).addBox(-0.5F, -2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(60, 59).addBox(-0.5F, -3F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(-6.5F, 0F, -11.5F));
        PartDefinition p_ware2 = p_orbit.addOrReplaceChild("ware2", CubeListBuilder.create()
            .texOffs(108, 36).addBox(-1F, -2.5F, -2F, 2F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(6.5F, 0F, -11.5F));
        PartDefinition p_ware3 = p_orbit.addOrReplaceChild("ware3", CubeListBuilder.create()
            .texOffs(77, 50).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)),
            PartPose.offset(13F, 0F, 0F));
        PartDefinition p_ware4 = p_orbit.addOrReplaceChild("ware4", CubeListBuilder.create()
            .texOffs(90, 50).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 59).addBox(-1.5F, -2.5F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(65, 59).addBox(-0.5F, -3.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(6.5F, 0F, 11.5F));
        PartDefinition p_ware5 = p_orbit.addOrReplaceChild("ware5", CubeListBuilder.create()
            .texOffs(103, 50).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(70, 59).addBox(-0.5F, -2.5F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(-6.5F, 0F, 11.5F));
        PartDefinition p_ware6 = p_orbit.addOrReplaceChild("ware6", CubeListBuilder.create()
            .texOffs(0, 50).addBox(-2F, -2F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(-13F, 0F, 0F));
        PartDefinition p_eyes = p_head.addOrReplaceChild("eyes", CubeListBuilder.create(),
            PartPose.offset(0F, -6F, -4.5F));
        PartDefinition p_shop_pos = p_orbit.addOrReplaceChild("shop_pos", CubeListBuilder.create(),
            PartPose.offset(0F, -2F, -12F));
        PartDefinition p_ware_hold = p_hand_r.addOrReplaceChild("ware_hold", CubeListBuilder.create(),
            PartPose.offset(0F, 4F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
