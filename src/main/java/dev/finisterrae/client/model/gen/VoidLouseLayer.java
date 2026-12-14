package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidLouseLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
            .texOffs(23, 15).addBox(-3.5F, 0F, 0F, 7F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 19F, -8F));
        PartDefinition p_leg0l = p_seg0.addOrReplaceChild("leg0l", CubeListBuilder.create()
            .texOffs(0, 28).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg0r = p_seg0.addOrReplaceChild("leg0r", CubeListBuilder.create()
            .texOffs(11, 28).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create()
            .texOffs(25, 8).addBox(-4F, 0F, 0F, 8F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_leg1l = p_seg1.addOrReplaceChild("leg1l", CubeListBuilder.create()
            .texOffs(22, 28).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg1r = p_seg1.addOrReplaceChild("leg1r", CubeListBuilder.create()
            .texOffs(33, 28).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
            .texOffs(30, 0).addBox(-4.5F, 0F, 0F, 9F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_leg2l = p_seg2.addOrReplaceChild("leg2l", CubeListBuilder.create()
            .texOffs(44, 28).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.5F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg2r = p_seg2.addOrReplaceChild("leg2r", CubeListBuilder.create()
            .texOffs(0, 31).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.5F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
            .texOffs(0, 8).addBox(-4.5F, 0F, 0F, 9F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_leg3l = p_seg3.addOrReplaceChild("leg3l", CubeListBuilder.create()
            .texOffs(11, 31).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.5F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg3r = p_seg3.addOrReplaceChild("leg3r", CubeListBuilder.create()
            .texOffs(22, 31).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.5F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
            .texOffs(0, 15).addBox(-4F, 0F, 0F, 8F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_leg4l = p_seg4.addOrReplaceChild("leg4l", CubeListBuilder.create()
            .texOffs(33, 31).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg4r = p_seg4.addOrReplaceChild("leg4r", CubeListBuilder.create()
            .texOffs(44, 31).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
            .texOffs(44, 15).addBox(-3.5F, 0F, 0F, 7F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_leg5l = p_seg5.addOrReplaceChild("leg5l", CubeListBuilder.create()
            .texOffs(0, 34).addBox(0F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, 2.5F, 1.5F, 0F, 0F, 0.62F));
        PartDefinition p_leg5r = p_seg5.addOrReplaceChild("leg5r", CubeListBuilder.create()
            .texOffs(11, 34).addBox(-4F, -0.5F, -0.5F, 4F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, 2.5F, 1.5F, 0F, 0F, -0.62F));
        PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create()
            .texOffs(19, 22).addBox(-2.5F, 0F, 0F, 5F, 2F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 2.5F));
        PartDefinition p_head = p_seg0.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-3F, 0F, -3F, 6F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(22, 34).addBox(-3.3F, 0.6F, -2.6F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(27, 34).addBox(2.3F, 0.6F, -2.6F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0.5F, 0F));
        PartDefinition p_feeler_l = p_head.addOrReplaceChild("feeler_l", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-0.5F, -0.5F, -6F, 1F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.5F, 0.3F, -3F, -0.35F, -0.45F, 0F));
        PartDefinition p_feeler_r = p_head.addOrReplaceChild("feeler_r", CubeListBuilder.create()
            .texOffs(15, 0).addBox(-0.5F, -0.5F, -6F, 1F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.5F, 0.3F, -3F, -0.35F, 0.45F, 0F));
        PartDefinition p_tail = p_seg6.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(36, 22).addBox(-4F, 0F, 0F, 8F, 1F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0.2F, 3F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private VoidLouseLayer() {
    }
}
