package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class ChainWardenLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
            .texOffs(82, 148).addBox(-6F, -1.5F, -16F, 3F, 3F, 16F, new CubeDeformation(0F))
            .texOffs(121, 148).addBox(3F, -1.5F, -16F, 3F, 3F, 16F, new CubeDeformation(0F))
            .texOffs(0, 204).addBox(-6F, -1.5F, -16F, 12F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(78, 204).addBox(-6F, -1.5F, -3F, 12F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(108, 168).addBox(-1F, -1F, -15F, 2F, 2F, 14F, new CubeDeformation(0F)), PartPose.offset(0F, 13F, 60F));
        PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create()
            .texOffs(192, 103).addBox(-1.5F, -7F, -18F, 3F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(0, 106).addBox(-1.5F, 4F, -18F, 3F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(82, 168).addBox(-1.5F, -7F, -18F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(95, 168).addBox(-1.5F, -7F, -3F, 3F, 14F, 3F, new CubeDeformation(0F))
            .texOffs(0, 149).addBox(-1F, -1F, -17F, 2F, 2F, 16F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, -11F));
        PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
            .texOffs(0, 59).addBox(-8F, -1.5F, -20F, 3F, 3F, 20F, new CubeDeformation(0F))
            .texOffs(179, 79).addBox(5F, -1.5F, -20F, 3F, 3F, 20F, new CubeDeformation(0F))
            .texOffs(106, 197).addBox(-8F, -1.5F, -20F, 16F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(201, 201).addBox(-8F, -1.5F, -3F, 16F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 128).addBox(-1F, -1F, -19F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -13F, -0.1F, 0F, 0F));
        PartDefinition p_cuff2r = p_seg2.addOrReplaceChild("cuff2r", CubeListBuilder.create()
            .texOffs(240, 201).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(50, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-9F, 0F, -10F, 0F, 0F, -0.3F));
        PartDefinition p_cuff2r_m = p_cuff2r.addOrReplaceChild("cuff2r_m", CubeListBuilder.create()
            .texOffs(37, 179).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(184, 168).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(201, 168).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_cuff2l = p_seg2.addOrReplaceChild("cuff2l", CubeListBuilder.create()
            .texOffs(180, 203).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(158, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(9F, 0F, -10F, 0F, 0F, 0.3F));
        PartDefinition p_cuff2l_m = p_cuff2l.addOrReplaceChild("cuff2l_m", CubeListBuilder.create()
            .texOffs(108, 185).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(218, 168).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(235, 168).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
            .texOffs(128, 28).addBox(-1.5F, -9F, -22F, 3F, 3F, 22F, new CubeDeformation(0F))
            .texOffs(179, 28).addBox(-1.5F, 6F, -22F, 3F, 3F, 22F, new CubeDeformation(0F))
            .texOffs(235, 48).addBox(-1.5F, -9F, -22F, 3F, 18F, 3F, new CubeDeformation(0F))
            .texOffs(235, 70).addBox(-1.5F, -9F, -3F, 3F, 18F, 3F, new CubeDeformation(0F))
            .texOffs(0, 83).addBox(-1F, -1F, -21F, 2F, 2F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -15F, -0.15F, 0F, 0F));
        PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
            .texOffs(73, 0).addBox(-10F, -1.5F, -24F, 3F, 3F, 24F, new CubeDeformation(0F))
            .texOffs(128, 0).addBox(7F, -1.5F, -24F, 3F, 3F, 24F, new CubeDeformation(0F))
            .texOffs(203, 194).addBox(-10F, -1.5F, -24F, 20F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(59, 195).addBox(-10F, -1.5F, -3F, 20F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(179, 54).addBox(-1F, -1F, -23F, 2F, 2F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -17F, -0.2F, 0F, 0F));
        PartDefinition p_cuff4r = p_seg4.addOrReplaceChild("cuff4r", CubeListBuilder.create()
            .texOffs(189, 203).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(167, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-11F, 0F, -12F, 0F, 0F, -0.3F));
        PartDefinition p_cuff4r_m = p_cuff4r.addOrReplaceChild("cuff4r_m", CubeListBuilder.create()
            .texOffs(62, 186).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(37, 169).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(54, 169).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_cuff4l = p_seg4.addOrReplaceChild("cuff4l", CubeListBuilder.create()
            .texOffs(31, 204).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(176, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(11F, 0F, -12F, 0F, 0F, 0.3F));
        PartDefinition p_cuff4l_m = p_cuff4l.addOrReplaceChild("cuff4l_m", CubeListBuilder.create()
            .texOffs(0, 187).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(141, 178).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(158, 178).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
            .texOffs(183, 0).addBox(-1.5F, -10F, -24F, 3F, 3F, 24F, new CubeDeformation(0F))
            .texOffs(73, 28).addBox(-1.5F, 7F, -24F, 3F, 3F, 24F, new CubeDeformation(0F))
            .texOffs(238, 0).addBox(-1.5F, -10F, -24F, 3F, 20F, 3F, new CubeDeformation(0F))
            .texOffs(238, 24).addBox(-1.5F, -10F, -3F, 3F, 20F, 3F, new CubeDeformation(0F))
            .texOffs(51, 56).addBox(-1F, -1F, -23F, 2F, 2F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -19F, -0.2F, 0F, 0F));
        PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-9F, -1.5F, -22F, 3F, 3F, 22F, new CubeDeformation(0F))
            .texOffs(128, 54).addBox(6F, -1.5F, -22F, 3F, 3F, 22F, new CubeDeformation(0F))
            .texOffs(158, 196).addBox(-9F, -1.5F, -22F, 18F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 197).addBox(-9F, -1.5F, -3F, 18F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(147, 103).addBox(-1F, -1F, -21F, 2F, 2F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -19F, -0.05F, 0F, 0F));
        PartDefinition p_cuff6r = p_seg6.addOrReplaceChild("cuff6r", CubeListBuilder.create()
            .texOffs(109, 204).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(185, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, -11F, 0F, 0F, -0.3F));
        PartDefinition p_cuff6r_m = p_cuff6r.addOrReplaceChild("cuff6r_m", CubeListBuilder.create()
            .texOffs(25, 188).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(175, 178).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(192, 178).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_cuff6l = p_seg6.addOrReplaceChild("cuff6l", CubeListBuilder.create()
            .texOffs(118, 204).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(194, 188).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, -11F, 0F, 0F, 0.3F));
        PartDefinition p_cuff6l_m = p_cuff6l.addOrReplaceChild("cuff6l_m", CubeListBuilder.create()
            .texOffs(133, 188).addBox(-3F, 0F, -3F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(209, 178).addBox(-3F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(226, 178).addBox(1F, 2F, -3F, 2F, 3F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 6F, 0F));
        PartDefinition p_seg7 = p_seg6.addOrReplaceChild("seg7", CubeListBuilder.create()
            .texOffs(100, 80).addBox(-1.5F, -8F, -20F, 3F, 3F, 20F, new CubeDeformation(0F))
            .texOffs(47, 81).addBox(-1.5F, 5F, -20F, 3F, 3F, 20F, new CubeDeformation(0F))
            .texOffs(238, 92).addBox(-1.5F, -8F, -20F, 3F, 16F, 3F, new CubeDeformation(0F))
            .texOffs(238, 112).addBox(-1.5F, -8F, -3F, 3F, 16F, 3F, new CubeDeformation(0F))
            .texOffs(41, 148).addBox(-1F, -1F, -19F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -17F, 0.2F, 0F, 0F));
        PartDefinition p_seg8 = p_seg7.addOrReplaceChild("seg8", CubeListBuilder.create()
            .texOffs(192, 125).addBox(-7F, -1.5F, -18F, 3F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(126, 126).addBox(4F, -1.5F, -18F, 3F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(43, 202).addBox(-7F, -1.5F, -18F, 14F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(145, 203).addBox(-7F, -1.5F, -3F, 14F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(0, 168).addBox(-1F, -1F, -17F, 2F, 2F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -15F, 0.3F, 0F, 0F));
        PartDefinition p_head = p_seg8.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10F, -10F, -18F, 20F, 16F, 16F, new CubeDeformation(0F))
            .texOffs(45, 105).addBox(-11F, -11F, -19F, 22F, 3F, 18F, new CubeDeformation(0F))
            .texOffs(43, 127).addBox(-11F, 4F, -19F, 22F, 2F, 18F, new CubeDeformation(0F))
            .texOffs(87, 186).addBox(-3F, -7F, -19F, 6F, 6F, 1F, new CubeDeformation(0F))
            .texOffs(250, 194).addBox(-1F, -1.5F, -19F, 2F, 5F, 1F, new CubeDeformation(0F))
            .texOffs(243, 178).addBox(-11F, -6F, -15F, 1F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(243, 186).addBox(10F, -6F, -15F, 1F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(238, 132).addBox(-8F, -23F, -14F, 4F, 12F, 5F, new CubeDeformation(0F))
            .texOffs(238, 150).addBox(4F, -23F, -14F, 4F, 12F, 5F, new CubeDeformation(0F))
            .texOffs(141, 168).addBox(-8F, -27F, -14F, 16F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -13F, 0.15F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(169, 147).addBox(-9F, 0F, -16F, 18F, 4F, 16F, new CubeDeformation(0F))
            .texOffs(127, 204).addBox(-8F, -3F, -15F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(136, 204).addBox(-4F, -3F, -15F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(240, 207).addBox(1F, -3F, -15F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(198, 208).addBox(5F, -3F, -15F, 2F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 6F, -2F, 0.45F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private ChainWardenLayer() {
    }
}
