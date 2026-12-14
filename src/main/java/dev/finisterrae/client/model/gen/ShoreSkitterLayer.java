package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class ShoreSkitterLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 10).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(0, 0).addBox(-4.5F, -1F, -4F, 9F, 1F, 8F, new CubeDeformation(0F))
            .texOffs(35, 0).addBox(-3.5F, -3F, -3F, 7F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(43, 10).addBox(-1.5F, -4F, -2F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(25, 10).addBox(0F, -6F, -2.5F, 0F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(0, 19).addBox(-2F, -0.5F, 4F, 4F, 2F, 2F, new CubeDeformation(0F)), PartPose.offset(0F, 11F, 0F));
        PartDefinition p_stalk_l = p_body.addOrReplaceChild("stalk_l", CubeListBuilder.create()
            .texOffs(27, 24).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F))
            .texOffs(13, 19).addBox(-1F, -5F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -2.5F, -2.5F, 0.2F, 0F, 0.3F));
        PartDefinition p_stalk_r = p_body.addOrReplaceChild("stalk_r", CubeListBuilder.create()
            .texOffs(32, 24).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F))
            .texOffs(22, 19).addBox(-1F, -5F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -2.5F, -2.5F, 0.2F, 0F, -0.3F));
        PartDefinition p_sucker = p_body.addOrReplaceChild("sucker", CubeListBuilder.create()
            .texOffs(38, 10).addBox(-0.5F, 0F, -0.5F, 1F, 6F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.5F, -2.5F, -0.54F, 0F, 0F));
        PartDefinition p_sucker_tip = p_sucker.addOrReplaceChild("sucker_tip", CubeListBuilder.create()
            .texOffs(37, 24).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 6F, 0F, 0.29F, 0F, 0F));
        PartDefinition p_cup = p_sucker_tip.addOrReplaceChild("cup", CubeListBuilder.create()
            .texOffs(42, 24).addBox(-1F, 0F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 3F, 0F, 0.25F, 0F, 0F));
        PartDefinition p_hip0l = p_body.addOrReplaceChild("hip0l", CubeListBuilder.create(), PartPose.offsetAndRotation(3.5F, 1F, -2.5F, 0F, 0.5337F, 0F));
        PartDefinition p_femur0l = p_hip0l.addOrReplaceChild("femur0l", CubeListBuilder.create()
            .texOffs(39, 44).addBox(0F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.8378F));
        PartDefinition p_shin0l = p_femur0l.addOrReplaceChild("shin0l", CubeListBuilder.create()
            .texOffs(0, 29).addBox(0F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(31, 19).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, 1.9977F));
        PartDefinition p_hip0r = p_body.addOrReplaceChild("hip0r", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.5F, 1F, -2.5F, 0F, -0.5337F, 0F));
        PartDefinition p_femur0r = p_hip0r.addOrReplaceChild("femur0r", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-7F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.8378F));
        PartDefinition p_shin0r = p_femur0r.addOrReplaceChild("shin0r", CubeListBuilder.create()
            .texOffs(0, 32).addBox(-18F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(40, 19).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, -1.9977F));
        PartDefinition p_hip1l = p_body.addOrReplaceChild("hip1l", CubeListBuilder.create(), PartPose.offset(3.5F, 1F, 0F));
        PartDefinition p_femur1l = p_hip1l.addOrReplaceChild("femur1l", CubeListBuilder.create()
            .texOffs(17, 47).addBox(0F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.8378F));
        PartDefinition p_shin1l = p_femur1l.addOrReplaceChild("shin1l", CubeListBuilder.create()
            .texOffs(0, 35).addBox(0F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(49, 19).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, 1.9977F));
        PartDefinition p_hip1r = p_body.addOrReplaceChild("hip1r", CubeListBuilder.create(), PartPose.offset(-3.5F, 1F, 0F));
        PartDefinition p_femur1r = p_hip1r.addOrReplaceChild("femur1r", CubeListBuilder.create()
            .texOffs(34, 47).addBox(-7F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.8378F));
        PartDefinition p_shin1r = p_femur1r.addOrReplaceChild("shin1r", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-18F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(0, 24).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, -1.9977F));
        PartDefinition p_hip2l = p_body.addOrReplaceChild("hip2l", CubeListBuilder.create(), PartPose.offsetAndRotation(3.5F, 1F, 2.5F, 0F, -0.5337F, 0F));
        PartDefinition p_femur2l = p_hip2l.addOrReplaceChild("femur2l", CubeListBuilder.create()
            .texOffs(0, 50).addBox(0F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.8378F));
        PartDefinition p_shin2l = p_femur2l.addOrReplaceChild("shin2l", CubeListBuilder.create()
            .texOffs(0, 41).addBox(0F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(9, 24).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, 1.9977F));
        PartDefinition p_hip2r = p_body.addOrReplaceChild("hip2r", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.5F, 1F, 2.5F, 0F, 0.5337F, 0F));
        PartDefinition p_femur2r = p_hip2r.addOrReplaceChild("femur2r", CubeListBuilder.create()
            .texOffs(17, 50).addBox(-7F, -0.5F, -0.5F, 7F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.8378F));
        PartDefinition p_shin2r = p_femur2r.addOrReplaceChild("shin2r", CubeListBuilder.create()
            .texOffs(0, 44).addBox(-18F, -0.5F, -0.5F, 18F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(18, 24).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, -1.9977F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private ShoreSkitterLayer() {
    }
}
