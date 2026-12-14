package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class CraterToadLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6F, -4F, -5F, 12F, 8F, 11F, new CubeDeformation(0F))
            .texOffs(0, 20).addBox(-5F, -6F, -3F, 10F, 2F, 8F, new CubeDeformation(0F))
            .texOffs(47, 0).addBox(-5F, 4F, -4F, 10F, 2F, 9F, new CubeDeformation(0F))
            .texOffs(47, 39).addBox(-3F, -7F, -1F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(60, 39).addBox(1F, -7F, 1F, 2F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(71, 39).addBox(3F, -6F, -2F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(67, 31).addBox(-6.5F, -3F, 0F, 1F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 17F, 0F, -0.08F, 0F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(37, 20).addBox(-6F, -3F, -5F, 12F, 4F, 5F, new CubeDeformation(0F))
            .texOffs(17, 39).addBox(-6F, -5F, -4F, 4F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(32, 39).addBox(2F, -5F, -4F, 4F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(82, 39).addBox(-5F, -4.5F, -4.3F, 2F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(89, 39).addBox(3F, -4.5F, -4.3F, 2F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1F, -5F, 0.08F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(0, 31).addBox(-5.5F, 0F, -4F, 11F, 2F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 1F, -1F));
        PartDefinition p_sac = p_jaw.addOrReplaceChild("sac", CubeListBuilder.create()
            .texOffs(72, 20).addBox(-3.5F, -0.5F, -2.5F, 7F, 3F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 2F, -1.5F));
        PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(97, 20).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F))
            .texOffs(78, 31).addBox(-2F, 3.5F, -3F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.5F, 2F, -3.5F, 0.15F, 0F, -0.12F));
        PartDefinition p_haunch_l = p_body.addOrReplaceChild("haunch_l", CubeListBuilder.create()
            .texOffs(86, 0).addBox(-2F, -2F, -2.5F, 4F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(33, 31).addBox(-1F, 2.5F, -4F, 3F, 2F, 5F, new CubeDeformation(0F))
            .texOffs(95, 31).addBox(-1F, 4F, -6F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.5F, 2F, 2.5F, 0F, -0.15F, 0F));
        PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(110, 20).addBox(-1.5F, -1F, -1.5F, 3F, 5F, 3F, new CubeDeformation(0F))
            .texOffs(112, 31).addBox(-2F, 3.5F, -3F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.5F, 2F, -3.5F, 0.15F, 0F, 0.12F));
        PartDefinition p_haunch_r = p_body.addOrReplaceChild("haunch_r", CubeListBuilder.create()
            .texOffs(107, 0).addBox(-2F, -2F, -2.5F, 4F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(50, 31).addBox(-2F, 2.5F, -4F, 3F, 2F, 5F, new CubeDeformation(0F))
            .texOffs(0, 39).addBox(-3F, 4F, -6F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.5F, 2F, 2.5F, 0F, 0.15F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private CraterToadLayer() {
    }
}
