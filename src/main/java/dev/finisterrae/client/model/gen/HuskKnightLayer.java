package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class HuskKnightLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(13, 24).addBox(-7F, -3F, -4F, 14F, 5F, 8F, new CubeDeformation(0F))
            .texOffs(246, 17).addBox(-6F, 2F, -4.5F, 4F, 12F, 1F, new CubeDeformation(0F))
            .texOffs(150, 17).addBox(-2F, 2F, -4.5F, 4F, 15F, 1F, new CubeDeformation(0F))
            .texOffs(235, 17).addBox(2F, 2F, -4.5F, 4F, 13F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 3F, 0F));
        PartDefinition p_leg_l = p_hips.addOrReplaceChild("leg_l", CubeListBuilder.create()
            .texOffs(201, 0).addBox(-3F, 0F, -3F, 6F, 10F, 6F, new CubeDeformation(0F))
            .texOffs(195, 32).addBox(-3.5F, 10F, -4F, 7F, 4F, 7F, new CubeDeformation(0F))
            .texOffs(95, 19).addBox(-3F, 14F, -4F, 6F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4F, 0F, 0F, -0.2F, 0F, 0F));
        PartDefinition p_leg_r = p_hips.addOrReplaceChild("leg_r", CubeListBuilder.create()
            .texOffs(226, 0).addBox(-3F, 0F, -3F, 6F, 10F, 6F, new CubeDeformation(0F))
            .texOffs(83, 34).addBox(-3.5F, 10F, -4F, 7F, 4F, 7F, new CubeDeformation(0F))
            .texOffs(122, 19).addBox(-3F, 14F, -4F, 6F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4F, 0F, 0F, 0.2F, 0F, 0F));
        PartDefinition p_torso = p_hips.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(13, 0).addBox(-7F, -15F, -4F, 14F, 15F, 8F, new CubeDeformation(0F))
            .texOffs(112, 34).addBox(-6F, -14F, -5F, 12F, 9F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, 0F, 0.15F, 0.2F, 0F));
        PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(58, 0).addBox(-4.5F, -10F, -4.5F, 9F, 10F, 9F, new CubeDeformation(0F))
            .texOffs(13, 44).addBox(-3.5F, -6F, -5F, 7F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(40, 38).addBox(-3.5F, -4F, -5F, 7F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -15F, -1F, 0.1F, -0.2F, 0F));
        PartDefinition p_horn_m1 = p_head.addOrReplaceChild("horn-1", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-1.5F, -10F, -1.5F, 3F, 10F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4F, -8F, 0F, 0.5F, 0F, -1.1F));
        PartDefinition p_horn2_m1 = p_horn_m1.addOrReplaceChild("horn2-1", CubeListBuilder.create()
            .texOffs(83, 20).addBox(-1F, -10F, -1F, 2F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(241, 32).addBox(-0.5F, -13F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, 0.9F));
        PartDefinition p_horn1 = p_head.addOrReplaceChild("horn1", CubeListBuilder.create()
            .texOffs(161, 32).addBox(-1.5F, -10F, -1.5F, 3F, 10F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4F, -8F, 0F, 0.5F, 0F, 1.1F));
        PartDefinition p_horn21 = p_horn1.addOrReplaceChild("horn21", CubeListBuilder.create()
            .texOffs(246, 31).addBox(-1F, -10F, -1F, 2F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(241, 37).addBox(-0.5F, -13F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, -0.9F));
        PartDefinition p_pld = p_torso.addOrReplaceChild("pld", CubeListBuilder.create()
            .texOffs(95, 0).addBox(-10F, -2.5F, -6.5F, 14F, 5F, 13F, new CubeDeformation(0F))
            .texOffs(150, 0).addBox(-10.5F, 2.5F, -6F, 13F, 4F, 12F, new CubeDeformation(0F))
            .texOffs(161, 17).addBox(-10.5F, 6.5F, -5.5F, 11F, 3F, 11F, new CubeDeformation(0F))
            .texOffs(139, 34).addBox(-5F, -6.5F, -5F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(148, 34).addBox(-5F, -6.5F, -1F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(58, 35).addBox(-5F, -6.5F, 3F, 2F, 5F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8F, -15F, 0F, 0F, 0F, 0.3F));
        PartDefinition p_arm_r = p_torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(58, 20).addBox(-3F, 0F, -3F, 6F, 8F, 6F, new CubeDeformation(0F))
            .texOffs(206, 17).addBox(-3.5F, 8F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-9F, -12F, 0F, -0.6F, 0F, 0.15F));
        PartDefinition p_sword = p_arm_r.addOrReplaceChild("sword", CubeListBuilder.create()
            .texOffs(67, 35).addBox(-1F, -4F, -1F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(0, 42).addBox(-1.5F, -6F, -1.5F, 3F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(13, 38).addBox(-5F, 1F, -1.5F, 10F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(0, 0).addBox(-2.5F, 3F, -0.5F, 5F, 26F, 1F, new CubeDeformation(0F))
            .texOffs(70, 43).addBox(-2.5F, 29F, -0.5F, 4F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 14F, 0F, -0.5F, 0F, 0F));
        PartDefinition p_arm_l = p_torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(224, 32).addBox(-2F, 0F, -2F, 4F, 7F, 4F, new CubeDeformation(0F))
            .texOffs(57, 43).addBox(-1.5F, 7F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(174, 32).addBox(-2.5F, 8F, -2.5F, 5F, 7F, 5F, new CubeDeformation(0F))
            .texOffs(139, 42).addBox(-2F, -1F, -2F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8F, -13F, 0F, -0.1F, 0F, -0.2F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private HuskKnightLayer() {
    }
}
