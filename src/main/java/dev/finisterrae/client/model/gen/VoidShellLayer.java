package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidShellLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
            .texOffs(0, 163).addBox(-11F, -4.1373F, -0.2023F, 22F, 11F, 8F, new CubeDeformation(0F))
            .texOffs(0, 118).addBox(-12.5F, -11.8615F, -2.3554F, 25F, 13F, 9F, new CubeDeformation(0F))
            .texOffs(106, 234).addBox(-4.5F, -13.4387F, -2.2851F, 9F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(447, 141).addBox(-12.2953F, -4.9277F, -1.8554F, 1F, 12F, 8F, new CubeDeformation(0F))
            .texOffs(466, 141).addBox(11.2953F, -4.9277F, -1.8554F, 1F, 12F, 8F, new CubeDeformation(0F))
            .texOffs(236, 163).addBox(-10.5F, -5.5454F, 8.7336F, 21F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(0, 141).addBox(-12F, -12.6228F, 5.2401F, 24F, 12F, 9F, new CubeDeformation(0F))
            .texOffs(137, 234).addBox(-4F, -14.3008F, 5.3103F, 8F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(198, 163).addBox(-11.6299F, -6.052F, 5.7401F, 1F, 11F, 8F, new CubeDeformation(0F))
            .texOffs(217, 163).addBox(10.6299F, -6.052F, 5.7401F, 1F, 11F, 8F, new CubeDeformation(0F)), PartPose.offset(0F, 11.073F, -57.1894F));
        PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create()
            .texOffs(295, 163).addBox(-9.5558F, -4.0468F, 1.2498F, 19F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(114, 141).addBox(-11F, -10.2566F, -2.3554F, 22F, 11F, 9F, new CubeDeformation(0F))
            .texOffs(166, 234).addBox(-4F, -12.0354F, -2.2851F, 8F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(148, 183).addBox(-10.9646F, -4.0487F, -1.8554F, 1F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(167, 183).addBox(9.9646F, -4.0487F, -1.8554F, 1F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(224, 183).addBox(-9.0558F, -5.4549F, 11.9728F, 18F, 9F, 8F, new CubeDeformation(0F))
            .texOffs(177, 141).addBox(-10.6117F, -11.853F, 8.1442F, 21F, 11F, 9F, new CubeDeformation(0F))
            .texOffs(195, 234).addBox(-3.6117F, -13.2326F, 8.2145F, 7F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(186, 183).addBox(-10.4109F, -6.008F, 8.6442F, 1F, 10F, 8F, new CubeDeformation(0F))
            .texOffs(205, 183).addBox(9.1875F, -6.008F, 8.6442F, 1F, 10F, 8F, new CubeDeformation(0F)), PartPose.offset(0F, -3.5743F, 17.8717F));
        PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
            .texOffs(364, 183).addBox(-8.1091F, -2.8419F, 1.3615F, 17F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(61, 163).addBox(-10F, -9.1517F, -2.3554F, 20F, 10F, 9F, new CubeDeformation(0F))
            .texOffs(222, 234).addBox(-3.5F, -10.632F, -2.2851F, 7F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(326, 183).addBox(-9.6338F, -3.6697F, -1.8554F, 1F, 9F, 8F, new CubeDeformation(0F))
            .texOffs(345, 183).addBox(8.6338F, -3.6697F, -1.8554F, 1F, 9F, 8F, new CubeDeformation(0F))
            .texOffs(415, 183).addBox(-6.7155F, -3.8565F, 12.0845F, 16F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(350, 163).addBox(-8.2181F, -9.3546F, 8.3676F, 18F, 9F, 9F, new CubeDeformation(0F))
            .texOffs(276, 234).addBox(-2.2181F, -10.9356F, 8.4379F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(35, 202).addBox(-8.1865F, -4.2354F, 8.8676F, 1F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(54, 202).addBox(8.7503F, -4.2354F, 8.8676F, 1F, 8F, 8F, new CubeDeformation(0F)), PartPose.offset(0F, -3.5743F, 21.446F));
        PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
            .texOffs(111, 202).addBox(-6.3857F, -2.4722F, 1.3615F, 14F, 7F, 8F, new CubeDeformation(0F))
            .texOffs(405, 163).addBox(-8.5F, -8.0468F, -2.3554F, 17F, 9F, 9F, new CubeDeformation(0F))
            .texOffs(301, 234).addBox(-3F, -9.2287F, -2.2851F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(73, 202).addBox(-8.3031F, -3.2906F, -1.8554F, 1F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(92, 202).addBox(7.3031F, -3.2906F, -1.8554F, 1F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(373, 202).addBox(-4.9921F, -2.9868F, 12.0845F, 13F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(277, 183).addBox(-6.2713F, -8.0263F, 8.3676F, 15F, 8F, 9F, new CubeDeformation(0F))
            .texOffs(326, 234).addBox(-1.2713F, -9.3089F, 8.4379F, 5F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(335, 202).addBox(-6.409F, -3.633F, 8.8676F, 1F, 7F, 8F, new CubeDeformation(0F))
            .texOffs(354, 202).addBox(7.8664F, -3.633F, 8.8676F, 1F, 7F, 8F, new CubeDeformation(0F)), PartPose.offset(1.7872F, -1.7872F, 21.446F));
        PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
            .texOffs(416, 202).addBox(-6.726F, -2.6051F, 1.4732F, 12F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(464, 183).addBox(-7F, -6.442F, -2.3554F, 14F, 7F, 9F, new CubeDeformation(0F))
            .texOffs(349, 234).addBox(-2.5F, -7.8253F, -2.2851F, 5F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(0, 219).addBox(-6.9723F, -2.4116F, -1.8554F, 1F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(19, 219).addBox(5.9723F, -2.4116F, -1.8554F, 1F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(76, 219).addBox(-8.0132F, -4.0133F, 12.1962F, 11F, 5F, 8F, new CubeDeformation(0F))
            .texOffs(156, 202).addBox(-7.4521F, -7.2033F, 8.591F, 12F, 6F, 9F, new CubeDeformation(0F))
            .texOffs(372, 234).addBox(-3.4521F, -8.6874F, 8.6613F, 4F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(38, 219).addBox(-7.759F, -4.0359F, 9.091F, 1F, 6F, 8F, new CubeDeformation(0F))
            .texOffs(57, 219).addBox(3.8548F, -4.0359F, 9.091F, 1F, 6F, 8F, new CubeDeformation(0F)), PartPose.offset(1.7872F, -1.7872F, 21.446F));
        PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
            .texOffs(115, 219).addBox(-6.0053F, -2.8497F, 0.6913F, 10F, 5F, 8F, new CubeDeformation(0F))
            .texOffs(199, 202).addBox(-5.5F, -5.3371F, -2.3554F, 11F, 6F, 9F, new CubeDeformation(0F))
            .texOffs(393, 234).addBox(-2F, -6.422F, -2.2851F, 4F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(187, 219).addBox(-5.6415F, -2.0326F, -1.8554F, 1F, 5F, 8F, new CubeDeformation(0F))
            .texOffs(206, 219).addBox(4.6415F, -2.0326F, -1.8554F, 1F, 5F, 8F, new CubeDeformation(0F))
            .texOffs(225, 219).addBox(-6.7925F, -5.1514F, 9.6272F, 8F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(457, 202).addBox(-7.0106F, -7.1037F, 7.0272F, 10F, 5F, 9F, new CubeDeformation(0F))
            .texOffs(414, 234).addBox(-3.5106F, -8.2894F, 7.0975F, 3F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(291, 219).addBox(-6.9867F, -4.1621F, 7.5272F, 1F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(310, 219).addBox(1.9656F, -4.1621F, 7.5272F, 1F, 4F, 8F, new CubeDeformation(0F)), PartPose.offset(-3.5743F, -3.5743F, 21.446F));
        PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create()
            .texOffs(367, 219).addBox(-3.6117F, -2.3151F, 0.1328F, 7F, 3F, 8F, new CubeDeformation(0F))
            .texOffs(152, 219).addBox(-4F, -3.7322F, -2.3554F, 8F, 4F, 9F, new CubeDeformation(0F))
            .texOffs(433, 234).addBox(-1.5F, -5.0187F, -2.2851F, 3F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(329, 219).addBox(-4.3108F, -1.6536F, -1.8554F, 1F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(348, 219).addBox(3.3108F, -1.6536F, -1.8554F, 1F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(398, 219).addBox(-3.1117F, -5.1168F, 7.2815F, 6F, 3F, 8F, new CubeDeformation(0F))
            .texOffs(258, 219).addBox(-3.7234F, -5.9456F, 5.9103F, 7F, 3F, 9F, new CubeDeformation(0F))
            .texOffs(452, 234).addBox(-1.2234F, -7.3328F, 5.9805F, 2F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(452, 219).addBox(-3.8688F, -4.2299F, 6.4103F, 1F, 3F, 8F, new CubeDeformation(0F))
            .texOffs(471, 219).addBox(2.422F, -4.2299F, 6.4103F, 1F, 3F, 8F, new CubeDeformation(0F)), PartPose.offset(-3.5743F, -5.3615F, 17.8717F));
        PartDefinition p_seg7 = p_seg6.addOrReplaceChild("seg7", CubeListBuilder.create()
            .texOffs(0, 234).addBox(-11.5F, -1F, 0.7892F, 23F, 2F, 7F, new CubeDeformation(0F))
            .texOffs(249, 234).addBox(-3.5F, -2.0723F, 0.5743F, 7F, 2F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, -5.3615F, 14.2974F));
        PartDefinition p_seg0_0 = p_seg0.addOrReplaceChild("seg0_0", CubeListBuilder.create()
            .texOffs(41, 65).addBox(-10.5F, -9F, -0.1226F, 21F, 18F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.203F, 0F, 0F));
        PartDefinition p_seg0_6 = p_seg0.addOrReplaceChild("seg0_6", CubeListBuilder.create()
            .texOffs(90, 35).addBox(-10F, -8.5F, 0.2355F, 20F, 17F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.5638F, 7.5955F, 0.1932F, 0F, 0F));
        PartDefinition p_fin_l1 = p_seg0.addOrReplaceChild("fin_l1", CubeListBuilder.create(), PartPose.offset(-11.1299F, 2.4835F, 7.5955F));
        PartDefinition p_fin_l1_12 = p_fin_l1.addOrReplaceChild("fin_l1_12", CubeListBuilder.create()
            .texOffs(389, 0).addBox(-0.5F, -4F, 0.0962F, 1F, 8F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l1_13 = p_fin_l1.addOrReplaceChild("fin_l1_13", CubeListBuilder.create()
            .texOffs(118, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l1_14 = p_fin_l1.addOrReplaceChild("fin_l1_14", CubeListBuilder.create()
            .texOffs(163, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r1 = p_seg0.addOrReplaceChild("fin_r1", CubeListBuilder.create(), PartPose.offset(11.1299F, 2.4835F, 7.5955F));
        PartDefinition p_fin_r1_15 = p_fin_r1.addOrReplaceChild("fin_r1_15", CubeListBuilder.create()
            .texOffs(434, 0).addBox(-0.5F, -4F, 0.0962F, 1F, 8F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r1_16 = p_fin_r1.addOrReplaceChild("fin_r1_16", CubeListBuilder.create()
            .texOffs(208, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r1_17 = p_fin_r1.addOrReplaceChild("fin_r1_17", CubeListBuilder.create()
            .texOffs(253, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg1_18 = p_seg1.addOrReplaceChild("seg1_18", CubeListBuilder.create()
            .texOffs(151, 35).addBox(-9.5F, -8F, -0.1647F, 19F, 16F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1789F, -0.0106F, 0F));
        PartDefinition p_fin_l2 = p_seg1.addOrReplaceChild("fin_l2", CubeListBuilder.create(), PartPose.offset(-10.4646F, 3.8053F, 0F));
        PartDefinition p_fin_l2_24 = p_fin_l2.addOrReplaceChild("fin_l2_24", CubeListBuilder.create()
            .texOffs(193, 0).addBox(-0.5F, -4F, 0.1924F, 1F, 8F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l2_25 = p_fin_l2.addOrReplaceChild("fin_l2_25", CubeListBuilder.create()
            .texOffs(53, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l2_26 = p_fin_l2.addOrReplaceChild("fin_l2_26", CubeListBuilder.create()
            .texOffs(102, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r2 = p_seg1.addOrReplaceChild("fin_r2", CubeListBuilder.create(), PartPose.offset(10.4646F, 3.8053F, 0F));
        PartDefinition p_fin_r2_27 = p_fin_r2.addOrReplaceChild("fin_r2_27", CubeListBuilder.create()
            .texOffs(242, 0).addBox(-0.5F, -4F, 0.1924F, 1F, 8F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r2_28 = p_fin_r2.addOrReplaceChild("fin_r2_28", CubeListBuilder.create()
            .texOffs(151, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r2_29 = p_fin_r2.addOrReplaceChild("fin_r2_29", CubeListBuilder.create()
            .texOffs(200, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg1_30 = p_seg1.addOrReplaceChild("seg1_30", CubeListBuilder.create()
            .texOffs(100, 65).addBox(-9F, -7.5F, 0.0372F, 18F, 15F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1117F, -1.8989F, 10.4996F, 0.1519F, 0.0102F, 0F));
        PartDefinition p_fin_l3 = p_seg1.addOrReplaceChild("fin_l3", CubeListBuilder.create(), PartPose.offset(-9.9109F, 1.6645F, 10.4996F));
        PartDefinition p_fin_l3_36 = p_fin_l3.addOrReplaceChild("fin_l3_36", CubeListBuilder.create()
            .texOffs(83, 0).addBox(-0.5F, -4F, -0.2114F, 1F, 8F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l3_37 = p_fin_l3.addOrReplaceChild("fin_l3_37", CubeListBuilder.create()
            .texOffs(212, 35).addBox(-0.5F, -0.5F, -0.2114F, 1F, 1F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l3_38 = p_fin_l3.addOrReplaceChild("fin_l3_38", CubeListBuilder.create()
            .texOffs(267, 35).addBox(-0.5F, -0.5F, -0.2114F, 1F, 1F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r3 = p_seg1.addOrReplaceChild("fin_r3", CubeListBuilder.create(), PartPose.offset(9.6875F, 1.6645F, 10.4996F));
        PartDefinition p_fin_r3_39 = p_fin_r3.addOrReplaceChild("fin_r3_39", CubeListBuilder.create()
            .texOffs(138, 0).addBox(-0.5F, -4F, -0.2114F, 1F, 8F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r3_40 = p_fin_r3.addOrReplaceChild("fin_r3_40", CubeListBuilder.create()
            .texOffs(322, 35).addBox(-0.5F, -0.5F, -0.2114F, 1F, 1F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r3_41 = p_fin_r3.addOrReplaceChild("fin_r3_41", CubeListBuilder.create()
            .texOffs(377, 35).addBox(-0.5F, -0.5F, -0.2114F, 1F, 1F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg2_42 = p_seg2.addOrReplaceChild("seg2_42", CubeListBuilder.create()
            .texOffs(159, 65).addBox(-8.5F, -7F, -0.1008F, 17F, 14F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0932F, 0.0728F, 0F));
        PartDefinition p_fin_l4 = p_seg2.addOrReplaceChild("fin_l4", CubeListBuilder.create(), PartPose.offset(-9.1338F, 3.3214F, 0F));
        PartDefinition p_fin_l4_48 = p_fin_l4.addOrReplaceChild("fin_l4_48", CubeListBuilder.create()
            .texOffs(291, 0).addBox(-0.5F, -4F, 0.1924F, 1F, 8F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l4_49 = p_fin_l4.addOrReplaceChild("fin_l4_49", CubeListBuilder.create()
            .texOffs(249, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l4_50 = p_fin_l4.addOrReplaceChild("fin_l4_50", CubeListBuilder.create()
            .texOffs(298, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r4 = p_seg2.addOrReplaceChild("fin_r4", CubeListBuilder.create(), PartPose.offset(9.1338F, 3.3214F, 0F));
        PartDefinition p_fin_r4_51 = p_fin_r4.addOrReplaceChild("fin_r4_51", CubeListBuilder.create()
            .texOffs(340, 0).addBox(-0.5F, -4F, 0.1924F, 1F, 8F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r4_52 = p_fin_r4.addOrReplaceChild("fin_r4_52", CubeListBuilder.create()
            .texOffs(347, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r4_53 = p_fin_r4.addOrReplaceChild("fin_r4_53", CubeListBuilder.create()
            .texOffs(396, 93).addBox(-0.5F, -0.5F, 0.1924F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg2_54 = p_seg2.addOrReplaceChild("seg2_54", CubeListBuilder.create()
            .texOffs(0, 93).addBox(-7.5F, -6.5F, -0.1008F, 15F, 13F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.7819F, -1.0053F, 10.723F, 0.0725F, 0.0935F, 0F));
        PartDefinition p_fin_l5 = p_seg2.addOrReplaceChild("fin_l5", CubeListBuilder.create(), PartPose.offset(-7.6865F, 2.0741F, 10.723F));
        PartDefinition p_fin_l5_60 = p_fin_l5.addOrReplaceChild("fin_l5_60", CubeListBuilder.create()
            .texOffs(0, 35).addBox(-0.5F, -4F, 0.0962F, 1F, 8F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l5_61 = p_fin_l5.addOrReplaceChild("fin_l5_61", CubeListBuilder.create()
            .texOffs(298, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l5_62 = p_fin_l5.addOrReplaceChild("fin_l5_62", CubeListBuilder.create()
            .texOffs(343, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r5 = p_seg2.addOrReplaceChild("fin_r5", CubeListBuilder.create(), PartPose.offset(9.2503F, 2.0741F, 10.723F));
        PartDefinition p_fin_r5_63 = p_fin_r5.addOrReplaceChild("fin_r5_63", CubeListBuilder.create()
            .texOffs(45, 35).addBox(-0.5F, -4F, 0.0962F, 1F, 8F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r5_64 = p_fin_r5.addOrReplaceChild("fin_r5_64", CubeListBuilder.create()
            .texOffs(388, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r5_65 = p_fin_r5.addOrReplaceChild("fin_r5_65", CubeListBuilder.create()
            .texOffs(433, 118).addBox(-0.5F, -0.5F, 0.0962F, 1F, 1F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg3_66 = p_seg3.addOrReplaceChild("seg3_66", CubeListBuilder.create()
            .texOffs(445, 93).addBox(-7F, -6F, -0.0893F, 14F, 12F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0723F, 0.1141F, 0F));
        PartDefinition p_fin_l6 = p_seg3.addOrReplaceChild("fin_l6", CubeListBuilder.create(), PartPose.offset(-7.8031F, 2.8375F, 0F));
        PartDefinition p_fin_l6_72 = p_fin_l6.addOrReplaceChild("fin_l6_72", CubeListBuilder.create()
            .texOffs(432, 35).addBox(-0.5F, -4F, 0.0001F, 1F, 8F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l6_73 = p_fin_l6.addOrReplaceChild("fin_l6_73", CubeListBuilder.create()
            .texOffs(283, 141).addBox(-0.5F, -0.5F, 0.0001F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l6_74 = p_fin_l6.addOrReplaceChild("fin_l6_74", CubeListBuilder.create()
            .texOffs(324, 141).addBox(-0.5F, -0.5F, 0.0001F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r6 = p_seg3.addOrReplaceChild("fin_r6", CubeListBuilder.create(), PartPose.offset(7.8031F, 2.8375F, 0F));
        PartDefinition p_fin_r6_75 = p_fin_r6.addOrReplaceChild("fin_r6_75", CubeListBuilder.create()
            .texOffs(0, 65).addBox(-0.5F, -4F, 0.0001F, 1F, 8F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r6_76 = p_fin_r6.addOrReplaceChild("fin_r6_76", CubeListBuilder.create()
            .texOffs(365, 141).addBox(-0.5F, -0.5F, 0.0001F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r6_77 = p_fin_r6.addOrReplaceChild("fin_r6_77", CubeListBuilder.create()
            .texOffs(406, 141).addBox(-0.5F, -0.5F, 0.0001F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg3_78 = p_seg3.addOrReplaceChild("seg3_78", CubeListBuilder.create()
            .texOffs(69, 118).addBox(-6.5F, -5.5F, -0.1077F, 13F, 11F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.2287F, -0.7819F, 10.723F, 0.0934F, 0.052F, 0F));
        PartDefinition p_fin_l7 = p_seg3.addOrReplaceChild("fin_l7", CubeListBuilder.create(), PartPose.offset(-5.909F, 1.8136F, 10.723F));
        PartDefinition p_fin_l7_84 = p_fin_l7.addOrReplaceChild("fin_l7_84", CubeListBuilder.create()
            .texOffs(216, 65).addBox(-0.5F, -4F, -0.0961F, 1F, 8F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l7_85 = p_fin_l7.addOrReplaceChild("fin_l7_85", CubeListBuilder.create()
            .texOffs(0, 183).addBox(-0.5F, -0.5F, -0.0961F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_l7_86 = p_fin_l7.addOrReplaceChild("fin_l7_86", CubeListBuilder.create()
            .texOffs(37, 183).addBox(-0.5F, -0.5F, -0.0961F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, -1.0584F, 0F));
        PartDefinition p_fin_r7 = p_seg3.addOrReplaceChild("fin_r7", CubeListBuilder.create(), PartPose.offset(8.3664F, 1.8136F, 10.723F));
        PartDefinition p_fin_r7_87 = p_fin_r7.addOrReplaceChild("fin_r7_87", CubeListBuilder.create()
            .texOffs(253, 65).addBox(-0.5F, -4F, -0.0961F, 1F, 8F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r7_88 = p_fin_r7.addOrReplaceChild("fin_r7_88", CubeListBuilder.create()
            .texOffs(74, 183).addBox(-0.5F, -0.5F, -0.0961F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.0723F, -2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_fin_r7_89 = p_fin_r7.addOrReplaceChild("fin_r7_89", CubeListBuilder.create()
            .texOffs(111, 183).addBox(-0.5F, -0.5F, -0.0961F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 1.0723F, 2.1446F, -0.4558F, 1.0584F, 0F));
        PartDefinition p_seg4_90 = p_seg4.addOrReplaceChild("seg4_90", CubeListBuilder.create()
            .texOffs(67, 141).addBox(-6F, -5F, 0.0762F, 12F, 10F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1407F, -0.1319F, 0F));
        PartDefinition p_seg4_96 = p_seg4.addOrReplaceChild("seg4_96", CubeListBuilder.create()
            .texOffs(238, 141).addBox(-5.5F, -4.5F, -0.0505F, 11F, 9F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.4521F, -1.5638F, 10.9464F, 0.1855F, -0.1994F, 0F));
        PartDefinition p_seg5_102 = p_seg5.addOrReplaceChild("seg5_102", CubeListBuilder.create()
            .texOffs(458, 163).addBox(-4.5F, -4F, -0.0332F, 9F, 8F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2616F, -0.2111F, 0F));
        PartDefinition p_seg5_108 = p_seg5.addOrReplaceChild("seg5_108", CubeListBuilder.create()
            .texOffs(0, 202).addBox(-4F, -3.5F, 0.0362F, 8F, 7F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.0106F, -2.5691F, 9.3826F, 0.3129F, -0.1822F, 0F));
        PartDefinition p_seg6_114 = p_seg6.addOrReplaceChild("seg6_114", CubeListBuilder.create()
            .texOffs(240, 202).addBox(-3.5F, -3F, -0.0993F, 7F, 6F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.3497F, -0.027F, 0F));
        PartDefinition p_seg6_120 = p_seg6.addOrReplaceChild("seg6_120", CubeListBuilder.create()
            .texOffs(427, 219).addBox(-3F, -2.5F, 0.2378F, 6F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.2234F, -3.0158F, 8.2657F, 0.3707F, 0.037F, 0F));
        PartDefinition p_head = p_seg0.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-11.5F, -9.4297F, -17.9358F, 23F, 16F, 18F, new CubeDeformation(0F))
            .texOffs(290, 65).addBox(-12F, -10.5784F, -20.0081F, 24F, 4F, 20F, new CubeDeformation(0F))
            .texOffs(61, 234).addBox(-9.5F, -7.2892F, -20.8014F, 19F, 6F, 3F, new CubeDeformation(0F))
            .texOffs(503, 234).addBox(-8.6487F, -4.5743F, -18.3717F, 3F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(9, 244).addBox(-11.723F, -3.002F, -16.2271F, 2F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(0, 244).addBox(5.6487F, -4.5743F, -18.3717F, 3F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(16, 244).addBox(9.723F, -3.002F, -16.2271F, 2F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_jaw_l = p_head.addOrReplaceChild("jaw_l", CubeListBuilder.create(), PartPose.offset(-0.7149F, 5.0041F, -1.7872F));
        PartDefinition p_jaw_l_133 = p_jaw_l.addOrReplaceChild("jaw_l_133", CubeListBuilder.create()
            .texOffs(379, 65).addBox(-9.8254F, -1.2851F, -20.1869F, 10F, 4F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.35F, -0.3F, 0F));
        PartDefinition p_hook_l = p_head.addOrReplaceChild("hook_l", CubeListBuilder.create(), PartPose.offset(-10.723F, 2.1446F, -7.1487F));
        PartDefinition p_hook_l_134 = p_hook_l.addOrReplaceChild("hook_l_134", CubeListBuilder.create()
            .texOffs(120, 163).addBox(-2F, -2F, 0.0167F, 4F, 4F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2893F, -2.6224F, 0F));
        PartDefinition p_hook_l_135 = p_hook_l.addOrReplaceChild("hook_l_135", CubeListBuilder.create()
            .texOffs(273, 202).addBox(-1.5F, -1.5F, 0.0895F, 3F, 3F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7.1487F, 4.2892F, -12.5102F, -0.237F, 2.6374F, 0F));
        PartDefinition p_hook_l_136 = p_hook_l.addOrReplaceChild("hook_l_136", CubeListBuilder.create()
            .texOffs(469, 234).addBox(-1F, -1F, -0.1856F, 2F, 2F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.4297F, 7.1487F, -22.8758F, 0.3909F, 1.8491F, 0F));
        PartDefinition p_jaw_r = p_head.addOrReplaceChild("jaw_r", CubeListBuilder.create(), PartPose.offset(0.7149F, 5.0041F, -1.7872F));
        PartDefinition p_jaw_r_139 = p_jaw_r.addOrReplaceChild("jaw_r_139", CubeListBuilder.create()
            .texOffs(440, 65).addBox(-0.1746F, -1.2851F, -20.1869F, 10F, 4F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.35F, 0.3F, 0F));
        PartDefinition p_hook_r = p_head.addOrReplaceChild("hook_r", CubeListBuilder.create(), PartPose.offset(10.723F, 2.1446F, -7.1487F));
        PartDefinition p_hook_r_140 = p_hook_r.addOrReplaceChild("hook_r_140", CubeListBuilder.create()
            .texOffs(159, 163).addBox(-2F, -2F, 0.0167F, 4F, 4F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2893F, 2.6224F, 0F));
        PartDefinition p_hook_r_141 = p_hook_r.addOrReplaceChild("hook_r_141", CubeListBuilder.create()
            .texOffs(304, 202).addBox(-1.5F, -1.5F, 0.0895F, 3F, 3F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7.1487F, 4.2892F, -12.5102F, -0.237F, -2.6374F, 0F));
        PartDefinition p_hook_r_142 = p_hook_r.addOrReplaceChild("hook_r_142", CubeListBuilder.create()
            .texOffs(486, 234).addBox(-1F, -1F, -0.1856F, 2F, 2F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.4297F, 7.1487F, -22.8758F, 0.3909F, -1.8491F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }

    private VoidShellLayer() {
    }
}
