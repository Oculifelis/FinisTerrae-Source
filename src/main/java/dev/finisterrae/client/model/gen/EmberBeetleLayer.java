package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class EmberBeetleLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(33, 18).addBox(-5F, -1F, -4F, 10F, 3F, 12F, new CubeDeformation(0F))
            .texOffs(0, 0).addBox(-0.5F, -6.6F, -2.5F, 1F, 6F, 11F, new CubeDeformation(0F)), PartPose.offset(0F, 19F, 2F));
        PartDefinition p_ely_l = p_body.addOrReplaceChild("ely_l", CubeListBuilder.create()
            .texOffs(25, 0).addBox(0F, 0F, 0F, 6F, 4F, 12F, new CubeDeformation(0F))
            .texOffs(78, 18).addBox(0F, -1.5F, 1F, 5F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(96, 35).addBox(0F, -2.5F, 2.5F, 3F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(118, 65).addBox(0F, 1F, 12F, 4F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0.5F, -4F, -3F));
        PartDefinition p_ely_r = p_body.addOrReplaceChild("ely_r", CubeListBuilder.create()
            .texOffs(62, 0).addBox(-6F, 0F, 0F, 6F, 4F, 12F, new CubeDeformation(0F))
            .texOffs(0, 35).addBox(-5F, -1.5F, 1F, 5F, 2F, 10F, new CubeDeformation(0F))
            .texOffs(0, 48).addBox(-3F, -2.5F, 2.5F, 3F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(0, 70).addBox(-4F, 1F, 12F, 4F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(-0.5F, -4F, -3F));
        PartDefinition p_pron = p_body.addOrReplaceChild("pron", CubeListBuilder.create()
            .texOffs(61, 35).addBox(-5.5F, -2F, -5.5F, 11F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(14, 57).addBox(-4.5F, -3F, -5F, 9F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, -3F, -3F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(43, 57).addBox(-3F, -2F, -3F, 6F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(62, 57).addBox(-3.5F, 0F, -5F, 7F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(84, 70).addBox(-3.5F, -1.5F, -2F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(89, 70).addBox(2.5F, -1.5F, -2F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -8.5F, 0.15F, 0F, 0F));
        PartDefinition p_horn = p_head.addOrReplaceChild("horn", CubeListBuilder.create()
            .texOffs(45, 65).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(79, 70).addBox(-0.5F, -4F, -1F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -2F, -2.5F, -0.3F, 0F, 0F));
        PartDefinition p_ant_l = p_head.addOrReplaceChild("ant_l", CubeListBuilder.create()
            .texOffs(65, 70).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(108, 65).addBox(-0.5F, -1.5F, -3F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, 0F, -3.5F, 0F, -0.5F, -0.3F));
        PartDefinition p_ant_r = p_head.addOrReplaceChild("ant_r", CubeListBuilder.create()
            .texOffs(72, 70).addBox(-0.5F, -0.5F, -2F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(113, 65).addBox(-0.5F, -1.5F, -3F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, 0F, -3.5F, 0F, 0.5F, 0.3F));
        PartDefinition p_hip0l = p_body.addOrReplaceChild("hip0l", CubeListBuilder.create()
            .texOffs(83, 57).addBox(0F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0.5F, -5F, 0F, 0.75F, -0.4F));
        PartDefinition p_tib0l = p_hip0l.addOrReplaceChild("tib0l", CubeListBuilder.create()
            .texOffs(54, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(101, 48).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(11, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(94, 70).addBox(0.5F, 2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(99, 70).addBox(0.5F, 4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0F, 0F, 0F, 0F, 0.15F));
        PartDefinition p_hip0r = p_body.addOrReplaceChild("hip0r", CubeListBuilder.create()
            .texOffs(98, 57).addBox(-5F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0.5F, -5F, 0F, -0.75F, 0.4F));
        PartDefinition p_tib0r = p_hip0r.addOrReplaceChild("tib0r", CubeListBuilder.create()
            .texOffs(63, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(108, 48).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(20, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(104, 70).addBox(-1.5F, 2F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(109, 70).addBox(-1.5F, 4F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0F, 0F, 0F, 0F, -0.15F));
        PartDefinition p_hip1l = p_body.addOrReplaceChild("hip1l", CubeListBuilder.create()
            .texOffs(113, 57).addBox(0F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0.5F, 0.5F, 0F, -0.15F, -0.4F));
        PartDefinition p_tib1l = p_hip1l.addOrReplaceChild("tib1l", CubeListBuilder.create()
            .texOffs(72, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(115, 48).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(29, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0F, 0F, 0F, 0F, 0.15F));
        PartDefinition p_hip1r = p_body.addOrReplaceChild("hip1r", CubeListBuilder.create()
            .texOffs(0, 65).addBox(-5F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0.5F, 0.5F, 0F, 0.15F, 0.4F));
        PartDefinition p_tib1r = p_hip1r.addOrReplaceChild("tib1r", CubeListBuilder.create()
            .texOffs(81, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(122, 48).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(38, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0F, 0F, 0F, 0F, -0.15F));
        PartDefinition p_hip2l = p_body.addOrReplaceChild("hip2l", CubeListBuilder.create()
            .texOffs(15, 65).addBox(0F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0.5F, 5.5F, 0F, -0.75F, -0.4F));
        PartDefinition p_tib2l = p_hip2l.addOrReplaceChild("tib2l", CubeListBuilder.create()
            .texOffs(90, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(0, 57).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(47, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5F, 0F, 0F, 0F, 0F, 0.15F));
        PartDefinition p_hip2r = p_body.addOrReplaceChild("hip2r", CubeListBuilder.create()
            .texOffs(30, 65).addBox(-5F, -1F, -1F, 5F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0.5F, 5.5F, 0F, 0.75F, 0.4F));
        PartDefinition p_tib2r = p_hip2r.addOrReplaceChild("tib2r", CubeListBuilder.create()
            .texOffs(99, 65).addBox(-1F, -1F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(7, 57).addBox(-0.5F, 1F, -1F, 1F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(56, 70).addBox(-1F, 5F, -1F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.5F, 0F, 0F, 0F, 0F, -0.15F));
        PartDefinition p_ball = root.addOrReplaceChild("ball", CubeListBuilder.create()
            .texOffs(0, 18).addBox(-4F, -4F, -4F, 8F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(21, 48).addBox(-3F, -5F, -3F, 6F, 1F, 6F, new CubeDeformation(0F))
            .texOffs(46, 48).addBox(-3F, 4F, -3F, 6F, 1F, 6F, new CubeDeformation(0F))
            .texOffs(31, 35).addBox(-5F, -3F, -3F, 1F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(46, 35).addBox(4F, -3F, -3F, 1F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(71, 48).addBox(-3F, -3F, -5F, 6F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(86, 48).addBox(-3F, -3F, 4F, 6F, 6F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 19F, -15.5F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private EmberBeetleLayer() {
    }
}
