package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class AshHeronLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 10F, new CubeDeformation(0F))
            .texOffs(0, 27).addBox(-2.5F, -1F, -6F, 5F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(56, 27).addBox(-1F, 0.5F, -6.5F, 2F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(0, 17).addBox(-2.5F, 3F, -4F, 5F, 1F, 8F, new CubeDeformation(0F))
            .texOffs(108, 17).addBox(-2F, -2F, 5F, 4F, 2F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, -0.25F, 0F, 0F));
        PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create()
            .texOffs(33, 0).addBox(-0.05F, 0F, 0F, 1F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(68, 17).addBox(-0.05F, 1F, 9F, 1F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, -2.95F, -3F, 0.08F, 0F, 0F));
        PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create()
            .texOffs(54, 0).addBox(-0.95F, 0F, 0F, 1F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(79, 17).addBox(-0.95F, 1F, 9F, 1F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, -2.95F, -3F, 0.08F, 0F, 0F));
        PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(88, 0).addBox(-1F, -6F, -1.5F, 2F, 9F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -2F, -5F, 0.45F, 0F, 0F));
        PartDefinition p_neck2 = p_neck.addOrReplaceChild("neck2", CubeListBuilder.create()
            .texOffs(44, 17).addBox(-1F, -6.05F, 0.05F, 2F, 6F, 2F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0F, -6F, -1.5F, -1F, 0F, 0F));
        PartDefinition p_head = p_neck2.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(53, 17).addBox(-1.5F, -2.5F, -2F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(63, 27).addBox(-1.7F, -1.8F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(68, 27).addBox(0.7F, -1.8F, -1.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(27, 17).addBox(-0.5F, -1.5F, -8F, 1F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(13, 27).addBox(-0.5F, -0.5F, -6F, 1F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(73, 27).addBox(-0.5F, -1.5F, -9F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(75, 0).addBox(0F, -6F, 0F, 0F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -5F, 1F, 0.75F, 0F, 0F));
        PartDefinition p_thigh_l = p_body.addOrReplaceChild("thigh_l", CubeListBuilder.create()
            .texOffs(90, 17).addBox(-1F, -2F, -1F, 2F, 5F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.25F, 2.5F, 0.5F, 0.25F, 0F, 0F));
        PartDefinition p_shank_l = p_thigh_l.addOrReplaceChild("shank_l", CubeListBuilder.create()
            .texOffs(97, 0).addBox(-0.5F, -1F, -0.5F, 1F, 10F, 1F, new CubeDeformation(0F))
            .texOffs(78, 27).addBox(-0.5F, 4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.1F))
            .texOffs(24, 27).addBox(-0.5F, 9F, -3.5F, 1F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(42, 27).addBox(1F, 9F, -2.5F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(83, 27).addBox(-0.5F, 9F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 3F, 0F));
        PartDefinition p_thigh_r = p_body.addOrReplaceChild("thigh_r", CubeListBuilder.create()
            .texOffs(99, 17).addBox(-1F, -2F, -1F, 2F, 5F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.25F, 2.5F, 0.5F, 0.25F, 0F, 0F));
        PartDefinition p_shank_r = p_thigh_r.addOrReplaceChild("shank_r", CubeListBuilder.create()
            .texOffs(102, 0).addBox(-0.5F, -1F, -0.5F, 1F, 10F, 1F, new CubeDeformation(0F))
            .texOffs(88, 27).addBox(-0.5F, 4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.1F))
            .texOffs(33, 27).addBox(-0.5F, 9F, -3.5F, 1F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(49, 27).addBox(-2F, 9F, -2.5F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(93, 27).addBox(-0.5F, 9F, 0.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 3F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private AshHeronLayer() {
    }
}
