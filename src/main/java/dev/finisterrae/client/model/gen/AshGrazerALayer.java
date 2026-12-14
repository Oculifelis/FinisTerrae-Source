package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class AshGrazerALayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(65, 0).addBox(-6F, -4F, -11F, 12F, 11F, 9F, new CubeDeformation(0F))
            .texOffs(0, 22).addBox(-5F, -2F, -3F, 10F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(86, 22).addBox(-4.5F, -2F, 4F, 9F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(0, 0).addBox(-7F, -6F, -12F, 14F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(37, 22).addBox(-6F, -8F, -11.5F, 12F, 2F, 12F, new CubeDeformation(0F))
            .texOffs(84, 39).addBox(-4.5F, -10F, -11F, 9F, 2F, 7F, new CubeDeformation(0F))
            .texOffs(39, 71).addBox(-3F, -11F, -10.5F, 6F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(25, 63).addBox(-5F, -4F, 6F, 10F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 10F, 0F));
        PartDefinition p_tuft0 = p_body.addOrReplaceChild("tuft0", CubeListBuilder.create()
            .texOffs(13, 77).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, -10F, -5F, 0F, 0.3F, 0F));
        PartDefinition p_tuft1 = p_body.addOrReplaceChild("tuft1", CubeListBuilder.create()
            .texOffs(22, 77).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, -10F, -6F, 0F, -0.4F, 0F));
        PartDefinition p_tuft2 = p_body.addOrReplaceChild("tuft2", CubeListBuilder.create()
            .texOffs(31, 77).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offset(-0.5F, -11F, -8F));
        PartDefinition p_tuft3 = p_body.addOrReplaceChild("tuft3", CubeListBuilder.create()
            .texOffs(40, 77).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, -8F, 0F, 0F, 0.2F, 0F));
        PartDefinition p_tuft4 = p_body.addOrReplaceChild("tuft4", CubeListBuilder.create()
            .texOffs(49, 77).addBox(-2F, -4F, 0F, 4F, 4F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, -6F, 3.5F, 0F, -0.3F, 0F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(117, 53).addBox(-1F, -0.5F, -0.5F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(18, 63).addBox(0F, 3F, 0F, 0F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1F, 10.5F, 0.5F, 0F, 0F));
        PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create()
            .texOffs(0, 39).addBox(-3.5F, -3.5F, -5F, 7F, 7F, 6F, new CubeDeformation(0F))
            .texOffs(52, 53).addBox(0F, 3F, -5F, 0F, 3F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -10F, 0.2F, 0F, 0F));
        PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(61, 39).addBox(-3F, -3F, -5F, 6F, 5F, 5F, new CubeDeformation(0F))
            .texOffs(100, 53).addBox(-2.5F, -1.5F, -8F, 5F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(56, 63).addBox(-3.5F, -4F, -5.5F, 7F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(80, 77).addBox(-3.5F, -1.5F, -4F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(87, 77).addBox(2.5F, -1.5F, -4F, 1F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0.5F, -4.5F, 0.15F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(81, 53).addBox(-2F, -0.5F, -5F, 4F, 2F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 2F, -3F, 0.05F, 0F, 0F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
            .texOffs(58, 71).addBox(0F, -1F, -1F, 4F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, -3F, -4F, 0F, 0F, -0.25F));
        PartDefinition p_horntip_l = p_horn_l.addOrReplaceChild("horntip_l", CubeListBuilder.create()
            .texOffs(17, 71).addBox(-1F, -1F, -3F, 2F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(94, 77).addBox(-0.5F, -1.5F, -5F, 1F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.5F, 0F, 0F, 0F, 0.5F, 0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
            .texOffs(58, 77).addBox(0F, 0F, -1F, 3F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, -1F, -1.5F, 0F, -0.5F, 0.4F));
        PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
            .texOffs(71, 71).addBox(-4F, -1F, -1F, 4F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, -3F, -4F, 0F, 0F, 0.25F));
        PartDefinition p_horntip_r = p_horn_r.addOrReplaceChild("horntip_r", CubeListBuilder.create()
            .texOffs(28, 71).addBox(-1F, -1F, -3F, 2F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(101, 77).addBox(-0.5F, -1.5F, -5F, 1F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.5F, 0F, 0F, 0F, -0.5F, 0F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
            .texOffs(69, 77).addBox(-3F, 0F, -1F, 3F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, -1F, -1.5F, 0F, 0.5F, -0.4F));
        PartDefinition p_hip0l = p_body.addOrReplaceChild("hip0l", CubeListBuilder.create()
            .texOffs(27, 39).addBox(-2F, -1F, -2F, 4F, 7F, 4F, new CubeDeformation(0F)), PartPose.offset(4.5F, 6F, -7.5F));
        PartDefinition p_shin0l = p_hip0l.addOrReplaceChild("shin0l", CubeListBuilder.create()
            .texOffs(79, 63).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(105, 63).addBox(-2F, 2F, -2F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_hip1l = p_body.addOrReplaceChild("hip1l", CubeListBuilder.create()
            .texOffs(0, 53).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F, new CubeDeformation(0F)), PartPose.offset(3.8F, 5F, 1F));
        PartDefinition p_shin1l = p_hip1l.addOrReplaceChild("shin1l", CubeListBuilder.create()
            .texOffs(0, 63).addBox(-1F, -1F, -1F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(84, 71).addBox(-1.5F, 4F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 5F, 0F));
        PartDefinition p_hip2l = p_body.addOrReplaceChild("hip2l", CubeListBuilder.create()
            .texOffs(13, 53).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.5F, 4F, 7.5F, 0.25F, 0F, 0F));
        PartDefinition p_shin2l = p_hip2l.addOrReplaceChild("shin2l", CubeListBuilder.create()
            .texOffs(63, 53).addBox(-1F, -1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(97, 71).addBox(-1.5F, 5F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 5F, 0F, -0.25F, 0F, 0F));
        PartDefinition p_hip0r = p_body.addOrReplaceChild("hip0r", CubeListBuilder.create()
            .texOffs(44, 39).addBox(-2F, -1F, -2F, 4F, 7F, 4F, new CubeDeformation(0F)), PartPose.offset(-4.5F, 6F, -7.5F));
        PartDefinition p_shin0r = p_hip0r.addOrReplaceChild("shin0r", CubeListBuilder.create()
            .texOffs(92, 63).addBox(-1.5F, -1F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 71).addBox(-2F, 2F, -2F, 4F, 1F, 4F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_hip1r = p_body.addOrReplaceChild("hip1r", CubeListBuilder.create()
            .texOffs(26, 53).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F, new CubeDeformation(0F)), PartPose.offset(-3.8F, 5F, 1F));
        PartDefinition p_shin1r = p_hip1r.addOrReplaceChild("shin1r", CubeListBuilder.create()
            .texOffs(9, 63).addBox(-1F, -1F, -1F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(110, 71).addBox(-1.5F, 4F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 5F, 0F));
        PartDefinition p_hip2r = p_body.addOrReplaceChild("hip2r", CubeListBuilder.create()
            .texOffs(39, 53).addBox(-1.5F, -1F, -1.5F, 3F, 6F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.5F, 4F, 7.5F, 0.25F, 0F, 0F));
        PartDefinition p_shin2r = p_hip2r.addOrReplaceChild("shin2r", CubeListBuilder.create()
            .texOffs(72, 53).addBox(-1F, -1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(0, 77).addBox(-1.5F, 5F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 5F, 0F, -0.25F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private AshGrazerALayer() {
    }
}
