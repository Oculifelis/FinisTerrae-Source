package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class AshMothLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(100, 0).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(44, 31).addBox(-3F, -3F, -3.5F, 6F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(74, 31).addBox(-2F, 2F, -2F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offset(0F, 11F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(14, 31).addBox(-2F, -2F, -3F, 4F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(9, 41).addBox(-3F, -1.5F, -2.5F, 1F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(16, 41).addBox(2F, -1.5F, -2.5F, 1F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -3.5F, 0.2F, 0F, 0F));
        PartDefinition p_ant_l = p_head.addOrReplaceChild("ant_l", CubeListBuilder.create()
            .texOffs(0, 31).addBox(0F, -6F, -3F, 0F, 6F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1F, -2F, -2.5F, -0.55F, 0F, 0.35F));
        PartDefinition p_ant_r = p_head.addOrReplaceChild("ant_r", CubeListBuilder.create()
            .texOffs(7, 31).addBox(0F, -6F, -3F, 0F, 6F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1F, -2F, -2.5F, -0.55F, 0F, -0.35F));
        PartDefinition p_abd = p_body.addOrReplaceChild("abd", CubeListBuilder.create()
            .texOffs(29, 31).addBox(-2F, -2F, 0F, 4F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(61, 31).addBox(-1.5F, -1.5F, 3F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 41).addBox(-1F, -1F, 6F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 3F, 0.3F, 0F, 0F));
        PartDefinition p_fwing_l = p_body.addOrReplaceChild("fwing_l", CubeListBuilder.create()
            .texOffs(0, 0).addBox(0F, -16F, -4F, 0F, 16F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -2.5F, -1.5F, 0.1F, 0F, 0.62F));
        PartDefinition p_hwing_l = p_body.addOrReplaceChild("hwing_l", CubeListBuilder.create()
            .texOffs(58, 0).addBox(0F, -11F, -1F, 0F, 11F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -1.5F, 1.5F, -0.15F, 0F, 0.95F));
        PartDefinition p_leg0l = p_body.addOrReplaceChild("leg0l", CubeListBuilder.create()
            .texOffs(91, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, 2.5F, -2F, -0.35F, 0F, -0.75F));
        PartDefinition p_leg1l = p_body.addOrReplaceChild("leg1l", CubeListBuilder.create()
            .texOffs(96, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, 2.5F, 0F, 0F, 0F, -0.75F));
        PartDefinition p_leg2l = p_body.addOrReplaceChild("leg2l", CubeListBuilder.create()
            .texOffs(101, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, 2.5F, 2F, 0.35F, 0F, -0.75F));
        PartDefinition p_fwing_r = p_body.addOrReplaceChild("fwing_r", CubeListBuilder.create()
            .texOffs(29, 0).addBox(0F, -16F, -4F, 0F, 16F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -2.5F, -1.5F, 0.1F, 0F, -0.62F));
        PartDefinition p_hwing_r = p_body.addOrReplaceChild("hwing_r", CubeListBuilder.create()
            .texOffs(79, 0).addBox(0F, -11F, -1F, 0F, 11F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -1.5F, 1.5F, -0.15F, 0F, -0.95F));
        PartDefinition p_leg0r = p_body.addOrReplaceChild("leg0r", CubeListBuilder.create()
            .texOffs(106, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, 2.5F, -2F, -0.35F, 0F, 0.75F));
        PartDefinition p_leg1r = p_body.addOrReplaceChild("leg1r", CubeListBuilder.create()
            .texOffs(111, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, 2.5F, 0F, 0F, 0F, 0.75F));
        PartDefinition p_leg2r = p_body.addOrReplaceChild("leg2r", CubeListBuilder.create()
            .texOffs(116, 31).addBox(-0.5F, 0F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, 2.5F, 2F, 0.35F, 0F, 0.75F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private AshMothLayer() {
    }
}
