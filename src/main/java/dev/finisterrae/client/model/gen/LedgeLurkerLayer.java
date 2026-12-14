package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class LedgeLurkerLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8F, 0F, -7F, 16F, 3F, 15F, new CubeDeformation(0F))
            .texOffs(63, 0).addBox(-7F, -2F, -6F, 13F, 2F, 13F, new CubeDeformation(0F))
            .texOffs(23, 33).addBox(-4F, -3F, -4F, 8F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(110, 33).addBox(3F, -3F, 2F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(54, 33).addBox(-9F, 0F, 1F, 2F, 2F, 5F, new CubeDeformation(0F))
            .texOffs(69, 33).addBox(6F, -2F, -7F, 3F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(0, 19).addBox(-6F, 3F, -6F, 12F, 1F, 12F, new CubeDeformation(0F))
            .texOffs(74, 45).addBox(-4.5F, 1F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(79, 45).addBox(-3F, 1F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(84, 45).addBox(-0.5F, 1F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(89, 45).addBox(1F, 1F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(94, 45).addBox(3.5F, 1F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(99, 45).addBox(5.5F, 0F, -7.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 20F, 0F));
        PartDefinition p_mand_l = p_body.addOrReplaceChild("mand_l", CubeListBuilder.create()
            .texOffs(84, 33).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(54, 45).addBox(-1F, -1F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(104, 45).addBox(-2F, -1F, -5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5F, 2F, -7F, 0F, -0.35F, 0F));
        PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(99, 19).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7.5F, 1F, -3F, 0F, 0.25F, 0F));
        PartDefinition p_fore_l = p_arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create()
            .texOffs(49, 19).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(36, 45).addBox(-1F, -1F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(59, 45).addBox(-1.5F, -1F, 11F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 9F, 0F, 2.9F, 0F));
        PartDefinition p_leg0l = p_body.addOrReplaceChild("leg0l", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-1F, 0F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(6F, 3F, -3.5F, 0F, 0F, -0.5F));
        PartDefinition p_leg1l = p_body.addOrReplaceChild("leg1l", CubeListBuilder.create()
            .texOffs(9, 45).addBox(-1F, 0F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(6F, 3F, 3.5F, 0F, 0F, -0.5F));
        PartDefinition p_mand_r = p_body.addOrReplaceChild("mand_r", CubeListBuilder.create()
            .texOffs(97, 33).addBox(-1F, -1F, -4F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(64, 45).addBox(0F, -1F, -5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(109, 45).addBox(1F, -1F, -5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5F, 2F, -7F, 0F, 0.35F, 0F));
        PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-1F, -1F, 0F, 2F, 2F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7.5F, 1F, -3F, 0F, -0.25F, 0F));
        PartDefinition p_fore_r = p_arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create()
            .texOffs(74, 19).addBox(-1F, -1F, 0F, 2F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(45, 45).addBox(-1F, -1F, 10F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(69, 45).addBox(0.5F, -1F, 11F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 9F, 0F, -2.9F, 0F));
        PartDefinition p_leg0r = p_body.addOrReplaceChild("leg0r", CubeListBuilder.create()
            .texOffs(18, 45).addBox(-1F, 0F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-6F, 3F, -3.5F, 0F, 0F, 0.5F));
        PartDefinition p_leg1r = p_body.addOrReplaceChild("leg1r", CubeListBuilder.create()
            .texOffs(27, 45).addBox(-1F, 0F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-6F, 3F, 3.5F, 0F, 0F, 0.5F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private LedgeLurkerLayer() {
    }
}
