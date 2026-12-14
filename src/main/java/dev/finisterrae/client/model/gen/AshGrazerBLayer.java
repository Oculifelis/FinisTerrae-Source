package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class AshGrazerBLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(49, 0).addBox(-4F, -3F, -8F, 8F, 8F, 7F, new CubeDeformation(0F))
            .texOffs(37, 17).addBox(-3.5F, -2F, -1F, 7F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(13, 30).addBox(-3.5F, -2.5F, 5F, 7F, 6F, 5F, new CubeDeformation(0F))
            .texOffs(0, 0).addBox(-5F, -5F, -7F, 10F, 2F, 14F, new CubeDeformation(0F))
            .texOffs(0, 17).addBox(-4F, -7F, -5.5F, 8F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(0, 43).addBox(-3F, -9F, -4F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(0, 52).addBox(-1.5F, -10F, -3F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 4F, 0F));
        PartDefinition p_tuft0 = p_body.addOrReplaceChild("tuft0", CubeListBuilder.create()
            .texOffs(91, 52).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.5F, -9F, -1.5F, 0F, 0.3F, 0F));
        PartDefinition p_tuft1 = p_body.addOrReplaceChild("tuft1", CubeListBuilder.create()
            .texOffs(100, 52).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.5F, -9F, -3F, 0F, -0.4F, 0F));
        PartDefinition p_tuft2 = p_body.addOrReplaceChild("tuft2", CubeListBuilder.create()
            .texOffs(109, 52).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, -7F, 3F, 0F, 0.1F, 0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(73, 43).addBox(-1F, -0.5F, -0.5F, 2F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(25, 43).addBox(0F, 2.5F, 0F, 0F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.5F, 9.5F, 0.7F, 0F, 0F));
        PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-2F, -2F, -10F, 4F, 4F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1F, -7F, -0.75F, 0F, 0F));
        PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(92, 30).addBox(-2.5F, -2.5F, -4.5F, 5F, 4F, 5F, new CubeDeformation(0F))
            .texOffs(32, 43).addBox(-2F, -1.5F, -7.5F, 4F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(82, 43).addBox(-3F, -3.5F, -4.5F, 6F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(31, 57).addBox(-3F, -1F, -3.5F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(38, 57).addBox(2F, -1F, -3.5F, 1F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -9.5F, 0.95F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(103, 43).addBox(-1.5F, -0.5F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.5F, -2.5F, 0.05F, 0F, 0F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
            .texOffs(47, 43).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -2.5F, -1.5F, 0.35F, 0.3F, 0F));
        PartDefinition p_horntip_l = p_horn_l.addOrReplaceChild("horntip_l", CubeListBuilder.create()
            .texOffs(118, 52).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 3.5F, -0.5F, 0F, 0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
            .texOffs(9, 57).addBox(0F, 0F, -1F, 3F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, -1.5F, -0.5F, 0F, -0.6F, 0.5F));
        PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
            .texOffs(60, 43).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, -2.5F, -1.5F, 0.35F, -0.3F, 0F));
        PartDefinition p_horntip_r = p_horn_r.addOrReplaceChild("horntip_r", CubeListBuilder.create()
            .texOffs(0, 57).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 3.5F, -0.5F, 0F, 0F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
            .texOffs(20, 57).addBox(-3F, 0F, -1F, 3F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, -1.5F, -0.5F, 0F, 0.6F, -0.5F));
        PartDefinition p_hip0l = p_body.addOrReplaceChild("hip0l", CubeListBuilder.create()
            .texOffs(64, 17).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 3F, -5.5F, -0.1F, 0F, 0F));
        PartDefinition p_shin0l = p_hip0l.addOrReplaceChild("shin0l", CubeListBuilder.create()
            .texOffs(38, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(13, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, 0.1F, 0F, 0F));
        PartDefinition p_hip1l = p_body.addOrReplaceChild("hip1l", CubeListBuilder.create()
            .texOffs(77, 17).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 3F, 1.5F, -0.1F, 0F, 0F));
        PartDefinition p_shin1l = p_hip1l.addOrReplaceChild("shin1l", CubeListBuilder.create()
            .texOffs(47, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(26, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, 0.1F, 0F, 0F));
        PartDefinition p_hip2l = p_body.addOrReplaceChild("hip2l", CubeListBuilder.create()
            .texOffs(90, 17).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 3F, 7.5F, 0.3F, 0F, 0F));
        PartDefinition p_shin2l = p_hip2l.addOrReplaceChild("shin2l", CubeListBuilder.create()
            .texOffs(56, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(39, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, -0.3F, 0F, 0F));
        PartDefinition p_hip0r = p_body.addOrReplaceChild("hip0r", CubeListBuilder.create()
            .texOffs(103, 17).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, 3F, -5.5F, -0.1F, 0F, 0F));
        PartDefinition p_shin0r = p_hip0r.addOrReplaceChild("shin0r", CubeListBuilder.create()
            .texOffs(65, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(52, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, 0.1F, 0F, 0F));
        PartDefinition p_hip1r = p_body.addOrReplaceChild("hip1r", CubeListBuilder.create()
            .texOffs(116, 17).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, 3F, 1.5F, -0.1F, 0F, 0F));
        PartDefinition p_shin1r = p_hip1r.addOrReplaceChild("shin1r", CubeListBuilder.create()
            .texOffs(74, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(65, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, 0.1F, 0F, 0F));
        PartDefinition p_hip2r = p_body.addOrReplaceChild("hip2r", CubeListBuilder.create()
            .texOffs(0, 30).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, 3F, 7.5F, 0.3F, 0F, 0F));
        PartDefinition p_shin2r = p_hip2r.addOrReplaceChild("shin2r", CubeListBuilder.create()
            .texOffs(83, 30).addBox(-1F, -1F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(78, 52).addBox(-1.5F, 8F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 8F, 0F, -0.3F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private AshGrazerBLayer() {
    }
}
