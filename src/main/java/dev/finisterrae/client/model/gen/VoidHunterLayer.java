package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidHunterLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
            .texOffs(316, 98).addBox(-5.5F, -5.5F, -1F, 11F, 11F, 2F, new CubeDeformation(0F))
            .texOffs(130, 116).addBox(-6.0554F, -4.9426F, 0.8755F, 12F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(337, 129).addBox(-1.0554F, -7.2064F, 1.8755F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(135, 140).addBox(-3.5554F, 5.6675F, 1.3755F, 7F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(200, 98).addBox(-6.1107F, -3.2318F, 6.7509F, 12F, 12F, 2F, new CubeDeformation(0F))
            .texOffs(91, 116).addBox(-6.5554F, -1.6995F, 9.7336F, 13F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(350, 129).addBox(-1.0554F, -4.18F, 10.7336F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(81, 140).addBox(-4.0554F, 9.586F, 10.2336F, 8F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, -26.5163F, -77.952F));
        PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create()
            .texOffs(138, 98).addBox(-6.5F, -6.5F, -1F, 13F, 13F, 2F, new CubeDeformation(0F))
            .texOffs(0, 116).addBox(-6.7232F, -4.4374F, 1.3184F, 14F, 6F, 6F, new CubeDeformation(0F))
            .texOffs(363, 129).addBox(-0.7232F, -6.6347F, 2.3184F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(52, 140).addBox(-4.2232F, 8.0234F, 1.8184F, 9F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(229, 98).addBox(-5.4464F, -0.0207F, 7.6367F, 12F, 12F, 2F, new CubeDeformation(0F))
            .texOffs(167, 116).addBox(-4.8374F, 2.7061F, 10.1765F, 12F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(376, 129).addBox(0.1626F, 0.3285F, 11.1765F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(108, 140).addBox(-2.8374F, 13.6707F, 10.6765F, 8F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 7.0865F, 17.7164F));
        PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
            .texOffs(343, 98).addBox(-5.5F, -5.5F, -1F, 11F, 11F, 2F, new CubeDeformation(0F))
            .texOffs(204, 116).addBox(-4.7266F, -3.3474F, 2.2042F, 12F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(389, 129).addBox(0.2734F, -5.5787F, 3.2042F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(160, 140).addBox(-2.2266F, 7.1614F, 2.7042F, 7F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(370, 98).addBox(-2.9533F, 0.3685F, 9.4084F, 11F, 11F, 2F, new CubeDeformation(0F))
            .texOffs(329, 116).addBox(-1.5692F, 2.6701F, 12.834F, 11F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(402, 129).addBox(2.9308F, 0.0851F, 13.834F, 2F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(185, 140).addBox(0.4308F, 12.2231F, 13.334F, 7F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(1.7716F, 12.4015F, 17.7164F));
        PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
            .texOffs(41, 116).addBox(-5F, -5F, -1F, 10F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(364, 116).addBox(-3.8374F, -4.2139F, 2.4256F, 10F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(466, 129).addBox(0.1626F, -6.1525F, 3.4256F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(210, 140).addBox(-2.3374F, 4.8833F, 2.9256F, 7F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(241, 116).addBox(-2.1747F, -2.1747F, 9.8513F, 9F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(397, 116).addBox(-2.0657F, -2.2397F, 13.0555F, 10F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(479, 129).addBox(1.9343F, -4.032F, 14.0555F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(235, 140).addBox(-0.0657F, 6.4017F, 13.5555F, 6F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(5.3149F, 10.6298F, 21.2596F));
        PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
            .texOffs(264, 116).addBox(-4.5F, -4.5F, -1F, 9F, 9F, 2F, new CubeDeformation(0F))
            .texOffs(430, 116).addBox(-4.9429F, -4.4731F, 1.5398F, 9F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(492, 129).addBox(-1.4429F, -6.119F, 2.5398F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(258, 140).addBox(-3.4429F, 3.7125F, 2.0398F, 6F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(461, 116).addBox(-4.8858F, -3.0035F, 8.0796F, 8F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(42, 129).addBox(-6.2145F, -2.8847F, 10.398F, 8F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(0, 140).addBox(-3.2145F, -4.8843F, 11.398F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(281, 140).addBox(-4.7145F, 4.345F, 10.898F, 5F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(3.5433F, 3.5433F, 21.2596F));
        PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
            .texOffs(482, 116).addBox(-4F, -4F, -1F, 8F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(71, 129).addBox(-6.5467F, -3.5125F, 1.4291F, 8F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(13, 140).addBox(-3.5467F, -5.3659F, 2.4291F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(302, 140).addBox(-5.0467F, 3.2613F, 1.9291F, 5F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(154, 129).addBox(-8.5935F, -2.3927F, 7.8582F, 7F, 7F, 2F, new CubeDeformation(0F))
            .texOffs(100, 129).addBox(-11.3616F, -2.4241F, 10.2873F, 7F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(26, 140).addBox(-8.8616F, -4.1311F, 11.2873F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(323, 140).addBox(-10.3616F, 3.8939F, 10.7873F, 5F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(-3.5433F, 1.7716F, 17.7164F));
        PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create()
            .texOffs(303, 129).addBox(-3F, -3F, -1F, 6F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(127, 129).addBox(-5.6592F, -3.9378F, 1.4291F, 7F, 3F, 6F, new CubeDeformation(0F))
            .texOffs(39, 140).addBox(-3.1592F, -5.4985F, 2.4291F, 2F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(344, 140).addBox(-4.1592F, 1.9244F, 1.9291F, 4F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(320, 129).addBox(-7.3184F, -3.5536F, 7.8582F, 6F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(211, 129).addBox(-8.7025F, -4.121F, 10.2873F, 6F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(448, 140).addBox(-6.7025F, -5.5354F, 11.2873F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(363, 140).addBox(-7.7025F, 0.7853F, 10.7873F, 4F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(-10.6298F, 1.7716F, 17.7164F));
        PartDefinition p_seg7 = p_seg6.addOrReplaceChild("seg7", CubeListBuilder.create()
            .texOffs(436, 129).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(236, 129).addBox(-2.5554F, -3.5863F, 1.4291F, 5F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(461, 140).addBox(-1.0554F, -4.8543F, 2.4291F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(382, 140).addBox(-1.5554F, 0.8643F, 1.9291F, 3F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(451, 129).addBox(-2.6107F, -4.1609F, 7.8582F, 5F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(259, 129).addBox(-1.6695F, -5.1553F, 10.2873F, 5F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(474, 140).addBox(-0.1695F, -6.2771F, 11.2873F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(399, 140).addBox(-0.6695F, -1.1606F, 10.7873F, 3F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(-7.0865F, -1.7716F, 17.7164F));
        PartDefinition p_seg8 = p_seg7.addOrReplaceChild("seg8", CubeListBuilder.create()
            .texOffs(487, 140).addBox(-2F, -2F, -1F, 4F, 4F, 2F, new CubeDeformation(0F))
            .texOffs(282, 129).addBox(0.2699F, -3.3472F, 1.9827F, 4F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(500, 140).addBox(1.2699F, -4.3226F, 2.9827F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(416, 140).addBox(0.7699F, 0.1917F, 2.4827F, 3F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(13, 148).addBox(3.0398F, -3.4931F, 8.9655F, 3F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(415, 129).addBox(4.699F, -4.4162F, 10.8409F, 4F, 1F, 6F, new CubeDeformation(0F))
            .texOffs(0, 148).addBox(5.699F, -5.7453F, 11.8409F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(433, 140).addBox(5.699F, -1.8332F, 11.3409F, 2F, 1F, 5F, new CubeDeformation(0F)), PartPose.offset(1.7716F, -3.5433F, 17.7164F));
        PartDefinition p_seg9 = p_seg8.addOrReplaceChild("seg9", CubeListBuilder.create(), PartPose.offset(8.8582F, -3.5433F, 17.7164F));
        PartDefinition p_seg0_0 = p_seg0.addOrReplaceChild("seg0_0", CubeListBuilder.create()
            .texOffs(383, 75).addBox(-5.5F, -5.5F, 0.1156F, 11F, 11F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.343F, -0.0143F, 0F));
        PartDefinition p_seg0_5 = p_seg0.addOrReplaceChild("seg0_5", CubeListBuilder.create()
            .texOffs(455, 45).addBox(-5.5F, -5.5F, -0.0693F, 11F, 11F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1107F, 2.7682F, 7.7509F, -0.4089F, 0.0111F, 0F));
        PartDefinition p_seg1_10 = p_seg1.addOrReplaceChild("seg1_10", CubeListBuilder.create()
            .texOffs(361, 45).addBox(-6F, -6F, -0.2405F, 12F, 12F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.6046F, 0.064F, 0F));
        PartDefinition p_seg1_15 = p_seg1.addOrReplaceChild("seg1_15", CubeListBuilder.create()
            .texOffs(0, 75).addBox(-5.5F, -5.5F, 0.0939F, 11F, 11F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.5536F, 5.9793F, 8.6367F, -0.6114F, 0.1334F, 0F));
        PartDefinition p_seg2_20 = p_seg2.addOrReplaceChild("seg2_20", CubeListBuilder.create()
            .texOffs(408, 45).addBox(-5.5F, -5.5F, 0.1086F, 11F, 11F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.5011F, 0.24F, 0F));
        PartDefinition p_seg2_25 = p_seg2.addOrReplaceChild("seg2_25", CubeListBuilder.create()
            .texOffs(45, 75).addBox(-5F, -5F, 0.0845F, 10F, 10F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5467F, 5.8685F, 10.4084F, -0.402F, 0.2498F, 0F));
        PartDefinition p_seg3_30 = p_seg3.addOrReplaceChild("seg3_30", CubeListBuilder.create()
            .texOffs(176, 75).addBox(-4.5F, -4.5F, 0.1693F, 9F, 9F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2065F, 0.2111F, 0F));
        PartDefinition p_seg3_35 = p_seg3.addOrReplaceChild("seg3_35", CubeListBuilder.create()
            .texOffs(217, 75).addBox(-4.5F, -4.5F, -0.225F, 9F, 9F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.3253F, 2.3253F, 10.8513F, -0.1157F, 0.1165F, 0F));
        PartDefinition p_seg4_40 = p_seg4.addOrReplaceChild("seg4_40", CubeListBuilder.create()
            .texOffs(471, 75).addBox(-4F, -4F, 0.0885F, 8F, 8F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.1088F, -0.0973F, 0F));
        PartDefinition p_seg4_45 = p_seg4.addOrReplaceChild("seg4_45", CubeListBuilder.create()
            .texOffs(0, 98).addBox(-4F, -4F, 0.0348F, 8F, 8F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.8858F, 0.9965F, 9.0796F, -0.0856F, -0.2985F, 0F));
        PartDefinition p_seg5_50 = p_seg5.addOrReplaceChild("seg5_50", CubeListBuilder.create()
            .texOffs(35, 98).addBox(-3.5F, -3.5F, 0.139F, 7F, 7F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.1079F, -0.5218F, 0F));
        PartDefinition p_seg5_55 = p_seg5.addOrReplaceChild("seg5_55", CubeListBuilder.create()
            .texOffs(70, 98).addBox(-3.5F, -3.5F, 0.2335F, 7F, 7F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0935F, 1.1073F, 8.8582F, -0.0635F, -0.5586F, 0F));
        PartDefinition p_seg6_60 = p_seg6.addOrReplaceChild("seg6_60", CubeListBuilder.create()
            .texOffs(105, 98).addBox(-3F, -3F, -0.0649F, 6F, 6F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0561F, -0.4536F, 0F));
        PartDefinition p_seg6_65 = p_seg6.addOrReplaceChild("seg6_65", CubeListBuilder.create()
            .texOffs(258, 98).addBox(-2.5F, -2.5F, 0.1801F, 5F, 5F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.3184F, -0.5536F, 8.8582F, 0.1305F, -0.3029F, 0F));
        PartDefinition p_seg7_70 = p_seg7.addOrReplaceChild("seg7_70", CubeListBuilder.create()
            .texOffs(287, 98).addBox(-2.5F, -2.5F, 0.0066F, 5F, 5F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1853F, -0.0125F, 0F));
        PartDefinition p_seg7_75 = p_seg7.addOrReplaceChild("seg7_75", CubeListBuilder.create()
            .texOffs(397, 98).addBox(-2F, -2F, 0.1248F, 4F, 4F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.1107F, -1.6609F, 8.8582F, 0.2049F, 0.2094F, 0F));
        PartDefinition p_seg8_80 = p_seg8.addOrReplaceChild("seg8_80", CubeListBuilder.create()
            .texOffs(169, 98).addBox(-2F, -2F, 0.0654F, 4F, 4F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.18F, 0.4275F, 0F));
        PartDefinition p_seg8_85 = p_seg8.addOrReplaceChild("seg8_85", CubeListBuilder.create()
            .texOffs(66, 116).addBox(-1.5F, -1.5F, 0.0036F, 3F, 3F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.5398F, -1.9931F, 9.9655F, 0.173F, 0.5083F, 0F));
        PartDefinition p_fin_l0 = p_seg2.addOrReplaceChild("fin_l0", CubeListBuilder.create(), PartPose.offset(-3.1225F, 7.6402F, 10.4084F));
        PartDefinition p_fin_l0_90 = p_fin_l0.addOrReplaceChild("fin_l0_90", CubeListBuilder.create()
            .texOffs(190, 0).addBox(-0.5F, -3F, 0.0312F, 1F, 6F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2488F, -0.7532F, 0F));
        PartDefinition p_fin_l0_91 = p_fin_l0.addOrReplaceChild("fin_l0_91", CubeListBuilder.create()
            .texOffs(397, 0).addBox(-0.5F, -0.5F, -0.0901F, 1F, 1F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.063F, 0F, -0.2117F, -0.7532F, 0F));
        PartDefinition p_fin_l1 = p_seg3.addOrReplaceChild("fin_l1", CubeListBuilder.create(), PartPose.offset(-3.344F, 4.0969F, 10.8513F));
        PartDefinition p_fin_l1_92 = p_fin_l1.addOrReplaceChild("fin_l1_92", CubeListBuilder.create()
            .texOffs(275, 45).addBox(-0.5F, -3F, -0.037F, 1F, 6F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2241F, -0.7532F, 0F));
        PartDefinition p_fin_l1_93 = p_fin_l1.addOrReplaceChild("fin_l1_93", CubeListBuilder.create()
            .texOffs(90, 75).addBox(-0.5F, -0.5F, -0.1415F, 1F, 1F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.063F, 0F, -0.1716F, -0.7532F, 0F));
        PartDefinition p_fin_r0 = p_seg2.addOrReplaceChild("fin_r0", CubeListBuilder.create(), PartPose.offset(8.216F, 7.6402F, 10.4084F));
        PartDefinition p_fin_r0_94 = p_fin_r0.addOrReplaceChild("fin_r0_94", CubeListBuilder.create()
            .texOffs(249, 0).addBox(-0.5F, -3F, 0.0312F, 1F, 6F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2488F, 0.7532F, 0F));
        PartDefinition p_fin_r0_95 = p_fin_r0.addOrReplaceChild("fin_r0_95", CubeListBuilder.create()
            .texOffs(0, 45).addBox(-0.5F, -0.5F, -0.0901F, 1F, 1F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.063F, 0F, -0.2117F, 0.7532F, 0F));
        PartDefinition p_fin_r1 = p_seg3.addOrReplaceChild("fin_r1", CubeListBuilder.create(), PartPose.offset(7.9945F, 4.0969F, 10.8513F));
        PartDefinition p_fin_r1_96 = p_fin_r1.addOrReplaceChild("fin_r1_96", CubeListBuilder.create()
            .texOffs(318, 45).addBox(-0.5F, -3F, -0.037F, 1F, 6F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.2241F, 0.7532F, 0F));
        PartDefinition p_fin_r1_97 = p_fin_r1.addOrReplaceChild("fin_r1_97", CubeListBuilder.create()
            .texOffs(133, 75).addBox(-0.5F, -0.5F, -0.1415F, 1F, 1F, 20F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1.063F, 0F, -0.1716F, 0.7532F, 0F));
        PartDefinition p_seg9_98 = p_seg9.addOrReplaceChild("seg9_98", CubeListBuilder.create()
            .texOffs(258, 75).addBox(-1F, -1F, 0.2142F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2725F, -0.4547F, 0F));
        PartDefinition p_seg9_99 = p_seg9.addOrReplaceChild("seg9_99", CubeListBuilder.create()
            .texOffs(173, 129).addBox(-0.5F, -0.5F, 0.2074F, 1F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7.7952F, -4.9606F, 15.9447F, -0.3436F, -0.4636F, 0F));
        PartDefinition p_seg9_100 = p_seg9.addOrReplaceChild("seg9_100", CubeListBuilder.create()
            .texOffs(299, 75).addBox(-1F, -1F, 0.2142F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2725F, 0.4547F, 0F));
        PartDefinition p_seg9_101 = p_seg9.addOrReplaceChild("seg9_101", CubeListBuilder.create()
            .texOffs(192, 129).addBox(-0.5F, -0.5F, 0.2074F, 1F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(7.7952F, -4.9606F, 15.9447F, -0.3436F, 0.4636F, 0F));
        PartDefinition p_head = p_seg0.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8.5F, -7.5F, -27.7873F, 17F, 15F, 29F, new CubeDeformation(0F))
            .texOffs(93, 0).addBox(-7.5F, -9.4724F, -31.3817F, 15F, 3F, 33F, new CubeDeformation(0F))
            .texOffs(340, 75).addBox(-5.5F, -6.626F, -37.9524F, 11F, 9F, 10F, new CubeDeformation(0F))
            .texOffs(422, 75).addBox(-5.5F, 3.8779F, -14.4724F, 11F, 5F, 13F, new CubeDeformation(0F))
            .texOffs(287, 116).addBox(-9.1102F, -4.1889F, -23.6337F, 1F, 2F, 9F, new CubeDeformation(0F))
            .texOffs(308, 116).addBox(8.1102F, -4.1889F, -23.6337F, 1F, 2F, 9F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(24, 148).addBox(-6.3149F, 0.626F, -28.106F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(33, 148).addBox(4.3149F, 0.626F, -28.106F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(42, 148).addBox(-6.3149F, 0.626F, -21.7281F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(51, 148).addBox(4.3149F, 0.626F, -21.7281F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(60, 148).addBox(-6.3149F, 0.626F, -15.3503F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(69, 148).addBox(4.3149F, 0.626F, -15.3503F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(78, 148).addBox(-6.3149F, 0.626F, -8.9724F, 2F, 3F, 2F, new CubeDeformation(0F))
            .texOffs(87, 148).addBox(4.3149F, 0.626F, -8.9724F, 2F, 3F, 2F, new CubeDeformation(0F)), PartPose.offset(0F, 6.3779F, -2.6575F));
        PartDefinition p_jaw_105 = p_jaw.addOrReplaceChild("jaw_105", CubeListBuilder.create()
            .texOffs(308, 0).addBox(-7.5F, 0.126F, -29.116F, 15F, 4F, 29F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.5F, 0F, 0F));
        PartDefinition p_mand_l = p_head.addOrReplaceChild("mand_l", CubeListBuilder.create()
            .texOffs(0, 129).addBox(-18.4447F, -4.626F, -17.3817F, 5F, 5F, 5F, new CubeDeformation(0F)), PartPose.offset(-8.5039F, 3.1889F, -5.3149F));
        PartDefinition p_mand_l_116 = p_mand_l.addOrReplaceChild("mand_l_116", CubeListBuilder.create()
            .texOffs(169, 45).addBox(-2F, -2F, -0.043F, 4F, 4F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0972F, -2.3217F, 0F));
        PartDefinition p_mand_l_117 = p_mand_l.addOrReplaceChild("mand_l_117", CubeListBuilder.create()
            .texOffs(59, 45).addBox(-1.5F, -1.5F, 0.178F, 3F, 3F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-15.9447F, -2.126F, -14.8817F, -0.1755F, 2.9181F, 0F));
        PartDefinition p_mand_l_118 = p_mand_l.addOrReplaceChild("mand_l_118", CubeListBuilder.create()
            .texOffs(424, 98).addBox(-1F, -1F, 0.1996F, 2F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10.6298F, 2.126F, -38.2673F, -0.2835F, 2.0779F, 0F));
        PartDefinition p_mand_r = p_head.addOrReplaceChild("mand_r", CubeListBuilder.create()
            .texOffs(21, 129).addBox(13.4447F, -4.626F, -17.3817F, 5F, 5F, 5F, new CubeDeformation(0F)), PartPose.offset(8.5039F, 3.1889F, -5.3149F));
        PartDefinition p_mand_r_121 = p_mand_r.addOrReplaceChild("mand_r_121", CubeListBuilder.create()
            .texOffs(222, 45).addBox(-2F, -2F, -0.043F, 4F, 4F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0972F, 2.3217F, 0F));
        PartDefinition p_mand_r_122 = p_mand_r.addOrReplaceChild("mand_r_122", CubeListBuilder.create()
            .texOffs(114, 45).addBox(-1.5F, -1.5F, 0.178F, 3F, 3F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(15.9447F, -2.126F, -14.8817F, -0.1755F, -2.9181F, 0F));
        PartDefinition p_mand_r_123 = p_mand_r.addOrReplaceChild("mand_r_123", CubeListBuilder.create()
            .texOffs(451, 98).addBox(-1F, -1F, 0.1996F, 2F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10.6298F, 2.126F, -38.2673F, -0.2835F, -2.0779F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }

    private VoidHunterLayer() {
    }
}
