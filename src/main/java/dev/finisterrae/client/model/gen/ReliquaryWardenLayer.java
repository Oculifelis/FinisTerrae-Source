package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class ReliquaryWardenLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(187, 173).addBox(-6F, 8F, -6F, 12F, 6F, 12F, new CubeDeformation(0F))
            .texOffs(60, 228).addBox(-3F, 14F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(7, 255).addBox(-1.5F, 18F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(162, 150).addBox(-10F, -8F, -10F, 20F, 2F, 20F, new CubeDeformation(0F))
            .texOffs(65, 101).addBox(-12F, -24F, -12F, 24F, 2F, 24F, new CubeDeformation(0F))
            .texOffs(245, 266).addBox(-6F, 14F, -6F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(245, 272).addBox(4F, 14F, -6F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(30, 278).addBox(-6F, 14F, 4F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(238, 278).addBox(4F, 14F, 4F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(0, 204).addBox(-7F, 8F, -7F, 14F, 1F, 14F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_t1 = p_body.addOrReplaceChild("t1", CubeListBuilder.create()
            .texOffs(105, 0).addBox(-11F, -6F, -11F, 22F, 14F, 22F, new CubeDeformation(0F))
            .texOffs(243, 150).addBox(-12.5F, -6F, -12.5F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(243, 168).addBox(9.5F, -6F, -12.5F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(97, 178).addBox(-12.5F, -6F, 9.5F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(110, 178).addBox(9.5F, -6F, 9.5F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(65, 128).addBox(-12F, -6F, -12F, 24F, 2F, 24F, new CubeDeformation(0F))
            .texOffs(0, 155).addBox(-12F, 6F, -12F, 24F, 2F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.35F, 0F));
        PartDefinition p_t2 = p_body.addOrReplaceChild("t2", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-13F, -22F, -13F, 26F, 14F, 26F, new CubeDeformation(0F))
            .texOffs(0, 70).addBox(-14F, -10F, -14F, 28F, 2F, 28F, new CubeDeformation(0F))
            .texOffs(126, 178).addBox(-14.5F, -22F, -14.5F, 2F, 14F, 2F, new CubeDeformation(0F))
            .texOffs(97, 283).addBox(-15F, -23F, -15F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(240, 186).addBox(12.5F, -22F, -14.5F, 2F, 14F, 2F, new CubeDeformation(0F))
            .texOffs(110, 283).addBox(12F, -23F, -15F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(126, 195).addBox(-14.5F, -22F, 12.5F, 2F, 14F, 2F, new CubeDeformation(0F))
            .texOffs(123, 283).addBox(-15F, -23F, 12F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(135, 196).addBox(12.5F, -22F, 12.5F, 2F, 14F, 2F, new CubeDeformation(0F))
            .texOffs(136, 283).addBox(12F, -23F, 12F, 3F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(113, 70).addBox(-14F, -22F, -14F, 28F, 2F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.2F, 0F));
        PartDefinition p_t2_n0 = p_t2.addOrReplaceChild("t2_n0", CubeListBuilder.create()
            .texOffs(0, 235).addBox(-10.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(174, 257).addBox(-10F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(229, 292).addBox(-10F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(234, 292).addBox(-7F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(13, 235).addBox(-4.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(241, 259).addBox(-4F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(239, 292).addBox(-4F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(244, 292).addBox(-1F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(26, 235).addBox(1.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(7, 262).addBox(2F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(249, 292).addBox(2F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(0, 293).addBox(5F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(201, 236).addBox(7.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(20, 262).addBox(8F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(5, 293).addBox(8F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(10, 293).addBox(11F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_t2_n1 = p_t2.addOrReplaceChild("t2_n1", CubeListBuilder.create()
            .texOffs(214, 236).addBox(-10.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(187, 262).addBox(-10F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(15, 293).addBox(-10F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(20, 293).addBox(-7F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(144, 238).addBox(-4.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(200, 262).addBox(-4F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(25, 293).addBox(-4F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(30, 293).addBox(-1F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(60, 239).addBox(1.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(57, 264).addBox(2F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(35, 293).addBox(2F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(40, 293).addBox(5F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(73, 239).addBox(7.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(70, 264).addBox(8F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(45, 293).addBox(8F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(50, 293).addBox(11F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_t2_n2 = p_t2.addOrReplaceChild("t2_n2", CubeListBuilder.create()
            .texOffs(86, 239).addBox(-10.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(83, 264).addBox(-10F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(55, 293).addBox(-10F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(60, 293).addBox(-7F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(99, 239).addBox(-4.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(96, 264).addBox(-4F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(65, 293).addBox(-4F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(70, 293).addBox(-1F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(112, 239).addBox(1.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(109, 264).addBox(2F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(75, 293).addBox(2F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(80, 293).addBox(5F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(125, 239).addBox(7.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(122, 264).addBox(8F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(85, 293).addBox(8F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(158, 295).addBox(11F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        PartDefinition p_t2_n3 = p_t2.addOrReplaceChild("t2_n3", CubeListBuilder.create()
            .texOffs(157, 239).addBox(-10.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(135, 264).addBox(-10F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(163, 295).addBox(-10F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(168, 295).addBox(-7F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(170, 239).addBox(-4.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(148, 264).addBox(-4F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(173, 295).addBox(-4F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(178, 295).addBox(-1F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(183, 239).addBox(1.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(161, 264).addBox(2F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(183, 295).addBox(2F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(188, 295).addBox(5F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(39, 240).addBox(7.5F, -20F, -14F, 5F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(174, 264).addBox(8F, -18F, -15F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(193, 295).addBox(8F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(207, 295).addBox(11F, -17F, -15.5F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        PartDefinition p_lamp0 = p_t2.addOrReplaceChild("lamp0", CubeListBuilder.create()
            .texOffs(247, 278).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(155, 249).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(174, 281).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(-13F, -9F, -13F));
        PartDefinition p_lamp0_l = p_lamp0.addOrReplaceChild("lamp0_l", CubeListBuilder.create()
            .texOffs(191, 255).addBox(-2.5F, 0F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(213, 246).addBox(-1.5F, 1F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(69, 257).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(252, 288).addBox(-0.5F, 6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 7F, 0F));
        PartDefinition p_lamp1 = p_t2.addOrReplaceChild("lamp1", CubeListBuilder.create()
            .texOffs(183, 281).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(164, 249).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(192, 281).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(13F, -9F, -13F));
        PartDefinition p_lamp1_l = p_lamp1.addOrReplaceChild("lamp1_l", CubeListBuilder.create()
            .texOffs(90, 257).addBox(-2.5F, 0F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(99, 249).addBox(-1.5F, 1F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(111, 257).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(197, 291).addBox(-0.5F, 6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 7F, 0F));
        PartDefinition p_lamp2 = p_t2.addOrReplaceChild("lamp2", CubeListBuilder.create()
            .texOffs(201, 281).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(173, 249).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(210, 281).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(-13F, -9F, 13F));
        PartDefinition p_lamp2_l = p_lamp2.addOrReplaceChild("lamp2_l", CubeListBuilder.create()
            .texOffs(132, 257).addBox(-2.5F, 0F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(112, 249).addBox(-1.5F, 1F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(153, 257).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(93, 292).addBox(-0.5F, 6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 7F, 0F));
        PartDefinition p_lamp3 = p_t2.addOrReplaceChild("lamp3", CubeListBuilder.create()
            .texOffs(39, 283).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(182, 249).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(48, 283).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(13F, -9F, 13F));
        PartDefinition p_lamp3_l = p_lamp3.addOrReplaceChild("lamp3_l", CubeListBuilder.create()
            .texOffs(36, 258).addBox(-2.5F, 0F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(125, 249).addBox(-1.5F, 1F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(220, 259).addBox(-2.5F, 5F, -2.5F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(98, 292).addBox(-0.5F, 6F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 7F, 0F));
        PartDefinition p_t3 = p_body.addOrReplaceChild("t3", CubeListBuilder.create()
            .texOffs(105, 37).addBox(-10F, -36F, -10F, 20F, 12F, 20F, new CubeDeformation(0F))
            .texOffs(144, 196).addBox(-11.5F, -36F, -11.5F, 3F, 12F, 3F, new CubeDeformation(0F))
            .texOffs(157, 196).addBox(8.5F, -36F, -11.5F, 3F, 12F, 3F, new CubeDeformation(0F))
            .texOffs(170, 196).addBox(-11.5F, -36F, 8.5F, 3F, 12F, 3F, new CubeDeformation(0F))
            .texOffs(240, 203).addBox(8.5F, -36F, 8.5F, 3F, 12F, 3F, new CubeDeformation(0F))
            .texOffs(162, 101).addBox(-11F, -37F, -11F, 22F, 2F, 22F, new CubeDeformation(0F))
            .texOffs(162, 126).addBox(-11F, -25F, -11F, 22F, 1F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.3F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 101).addBox(-8F, -14F, -8F, 16F, 14F, 16F, new CubeDeformation(0F))
            .texOffs(149, 283).addBox(-6F, -10F, -9F, 4F, 3F, 1F, new CubeDeformation(0F))
            .texOffs(160, 283).addBox(2F, -10F, -9F, 4F, 3F, 1F, new CubeDeformation(0F))
            .texOffs(233, 288).addBox(-4F, -3F, -9F, 8F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(0, 182).addBox(-9F, -16F, -9F, 18F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(108, 228).addBox(-1F, -24F, 6F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(0, 284).addBox(-1F, -26F, 6F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(39, 250).addBox(3.9497F, -21F, 3.9497F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(117, 228).addBox(6F, -24F, -1F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(9, 284).addBox(6F, -26F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(226, 251).addBox(3.9497F, -21F, -5.9497F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(126, 228).addBox(-1F, -24F, -8F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(18, 284).addBox(-1F, -26F, -8F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(235, 251).addBox(-5.9497F, -21F, -5.9497F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(135, 228).addBox(-8F, -24F, -1F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(27, 284).addBox(-8F, -26F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(244, 251).addBox(-5.9497F, -21F, 3.9497F, 2F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(219, 284).addBox(-8F, -12F, -9.5F, 16F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(207, 292).addBox(-8F, -6F, -9F, 4F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(218, 292).addBox(4F, -6F, -9F, 4F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(103, 292).addBox(-3.5F, -3F, -9.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(108, 292).addBox(-1.5F, -3F, -9.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(113, 292).addBox(0.5F, -3F, -9.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(118, 292).addBox(2.5F, -3F, -9.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(163, 212).addBox(-9F, -11F, -4F, 1F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(33, 265).addBox(-10F, -9.5F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(182, 224).addBox(8F, -11F, -4F, 1F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(42, 265).addBox(9F, -9.5F, -1.5F, 1F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(85, 228).addBox(-5F, -12F, 8F, 10F, 9F, 1F, new CubeDeformation(0F))
            .texOffs(213, 262).addBox(-1F, -10F, 8.25F, 2F, 5F, 1F, new CubeDeformation(0F))
            .texOffs(190, 291).addBox(-1F, -15.5F, -10F, 2F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(212, 295).addBox(-5.5F, -15F, -10F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(217, 295).addBox(4.5F, -15F, -10F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -36F, 0F));
        PartDefinition p_halo = p_head.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -8F, 11F, 0F, 0F, 0.39F));
        PartDefinition p_halo_s0 = p_halo.addOrReplaceChild("halo_s0", CubeListBuilder.create()
            .texOffs(187, 269).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_halo_j0 = p_halo.addOrReplaceChild("halo_j0", CubeListBuilder.create()
            .texOffs(22, 245).addBox(-2F, 18F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        PartDefinition p_halo_s1 = p_halo.addOrReplaceChild("halo_s1", CubeListBuilder.create()
            .texOffs(51, 271).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_halo_s2 = p_halo.addOrReplaceChild("halo_s2", CubeListBuilder.create()
            .texOffs(94, 271).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_halo_j2 = p_halo.addOrReplaceChild("halo_j2", CubeListBuilder.create()
            .texOffs(196, 246).addBox(-2F, 18F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        PartDefinition p_halo_s3 = p_halo.addOrReplaceChild("halo_s3", CubeListBuilder.create()
            .texOffs(137, 271).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_halo_s4 = p_halo.addOrReplaceChild("halo_s4", CubeListBuilder.create()
            .texOffs(0, 272).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_halo_j4 = p_halo.addOrReplaceChild("halo_j4", CubeListBuilder.create()
            .texOffs(138, 248).addBox(-2F, 18F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        PartDefinition p_halo_s5 = p_halo.addOrReplaceChild("halo_s5", CubeListBuilder.create()
            .texOffs(180, 275).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_halo_s6 = p_halo.addOrReplaceChild("halo_s6", CubeListBuilder.create()
            .texOffs(43, 277).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_halo_j6 = p_halo.addOrReplaceChild("halo_j6", CubeListBuilder.create()
            .texOffs(52, 249).addBox(-2F, 18F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        PartDefinition p_halo_s7 = p_halo.addOrReplaceChild("halo_s7", CubeListBuilder.create()
            .texOffs(86, 277).addBox(-9.4843F, 18.5F, -1F, 19F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_hand_l = p_body.addOrReplaceChild("hand_l", CubeListBuilder.create()
            .texOffs(187, 192).addBox(-7F, -10F, -5F, 14F, 4F, 12F, new CubeDeformation(0F))
            .texOffs(97, 155).addBox(-6F, -6F, -5F, 12F, 12F, 10F, new CubeDeformation(0F))
            .texOffs(69, 249).addBox(-3F, -2F, -6F, 6F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(227, 241).addBox(-5.5F, 6F, -4F, 2F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(240, 219).addBox(-2.5F, 6F, -4F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(201, 224).addBox(0.5F, 6F, -4F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(238, 241).addBox(3.5F, 6F, -4F, 2F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(212, 224).addBox(-8F, -2F, -3F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(183, 209).addBox(-7.5F, -11F, -5.5F, 15F, 1F, 13F, new CubeDeformation(0F))
            .texOffs(114, 213).addBox(-6.5F, 4F, -5.5F, 13F, 3F, 11F, new CubeDeformation(0F))
            .texOffs(144, 228).addBox(-4F, -4F, 5F, 8F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(230, 266).addBox(-6F, 9F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(123, 292).addBox(-5F, 12F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(230, 272).addBox(-3F, 10F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(128, 292).addBox(-2F, 14F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(129, 277).addBox(0F, 10F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(133, 292).addBox(1F, 14F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(144, 277).addBox(3F, 9F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(138, 292).addBox(4F, 12F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27F, -16F, -4F, 0.25F, 0F, 0.25F));
        PartDefinition p_hand_r = p_body.addOrReplaceChild("hand_r", CubeListBuilder.create()
            .texOffs(73, 196).addBox(-7F, -10F, -5F, 14F, 4F, 12F, new CubeDeformation(0F))
            .texOffs(142, 173).addBox(-6F, -6F, -5F, 12F, 12F, 10F, new CubeDeformation(0F))
            .texOffs(84, 249).addBox(-3F, -2F, -6F, 6F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(0, 245).addBox(-5.5F, 6F, -4F, 2F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(223, 224).addBox(-2.5F, 6F, -4F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(163, 227).addBox(0.5F, 6F, -4F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(11, 245).addBox(3.5F, 6F, -4F, 2F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(49, 228).addBox(6F, -2F, -3F, 2F, 8F, 3F, new CubeDeformation(0F))
            .texOffs(57, 213).addBox(-7.5F, -11F, -5.5F, 15F, 1F, 13F, new CubeDeformation(0F))
            .texOffs(0, 220).addBox(-6.5F, 4F, -5.5F, 13F, 3F, 11F, new CubeDeformation(0F))
            .texOffs(234, 231).addBox(-4F, -4F, 5F, 8F, 8F, 1F, new CubeDeformation(0F))
            .texOffs(159, 277).addBox(-6F, 9F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(143, 292).addBox(-5F, 12F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(0, 278).addBox(-3F, 10F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(148, 292).addBox(-2F, 14F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(15, 278).addBox(0F, 10F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(153, 292).addBox(1F, 14F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(223, 278).addBox(3F, 9F, -4.5F, 3F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(202, 292).addBox(4F, 12F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27F, -16F, -4F, 0.25F, 0F, -0.25F));
        PartDefinition p_t3_r0 = p_t3.addOrReplaceChild("t3_r0", CubeListBuilder.create()
            .texOffs(22, 254).addBox(-1F, -33F, -11F, 2F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(57, 283).addBox(-5.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(62, 283).addBox(4.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_t3_r1 = p_t3.addOrReplaceChild("t3_r1", CubeListBuilder.create()
            .texOffs(29, 254).addBox(-1F, -33F, -11F, 2F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(67, 283).addBox(-5.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(72, 283).addBox(4.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_t3_r2 = p_t3.addOrReplaceChild("t3_r2", CubeListBuilder.create()
            .texOffs(213, 254).addBox(-1F, -33F, -11F, 2F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(77, 283).addBox(-5.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(82, 283).addBox(4.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 3.1416F, 0F));
        PartDefinition p_t3_r3 = p_t3.addOrReplaceChild("t3_r3", CubeListBuilder.create()
            .texOffs(0, 255).addBox(-1F, -33F, -11F, 2F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(87, 283).addBox(-5.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(92, 283).addBox(4.5F, -32F, -11F, 1F, 4F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 4.7124F, 0F));
        PartDefinition p_halo_in = p_head.addOrReplaceChild("halo_in", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -8F, 11F, 0F, 0F, -0.39F));
        PartDefinition p_halo_in_s0 = p_halo_in.addOrReplaceChild("halo_in_s0", CubeListBuilder.create()
            .texOffs(171, 287).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_halo_in_s1 = p_halo_in.addOrReplaceChild("halo_in_s1", CubeListBuilder.create()
            .texOffs(97, 288).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_halo_in_s2 = p_halo_in.addOrReplaceChild("halo_in_s2", CubeListBuilder.create()
            .texOffs(128, 288).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_halo_in_s3 = p_halo_in.addOrReplaceChild("halo_in_s3", CubeListBuilder.create()
            .texOffs(202, 288).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_halo_in_s4 = p_halo_in.addOrReplaceChild("halo_in_s4", CubeListBuilder.create()
            .texOffs(0, 289).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_halo_in_s5 = p_halo_in.addOrReplaceChild("halo_in_s5", CubeListBuilder.create()
            .texOffs(31, 289).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_halo_in_s6 = p_halo_in.addOrReplaceChild("halo_in_s6", CubeListBuilder.create()
            .texOffs(62, 289).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_halo_in_s7 = p_halo_in.addOrReplaceChild("halo_in_s7", CubeListBuilder.create()
            .texOffs(159, 291).addBox(-7.0132F, 14F, -0.5F, 14F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        return LayerDefinition.create(mesh, 256, 512);
    }

    private ReliquaryWardenLayer() {
    }
}
