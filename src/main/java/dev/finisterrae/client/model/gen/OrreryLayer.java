package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class OrreryLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8F, -8F, -8F, 16F, 16F, 16F, new CubeDeformation(0F))
            .texOffs(337, 55).addBox(-11.5F, -11.5F, -11.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(366, 55).addBox(-11.5F, -11.5F, 4.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(395, 55).addBox(-11.5F, 4.5F, -11.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(424, 55).addBox(-11.5F, 4.5F, 4.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(453, 55).addBox(4.5F, -11.5F, -11.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(482, 55).addBox(4.5F, -11.5F, 4.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(272, 56).addBox(4.5F, 4.5F, -11.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(161, 57).addBox(4.5F, 4.5F, 4.5F, 7F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(272, 39).addBox(-9F, -4F, -4F, 2F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(334, 118).addBox(-4F, -4F, -9F, 8F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(293, 39).addBox(7F, -4F, -4F, 2F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(355, 118).addBox(-4F, -4F, 7F, 8F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(284, 118).addBox(-3F, -14F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(499, 117).addBox(-1F, -19F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(309, 118).addBox(-3F, 10F, -3F, 6F, 4F, 6F, new CubeDeformation(0F))
            .texOffs(376, 118).addBox(-2F, 14F, -2F, 4F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(499, 126).addBox(-1F, 19.5F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)), PartPose.offset(0F, -40F, 0F));
        PartDefinition p_ring_inner = p_core.addOrReplaceChild("ring_inner", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7F, 0.2F));
        PartDefinition p_ring_inner_s0 = p_ring_inner.addOrReplaceChild("ring_inner_s0", CubeListBuilder.create()
            .texOffs(58, 150).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ring_inner_s1 = p_ring_inner.addOrReplaceChild("ring_inner_s1", CubeListBuilder.create()
            .texOffs(58, 158).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_ring_inner_s2 = p_ring_inner.addOrReplaceChild("ring_inner_s2", CubeListBuilder.create()
            .texOffs(348, 158).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_ring_inner_s3 = p_ring_inner.addOrReplaceChild("ring_inner_s3", CubeListBuilder.create()
            .texOffs(391, 158).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_ring_inner_s4 = p_ring_inner.addOrReplaceChild("ring_inner_s4", CubeListBuilder.create()
            .texOffs(434, 158).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_ring_inner_s5 = p_ring_inner.addOrReplaceChild("ring_inner_s5", CubeListBuilder.create()
            .texOffs(101, 159).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_ring_inner_s6 = p_ring_inner.addOrReplaceChild("ring_inner_s6", CubeListBuilder.create()
            .texOffs(144, 159).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_ring_inner_s7 = p_ring_inner.addOrReplaceChild("ring_inner_s7", CubeListBuilder.create()
            .texOffs(187, 159).addBox(-8.6558F, 16.5F, -2F, 17F, 3F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_ring_inner_x0 = p_ring_inner.addOrReplaceChild("ring_inner_x0", CubeListBuilder.create()
            .texOffs(456, 128).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3927F));
        PartDefinition p_ring_inner_x0_f0 = p_ring_inner_x0.addOrReplaceChild("ring_inner_x0_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x1 = p_ring_inner.addOrReplaceChild("ring_inner_x1", CubeListBuilder.create()
            .texOffs(315, 129).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.1781F));
        PartDefinition p_ring_inner_x1_f0 = p_ring_inner_x1.addOrReplaceChild("ring_inner_x1_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x2 = p_ring_inner.addOrReplaceChild("ring_inner_x2", CubeListBuilder.create()
            .texOffs(344, 129).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.9635F));
        PartDefinition p_ring_inner_x2_f0 = p_ring_inner_x2.addOrReplaceChild("ring_inner_x2_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x3 = p_ring_inner.addOrReplaceChild("ring_inner_x3", CubeListBuilder.create()
            .texOffs(0, 130).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.7489F));
        PartDefinition p_ring_inner_x3_f0 = p_ring_inner_x3.addOrReplaceChild("ring_inner_x3_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x4 = p_ring_inner.addOrReplaceChild("ring_inner_x4", CubeListBuilder.create()
            .texOffs(29, 130).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.5343F));
        PartDefinition p_ring_inner_x4_f0 = p_ring_inner_x4.addOrReplaceChild("ring_inner_x4_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x5 = p_ring_inner.addOrReplaceChild("ring_inner_x5", CubeListBuilder.create()
            .texOffs(58, 130).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3197F));
        PartDefinition p_ring_inner_x5_f0 = p_ring_inner_x5.addOrReplaceChild("ring_inner_x5_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x6 = p_ring_inner.addOrReplaceChild("ring_inner_x6", CubeListBuilder.create()
            .texOffs(87, 130).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.1051F));
        PartDefinition p_ring_inner_x6_f0 = p_ring_inner_x6.addOrReplaceChild("ring_inner_x6_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_inner_x7 = p_ring_inner.addOrReplaceChild("ring_inner_x7", CubeListBuilder.create()
            .texOffs(373, 138).addBox(-3.5F, 19F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.8905F));
        PartDefinition p_ring_inner_x7_f0 = p_ring_inner_x7.addOrReplaceChild("ring_inner_x7_f0", CubeListBuilder.create(), PartPose.offset(0F, 19.5F, 0F));
        PartDefinition p_ring_mid = p_core.addOrReplaceChild("ring_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 1.1F, -0.5F, 0F));
        PartDefinition p_ring_mid_s0 = p_ring_mid.addOrReplaceChild("ring_mid_s0", CubeListBuilder.create()
            .texOffs(138, 119).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ring_mid_s1 = p_ring_mid.addOrReplaceChild("ring_mid_s1", CubeListBuilder.create()
            .texOffs(201, 119).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_ring_mid_s2 = p_ring_mid.addOrReplaceChild("ring_mid_s2", CubeListBuilder.create()
            .texOffs(0, 120).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_ring_mid_s3 = p_ring_mid.addOrReplaceChild("ring_mid_s3", CubeListBuilder.create()
            .texOffs(63, 120).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_ring_mid_s4 = p_ring_mid.addOrReplaceChild("ring_mid_s4", CubeListBuilder.create()
            .texOffs(393, 128).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_ring_mid_s5 = p_ring_mid.addOrReplaceChild("ring_mid_s5", CubeListBuilder.create()
            .texOffs(126, 129).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_ring_mid_s6 = p_ring_mid.addOrReplaceChild("ring_mid_s6", CubeListBuilder.create()
            .texOffs(189, 129).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_ring_mid_s7 = p_ring_mid.addOrReplaceChild("ring_mid_s7", CubeListBuilder.create()
            .texOffs(252, 129).addBox(-13.198F, 26F, -2.5F, 26F, 4F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_ring_mid_x0 = p_ring_mid.addOrReplaceChild("ring_mid_x0", CubeListBuilder.create()
            .texOffs(402, 138).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ring_mid_x0_f0 = p_ring_mid_x0.addOrReplaceChild("ring_mid_x0_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x1 = p_ring_mid.addOrReplaceChild("ring_mid_x1", CubeListBuilder.create()
            .texOffs(431, 138).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_ring_mid_x1_f0 = p_ring_mid_x1.addOrReplaceChild("ring_mid_x1_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x2 = p_ring_mid.addOrReplaceChild("ring_mid_x2", CubeListBuilder.create()
            .texOffs(460, 138).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_ring_mid_x2_f0 = p_ring_mid_x2.addOrReplaceChild("ring_mid_x2_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x3 = p_ring_mid.addOrReplaceChild("ring_mid_x3", CubeListBuilder.create()
            .texOffs(116, 139).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_ring_mid_x3_f0 = p_ring_mid_x3.addOrReplaceChild("ring_mid_x3_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x4 = p_ring_mid.addOrReplaceChild("ring_mid_x4", CubeListBuilder.create()
            .texOffs(145, 139).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_ring_mid_x4_f0 = p_ring_mid_x4.addOrReplaceChild("ring_mid_x4_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x5 = p_ring_mid.addOrReplaceChild("ring_mid_x5", CubeListBuilder.create()
            .texOffs(174, 139).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_ring_mid_x5_f0 = p_ring_mid_x5.addOrReplaceChild("ring_mid_x5_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x6 = p_ring_mid.addOrReplaceChild("ring_mid_x6", CubeListBuilder.create()
            .texOffs(203, 139).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_ring_mid_x6_f0 = p_ring_mid_x6.addOrReplaceChild("ring_mid_x6_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_mid_x7 = p_ring_mid.addOrReplaceChild("ring_mid_x7", CubeListBuilder.create()
            .texOffs(232, 139).addBox(-3.5F, 29F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_ring_mid_x7_f0 = p_ring_mid_x7.addOrReplaceChild("ring_mid_x7_f0", CubeListBuilder.create(), PartPose.offset(0F, 29.5F, 0F));
        PartDefinition p_ring_outer = p_core.addOrReplaceChild("ring_outer", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.3F, 0F, 0.5F));
        PartDefinition p_ring_outer_s0 = p_ring_outer.addOrReplaceChild("ring_outer_s0", CubeListBuilder.create()
            .texOffs(444, 95).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ring_outer_s1 = p_ring_outer.addOrReplaceChild("ring_outer_s1", CubeListBuilder.create()
            .texOffs(146, 97).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.6283F));
        PartDefinition p_ring_outer_s2 = p_ring_outer.addOrReplaceChild("ring_outer_s2", CubeListBuilder.create()
            .texOffs(444, 106).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.2566F));
        PartDefinition p_ring_outer_s3 = p_ring_outer.addOrReplaceChild("ring_outer_s3", CubeListBuilder.create()
            .texOffs(292, 107).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.885F));
        PartDefinition p_ring_outer_s4 = p_ring_outer.addOrReplaceChild("ring_outer_s4", CubeListBuilder.create()
            .texOffs(361, 107).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.5133F));
        PartDefinition p_ring_outer_s5 = p_ring_outer.addOrReplaceChild("ring_outer_s5", CubeListBuilder.create()
            .texOffs(146, 108).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_ring_outer_s6 = p_ring_outer.addOrReplaceChild("ring_outer_s6", CubeListBuilder.create()
            .texOffs(215, 108).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.7699F));
        PartDefinition p_ring_outer_s7 = p_ring_outer.addOrReplaceChild("ring_outer_s7", CubeListBuilder.create()
            .texOffs(0, 109).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.3982F));
        PartDefinition p_ring_outer_s8 = p_ring_outer.addOrReplaceChild("ring_outer_s8", CubeListBuilder.create()
            .texOffs(69, 109).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.0265F));
        PartDefinition p_ring_outer_s9 = p_ring_outer.addOrReplaceChild("ring_outer_s9", CubeListBuilder.create()
            .texOffs(430, 117).addBox(-14.3469F, 35.5F, -2.5F, 29F, 5F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.6549F));
        PartDefinition p_ring_outer_x0 = p_ring_outer.addOrReplaceChild("ring_outer_x0", CubeListBuilder.create()
            .texOffs(261, 139).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.3142F));
        PartDefinition p_ring_outer_x0_f0 = p_ring_outer_x0.addOrReplaceChild("ring_outer_x0_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x1 = p_ring_outer.addOrReplaceChild("ring_outer_x1", CubeListBuilder.create()
            .texOffs(290, 139).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.9425F));
        PartDefinition p_ring_outer_x1_f0 = p_ring_outer_x1.addOrReplaceChild("ring_outer_x1_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x2 = p_ring_outer.addOrReplaceChild("ring_outer_x2", CubeListBuilder.create()
            .texOffs(319, 139).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_ring_outer_x2_f0 = p_ring_outer_x2.addOrReplaceChild("ring_outer_x2_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x3 = p_ring_outer.addOrReplaceChild("ring_outer_x3", CubeListBuilder.create()
            .texOffs(0, 140).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.1991F));
        PartDefinition p_ring_outer_x3_f0 = p_ring_outer_x3.addOrReplaceChild("ring_outer_x3_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x4 = p_ring_outer.addOrReplaceChild("ring_outer_x4", CubeListBuilder.create()
            .texOffs(29, 140).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.8274F));
        PartDefinition p_ring_outer_x4_f0 = p_ring_outer_x4.addOrReplaceChild("ring_outer_x4_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x5 = p_ring_outer.addOrReplaceChild("ring_outer_x5", CubeListBuilder.create()
            .texOffs(58, 140).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.4558F));
        PartDefinition p_ring_outer_x5_f0 = p_ring_outer_x5.addOrReplaceChild("ring_outer_x5_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x6 = p_ring_outer.addOrReplaceChild("ring_outer_x6", CubeListBuilder.create()
            .texOffs(87, 140).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.0841F));
        PartDefinition p_ring_outer_x6_f0 = p_ring_outer_x6.addOrReplaceChild("ring_outer_x6_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x7 = p_ring_outer.addOrReplaceChild("ring_outer_x7", CubeListBuilder.create()
            .texOffs(348, 148).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_ring_outer_x7_f0 = p_ring_outer_x7.addOrReplaceChild("ring_outer_x7_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x8 = p_ring_outer.addOrReplaceChild("ring_outer_x8", CubeListBuilder.create()
            .texOffs(377, 148).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.3407F));
        PartDefinition p_ring_outer_x8_f0 = p_ring_outer_x8.addOrReplaceChild("ring_outer_x8_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_outer_x9 = p_ring_outer.addOrReplaceChild("ring_outer_x9", CubeListBuilder.create()
            .texOffs(406, 148).addBox(-3.5F, 39F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.969F));
        PartDefinition p_ring_outer_x9_f0 = p_ring_outer_x9.addOrReplaceChild("ring_outer_x9_f0", CubeListBuilder.create(), PartPose.offset(0F, 39.5F, 0F));
        PartDefinition p_ring_grand = p_core.addOrReplaceChild("ring_grand", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 1.45F, 0.9F, 0F));
        PartDefinition p_ring_grand_s0 = p_ring_grand.addOrReplaceChild("ring_grand_s0", CubeListBuilder.create()
            .texOffs(29, 73).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ring_grand_j0 = p_ring_grand.addOrReplaceChild("ring_grand_j0", CubeListBuilder.create()
            .texOffs(190, 57).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.2618F));
        PartDefinition p_ring_grand_s1 = p_ring_grand.addOrReplaceChild("ring_grand_s1", CubeListBuilder.create()
            .texOffs(317, 83).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        PartDefinition p_ring_grand_s2 = p_ring_grand.addOrReplaceChild("ring_grand_s2", CubeListBuilder.create()
            .texOffs(390, 83).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        PartDefinition p_ring_grand_j2 = p_ring_grand.addOrReplaceChild("ring_grand_j2", CubeListBuilder.create()
            .texOffs(219, 57).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.309F));
        PartDefinition p_ring_grand_s3 = p_ring_grand.addOrReplaceChild("ring_grand_s3", CubeListBuilder.create()
            .texOffs(225, 84).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_ring_grand_s4 = p_ring_grand.addOrReplaceChild("ring_grand_s4", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        PartDefinition p_ring_grand_j4 = p_ring_grand.addOrReplaceChild("ring_grand_j4", CubeListBuilder.create()
            .texOffs(46, 58).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_ring_grand_s5 = p_ring_grand.addOrReplaceChild("ring_grand_s5", CubeListBuilder.create()
            .texOffs(73, 85).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        PartDefinition p_ring_grand_s6 = p_ring_grand.addOrReplaceChild("ring_grand_s6", CubeListBuilder.create()
            .texOffs(146, 85).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_ring_grand_j6 = p_ring_grand.addOrReplaceChild("ring_grand_j6", CubeListBuilder.create()
            .texOffs(75, 58).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.4034F));
        PartDefinition p_ring_grand_s7 = p_ring_grand.addOrReplaceChild("ring_grand_s7", CubeListBuilder.create()
            .texOffs(298, 95).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        PartDefinition p_ring_grand_s8 = p_ring_grand.addOrReplaceChild("ring_grand_s8", CubeListBuilder.create()
            .texOffs(371, 95).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        PartDefinition p_ring_grand_j8 = p_ring_grand.addOrReplaceChild("ring_grand_j8", CubeListBuilder.create()
            .texOffs(104, 58).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.4506F));
        PartDefinition p_ring_grand_s9 = p_ring_grand.addOrReplaceChild("ring_grand_s9", CubeListBuilder.create()
            .texOffs(219, 96).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_ring_grand_s10 = p_ring_grand.addOrReplaceChild("ring_grand_s10", CubeListBuilder.create()
            .texOffs(0, 97).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        PartDefinition p_ring_grand_j10 = p_ring_grand.addOrReplaceChild("ring_grand_j10", CubeListBuilder.create()
            .texOffs(0, 67).addBox(-3.5F, 44.5F, -3.5F, 7F, 7F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_ring_grand_s11 = p_ring_grand.addOrReplaceChild("ring_grand_s11", CubeListBuilder.create()
            .texOffs(73, 97).addBox(-14.8616F, 45.5F, -3F, 30F, 5F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        PartDefinition p_ring_grand_x0 = p_ring_grand.addOrReplaceChild("ring_grand_x0", CubeListBuilder.create()
            .texOffs(435, 148).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.2618F));
        PartDefinition p_ring_grand_x0_f0 = p_ring_grand_x0.addOrReplaceChild("ring_grand_x0_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x1 = p_ring_grand.addOrReplaceChild("ring_grand_x1", CubeListBuilder.create()
            .texOffs(464, 148).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.7854F));
        PartDefinition p_ring_grand_x1_f0 = p_ring_grand_x1.addOrReplaceChild("ring_grand_x1_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x2 = p_ring_grand.addOrReplaceChild("ring_grand_x2", CubeListBuilder.create()
            .texOffs(116, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.309F));
        PartDefinition p_ring_grand_x2_f0 = p_ring_grand_x2.addOrReplaceChild("ring_grand_x2_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x3 = p_ring_grand.addOrReplaceChild("ring_grand_x3", CubeListBuilder.create()
            .texOffs(145, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.8326F));
        PartDefinition p_ring_grand_x3_f0 = p_ring_grand_x3.addOrReplaceChild("ring_grand_x3_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x4 = p_ring_grand.addOrReplaceChild("ring_grand_x4", CubeListBuilder.create()
            .texOffs(174, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.3562F));
        PartDefinition p_ring_grand_x4_f0 = p_ring_grand_x4.addOrReplaceChild("ring_grand_x4_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x5 = p_ring_grand.addOrReplaceChild("ring_grand_x5", CubeListBuilder.create()
            .texOffs(203, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.8798F));
        PartDefinition p_ring_grand_x5_f0 = p_ring_grand_x5.addOrReplaceChild("ring_grand_x5_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x6 = p_ring_grand.addOrReplaceChild("ring_grand_x6", CubeListBuilder.create()
            .texOffs(232, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.4034F));
        PartDefinition p_ring_grand_x6_f0 = p_ring_grand_x6.addOrReplaceChild("ring_grand_x6_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x7 = p_ring_grand.addOrReplaceChild("ring_grand_x7", CubeListBuilder.create()
            .texOffs(261, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.927F));
        PartDefinition p_ring_grand_x7_f0 = p_ring_grand_x7.addOrReplaceChild("ring_grand_x7_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x8 = p_ring_grand.addOrReplaceChild("ring_grand_x8", CubeListBuilder.create()
            .texOffs(290, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.4506F));
        PartDefinition p_ring_grand_x8_f0 = p_ring_grand_x8.addOrReplaceChild("ring_grand_x8_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x9 = p_ring_grand.addOrReplaceChild("ring_grand_x9", CubeListBuilder.create()
            .texOffs(319, 149).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.9742F));
        PartDefinition p_ring_grand_x9_f0 = p_ring_grand_x9.addOrReplaceChild("ring_grand_x9_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x10 = p_ring_grand.addOrReplaceChild("ring_grand_x10", CubeListBuilder.create()
            .texOffs(0, 150).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.4978F));
        PartDefinition p_ring_grand_x10_f0 = p_ring_grand_x10.addOrReplaceChild("ring_grand_x10_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        PartDefinition p_ring_grand_x11 = p_ring_grand.addOrReplaceChild("ring_grand_x11", CubeListBuilder.create()
            .texOffs(29, 150).addBox(-3.5F, 49F, -3.5F, 7F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 6.0214F));
        PartDefinition p_ring_grand_x11_f0 = p_ring_grand_x11.addOrReplaceChild("ring_grand_x11_f0", CubeListBuilder.create(), PartPose.offset(0F, 49.5F, 0F));
        return LayerDefinition.create(mesh, 512, 256);
    }

    private OrreryLayer() {
    }
}
