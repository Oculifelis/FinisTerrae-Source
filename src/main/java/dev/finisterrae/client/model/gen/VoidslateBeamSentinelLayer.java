package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidslateBeamSentinelLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_root = root.addOrReplaceChild("root", CubeListBuilder.create()
            .texOffs(191, 47).addBox(-10F, -8F, -5F, 8F, 8F, 10F, new CubeDeformation(0F))
            .texOffs(191, 66).addBox(-10.5F, -9F, -6F, 9F, 2F, 11F, new CubeDeformation(0F))
            .texOffs(45, 48).addBox(2F, -8F, -5F, 8F, 8F, 10F, new CubeDeformation(0F))
            .texOffs(41, 67).addBox(1.5F, -9F, -6F, 9F, 2F, 11F, new CubeDeformation(0F)), PartPose.offset(0F, 24F, 0F));
        PartDefinition p_body = p_root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10F, -30F, -7F, 20F, 30F, 14F, new CubeDeformation(0F))
            .texOffs(146, 26).addBox(-11F, -4F, -8F, 22F, 4F, 16F, new CubeDeformation(0F))
            .texOffs(69, 26).addBox(-11F, -34F, -8F, 22F, 5F, 16F, new CubeDeformation(0F))
            .texOffs(82, 48).addBox(-7F, -39F, -5F, 14F, 5F, 10F, new CubeDeformation(0F))
            .texOffs(232, 26).addBox(-3F, -43F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(153, 90).addBox(-1.5F, -46.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(9, 81).addBox(-8F, -21F, -8F, 16F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(181, 90).addBox(-6F, -20F, -8.5F, 12F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(31, 89).addBox(-1.5F, -21F, -9F, 3F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(171, 0).addBox(-9F, -28F, -8F, 2F, 24F, 1F, new CubeDeformation(0F))
            .texOffs(178, 0).addBox(7F, -28F, -8F, 2F, 24F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -9F, 0F));
        PartDefinition p_sh_l = p_body.addOrReplaceChild("sh_l", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-5F, -4F, -6F, 10F, 8F, 12F, new CubeDeformation(0F))
            .texOffs(123, 68).addBox(-4F, -6F, -5F, 8F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(160, 68).addBox(-3F, 4F, -4F, 6F, 2F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16F, -32F, 0F, 0.1F, 0F, -0.3F));
        PartDefinition p_sh_r = p_body.addOrReplaceChild("sh_r", CubeListBuilder.create()
            .texOffs(146, 47).addBox(-5F, -4F, -6F, 10F, 8F, 12F, new CubeDeformation(0F))
            .texOffs(82, 79).addBox(-4F, -6F, -5F, 8F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(160, 79).addBox(-3F, 4F, -4F, 6F, 2F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16F, -32F, 0F, 0.1F, 0F, 0.3F));
        PartDefinition p_fist_l = p_body.addOrReplaceChild("fist_l", CubeListBuilder.create()
            .texOffs(69, 0).addBox(-6F, -6F, -6.5F, 12F, 12F, 13F, new CubeDeformation(0F))
            .texOffs(82, 64).addBox(-5F, -10F, -4F, 10F, 4F, 10F, new CubeDeformation(0F))
            .texOffs(44, 81).addBox(-6F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(55, 81).addBox(-3F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(66, 81).addBox(0F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(119, 81).addBox(3F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(237, 0).addBox(5.5F, -4F, -5F, 2F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(189, 80).addBox(-4F, 6.5F, -4F, 8F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(19F, -12F, -4F, 0.2F, 0F, 0.1F));
        PartDefinition p_fist_r = p_body.addOrReplaceChild("fist_r", CubeListBuilder.create()
            .texOffs(120, 0).addBox(-6F, -6F, -6.5F, 12F, 12F, 13F, new CubeDeformation(0F))
            .texOffs(0, 66).addBox(-5F, -10F, -4F, 10F, 4F, 10F, new CubeDeformation(0F))
            .texOffs(130, 81).addBox(-6F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(141, 81).addBox(-3F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(9, 89).addBox(0F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(20, 89).addBox(3F, 0.5F, -8F, 3F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(237, 13).addBox(-7.5F, -4F, -5F, 2F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(222, 80).addBox(-4F, 6.5F, -4F, 8F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-19F, -6F, -8F, 0.2F, 0F, -0.1F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private VoidslateBeamSentinelLayer() {
    }
}
