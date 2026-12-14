package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

@SuppressWarnings("unused")
public final class VeilwingLayer {
    private VeilwingLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-6F, -4F, -9F, 12F, 8F, 10F, new CubeDeformation(0F))
            .texOffs(35, 19).addBox(-5F, -3F, 1F, 10F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(45, 0).addBox(-5F, 4F, -8F, 10F, 1F, 16F, new CubeDeformation(0F))
            .texOffs(0, 19).addBox(-2F, -6F, -7F, 4F, 2F, 13F, new CubeDeformation(0F)),
            PartPose.offset(0F, 19F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(72, 19).addBox(-5F, -3F, -6F, 10F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(72, 65).addBox(-6F, -1F, -5F, 12F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(99, 73).addBox(-3F, 1F, -7F, 6F, 2F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, -9F));
        PartDefinition p_eyestalk_l = p_head.addOrReplaceChild("eyestalk_l", CubeListBuilder.create()
            .texOffs(58, 73).addBox(-1F, -1F, -3F, 2F, 2F, 3F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(-4F, -1F, -6F, 0F, 0.38397F, 0F));
        PartDefinition p_eyestalk_l2 = p_eyestalk_l.addOrReplaceChild("eyestalk_l2", CubeListBuilder.create()
            .texOffs(116, 73).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, -0.17453F, 0F));
        PartDefinition p_eye_l = p_eyestalk_l2.addOrReplaceChild("eye_l", CubeListBuilder.create()
            .texOffs(0, 47).addBox(-3F, -3F, -3F, 6F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(0, 65).addBox(-2.5F, -2.5F, -4F, 5F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(27, 79).addBox(-3F, -4F, -4.5F, 6F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, -3F));
        PartDefinition p_eyestalk_r = p_head.addOrReplaceChild("eyestalk_r", CubeListBuilder.create()
            .texOffs(69, 73).addBox(-1F, -1F, -3F, 2F, 2F, 3F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(4F, -1F, -6F, 0F, -0.38397F, 0F));
        PartDefinition p_eyestalk_r2 = p_eyestalk_r.addOrReplaceChild("eyestalk_r2", CubeListBuilder.create()
            .texOffs(0, 79).addBox(-0.5F, -0.5F, -3F, 1F, 1F, 3F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0.17453F, 0F));
        PartDefinition p_eye_r = p_eyestalk_r2.addOrReplaceChild("eye_r", CubeListBuilder.create()
            .texOffs(19, 47).addBox(-3F, -3F, -3F, 6F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(15, 65).addBox(-2.5F, -2.5F, -4F, 5F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(44, 79).addBox(-3F, -4F, -4.5F, 6F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, -3F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(80, 73).addBox(-3F, 0F, -2F, 6F, 1F, 3F, new CubeDeformation(0F)),
            PartPose.offset(0F, 2F, -5F));
        PartDefinition p_fin1_l = p_body.addOrReplaceChild("fin1_l", CubeListBuilder.create()
            .texOffs(27, 35).addBox(-16F, 0F, -4.5F, 16F, 0F, 9F, new CubeDeformation(0F))
            .texOffs(61, 79).addBox(-16F, -0.5F, -4.5F, 16F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(-6F, 0F, -6F));
        PartDefinition p_fin1_r = p_body.addOrReplaceChild("fin1_r", CubeListBuilder.create()
            .texOffs(78, 35).addBox(0F, 0F, -4.5F, 16F, 0F, 9F, new CubeDeformation(0F))
            .texOffs(0, 84).addBox(0F, -0.5F, -4.5F, 16F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(6F, 0F, -6F));
        PartDefinition p_fin2_l = p_body.addOrReplaceChild("fin2_l", CubeListBuilder.create()
            .texOffs(0, 57).addBox(-13F, 0F, -3.5F, 13F, 0F, 7F, new CubeDeformation(0F))
            .texOffs(35, 84).addBox(-13F, -0.5F, -3.5F, 13F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(-6F, 0F, 1F));
        PartDefinition p_fin2_r = p_body.addOrReplaceChild("fin2_r", CubeListBuilder.create()
            .texOffs(41, 57).addBox(0F, 0F, -3.5F, 13F, 0F, 7F, new CubeDeformation(0F))
            .texOffs(64, 84).addBox(0F, -0.5F, -3.5F, 13F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(6F, 0F, 1F));
        PartDefinition p_fin3_l = p_body.addOrReplaceChild("fin3_l", CubeListBuilder.create()
            .texOffs(0, 73).addBox(-9F, 0F, -2.5F, 9F, 0F, 5F, new CubeDeformation(0F))
            .texOffs(93, 84).addBox(-9F, -0.5F, -2.5F, 9F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(-6F, 0F, 6F));
        PartDefinition p_fin3_r = p_body.addOrReplaceChild("fin3_r", CubeListBuilder.create()
            .texOffs(29, 73).addBox(0F, 0F, -2.5F, 9F, 0F, 5F, new CubeDeformation(0F))
            .texOffs(0, 87).addBox(0F, -0.5F, -2.5F, 9F, 1F, 1F, new CubeDeformation(0F)),
            PartPose.offset(6F, 0F, 6F));
        PartDefinition p_tail1 = p_body.addOrReplaceChild("tail1", CubeListBuilder.create()
            .texOffs(0, 35).addBox(-3F, -2F, 0F, 6F, 4F, 7F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 9F));
        PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
            .texOffs(38, 47).addBox(-1.5F, -1F, 0F, 3F, 2F, 6F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 7F));
        PartDefinition p_streamer_l1 = p_tail2.addOrReplaceChild("streamer_l1", CubeListBuilder.create()
            .texOffs(57, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(82, 57).addBox(-2F, 0F, 0F, 4F, 0F, 7F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(-1F, 0F, 6F, 0F, -0.20944F, 0F));
        PartDefinition p_streamer_l2 = p_streamer_l1.addOrReplaceChild("streamer_l2", CubeListBuilder.create()
            .texOffs(30, 65).addBox(-2F, 0F, 0F, 4F, 0F, 6F, new CubeDeformation(0F))
            .texOffs(9, 79).addBox(-1F, -1F, 5F, 2F, 2F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 7F));
        PartDefinition p_streamer_r1 = p_tail2.addOrReplaceChild("streamer_r1", CubeListBuilder.create()
            .texOffs(74, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(105, 57).addBox(-2F, 0F, 0F, 4F, 0F, 7F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(1F, 0F, 6F, 0F, 0.20944F, 0F));
        PartDefinition p_streamer_r2 = p_streamer_r1.addOrReplaceChild("streamer_r2", CubeListBuilder.create()
            .texOffs(51, 65).addBox(-2F, 0F, 0F, 4F, 0F, 6F, new CubeDeformation(0F))
            .texOffs(18, 79).addBox(-1F, -1F, 5F, 2F, 2F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 7F));
        PartDefinition p_mouth_loc = p_jaw.addOrReplaceChild("mouth_loc", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_rider = p_body.addOrReplaceChild("rider", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_head_loc = p_head.addOrReplaceChild("head_loc", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_saddle = p_body.addOrReplaceChild("saddle", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_tail_loc = p_tail2.addOrReplaceChild("tail_loc", CubeListBuilder.create(),
            PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
