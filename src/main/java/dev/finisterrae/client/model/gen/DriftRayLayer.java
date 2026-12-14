package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DriftRayLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8F, -2.5F, -14F, 16F, 5F, 28F, new CubeDeformation(0F))
            .texOffs(63, 59).addBox(-5F, -3.5F, -9F, 10F, 1F, 17F, new CubeDeformation(0F)), PartPose.offset(0F, 16F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(191, 59).addBox(-6F, -1.5F, -4F, 12F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(47, 80).addBox(5.5F, -0.5F, -3F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(52, 80).addBox(-6.5F, -0.5F, -3F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0.5F, -14F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
            .texOffs(228, 59).addBox(-1F, -0.5F, -7F, 2F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5F, 0F, -4F, 0.1F, 0.12F, 0F));
        PartDefinition p_horn_l_tip = p_horn_l.addOrReplaceChild("horn_l_tip", CubeListBuilder.create()
            .texOffs(21, 80).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -7F, 0F, -0.54F, 0F));
        PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
            .texOffs(0, 80).addBox(-1F, -0.5F, -7F, 2F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5F, 0F, -4F, 0.1F, -0.12F, 0F));
        PartDefinition p_horn_r_tip = p_horn_r.addOrReplaceChild("horn_r_tip", CubeListBuilder.create()
            .texOffs(34, 80).addBox(-0.5F, -0.5F, -4F, 1F, 1F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -7F, 0F, 0.54F, 0F));
        PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create()
            .texOffs(89, 0).addBox(0F, -1F, -13F, 12F, 2F, 27F, new CubeDeformation(0F)), PartPose.offset(8F, 0F, 0F));
        PartDefinition p_wing_l2 = p_wing_l.addOrReplaceChild("wing_l2", CubeListBuilder.create()
            .texOffs(0, 34).addBox(0F, -1F, -10F, 11F, 2F, 22F, new CubeDeformation(0F)), PartPose.offset(12F, 0F, 0F));
        PartDefinition p_wing_l3 = p_wing_l2.addOrReplaceChild("wing_l3", CubeListBuilder.create()
            .texOffs(134, 34).addBox(-1F, -0.5F, -1F, 12F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, -0.1F));
        PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create()
            .texOffs(168, 0).addBox(-12F, -1F, -13F, 12F, 2F, 27F, new CubeDeformation(0F)), PartPose.offset(-8F, 0F, 0F));
        PartDefinition p_wing_r2 = p_wing_r.addOrReplaceChild("wing_r2", CubeListBuilder.create()
            .texOffs(67, 34).addBox(-11F, -1F, -10F, 11F, 2F, 22F, new CubeDeformation(0F)), PartPose.offset(-12F, 0F, 0F));
        PartDefinition p_wing_r3 = p_wing_r2.addOrReplaceChild("wing_r3", CubeListBuilder.create()
            .texOffs(0, 59).addBox(-11F, -0.5F, -1F, 12F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, 0.1F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(118, 59).addBox(-1F, -1F, -1F, 2F, 2F, 13F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 14F));
        PartDefinition p_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
            .texOffs(149, 59).addBox(-0.5F, -0.5F, -1F, 1F, 1F, 9F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 12F));
        PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
            .texOffs(170, 59).addBox(-0.5F, -0.5F, -1F, 1F, 1F, 9F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 8F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    private DriftRayLayer() {
    }
}
