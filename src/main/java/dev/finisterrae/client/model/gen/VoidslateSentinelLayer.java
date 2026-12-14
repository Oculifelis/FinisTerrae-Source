package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidslateSentinelLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_root = root.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0F, 21F, 0F));
        PartDefinition p_hips = p_root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(182, 38).addBox(-8F, -3F, -5F, 16F, 5F, 10F, new CubeDeformation(0F))
            .texOffs(159, 69).addBox(-4F, 2F, -6F, 8F, 10F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -24F, 0F));
        PartDefinition p_leg_l = p_hips.addOrReplaceChild("leg_l", CubeListBuilder.create()
            .texOffs(153, 22).addBox(-3.5F, 0F, -3.5F, 7F, 10F, 7F, new CubeDeformation(0F))
            .texOffs(222, 68).addBox(-4F, 9F, -4.5F, 8F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(41, 64).addBox(-3.5F, 13F, -4.5F, 7F, 5F, 8F, new CubeDeformation(0F)), PartPose.offset(4F, 0F, 0F));
        PartDefinition p_leg_r = p_hips.addOrReplaceChild("leg_r", CubeListBuilder.create()
            .texOffs(118, 30).addBox(-3.5F, 0F, -3.5F, 7F, 10F, 7F, new CubeDeformation(0F))
            .texOffs(0, 69).addBox(-4F, 9F, -4.5F, 8F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(72, 64).addBox(-3.5F, 13F, -4.5F, 7F, 5F, 8F, new CubeDeformation(0F)), PartPose.offset(-4F, 0F, 0F));
        PartDefinition p_torso = p_hips.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(67, 0).addBox(-9F, -18F, -5.5F, 18F, 18F, 11F, new CubeDeformation(0F))
            .texOffs(132, 69).addBox(-6F, -15F, -6.5F, 12F, 10F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -3F, 0F));
        PartDefinition p_pld_l = p_torso.addOrReplaceChild("pld_l", CubeListBuilder.create()
            .texOffs(194, 20).addBox(-4F, -2F, -6.5F, 12F, 4F, 13F, new CubeDeformation(0F))
            .texOffs(50, 48).addBox(-2.5F, 2F, -6F, 11F, 3F, 12F, new CubeDeformation(0F))
            .texOffs(193, 54).addBox(-0.5F, 5F, -5.5F, 9F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, -17F, 0F, 0F, 0F, -0.25F));
        PartDefinition p_pld_r = p_torso.addOrReplaceChild("pld_r", CubeListBuilder.create()
            .texOffs(67, 30).addBox(-8F, -2F, -6.5F, 12F, 4F, 13F, new CubeDeformation(0F))
            .texOffs(97, 48).addBox(-8.5F, 2F, -6F, 11F, 3F, 12F, new CubeDeformation(0F))
            .texOffs(0, 55).addBox(-8.5F, 5F, -5.5F, 9F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, -17F, 0F, 0F, 0F, 0.25F));
        PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(153, 0).addBox(-5F, -11F, -5F, 10F, 11F, 10F, new CubeDeformation(0F))
            .texOffs(0, 82).addBox(-4F, -7F, -6F, 8F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(222, 81).addBox(-1F, -5F, -6F, 2F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(194, 0).addBox(-1F, -17F, -6F, 2F, 7F, 12F, new CubeDeformation(0F))
            .texOffs(144, 54).addBox(-6F, -2F, -6F, 12F, 2F, 12F, new CubeDeformation(0F)), PartPose.offset(0F, -18F, 0F));
        PartDefinition p_arm_l = p_torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-3F, 0F, -3F, 6F, 10F, 6F, new CubeDeformation(0F))
            .texOffs(103, 64).addBox(-3.5F, 9F, -3.5F, 7F, 6F, 7F, new CubeDeformation(0F))
            .texOffs(33, 78).addBox(-3F, 15F, -3F, 6F, 4F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(11F, -15F, 0F, -0.6F, 0F, 0.35F));
        PartDefinition p_arm_r = p_torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(25, 38).addBox(-3F, 0F, -3F, 6F, 10F, 6F, new CubeDeformation(0F))
            .texOffs(193, 68).addBox(-3.5F, 9F, -3.5F, 7F, 6F, 7F, new CubeDeformation(0F))
            .texOffs(58, 78).addBox(-3F, 15F, -3F, 6F, 4F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-11F, -15F, 0F, -0.6F, 0F, -0.35F));
        PartDefinition p_sword = p_root.addOrReplaceChild("sword", CubeListBuilder.create()
            .texOffs(54, 0).addBox(-2F, -28F, -1F, 4F, 28F, 2F, new CubeDeformation(0F))
            .texOffs(144, 0).addBox(-0.5F, -27F, -1.5F, 1F, 24F, 3F, new CubeDeformation(0F))
            .texOffs(126, 0).addBox(-3F, -28F, -1.5F, 1F, 26F, 3F, new CubeDeformation(0F))
            .texOffs(135, 0).addBox(2F, -28F, -1.5F, 1F, 26F, 3F, new CubeDeformation(0F))
            .texOffs(104, 81).addBox(-8F, -31F, -2F, 16F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(178, 69).addBox(-1.5F, -38F, -1.5F, 3F, 7F, 3F, new CubeDeformation(0F))
            .texOffs(83, 78).addBox(-2.5F, -41F, -2.5F, 5F, 3F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, -4F, -10F));
        PartDefinition p_cape = p_torso.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.offset(0F, -17F, 5.5F));
        PartDefinition p_shield = p_cape.addOrReplaceChild("shield", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10F, -8F, 0F, 20F, 34F, 3F, new CubeDeformation(0F))
            .texOffs(145, 82).addBox(-11F, -10F, 1F, 22F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(47, 0).addBox(-1F, -6F, 3F, 2F, 30F, 1F, new CubeDeformation(0F))
            .texOffs(229, 81).addBox(-5F, 4F, 3F, 10F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(6F, 5F, 1.5F, 0.08F, 0.5F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private VoidslateSentinelLayer() {
    }
}
