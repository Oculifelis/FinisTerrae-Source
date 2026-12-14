package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class GloomshellLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-10F, -2F, -16F, 20F, 4F, 32F, new CubeDeformation(0F))
            .texOffs(105, 0).addBox(-9F, -3F, -15F, 18F, 1F, 30F, new CubeDeformation(0F))
            .texOffs(105, 32).addBox(-9F, 2F, -14F, 18F, 1F, 28F, new CubeDeformation(0F)), PartPose.offset(0F, 21F, 0F));
        PartDefinition p_plate0 = p_body.addOrReplaceChild("plate0", CubeListBuilder.create()
            .texOffs(198, 32).addBox(-10F, -5F, 0F, 20F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(53, 101).addBox(-10.5F, -1.5F, 7F, 21F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(129, 92).addBox(-9F, 0F, 2F, 18F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, -16F, 0.14F, 0F, 0F));
        PartDefinition p_plate1 = p_body.addOrReplaceChild("plate1", CubeListBuilder.create()
            .texOffs(0, 52).addBox(-11F, -5F, 0F, 22F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(0, 101).addBox(-11.5F, -1.5F, 7F, 23F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(0, 85).addBox(-10F, 0F, 2F, 20F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, -9F, 0.14F, 0F, 0F));
        PartDefinition p_plate2 = p_body.addOrReplaceChild("plate2", CubeListBuilder.create()
            .texOffs(0, 37).addBox(-12F, -5F, 0F, 24F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(130, 100).addBox(-12.5F, -1.5F, 7F, 25F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(162, 84).addBox(-11F, 0F, 2F, 22F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, -2F, 0.14F, 0F, 0F));
        PartDefinition p_plate3 = p_body.addOrReplaceChild("plate3", CubeListBuilder.create()
            .texOffs(63, 62).addBox(-11F, -5F, 0F, 22F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(130, 106).addBox(-11.5F, -1.5F, 7F, 23F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(76, 85).addBox(-10F, 0F, 2F, 20F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, 5F, 0.14F, 0F, 0F));
        PartDefinition p_plate4 = p_body.addOrReplaceChild("plate4", CubeListBuilder.create()
            .texOffs(198, 47).addBox(-10F, -5F, 0F, 20F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(183, 106).addBox(-10.5F, -1.5F, 7F, 21F, 2F, 3F, new CubeDeformation(0F))
            .texOffs(178, 92).addBox(-9F, 0F, 2F, 18F, 1F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, 12F, 0.14F, 0F, 0F));
        PartDefinition p_rune = p_plate2.addOrReplaceChild("rune", CubeListBuilder.create()
            .texOffs(212, 74).addBox(-5F, -2F, -3F, 10F, 2F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, -5F, 4.5F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(0, 67).addBox(-7F, -4F, -1F, 14F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(0, 107).addBox(-6F, 0F, 0F, 12F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(240, 104).addBox(-3F, -3F, 5F, 6F, 2F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -2F, 16F, 0.2F, 0F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(126, 62).addBox(-7F, -5F, -6F, 14F, 7F, 6F, new CubeDeformation(0F))
            .texOffs(167, 74).addBox(-7.5F, -6F, -6.5F, 15F, 2F, 7F, new CubeDeformation(0F)), PartPose.offset(0F, -1F, -16F));
        PartDefinition p_eyes = p_head.addOrReplaceChild("eyes", CubeListBuilder.create()
            .texOffs(232, 106).addBox(-5F, -1.5F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(105, 107).addBox(-1F, -2F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(112, 107).addBox(3F, -1.5F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -2F, -6.5F));
        PartDefinition p_eyes_low = p_head.addOrReplaceChild("eyes_low", CubeListBuilder.create()
            .texOffs(119, 107).addBox(-3F, -1F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(239, 109).addBox(1F, -1F, -0.5F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, -6.5F));
        PartDefinition p_mand_r = p_head.addOrReplaceChild("mand_r", CubeListBuilder.create()
            .texOffs(41, 67).addBox(-1F, -1F, -6F, 2F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(246, 109).addBox(-1F, -1F, -7F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4F, 1F, -6F, 0F, 0.4F, 0F));
        PartDefinition p_mand_l = p_head.addOrReplaceChild("mand_l", CubeListBuilder.create()
            .texOffs(41, 76).addBox(-1F, -1F, -6F, 2F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(232, 110).addBox(-1F, -1F, -7F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4F, 1F, -6F, 0F, -0.4F, 0F));
        PartDefinition p_leg0 = p_body.addOrReplaceChild("leg0", CubeListBuilder.create()
            .texOffs(227, 83).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(167, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(244, 83).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, -12F, 0F, 0F, -2F));
        PartDefinition p_leg0b = p_leg0.addOrReplaceChild("leg0b", CubeListBuilder.create()
            .texOffs(245, 62).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(33, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(33, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 1.27F));
        PartDefinition p_leg1 = p_body.addOrReplaceChild("leg1", CubeListBuilder.create()
            .texOffs(53, 86).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(176, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(244, 90).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, -12F, 0F, 0F, 2F));
        PartDefinition p_leg1b = p_leg1.addOrReplaceChild("leg1b", CubeListBuilder.create()
            .texOffs(245, 71).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(42, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(38, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, -1.27F));
        PartDefinition p_leg2 = p_body.addOrReplaceChild("leg2", CubeListBuilder.create()
            .texOffs(227, 91).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(185, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(104, 93).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, -4F, 0F, 0F, -2F));
        PartDefinition p_leg2b = p_leg2.addOrReplaceChild("leg2b", CubeListBuilder.create()
            .texOffs(126, 76).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(51, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(43, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 1.27F));
        PartDefinition p_leg3 = p_body.addOrReplaceChild("leg3", CubeListBuilder.create()
            .texOffs(0, 93).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(194, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(51, 94).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, -4F, 0F, 0F, 2F));
        PartDefinition p_leg3b = p_leg3.addOrReplaceChild("leg3b", CubeListBuilder.create()
            .texOffs(135, 76).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(60, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(48, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, -1.27F));
        PartDefinition p_leg4 = p_body.addOrReplaceChild("leg4", CubeListBuilder.create()
            .texOffs(17, 93).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(203, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(244, 97).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, 4F, 0F, 0F, -2F));
        PartDefinition p_leg4b = p_leg4.addOrReplaceChild("leg4b", CubeListBuilder.create()
            .texOffs(144, 76).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(69, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(53, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 1.27F));
        PartDefinition p_leg5 = p_body.addOrReplaceChild("leg5", CubeListBuilder.create()
            .texOffs(34, 93).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(212, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(227, 99).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, 4F, 0F, 0F, 2F));
        PartDefinition p_leg5b = p_leg5.addOrReplaceChild("leg5b", CubeListBuilder.create()
            .texOffs(153, 76).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(78, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(58, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, -1.27F));
        PartDefinition p_leg6 = p_body.addOrReplaceChild("leg6", CubeListBuilder.create()
            .texOffs(70, 93).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(221, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(104, 100).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, 12F, 0F, 0F, -2F));
        PartDefinition p_leg6b = p_leg6.addOrReplaceChild("leg6b", CubeListBuilder.create()
            .texOffs(58, 77).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(87, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(63, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 1.27F));
        PartDefinition p_leg7 = p_body.addOrReplaceChild("leg7", CubeListBuilder.create()
            .texOffs(87, 93).addBox(-2F, -0.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(230, 62).addBox(-1F, 0F, -1F, 2F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(117, 100).addBox(-1.5F, 7.5F, -1.5F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, 12F, 0F, 0F, 2F));
        PartDefinition p_leg7b = p_leg7.addOrReplaceChild("leg7b", CubeListBuilder.create()
            .texOffs(67, 77).addBox(-1F, 1F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(96, 107).addBox(-1F, 7F, -1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(68, 111).addBox(-0.5F, 8F, -0.5F, 1F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, -1.27F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    private GloomshellLayer() {
    }
}
