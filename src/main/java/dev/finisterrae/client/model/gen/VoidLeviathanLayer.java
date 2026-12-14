package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VoidLeviathanLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create(), PartPose.offset(0F, 0.0282F, -145.1251F));
        PartDefinition p_seg1 = p_seg0.addOrReplaceChild("seg1", CubeListBuilder.create()
            .texOffs(636, 302).addBox(-5.5F, -0.5653F, -6.5F, 11F, 11F, 13F, new CubeDeformation(0F))
            .texOffs(636, 302).addBox(-4.1045F, -1.5745F, 9.3919F, 11F, 11F, 13F, new CubeDeformation(-1F, -1F, 3.3919F)), PartPose.offset(-0.6202F, -3.7212F, 27.7019F));
        PartDefinition p_seg2 = p_seg1.addOrReplaceChild("seg2", CubeListBuilder.create()
            .texOffs(472, 268).addBox(-6.5F, -0.3794F, -8F, 13F, 13F, 16F, new CubeDeformation(0F))
            .texOffs(472, 268).addBox(-3.3990F, -0.7468F, 8.4520F, 13F, 13F, 16F, new CubeDeformation(-1F, -1F, 0.9520F)), PartPose.offset(2.7909F, -3.2043F, 33.2837F));
        PartDefinition p_seg3 = p_seg2.addOrReplaceChild("seg3", CubeListBuilder.create()
            .texOffs(831, 224).addBox(-7.5F, -0.667F, -9F, 15F, 15F, 18F, new CubeDeformation(0F))
            .texOffs(831, 224).addBox(-4.2957F, 0.1119F, 7.7452F, 15F, 15F, 18F, new CubeDeformation(-1F, -1F, -0.7548F)), PartPose.offset(6.2019F, -1.4471F, 33.9039F));
        PartDefinition p_seg4 = p_seg3.addOrReplaceChild("seg4", CubeListBuilder.create()
            .texOffs(898, 224).addBox(-7.5F, -0.5564F, -9F, 15F, 15F, 18F, new CubeDeformation(0F))
            .texOffs(898, 224).addBox(-6.3630F, 0.6868F, 7.9952F, 15F, 15F, 18F, new CubeDeformation(-1F, -1F, -0.5048F)), PartPose.offset(6.4087F, 1.4471F, 33.4904F));
        PartDefinition p_seg5 = p_seg4.addOrReplaceChild("seg5", CubeListBuilder.create()
            .texOffs(340, 268).addBox(-7F, -0.5675F, -8.5F, 14F, 14F, 17F, new CubeDeformation(0F)), PartPose.offset(2.274F, 2.9976F, 33.4904F));
        PartDefinition p_seg6 = p_seg5.addOrReplaceChild("seg6", CubeListBuilder.create(), PartPose.offset(-3.101F, 3.9279F, 33.4904F));
        PartDefinition p_seg7 = p_seg6.addOrReplaceChild("seg7", CubeListBuilder.create(), PartPose.offset(-8.8894F, 3.9279F, 33.4904F));
        PartDefinition p_seg8 = p_seg7.addOrReplaceChild("seg8", CubeListBuilder.create(), PartPose.offset(-10.1298F, 2.8942F, 33.9039F));
        PartDefinition p_seg9 = p_seg8.addOrReplaceChild("seg9", CubeListBuilder.create(), PartPose.offset(-8.8894F, 1.5505F, 33.0769F));
        PartDefinition p_seg10 = p_seg9.addOrReplaceChild("seg10", CubeListBuilder.create(), PartPose.offset(-2.4808F, 0.1034F, 29.3558F));
        PartDefinition p_seg11 = p_seg10.addOrReplaceChild("seg11", CubeListBuilder.create(), PartPose.offset(-0.3101F, -0.1034F, 9.7163F));
        PartDefinition p_seg0_0 = p_seg0.addOrReplaceChild("seg0_0", CubeListBuilder.create()
            .texOffs(181, 490).addBox(-2F, -2F, 0.2398F, 4F, 4F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1355F, -0.0273F, 0F));
        PartDefinition p_seg0_1 = p_seg0.addOrReplaceChild("seg0_1", CubeListBuilder.create()
            .texOffs(684, 331).addBox(-2F, -2F, 0.2391F, 4F, 4F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, -1.5505F, 11.3702F, 0.1321F, -0.019F, 0F));
        PartDefinition p_seg1_2 = p_seg1.addOrReplaceChild("seg1_2", CubeListBuilder.create()
            .texOffs(211, 331).addBox(-2F, -2F, 0.0325F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1092F, 0.0366F, 0F));
        PartDefinition p_seg1_3 = p_seg1.addOrReplaceChild("seg1_3", CubeListBuilder.create()
            .texOffs(254, 331).addBox(-2F, -2F, -0.235F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, -1.8606F, 16.9519F, 0.0814F, 0.1321F, 0F));
        PartDefinition p_seg2_4 = p_seg2.addOrReplaceChild("seg2_4", CubeListBuilder.create()
            .texOffs(297, 331).addBox(-2F, -2F, 0.1321F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0599F, 0.1809F, 0F));
        PartDefinition p_seg2_5 = p_seg2.addOrReplaceChild("seg2_5", CubeListBuilder.create()
            .texOffs(340, 331).addBox(-2F, -2F, 0.1191F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, -1.0337F, 16.9519F, 0.024F, 0.1809F, 0F));
        PartDefinition p_seg3_6 = p_seg3.addOrReplaceChild("seg3_6", CubeListBuilder.create()
            .texOffs(383, 331).addBox(-2F, -2F, 0.027F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0242F, 0.1891F, 0F));
        PartDefinition p_seg3_7 = p_seg3.addOrReplaceChild("seg3_7", CubeListBuilder.create()
            .texOffs(426, 331).addBox(-2F, -2F, 0.0402F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, 0.4135F, 16.7452F, -0.0606F, 0.1891F, 0F));
        PartDefinition p_seg4_8 = p_seg4.addOrReplaceChild("seg4_8", CubeListBuilder.create()
            .texOffs(469, 331).addBox(-2F, -2F, -0.0433F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0795F, 0.1168F, 0F));
        PartDefinition p_seg4_9 = p_seg4.addOrReplaceChild("seg4_9", CubeListBuilder.create()
            .texOffs(512, 331).addBox(-2F, -2F, -0.0852F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, 1.3438F, 16.7452F, -0.0984F, 0.0185F, 0F));
        PartDefinition p_seg5_10 = p_seg5.addOrReplaceChild("seg5_10", CubeListBuilder.create()
            .texOffs(555, 331).addBox(-2F, -2F, -0.0572F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.1166F, -0.0555F, 0F));
        PartDefinition p_seg5_11 = p_seg5.addOrReplaceChild("seg5_11", CubeListBuilder.create()
            .texOffs(598, 331).addBox(-2F, -2F, -0.0004F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, 1.9639F, 16.7452F, -0.1158F, -0.1289F, 0F));
        PartDefinition p_seg6_12 = p_seg6.addOrReplaceChild("seg6_12", CubeListBuilder.create()
            .texOffs(641, 331).addBox(-2F, -2F, 0.1442F, 4F, 4F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.1138F, -0.2245F, 0F));
        PartDefinition p_seg6_13 = p_seg6.addOrReplaceChild("seg6_13", CubeListBuilder.create()
            .texOffs(31, 331).addBox(-2F, -2F, -0.1978F, 4F, 4F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, 1.9639F, 16.7452F, -0.1118F, -0.2937F, 0F));
        PartDefinition p_seg7_14 = p_seg7.addOrReplaceChild("seg7_14", CubeListBuilder.create()
            .texOffs(76, 331).addBox(-2F, -2F, -0.2138F, 4F, 4F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0943F, -0.2937F, 0F));
        PartDefinition p_seg7_15 = p_seg7.addOrReplaceChild("seg7_15", CubeListBuilder.create()
            .texOffs(121, 331).addBox(-2F, -2F, -0.0332F, 4F, 4F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 1.6538F, 16.7452F, -0.0692F, -0.287F, 0F));
        PartDefinition p_seg8_16 = p_seg8.addOrReplaceChild("seg8_16", CubeListBuilder.create()
            .texOffs(166, 331).addBox(-2F, -2F, -0.0426F, 4F, 4F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.052F, -0.287F, 0F));
        PartDefinition p_seg8_17 = p_seg8.addOrReplaceChild("seg8_17", CubeListBuilder.create()
            .texOffs(725, 331).addBox(-2F, -2F, 0.1915F, 4F, 4F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 0.9303F, 17.1587F, -0.0379F, -0.2358F, 0F));
        PartDefinition p_seg9_18 = p_seg9.addOrReplaceChild("seg9_18", CubeListBuilder.create()
            .texOffs(861, 355).addBox(-2F, -2F, 0.2061F, 4F, 4F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0134F, -0.121F, 0F));
        PartDefinition p_seg9_19 = p_seg9.addOrReplaceChild("seg9_19", CubeListBuilder.create()
            .texOffs(289, 433).addBox(-2F, -2F, 0.0359F, 4F, 4F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, 0.2067F, 15.2981F, 0.0073F, -0.0441F, 0F));
        PartDefinition p_seg10_20 = p_seg10.addOrReplaceChild("seg10_20", CubeListBuilder.create()
            .texOffs(336, 490).addBox(-2F, -2F, -0.1391F, 4F, 4F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0106F, -0.0319F, 0F));
        PartDefinition p_seg0_21 = p_seg0.addOrReplaceChild("seg0_21", CubeListBuilder.create()
            .texOffs(326, 433).addBox(-1F, -1F, -0.0557F, 2F, 2F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, -1.5505F, 11.3702F, -0.6255F, -1.3966F, 0F));
        PartDefinition p_seg0_22 = p_seg0.addOrReplaceChild("seg0_22", CubeListBuilder.create()
            .texOffs(363, 433).addBox(-1F, -1F, -0.0557F, 2F, 2F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, -1.5505F, 11.3702F, -0.6255F, 1.3966F, 0F));
        PartDefinition p_seg1_23 = p_seg1.addOrReplaceChild("seg1_23", CubeListBuilder.create()
            .texOffs(881, 302).addBox(-1F, -1F, -0.0697F, 2F, 2F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, -1.8606F, 16.9519F, -0.6285F, -1.4381F, 0F));
        PartDefinition p_seg1_24 = p_seg1.addOrReplaceChild("seg1_24", CubeListBuilder.create()
            .texOffs(928, 302).addBox(-1F, -1F, -0.0697F, 2F, 2F, 21F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, -1.8606F, 16.9519F, -0.6285F, 1.4381F, 0F));
        PartDefinition p_seg2_25 = p_seg2.addOrReplaceChild("seg2_25", CubeListBuilder.create()
            .texOffs(428, 302).addBox(-1F, -1F, 0.228F, 2F, 2F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, -1.0337F, 16.9519F, -0.6297F, -1.4576F, 0F));
        PartDefinition p_seg2_26 = p_seg2.addOrReplaceChild("seg2_26", CubeListBuilder.create()
            .texOffs(481, 302).addBox(-1F, -1F, 0.228F, 2F, 2F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, -1.0337F, 16.9519F, -0.6297F, 1.4576F, 0F));
        PartDefinition p_seg3_27 = p_seg3.addOrReplaceChild("seg3_27", CubeListBuilder.create()
            .texOffs(684, 268).addBox(-1F, -1F, 0.0081F, 2F, 2F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, 0.4135F, 16.7452F, -0.63F, -1.4644F, 0F));
        PartDefinition p_seg3_28 = p_seg3.addOrReplaceChild("seg3_28", CubeListBuilder.create()
            .texOffs(741, 268).addBox(-1F, -1F, 0.0081F, 2F, 2F, 26F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, 0.4135F, 16.7452F, -0.63F, 1.4644F, 0F));
        PartDefinition p_seg4_29 = p_seg4.addOrReplaceChild("seg4_29", CubeListBuilder.create()
            .texOffs(318, 302).addBox(-1F, -1F, 0.1284F, 2F, 2F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, 1.3438F, 16.7452F, -0.6299F, -1.4612F, 0F));
        PartDefinition p_seg4_30 = p_seg4.addOrReplaceChild("seg4_30", CubeListBuilder.create()
            .texOffs(373, 302).addBox(-1F, -1F, 0.1284F, 2F, 2F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, 1.3438F, 16.7452F, -0.6299F, 1.4612F, 0F));
        PartDefinition p_seg5_31 = p_seg5.addOrReplaceChild("seg5_31", CubeListBuilder.create()
            .texOffs(685, 302).addBox(-1F, -1F, 0.1581F, 2F, 2F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, 1.9639F, 16.7452F, -0.6291F, -1.4467F, 0F));
        PartDefinition p_seg5_32 = p_seg5.addOrReplaceChild("seg5_32", CubeListBuilder.create()
            .texOffs(734, 302).addBox(-1F, -1F, 0.1581F, 2F, 2F, 22F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, 1.9639F, 16.7452F, -0.6291F, 1.4467F, 0F));
        PartDefinition p_seg6_33 = p_seg6.addOrReplaceChild("seg6_33", CubeListBuilder.create()
            .texOffs(766, 331).addBox(-1F, -1F, -0.1342F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, 1.9639F, 16.7452F, -0.6269F, -1.4147F, 0F));
        PartDefinition p_seg6_34 = p_seg6.addOrReplaceChild("seg6_34", CubeListBuilder.create()
            .texOffs(807, 331).addBox(-1F, -1F, -0.1342F, 2F, 2F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, 1.9639F, 16.7452F, -0.6269F, 1.4147F, 0F));
        PartDefinition p_seg7_35 = p_seg7.addOrReplaceChild("seg7_35", CubeListBuilder.create()
            .texOffs(606, 471).addBox(-1F, -1F, -0.1958F, 2F, 2F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 1.6538F, 16.7452F, -0.6242F, -1.3813F, 0F));
        PartDefinition p_seg7_36 = p_seg7.addOrReplaceChild("seg7_36", CubeListBuilder.create()
            .texOffs(641, 471).addBox(-1F, -1F, -0.1958F, 2F, 2F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 1.6538F, 16.7452F, -0.6242F, 1.3813F, 0F));
        PartDefinition p_seg8_37 = p_seg8.addOrReplaceChild("seg8_37", CubeListBuilder.create()
            .texOffs(448, 490).addBox(-1F, -1F, -0.2222F, 2F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 0.9303F, 17.1587F, -0.6163F, -1.3086F, 0F));
        PartDefinition p_seg8_38 = p_seg8.addOrReplaceChild("seg8_38", CubeListBuilder.create()
            .texOffs(475, 490).addBox(-1F, -1F, -0.2222F, 2F, 2F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 0.9303F, 17.1587F, -0.6163F, 1.3086F, 0F));
        PartDefinition p_seg9_39 = p_seg9.addOrReplaceChild("seg9_39", CubeListBuilder.create()
            .texOffs(893, 490).addBox(-1F, -1F, -0.2067F, 2F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, 0.2067F, 15.2981F, -0.59F, -1.1506F, 0F));
        PartDefinition p_seg9_40 = p_seg9.addOrReplaceChild("seg9_40", CubeListBuilder.create()
            .texOffs(912, 490).addBox(-1F, -1F, -0.2067F, 2F, 2F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, 0.2067F, 15.2981F, -0.59F, 1.1506F, 0F));
        PartDefinition p_seg0_46 = p_seg0.addOrReplaceChild("seg0_46", CubeListBuilder.create()
            .texOffs(531, 268).addBox(-0.5F, -0.5F, -0.0457F, 1F, 1F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.9543F, -11.8612F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg0_47 = p_seg0.addOrReplaceChild("seg0_47", CubeListBuilder.create()
            .texOffs(534, 302).addBox(-0.5F, -0.5F, -0.1388F, 1F, 1F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.9543F, -11.8612F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg0_48 = p_seg0.addOrReplaceChild("seg0_48", CubeListBuilder.create()
            .texOffs(590, 268).addBox(-0.5F, -0.5F, -0.0457F, 1F, 1F, 28F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.9543F, 11.8612F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg0_49 = p_seg0.addOrReplaceChild("seg0_49", CubeListBuilder.create()
            .texOffs(585, 302).addBox(-0.5F, -0.5F, -0.1388F, 1F, 1F, 24F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.9543F, 11.8612F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg0_50 = p_seg0.addOrReplaceChild("seg0_50", CubeListBuilder.create()
            .texOffs(502, 490).addBox(-0.5F, -0.5F, 0.0397F, 1F, 1F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -11.8612F, 0F, 0.3433F, -0.0273F, 0F));
        PartDefinition p_seg0_51 = p_seg0.addOrReplaceChild("seg0_51", CubeListBuilder.create()
            .texOffs(664, 490).addBox(-0.5F, -0.5F, 0.2076F, 1F, 1F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 11.8612F, 0F, -0.0847F, -0.0273F, 0F));
        PartDefinition p_seg0_52 = p_seg0.addOrReplaceChild("seg0_52", CubeListBuilder.create()
            .texOffs(529, 490).addBox(-0.5F, -0.5F, -0.1113F, 1F, 1F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.9543F, 0F, 0F, 0.132F, 0.2289F, 0F));
        PartDefinition p_seg0_53 = p_seg0.addOrReplaceChild("seg0_53", CubeListBuilder.create()
            .texOffs(556, 490).addBox(-0.5F, -0.5F, -0.0339F, 1F, 1F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.9543F, 0F, 0F, 0.1303F, -0.28F, 0F));
        PartDefinition p_seg0_54 = p_seg0.addOrReplaceChild("seg0_54", CubeListBuilder.create()
            .texOffs(365, 490).addBox(-14.5F, -0.5F, 0.0397F, 29F, 1F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -11.303F, 0F, 0.3433F, -0.0273F, 0F));
        PartDefinition p_seg0_55 = p_seg0.addOrReplaceChild("seg0_55", CubeListBuilder.create()
            .texOffs(583, 490).addBox(-14.5F, -0.5F, 0.2076F, 29F, 1F, 11F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 11.303F, 0F, -0.0847F, -0.0273F, 0F));
        PartDefinition p_seg0_56 = p_seg0.addOrReplaceChild("seg0_56", CubeListBuilder.create()
            .texOffs(635, 224).addBox(-0.5F, -12.5F, -0.0339F, 1F, 25F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.3962F, 0F, 0F, 0.1303F, -0.28F, 0F));
        PartDefinition p_seg0_57 = p_seg0.addOrReplaceChild("seg0_57", CubeListBuilder.create()
            .texOffs(662, 224).addBox(-0.5F, -12.5F, -0.1113F, 1F, 25F, 12F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.3962F, 0F, 0F, 0.132F, 0.2289F, 0F));
        PartDefinition p_seg0_58 = p_seg0.addOrReplaceChild("seg0_58", CubeListBuilder.create()
            .texOffs(400, 433).addBox(-0.5F, -0.5F, -0.0188F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, -15.9273F, 11.3702F, 0.2729F, -0.019F, 0F));
        PartDefinition p_seg0_59 = p_seg0.addOrReplaceChild("seg0_59", CubeListBuilder.create()
            .texOffs(676, 471).addBox(-0.5F, -0.5F, 0.1682F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, 12.8263F, 11.3702F, -0.0141F, -0.019F, 0F));
        PartDefinition p_seg0_60 = p_seg0.addOrReplaceChild("seg0_60", CubeListBuilder.create()
            .texOffs(437, 433).addBox(-0.5F, -0.5F, -0.1669F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.6038F, -1.5505F, 11.3702F, 0.1306F, 0.1528F, 0F));
        PartDefinition p_seg0_61 = p_seg0.addOrReplaceChild("seg0_61", CubeListBuilder.create()
            .texOffs(474, 433).addBox(-0.5F, -0.5F, -0.1145F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-17.224F, -1.5505F, 11.3702F, 0.1298F, -0.1897F, 0F));
        PartDefinition p_seg0_62 = p_seg0.addOrReplaceChild("seg0_62", CubeListBuilder.create()
            .texOffs(111, 433).addBox(-17.5F, -0.5F, -0.0188F, 35F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, -15.3691F, 11.3702F, 0.2729F, -0.019F, 0F));
        PartDefinition p_seg0_63 = p_seg0.addOrReplaceChild("seg0_63", CubeListBuilder.create()
            .texOffs(306, 471).addBox(-17.5F, -0.5F, 0.1682F, 35F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.3101F, 12.2682F, 11.3702F, -0.0141F, -0.019F, 0F));
        PartDefinition p_seg0_64 = p_seg0.addOrReplaceChild("seg0_64", CubeListBuilder.create()
            .texOffs(875, 125).addBox(-0.5F, -15F, -0.1145F, 1F, 30F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.6658F, -1.5505F, 11.3702F, 0.1298F, -0.1897F, 0F));
        PartDefinition p_seg0_65 = p_seg0.addOrReplaceChild("seg0_65", CubeListBuilder.create()
            .texOffs(912, 125).addBox(-0.5F, -15F, -0.1669F, 1F, 30F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.0456F, -1.5505F, 11.3702F, 0.1306F, 0.1528F, 0F));
        PartDefinition p_seg1_66 = p_seg1.addOrReplaceChild("seg1_66", CubeListBuilder.create()
            .texOffs(204, 224).addBox(-0.5F, -0.5F, 0.2388F, 1F, 1F, 39F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-19.7388F, -16.778F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg1_67 = p_seg1.addOrReplaceChild("seg1_67", CubeListBuilder.create()
            .texOffs(689, 224).addBox(-0.5F, -0.5F, -0.222F, 1F, 1F, 34F, new CubeDeformation(0F)), PartPose.offsetAndRotation(19.7388F, -16.778F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg1_68 = p_seg1.addOrReplaceChild("seg1_68", CubeListBuilder.create()
            .texOffs(285, 224).addBox(-0.5F, -0.5F, 0.2388F, 1F, 1F, 39F, new CubeDeformation(0F)), PartPose.offsetAndRotation(19.7388F, 16.778F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg1_69 = p_seg1.addOrReplaceChild("seg1_69", CubeListBuilder.create()
            .texOffs(760, 224).addBox(-0.5F, -0.5F, -0.222F, 1F, 1F, 34F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-19.7388F, 16.778F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg1_70 = p_seg1.addOrReplaceChild("seg1_70", CubeListBuilder.create()
            .texOffs(511, 433).addBox(-0.5F, -0.5F, 0.2186F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -16.778F, 0F, 0.2337F, 0.0366F, 0F));
        PartDefinition p_seg1_71 = p_seg1.addOrReplaceChild("seg1_71", CubeListBuilder.create()
            .texOffs(548, 433).addBox(-0.5F, -0.5F, -0.0169F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 16.778F, 0F, -0.0187F, 0.0366F, 0F));
        PartDefinition p_seg1_72 = p_seg1.addOrReplaceChild("seg1_72", CubeListBuilder.create()
            .texOffs(585, 433).addBox(-0.5F, -0.5F, 0.174F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(19.7388F, 0F, 0F, 0.1075F, 0.1855F, 0F));
        PartDefinition p_seg1_73 = p_seg1.addOrReplaceChild("seg1_73", CubeListBuilder.create()
            .texOffs(622, 433).addBox(-0.5F, -0.5F, 0.0819F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-19.7388F, 0F, 0F, 0.1086F, -0.114F, 0F));
        PartDefinition p_seg1_74 = p_seg1.addOrReplaceChild("seg1_74", CubeListBuilder.create()
            .texOffs(754, 414).addBox(-20F, -0.5F, 0.2186F, 40F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -16.2198F, 0F, 0.2337F, 0.0366F, 0F));
        PartDefinition p_seg1_75 = p_seg1.addOrReplaceChild("seg1_75", CubeListBuilder.create()
            .texOffs(869, 414).addBox(-20F, -0.5F, -0.0169F, 40F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 16.2198F, 0F, -0.0187F, 0.0366F, 0F));
        PartDefinition p_seg1_76 = p_seg1.addOrReplaceChild("seg1_76", CubeListBuilder.create()
            .texOffs(988, 67).addBox(-0.5F, -17F, 0.0819F, 1F, 34F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-19.1807F, 0F, 0F, 0.1086F, -0.114F, 0F));
        PartDefinition p_seg1_77 = p_seg1.addOrReplaceChild("seg1_77", CubeListBuilder.create()
            .texOffs(0, 125).addBox(-0.5F, -17F, 0.174F, 1F, 34F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(19.1807F, 0F, 0F, 0.1075F, 0.1855F, 0F));
        PartDefinition p_seg1_78 = p_seg1.addOrReplaceChild("seg1_78", CubeListBuilder.create()
            .texOffs(659, 433).addBox(-0.5F, -0.5F, -0.1085F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, -20.8161F, 16.9519F, 0.1917F, 0.1321F, 0F));
        PartDefinition p_seg1_79 = p_seg1.addOrReplaceChild("seg1_79", CubeListBuilder.create()
            .texOffs(711, 471).addBox(-0.5F, -0.5F, 0.2416F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, 17.0949F, 16.9519F, -0.031F, 0.1321F, 0F));
        PartDefinition p_seg1_80 = p_seg1.addOrReplaceChild("seg1_80", CubeListBuilder.create()
            .texOffs(696, 433).addBox(-0.5F, -0.5F, -0.0224F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(22.9208F, -1.8606F, 16.9519F, 0.0793F, 0.2605F, 0F));
        PartDefinition p_seg1_81 = p_seg1.addOrReplaceChild("seg1_81", CubeListBuilder.create()
            .texOffs(746, 471).addBox(-0.5F, -0.5F, 0.1935F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.6804F, -1.8606F, 16.9519F, 0.0821F, -0.0007F, 0F));
        PartDefinition p_seg1_82 = p_seg1.addOrReplaceChild("seg1_82", CubeListBuilder.create()
            .texOffs(389, 414).addBox(-22F, -0.5F, -0.1085F, 44F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, -20.2579F, 16.9519F, 0.1917F, 0.1321F, 0F));
        PartDefinition p_seg1_83 = p_seg1.addOrReplaceChild("seg1_83", CubeListBuilder.create()
            .texOffs(185, 471).addBox(-22F, -0.5F, 0.2416F, 44F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0.6202F, 16.5367F, 16.9519F, -0.031F, 0.1321F, 0F));
        PartDefinition p_seg1_84 = p_seg1.addOrReplaceChild("seg1_84", CubeListBuilder.create()
            .texOffs(704, 67).addBox(-0.5F, -19F, 0.1935F, 1F, 38F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.1222F, -1.8606F, 16.9519F, 0.0821F, -0.0007F, 0F));
        PartDefinition p_seg1_85 = p_seg1.addOrReplaceChild("seg1_85", CubeListBuilder.create()
            .texOffs(415, 67).addBox(-0.5F, -19F, -0.0224F, 1F, 38F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(22.3626F, -1.8606F, 16.9519F, 0.0793F, 0.2605F, 0F));
        PartDefinition p_seg2_86 = p_seg2.addOrReplaceChild("seg2_86", CubeListBuilder.create()
            .texOffs(37, 125).addBox(-0.5F, -0.5F, -0.0175F, 1F, 1F, 49F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.4825F, -20.8102F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg2_87 = p_seg2.addOrReplaceChild("seg2_87", CubeListBuilder.create()
            .texOffs(862, 177).addBox(-0.5F, -0.5F, -0.1898F, 1F, 1F, 42F, new CubeDeformation(0F)), PartPose.offsetAndRotation(24.4825F, -20.8102F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg2_88 = p_seg2.addOrReplaceChild("seg2_88", CubeListBuilder.create()
            .texOffs(138, 125).addBox(-0.5F, -0.5F, -0.0175F, 1F, 1F, 49F, new CubeDeformation(0F)), PartPose.offsetAndRotation(24.4825F, 20.8102F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg2_89 = p_seg2.addOrReplaceChild("seg2_89", CubeListBuilder.create()
            .texOffs(0, 224).addBox(-0.5F, -0.5F, -0.1898F, 1F, 1F, 42F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.4825F, 20.8102F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg2_90 = p_seg2.addOrReplaceChild("seg2_90", CubeListBuilder.create()
            .texOffs(733, 433).addBox(-0.5F, -0.5F, 0.2055F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -20.8102F, 0F, 0.143F, 0.1809F, 0F));
        PartDefinition p_seg2_91 = p_seg2.addOrReplaceChild("seg2_91", CubeListBuilder.create()
            .texOffs(770, 433).addBox(-0.5F, -0.5F, 0.1191F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 20.8102F, 0F, -0.024F, 0.1809F, 0F));
        PartDefinition p_seg2_92 = p_seg2.addOrReplaceChild("seg2_92", CubeListBuilder.create()
            .texOffs(900, 355).addBox(-0.5F, -0.5F, -0.1751F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(24.4825F, 0F, 0F, 0.0586F, 0.2761F, 0F));
        PartDefinition p_seg2_93 = p_seg2.addOrReplaceChild("seg2_93", CubeListBuilder.create()
            .texOffs(807, 433).addBox(-0.5F, -0.5F, 0.0204F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.4825F, 0F, 0F, 0.0607F, 0.0823F, 0F));
        PartDefinition p_seg2_94 = p_seg2.addOrReplaceChild("seg2_94", CubeListBuilder.create()
            .texOffs(822, 395).addBox(-24F, -0.5F, 0.2055F, 48F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -20.252F, 0F, 0.143F, 0.1809F, 0F));
        PartDefinition p_seg2_95 = p_seg2.addOrReplaceChild("seg2_95", CubeListBuilder.create()
            .texOffs(0, 414).addBox(-24F, -0.5F, 0.1191F, 48F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 20.252F, 0F, -0.024F, 0.1809F, 0F));
        PartDefinition p_seg2_96 = p_seg2.addOrReplaceChild("seg2_96", CubeListBuilder.create()
            .texOffs(861, 0).addBox(-0.5F, -20.5F, 0.0204F, 1F, 41F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-23.9244F, 0F, 0F, 0.0607F, 0.0823F, 0F));
        PartDefinition p_seg2_97 = p_seg2.addOrReplaceChild("seg2_97", CubeListBuilder.create()
            .texOffs(822, 0).addBox(-0.5F, -20.5F, -0.1751F, 1F, 41F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(23.9244F, 0F, 0F, 0.0586F, 0.2761F, 0F));
        PartDefinition p_seg2_98 = p_seg2.addOrReplaceChild("seg2_98", CubeListBuilder.create()
            .texOffs(844, 433).addBox(-0.5F, -0.5F, 0.1445F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, -23.2913F, 16.9519F, 0.0804F, 0.1809F, 0F));
        PartDefinition p_seg2_99 = p_seg2.addOrReplaceChild("seg2_99", CubeListBuilder.create()
            .texOffs(881, 433).addBox(-0.5F, -0.5F, 0.1212F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, 21.224F, 16.9519F, -0.0325F, 0.1809F, 0F));
        PartDefinition p_seg2_100 = p_seg2.addOrReplaceChild("seg2_100", CubeListBuilder.create()
            .texOffs(918, 433).addBox(-0.5F, -0.5F, 0.2404F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(29.2864F, -1.0337F, 16.9519F, 0.0237F, 0.2455F, 0F));
        PartDefinition p_seg2_101 = p_seg2.addOrReplaceChild("seg2_101", CubeListBuilder.create()
            .texOffs(955, 433).addBox(-0.5F, -0.5F, 0.0346F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-23.0845F, -1.0337F, 16.9519F, 0.0242F, 0.1148F, 0F));
        PartDefinition p_seg2_102 = p_seg2.addOrReplaceChild("seg2_102", CubeListBuilder.create()
            .texOffs(278, 395).addBox(-25.5F, -0.5F, 0.1445F, 51F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, -22.7331F, 16.9519F, 0.0804F, 0.1809F, 0F));
        PartDefinition p_seg2_103 = p_seg2.addOrReplaceChild("seg2_103", CubeListBuilder.create()
            .texOffs(415, 395).addBox(-25.5F, -0.5F, 0.1212F, 51F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.101F, 20.6658F, 16.9519F, -0.0325F, 0.1809F, 0F));
        PartDefinition p_seg2_104 = p_seg2.addOrReplaceChild("seg2_104", CubeListBuilder.create()
            .texOffs(674, 0).addBox(-0.5F, -21.5F, 0.0346F, 1F, 43F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-22.5263F, -1.0337F, 16.9519F, 0.0242F, 0.1148F, 0F));
        PartDefinition p_seg2_105 = p_seg2.addOrReplaceChild("seg2_105", CubeListBuilder.create()
            .texOffs(711, 0).addBox(-0.5F, -21.5F, 0.2404F, 1F, 43F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(28.7283F, -1.0337F, 16.9519F, 0.0237F, 0.2455F, 0F));
        PartDefinition p_seg3_106 = p_seg3.addOrReplaceChild("seg3_106", CubeListBuilder.create()
            .texOffs(189, 67).addBox(-0.5F, -0.5F, -0.1681F, 1F, 1F, 55F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.3319F, -23.2321F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg3_107 = p_seg3.addOrReplaceChild("seg3_107", CubeListBuilder.create()
            .texOffs(644, 125).addBox(-0.5F, -0.5F, 0.2321F, 1F, 1F, 46F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.3319F, -23.2321F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg3_108 = p_seg3.addOrReplaceChild("seg3_108", CubeListBuilder.create()
            .texOffs(302, 67).addBox(-0.5F, -0.5F, -0.1681F, 1F, 1F, 55F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.3319F, 23.2321F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg3_109 = p_seg3.addOrReplaceChild("seg3_109", CubeListBuilder.create()
            .texOffs(739, 125).addBox(-0.5F, -0.5F, 0.2321F, 1F, 1F, 46F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.3319F, 23.2321F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg3_110 = p_seg3.addOrReplaceChild("seg3_110", CubeListBuilder.create()
            .texOffs(0, 452).addBox(-0.5F, -0.5F, 0.0245F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -23.2321F, 0F, 0.0026F, 0.1891F, 0F));
        PartDefinition p_seg3_111 = p_seg3.addOrReplaceChild("seg3_111", CubeListBuilder.create()
            .texOffs(37, 452).addBox(-0.5F, -0.5F, 0.0356F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 23.2321F, 0F, -0.051F, 0.1891F, 0F));
        PartDefinition p_seg3_112 = p_seg3.addOrReplaceChild("seg3_112", CubeListBuilder.create()
            .texOffs(74, 452).addBox(-0.5F, -0.5F, 0.0816F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.3319F, 0F, 0F, -0.0241F, 0.2199F, 0F));
        PartDefinition p_seg3_113 = p_seg3.addOrReplaceChild("seg3_113", CubeListBuilder.create()
            .texOffs(111, 452).addBox(-0.5F, -0.5F, -0.0194F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.3319F, 0F, 0F, -0.0244F, 0.1579F, 0F));
        PartDefinition p_seg3_114 = p_seg3.addOrReplaceChild("seg3_114", CubeListBuilder.create()
            .texOffs(711, 375).addBox(-26F, -0.5F, 0.0245F, 52F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -22.6739F, 0F, 0.0026F, 0.1891F, 0F));
        PartDefinition p_seg3_115 = p_seg3.addOrReplaceChild("seg3_115", CubeListBuilder.create()
            .texOffs(850, 375).addBox(-26F, -0.5F, 0.0356F, 52F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 22.6739F, 0F, -0.051F, 0.1891F, 0F));
        PartDefinition p_seg3_116 = p_seg3.addOrReplaceChild("seg3_116", CubeListBuilder.create()
            .texOffs(452, 0).addBox(-0.5F, -22.5F, -0.0194F, 1F, 45F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-26.7737F, 0F, 0F, -0.0244F, 0.1579F, 0F));
        PartDefinition p_seg3_117 = p_seg3.addOrReplaceChild("seg3_117", CubeListBuilder.create()
            .texOffs(489, 0).addBox(-0.5F, -22.5F, 0.0816F, 1F, 45F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(26.7737F, 0F, 0F, -0.0241F, 0.2199F, 0F));
        PartDefinition p_seg3_118 = p_seg3.addOrReplaceChild("seg3_118", CubeListBuilder.create()
            .texOffs(148, 452).addBox(-0.5F, -0.5F, 0.0427F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, -23.2757F, 16.7452F, -0.0653F, 0.1891F, 0F));
        PartDefinition p_seg3_119 = p_seg3.addOrReplaceChild("seg3_119", CubeListBuilder.create()
            .texOffs(185, 452).addBox(-0.5F, -0.5F, 0.0378F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, 24.1027F, 16.7452F, -0.0558F, 0.1891F, 0F));
        PartDefinition p_seg3_120 = p_seg3.addOrReplaceChild("seg3_120", CubeListBuilder.create()
            .texOffs(222, 452).addBox(-0.5F, -0.5F, 0.0313F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(31.074F, 0.4135F, 16.7452F, -0.0606F, 0.1836F, 0F));
        PartDefinition p_seg3_121 = p_seg3.addOrReplaceChild("seg3_121", CubeListBuilder.create()
            .texOffs(259, 452).addBox(-0.5F, -0.5F, 0.0492F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.6653F, 0.4135F, 16.7452F, -0.0605F, 0.1946F, 0F));
        PartDefinition p_seg3_122 = p_seg3.addOrReplaceChild("seg3_122", CubeListBuilder.create()
            .texOffs(429, 375).addBox(-26.5F, -0.5F, 0.0427F, 53F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, -22.7176F, 16.7452F, -0.0653F, 0.1891F, 0F));
        PartDefinition p_seg3_123 = p_seg3.addOrReplaceChild("seg3_123", CubeListBuilder.create()
            .texOffs(570, 375).addBox(-26.5F, -0.5F, 0.0378F, 53F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.2043F, 23.5445F, 16.7452F, -0.0558F, 0.1891F, 0F));
        PartDefinition p_seg3_124 = p_seg3.addOrReplaceChild("seg3_124", CubeListBuilder.create()
            .texOffs(526, 0).addBox(-0.5F, -22.5F, 0.0492F, 1F, 45F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.1071F, 0.4135F, 16.7452F, -0.0605F, 0.1946F, 0F));
        PartDefinition p_seg3_125 = p_seg3.addOrReplaceChild("seg3_125", CubeListBuilder.create()
            .texOffs(563, 0).addBox(-0.5F, -22.5F, 0.0313F, 1F, 45F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(30.5158F, 0.4135F, 16.7452F, -0.0606F, 0.1836F, 0F));
        PartDefinition p_seg4_126 = p_seg4.addOrReplaceChild("seg4_126", CubeListBuilder.create()
            .texOffs(898, 0).addBox(-0.5F, -0.5F, -0.2258F, 1F, 1F, 56F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.7742F, -23.6081F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg4_127 = p_seg4.addOrReplaceChild("seg4_127", CubeListBuilder.create()
            .texOffs(450, 125).addBox(-0.5F, -0.5F, 0.1081F, 1F, 1F, 47F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.7742F, -23.6081F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg4_128 = p_seg4.addOrReplaceChild("seg4_128", CubeListBuilder.create()
            .texOffs(0, 67).addBox(-0.5F, -0.5F, -0.2258F, 1F, 1F, 56F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.7742F, 23.6081F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg4_129 = p_seg4.addOrReplaceChild("seg4_129", CubeListBuilder.create()
            .texOffs(547, 125).addBox(-0.5F, -0.5F, 0.1081F, 1F, 1F, 47F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.7742F, 23.6081F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg4_130 = p_seg4.addOrReplaceChild("seg4_130", CubeListBuilder.create()
            .texOffs(296, 452).addBox(-0.5F, -0.5F, -0.0133F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -23.6081F, 0F, -0.1157F, 0.1168F, 0F));
        PartDefinition p_seg4_131 = p_seg4.addOrReplaceChild("seg4_131", CubeListBuilder.create()
            .texOffs(333, 452).addBox(-0.5F, -0.5F, -0.0622F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 23.6081F, 0F, -0.0432F, 0.1168F, 0F));
        PartDefinition p_seg4_132 = p_seg4.addOrReplaceChild("seg4_132", CubeListBuilder.create()
            .texOffs(370, 452).addBox(-0.5F, -0.5F, -0.0776F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.7742F, 0F, 0F, -0.0799F, 0.0739F, 0F));
        PartDefinition p_seg4_133 = p_seg4.addOrReplaceChild("seg4_133", CubeListBuilder.create()
            .texOffs(407, 452).addBox(-0.5F, -0.5F, 0.0064F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.7742F, 0F, 0F, -0.0791F, 0.1592F, 0F));
        PartDefinition p_seg4_134 = p_seg4.addOrReplaceChild("seg4_134", CubeListBuilder.create()
            .texOffs(0, 395).addBox(-26F, -0.5F, -0.0133F, 52F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -23.0499F, 0F, -0.1157F, 0.1168F, 0F));
        PartDefinition p_seg4_135 = p_seg4.addOrReplaceChild("seg4_135", CubeListBuilder.create()
            .texOffs(139, 395).addBox(-26F, -0.5F, -0.0622F, 52F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 23.0499F, 0F, -0.0432F, 0.1168F, 0F));
        PartDefinition p_seg4_136 = p_seg4.addOrReplaceChild("seg4_136", CubeListBuilder.create()
            .texOffs(600, 0).addBox(-0.5F, -22F, 0.0064F, 1F, 44F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-27.2161F, 0F, 0F, -0.0791F, 0.1592F, 0F));
        PartDefinition p_seg4_137 = p_seg4.addOrReplaceChild("seg4_137", CubeListBuilder.create()
            .texOffs(637, 0).addBox(-0.5F, -22F, -0.0776F, 1F, 44F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(27.2161F, 0F, 0F, -0.0799F, 0.0739F, 0F));
        PartDefinition p_seg4_138 = p_seg4.addOrReplaceChild("seg4_138", CubeListBuilder.create()
            .texOffs(444, 452).addBox(-0.5F, -0.5F, -0.0117F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, -21.6488F, 16.7452F, -0.1643F, 0.0185F, 0F));
        PartDefinition p_seg4_139 = p_seg4.addOrReplaceChild("seg4_139", CubeListBuilder.create()
            .texOffs(481, 452).addBox(-0.5F, -0.5F, -0.1217F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, 24.3363F, 16.7452F, -0.0317F, 0.0185F, 0F));
        PartDefinition p_seg4_140 = p_seg4.addOrReplaceChild("seg4_140", CubeListBuilder.create()
            .texOffs(518, 452).addBox(-0.5F, -0.5F, -0.0715F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(29.014F, 1.3438F, 16.7452F, -0.0983F, -0.0602F, 0F));
        PartDefinition p_seg4_141 = p_seg4.addOrReplaceChild("seg4_141", CubeListBuilder.create()
            .texOffs(555, 452).addBox(-0.5F, -0.5F, -0.0473F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-25.0861F, 1.3438F, 16.7452F, -0.098F, 0.097F, 0F));
        PartDefinition p_seg4_142 = p_seg4.addOrReplaceChild("seg4_142", CubeListBuilder.create()
            .texOffs(552, 395).addBox(-25F, -0.5F, -0.0117F, 50F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, -21.0906F, 16.7452F, -0.1643F, 0.0185F, 0F));
        PartDefinition p_seg4_143 = p_seg4.addOrReplaceChild("seg4_143", CubeListBuilder.create()
            .texOffs(687, 395).addBox(-25F, -0.5F, -0.1217F, 50F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.9639F, 23.7781F, 16.7452F, -0.0317F, 0.0185F, 0F));
        PartDefinition p_seg4_144 = p_seg4.addOrReplaceChild("seg4_144", CubeListBuilder.create()
            .texOffs(748, 0).addBox(-0.5F, -21.5F, -0.0473F, 1F, 43F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.5279F, 1.3438F, 16.7452F, -0.098F, 0.097F, 0F));
        PartDefinition p_seg4_145 = p_seg4.addOrReplaceChild("seg4_145", CubeListBuilder.create()
            .texOffs(785, 0).addBox(-0.5F, -21.5F, -0.0715F, 1F, 43F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(28.4558F, 1.3438F, 16.7452F, -0.0983F, -0.0602F, 0F));
        PartDefinition p_seg5_146 = p_seg5.addOrReplaceChild("seg5_146", CubeListBuilder.create()
            .texOffs(739, 67).addBox(-0.5F, -0.5F, 0.23F, 1F, 1F, 51F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-25.73F, -21.8705F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg5_147 = p_seg5.addOrReplaceChild("seg5_147", CubeListBuilder.create()
            .texOffs(465, 177).addBox(-0.5F, -0.5F, -0.1295F, 1F, 1F, 44F, new CubeDeformation(0F)), PartPose.offsetAndRotation(25.73F, -21.8705F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg5_148 = p_seg5.addOrReplaceChild("seg5_148", CubeListBuilder.create()
            .texOffs(844, 67).addBox(-0.5F, -0.5F, 0.23F, 1F, 1F, 51F, new CubeDeformation(0F)), PartPose.offsetAndRotation(25.73F, 21.8705F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg5_149 = p_seg5.addOrReplaceChild("seg5_149", CubeListBuilder.create()
            .texOffs(556, 177).addBox(-0.5F, -0.5F, -0.1295F, 1F, 1F, 44F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-25.73F, 21.8705F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg5_150 = p_seg5.addOrReplaceChild("seg5_150", CubeListBuilder.create()
            .texOffs(592, 452).addBox(-0.5F, -0.5F, 0.0704F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -21.8705F, 0F, -0.2081F, -0.0555F, 0F));
        PartDefinition p_seg5_151 = p_seg5.addOrReplaceChild("seg5_151", CubeListBuilder.create()
            .texOffs(629, 452).addBox(-0.5F, -0.5F, -0.1123F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 21.8705F, 0F, -0.023F, -0.0555F, 0F));
        PartDefinition p_seg5_152 = p_seg5.addOrReplaceChild("seg5_152", CubeListBuilder.create()
            .texOffs(666, 452).addBox(-0.5F, -0.5F, 0.0443F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(25.73F, 0F, 0F, -0.1152F, -0.1649F, 0F));
        PartDefinition p_seg5_153 = p_seg5.addOrReplaceChild("seg5_153", CubeListBuilder.create()
            .texOffs(703, 452).addBox(-0.5F, -0.5F, -0.0573F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-25.73F, 0F, 0F, -0.1166F, 0.0552F, 0F));
        PartDefinition p_seg5_154 = p_seg5.addOrReplaceChild("seg5_154", CubeListBuilder.create()
            .texOffs(131, 414).addBox(-23.5F, -0.5F, 0.0704F, 47F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -21.3123F, 0F, -0.2081F, -0.0555F, 0F));
        PartDefinition p_seg5_155 = p_seg5.addOrReplaceChild("seg5_155", CubeListBuilder.create()
            .texOffs(260, 414).addBox(-23.5F, -0.5F, -0.1123F, 47F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 21.3123F, 0F, -0.023F, -0.0555F, 0F));
        PartDefinition p_seg5_156 = p_seg5.addOrReplaceChild("seg5_156", CubeListBuilder.create()
            .texOffs(115, 67).addBox(-0.5F, -20F, -0.0573F, 1F, 40F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-25.1718F, 0F, 0F, -0.1166F, 0.0552F, 0F));
        PartDefinition p_seg5_157 = p_seg5.addOrReplaceChild("seg5_157", CubeListBuilder.create()
            .texOffs(152, 67).addBox(-0.5F, -20F, 0.0443F, 1F, 40F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(25.1718F, 0F, 0F, -0.1152F, -0.1649F, 0F));
        PartDefinition p_seg5_158 = p_seg5.addOrReplaceChild("seg5_158", CubeListBuilder.create()
            .texOffs(740, 452).addBox(-0.5F, -0.5F, 0.1678F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, -18.3291F, 16.7452F, -0.2284F, -0.1289F, 0F));
        PartDefinition p_seg5_159 = p_seg5.addOrReplaceChild("seg5_159", CubeListBuilder.create()
            .texOffs(777, 452).addBox(-0.5F, -0.5F, -0.0573F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, 22.2569F, 16.7452F, -0.0002F, -0.1289F, 0F));
        PartDefinition p_seg5_160 = p_seg5.addOrReplaceChild("seg5_160", CubeListBuilder.create()
            .texOffs(814, 452).addBox(-0.5F, -0.5F, 0.2222F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(22.9438F, 1.9639F, 16.7452F, -0.1128F, -0.2613F, 0F));
        PartDefinition p_seg5_161 = p_seg5.addOrReplaceChild("seg5_161", CubeListBuilder.create()
            .texOffs(851, 452).addBox(-0.5F, -0.5F, -0.0697F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.8044F, 1.9639F, 16.7452F, -0.1167F, 0.0082F, 0F));
        PartDefinition p_seg5_162 = p_seg5.addOrReplaceChild("seg5_162", CubeListBuilder.create()
            .texOffs(512, 414).addBox(-21.5F, -0.5F, 0.1678F, 43F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, -17.7709F, 16.7452F, -0.2284F, -0.1289F, 0F));
        PartDefinition p_seg5_163 = p_seg5.addOrReplaceChild("seg5_163", CubeListBuilder.create()
            .texOffs(633, 414).addBox(-21.5F, -0.5F, -0.0573F, 43F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-0.9303F, 21.6988F, 16.7452F, -0.0002F, -0.1289F, 0F));
        PartDefinition p_seg5_164 = p_seg5.addOrReplaceChild("seg5_164", CubeListBuilder.create()
            .texOffs(630, 67).addBox(-0.5F, -18.5F, -0.0697F, 1F, 37F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-24.2462F, 1.9639F, 16.7452F, -0.1167F, 0.0082F, 0F));
        PartDefinition p_seg5_165 = p_seg5.addOrReplaceChild("seg5_165", CubeListBuilder.create()
            .texOffs(667, 67).addBox(-0.5F, -18.5F, 0.2222F, 1F, 37F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(22.3857F, 1.9639F, 16.7452F, -0.1128F, -0.2613F, 0F));
        PartDefinition p_seg6_166 = p_seg6.addOrReplaceChild("seg6_166", CubeListBuilder.create()
            .texOffs(684, 177).addBox(-0.5F, -0.5F, 0.0669F, 1F, 1F, 43F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.5669F, -18.3319F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg6_167 = p_seg6.addOrReplaceChild("seg6_167", CubeListBuilder.create()
            .texOffs(444, 224).addBox(-0.5F, -0.5F, -0.1681F, 1F, 1F, 37F, new CubeDeformation(0F)), PartPose.offsetAndRotation(21.5669F, -18.3319F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg6_168 = p_seg6.addOrReplaceChild("seg6_168", CubeListBuilder.create()
            .texOffs(773, 177).addBox(-0.5F, -0.5F, 0.0669F, 1F, 1F, 43F, new CubeDeformation(0F)), PartPose.offsetAndRotation(21.5669F, 18.3319F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg6_169 = p_seg6.addOrReplaceChild("seg6_169", CubeListBuilder.create()
            .texOffs(521, 224).addBox(-0.5F, -0.5F, -0.1681F, 1F, 1F, 37F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.5669F, 18.3319F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg6_170 = p_seg6.addOrReplaceChild("seg6_170", CubeListBuilder.create()
            .texOffs(939, 355).addBox(-0.5F, -0.5F, -0.1565F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -18.3319F, 0F, -0.2409F, -0.2245F, 0F));
        PartDefinition p_seg6_171 = p_seg6.addOrReplaceChild("seg6_171", CubeListBuilder.create()
            .texOffs(888, 452).addBox(-0.5F, -0.5F, 0.0894F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 18.3319F, 0F, 0.017F, -0.2245F, 0F));
        PartDefinition p_seg6_172 = p_seg6.addOrReplaceChild("seg6_172", CubeListBuilder.create()
            .texOffs(978, 355).addBox(-0.5F, -0.5F, 0.0308F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(21.5669F, 0F, 0F, -0.109F, -0.3691F, 0F));
        PartDefinition p_seg6_173 = p_seg6.addOrReplaceChild("seg6_173", CubeListBuilder.create()
            .texOffs(925, 452).addBox(-0.5F, -0.5F, -0.0497F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.5669F, 0F, 0F, -0.1165F, -0.0698F, 0F));
        PartDefinition p_seg6_174 = p_seg6.addOrReplaceChild("seg6_174", CubeListBuilder.create()
            .texOffs(0, 355).addBox(-19F, -0.5F, -0.1565F, 38F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -17.7737F, 0F, -0.2409F, -0.2245F, 0F));
        PartDefinition p_seg6_175 = p_seg6.addOrReplaceChild("seg6_175", CubeListBuilder.create()
            .texOffs(0, 433).addBox(-19F, -0.5F, 0.0894F, 38F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 17.7737F, 0F, 0.017F, -0.2245F, 0F));
        PartDefinition p_seg6_176 = p_seg6.addOrReplaceChild("seg6_176", CubeListBuilder.create()
            .texOffs(239, 125).addBox(-0.5F, -16.5F, -0.0497F, 1F, 33F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-21.0087F, 0F, 0F, -0.1165F, -0.0698F, 0F));
        PartDefinition p_seg6_177 = p_seg6.addOrReplaceChild("seg6_177", CubeListBuilder.create()
            .texOffs(949, 67).addBox(-0.5F, -16.5F, 0.0308F, 1F, 33F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(21.0087F, 0F, 0F, -0.109F, -0.3691F, 0F));
        PartDefinition p_seg6_178 = p_seg6.addOrReplaceChild("seg6_178", CubeListBuilder.create()
            .texOffs(0, 375).addBox(-0.5F, -0.5F, 0.021F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, -14.1124F, 16.7452F, -0.247F, -0.2937F, 0F));
        PartDefinition p_seg6_179 = p_seg6.addOrReplaceChild("seg6_179", CubeListBuilder.create()
            .texOffs(39, 375).addBox(-0.5F, -0.5F, -0.2494F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, 18.0403F, 16.7452F, 0.0276F, -0.2937F, 0F));
        PartDefinition p_seg6_180 = p_seg6.addOrReplaceChild("seg6_180", CubeListBuilder.create()
            .texOffs(848, 331).addBox(-0.5F, -0.5F, -0.1811F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(15.0888F, 1.9639F, 16.7452F, -0.1056F, -0.443F, 0F));
        PartDefinition p_seg6_181 = p_seg6.addOrReplaceChild("seg6_181", CubeListBuilder.create()
            .texOffs(962, 452).addBox(-0.5F, -0.5F, 0.0005F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-22.7379F, 1.9639F, 16.7452F, -0.1158F, -0.1298F, 0F));
        PartDefinition p_seg6_182 = p_seg6.addOrReplaceChild("seg6_182", CubeListBuilder.create()
            .texOffs(113, 355).addBox(-16.5F, -0.5F, 0.021F, 33F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, -13.5542F, 16.7452F, -0.247F, -0.2937F, 0F));
        PartDefinition p_seg6_183 = p_seg6.addOrReplaceChild("seg6_183", CubeListBuilder.create()
            .texOffs(216, 355).addBox(-16.5F, -0.5F, -0.2494F, 33F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8245F, 17.4821F, 16.7452F, 0.0276F, -0.2937F, 0F));
        PartDefinition p_seg6_184 = p_seg6.addOrReplaceChild("seg6_184", CubeListBuilder.create()
            .texOffs(647, 177).addBox(-0.5F, -14F, 0.0005F, 1F, 28F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-22.1797F, 1.9639F, 16.7452F, -0.1158F, -0.1298F, 0F));
        PartDefinition p_seg6_185 = p_seg6.addOrReplaceChild("seg6_185", CubeListBuilder.create()
            .texOffs(834, 125).addBox(-0.5F, -14F, -0.1811F, 1F, 28F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(14.5306F, 1.9639F, 16.7452F, -0.1056F, -0.443F, 0F));
        PartDefinition p_seg7_186 = p_seg7.addOrReplaceChild("seg7_186", CubeListBuilder.create()
            .texOffs(0, 268).addBox(-0.5F, -0.5F, 0.0341F, 1F, 1F, 32F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.0341F, -13.629F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg7_187 = p_seg7.addOrReplaceChild("seg7_187", CubeListBuilder.create()
            .texOffs(798, 268).addBox(-0.5F, -0.5F, 0.129F, 1F, 1F, 27F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.0341F, -13.629F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg7_188 = p_seg7.addOrReplaceChild("seg7_188", CubeListBuilder.create()
            .texOffs(67, 268).addBox(-0.5F, -0.5F, 0.0341F, 1F, 1F, 32F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.0341F, 13.629F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg7_189 = p_seg7.addOrReplaceChild("seg7_189", CubeListBuilder.create()
            .texOffs(855, 268).addBox(-0.5F, -0.5F, 0.129F, 1F, 1F, 27F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.0341F, 13.629F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg7_190 = p_seg7.addOrReplaceChild("seg7_190", CubeListBuilder.create()
            .texOffs(78, 375).addBox(-0.5F, -0.5F, -0.1907F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -13.629F, 0F, -0.1188F, -0.2937F, 0F));
        PartDefinition p_seg7_191 = p_seg7.addOrReplaceChild("seg7_191", CubeListBuilder.create()
            .texOffs(117, 375).addBox(-0.5F, -0.5F, -0.2316F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 13.629F, 0F, -0.0696F, -0.2937F, 0F));
        PartDefinition p_seg7_192 = p_seg7.addOrReplaceChild("seg7_192", CubeListBuilder.create()
            .texOffs(156, 375).addBox(-0.5F, -0.5F, -0.1367F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.0341F, 0F, 0F, -0.0934F, -0.3215F, 0F));
        PartDefinition p_seg7_193 = p_seg7.addOrReplaceChild("seg7_193", CubeListBuilder.create()
            .texOffs(0, 471).addBox(-0.5F, -0.5F, 0.2159F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.0341F, 0F, 0F, -0.095F, -0.2655F, 0F));
        PartDefinition p_seg7_194 = p_seg7.addOrReplaceChild("seg7_194", CubeListBuilder.create()
            .texOffs(319, 355).addBox(-15F, -0.5F, -0.1907F, 30F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -13.0708F, 0F, -0.1188F, -0.2937F, 0F));
        PartDefinition p_seg7_195 = p_seg7.addOrReplaceChild("seg7_195", CubeListBuilder.create()
            .texOffs(416, 355).addBox(-15F, -0.5F, -0.2316F, 30F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 13.0708F, 0F, -0.0696F, -0.2937F, 0F));
        PartDefinition p_seg7_196 = p_seg7.addOrReplaceChild("seg7_196", CubeListBuilder.create()
            .texOffs(167, 224).addBox(-0.5F, -12.5F, 0.2159F, 1F, 25F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-15.4759F, 0F, 0F, -0.095F, -0.2655F, 0F));
        PartDefinition p_seg7_197 = p_seg7.addOrReplaceChild("seg7_197", CubeListBuilder.create()
            .texOffs(87, 224).addBox(-0.5F, -12.5F, -0.1367F, 1F, 25F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(15.4759F, 0F, 0F, -0.0934F, -0.3215F, 0F));
        PartDefinition p_seg7_198 = p_seg7.addOrReplaceChild("seg7_198", CubeListBuilder.create()
            .texOffs(195, 375).addBox(-0.5F, -0.5F, 0.0806F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, -11.5403F, 16.7452F, -0.1728F, -0.287F, 0F));
        PartDefinition p_seg7_199 = p_seg7.addOrReplaceChild("seg7_199", CubeListBuilder.create()
            .texOffs(234, 375).addBox(-0.5F, -0.5F, -0.0489F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 14.848F, 16.7452F, 0.0359F, -0.287F, 0F));
        PartDefinition p_seg7_200 = p_seg7.addOrReplaceChild("seg7_200", CubeListBuilder.create()
            .texOffs(889, 331).addBox(-0.5F, -0.5F, -0.1598F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10.4576F, 1.6538F, 16.7452F, -0.0664F, -0.4013F, 0F));
        PartDefinition p_seg7_201 = p_seg7.addOrReplaceChild("seg7_201", CubeListBuilder.create()
            .texOffs(37, 471).addBox(-0.5F, -0.5F, 0.2189F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-20.5874F, 1.6538F, 16.7452F, -0.0712F, -0.1646F, 0F));
        PartDefinition p_seg7_202 = p_seg7.addOrReplaceChild("seg7_202", CubeListBuilder.create()
            .texOffs(513, 355).addBox(-13.5F, -0.5F, 0.0806F, 27F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, -10.9821F, 16.7452F, -0.1728F, -0.287F, 0F));
        PartDefinition p_seg7_203 = p_seg7.addOrReplaceChild("seg7_203", CubeListBuilder.create()
            .texOffs(604, 355).addBox(-13.5F, -0.5F, -0.0489F, 27F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 14.2898F, 16.7452F, 0.0359F, -0.287F, 0F));
        PartDefinition p_seg7_204 = p_seg7.addOrReplaceChild("seg7_204", CubeListBuilder.create()
            .texOffs(366, 224).addBox(-0.5F, -11.5F, 0.2189F, 1F, 23F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-20.0293F, 1.6538F, 16.7452F, -0.0712F, -0.1646F, 0F));
        PartDefinition p_seg7_205 = p_seg7.addOrReplaceChild("seg7_205", CubeListBuilder.create()
            .texOffs(126, 224).addBox(-0.5F, -11.5F, -0.1598F, 1F, 23F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(9.8995F, 1.6538F, 16.7452F, -0.0664F, -0.4013F, 0F));
        PartDefinition p_seg8_206 = p_seg8.addOrReplaceChild("seg8_206", CubeListBuilder.create()
            .texOffs(912, 268).addBox(-0.5F, -0.5F, -0.1924F, 1F, 1F, 27F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.3076F, -11.3114F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg8_207 = p_seg8.addOrReplaceChild("seg8_207", CubeListBuilder.create()
            .texOffs(783, 302).addBox(-0.5F, -0.5F, -0.1886F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.3076F, -11.3114F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg8_208 = p_seg8.addOrReplaceChild("seg8_208", CubeListBuilder.create()
            .texOffs(0, 302).addBox(-0.5F, -0.5F, -0.1924F, 1F, 1F, 27F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.3076F, 11.3114F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg8_209 = p_seg8.addOrReplaceChild("seg8_209", CubeListBuilder.create()
            .texOffs(832, 302).addBox(-0.5F, -0.5F, -0.1886F, 1F, 1F, 23F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.3076F, 11.3114F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg8_210 = p_seg8.addOrReplaceChild("seg8_210", CubeListBuilder.create()
            .texOffs(273, 375).addBox(-0.5F, -0.5F, 0.0552F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -11.3114F, 0F, -0.156F, -0.287F, 0F));
        PartDefinition p_seg8_211 = p_seg8.addOrReplaceChild("seg8_211", CubeListBuilder.create()
            .texOffs(312, 375).addBox(-0.5F, -0.5F, -0.042F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 11.3114F, 0F, 0.0532F, -0.287F, 0F));
        PartDefinition p_seg8_212 = p_seg8.addOrReplaceChild("seg8_212", CubeListBuilder.create()
            .texOffs(930, 331).addBox(-0.5F, -0.5F, -0.1688F, 1F, 1F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(13.3076F, 0F, 0F, -0.0499F, -0.4013F, 0F));
        PartDefinition p_seg8_213 = p_seg8.addOrReplaceChild("seg8_213", CubeListBuilder.create()
            .texOffs(74, 471).addBox(-0.5F, -0.5F, 0.2093F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-13.3076F, 0F, 0F, -0.0534F, -0.1646F, 0F));
        PartDefinition p_seg8_214 = p_seg8.addOrReplaceChild("seg8_214", CubeListBuilder.create()
            .texOffs(695, 355).addBox(-11.5F, -0.5F, 0.0552F, 23F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -10.7533F, 0F, -0.156F, -0.287F, 0F));
        PartDefinition p_seg8_215 = p_seg8.addOrReplaceChild("seg8_215", CubeListBuilder.create()
            .texOffs(778, 355).addBox(-11.5F, -0.5F, -0.042F, 23F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 10.7533F, 0F, 0.0532F, -0.287F, 0F));
        PartDefinition p_seg8_216 = p_seg8.addOrReplaceChild("seg8_216", CubeListBuilder.create()
            .texOffs(598, 224).addBox(-0.5F, -10F, 0.2093F, 1F, 20F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-12.7494F, 0F, 0F, -0.0534F, -0.1646F, 0F));
        PartDefinition p_seg8_217 = p_seg8.addOrReplaceChild("seg8_217", CubeListBuilder.create()
            .texOffs(403, 224).addBox(-0.5F, -10F, -0.1688F, 1F, 20F, 19F, new CubeDeformation(0F)), PartPose.offsetAndRotation(12.7494F, 0F, 0F, -0.0499F, -0.4013F, 0F));
        PartDefinition p_seg8_218 = p_seg8.addOrReplaceChild("seg8_218", CubeListBuilder.create()
            .texOffs(111, 471).addBox(-0.5F, -0.5F, -0.2193F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, -8.4984F, 17.1587F, -0.1517F, -0.2358F, 0F));
        PartDefinition p_seg8_219 = p_seg8.addOrReplaceChild("seg8_219", CubeListBuilder.create()
            .texOffs(781, 471).addBox(-0.5F, -0.5F, 0.2099F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 10.359F, 17.1587F, 0.077F, -0.2358F, 0F));
        PartDefinition p_seg8_220 = p_seg8.addOrReplaceChild("seg8_220", CubeListBuilder.create()
            .texOffs(148, 471).addBox(-0.5F, -0.5F, 0.0184F, 1F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(6.0277F, 0.9303F, 17.1587F, -0.0364F, -0.3626F, 0F));
        PartDefinition p_seg8_221 = p_seg8.addOrReplaceChild("seg8_221", CubeListBuilder.create()
            .texOffs(816, 471).addBox(-0.5F, -0.5F, 0.0057F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.1575F, 0.9303F, 17.1587F, -0.0387F, -0.1008F, 0F));
        PartDefinition p_seg8_222 = p_seg8.addOrReplaceChild("seg8_222", CubeListBuilder.create()
            .texOffs(216, 433).addBox(-9.5F, -0.5F, -0.2193F, 19F, 1F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, -7.9402F, 17.1587F, -0.1517F, -0.2358F, 0F));
        PartDefinition p_seg8_223 = p_seg8.addOrReplaceChild("seg8_223", CubeListBuilder.create()
            .texOffs(409, 471).addBox(-9.5F, -0.5F, 0.2099F, 19F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.0649F, 9.8008F, 17.1587F, 0.077F, -0.2358F, 0F));
        PartDefinition p_seg8_224 = p_seg8.addOrReplaceChild("seg8_224", CubeListBuilder.create()
            .texOffs(305, 268).addBox(-0.5F, -8F, 0.0057F, 1F, 16F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-15.5993F, 0.9303F, 17.1587F, -0.0387F, -0.1008F, 0F));
        PartDefinition p_seg8_225 = p_seg8.addOrReplaceChild("seg8_225", CubeListBuilder.create()
            .texOffs(268, 268).addBox(-0.5F, -8F, 0.0184F, 1F, 16F, 17F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.4695F, 0.9303F, 17.1587F, -0.0364F, -0.3626F, 0F));
        PartDefinition p_seg9_226 = p_seg9.addOrReplaceChild("seg9_226", CubeListBuilder.create()
            .texOffs(351, 375).addBox(-0.5F, -0.5F, -0.1224F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8.8776F, -7.546F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg9_227 = p_seg9.addOrReplaceChild("seg9_227", CubeListBuilder.create()
            .texOffs(956, 471).addBox(-0.5F, -0.5F, 0.046F, 1F, 1F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8.8776F, -7.546F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg9_228 = p_seg9.addOrReplaceChild("seg9_228", CubeListBuilder.create()
            .texOffs(390, 375).addBox(-0.5F, -0.5F, -0.1224F, 1F, 1F, 18F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8.8776F, 7.546F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg9_229 = p_seg9.addOrReplaceChild("seg9_229", CubeListBuilder.create()
            .texOffs(989, 471).addBox(-0.5F, -0.5F, 0.046F, 1F, 1F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8.8776F, 7.546F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg9_230 = p_seg9.addOrReplaceChild("seg9_230", CubeListBuilder.create()
            .texOffs(851, 471).addBox(-0.5F, -0.5F, -0.2241F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -7.546F, 0F, -0.1348F, -0.121F, 0F));
        PartDefinition p_seg9_231 = p_seg9.addOrReplaceChild("seg9_231", CubeListBuilder.create()
            .texOffs(886, 471).addBox(-0.5F, -0.5F, -0.2492F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 7.546F, 0F, 0.1083F, -0.121F, 0F));
        PartDefinition p_seg9_232 = p_seg9.addOrReplaceChild("seg9_232", CubeListBuilder.create()
            .texOffs(921, 471).addBox(-0.5F, -0.5F, -0.0835F, 1F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8.8776F, 0F, 0F, -0.0131F, -0.2604F, 0F));
        PartDefinition p_seg9_233 = p_seg9.addOrReplaceChild("seg9_233", CubeListBuilder.create()
            .texOffs(0, 490).addBox(-0.5F, -0.5F, 0.1518F, 1F, 1F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8.8776F, 0F, 0F, -0.0135F, 0.0232F, 0F));
        PartDefinition p_seg9_234 = p_seg9.addOrReplaceChild("seg9_234", CubeListBuilder.create()
            .texOffs(480, 471).addBox(-7.5F, -0.5F, -0.2241F, 15F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -6.9878F, 0F, -0.1348F, -0.121F, 0F));
        PartDefinition p_seg9_235 = p_seg9.addOrReplaceChild("seg9_235", CubeListBuilder.create()
            .texOffs(543, 471).addBox(-7.5F, -0.5F, -0.2492F, 15F, 1F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 6.9878F, 0F, 0.1083F, -0.121F, 0F));
        PartDefinition p_seg9_236 = p_seg9.addOrReplaceChild("seg9_236", CubeListBuilder.create()
            .texOffs(285, 302).addBox(-0.5F, -6.5F, 0.1518F, 1F, 13F, 15F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8.3194F, 0F, 0F, -0.0135F, 0.0232F, 0F));
        PartDefinition p_seg9_237 = p_seg9.addOrReplaceChild("seg9_237", CubeListBuilder.create()
            .texOffs(649, 268).addBox(-0.5F, -6.5F, -0.0835F, 1F, 13F, 16F, new CubeDeformation(0F)), PartPose.offsetAndRotation(8.3194F, 0F, 0F, -0.0131F, -0.2604F, 0F));
        PartDefinition p_seg9_238 = p_seg9.addOrReplaceChild("seg9_238", CubeListBuilder.create()
            .texOffs(212, 490).addBox(-0.5F, -0.5F, 0.0917F, 1F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, -5.4565F, 15.2981F, -0.1258F, -0.0441F, 0F));
        PartDefinition p_seg9_239 = p_seg9.addOrReplaceChild("seg9_239", CubeListBuilder.create()
            .texOffs(243, 490).addBox(-0.5F, -0.5F, 0.1054F, 1F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, 5.87F, 15.2981F, 0.1402F, -0.0441F, 0F));
        PartDefinition p_seg9_240 = p_seg9.addOrReplaceChild("seg9_240", CubeListBuilder.create()
            .texOffs(274, 490).addBox(-0.5F, -0.5F, 0.1706F, 1F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.8021F, 0.2067F, 15.2981F, 0.0072F, -0.199F, 0F));
        PartDefinition p_seg9_241 = p_seg9.addOrReplaceChild("seg9_241", CubeListBuilder.create()
            .texOffs(305, 490).addBox(-0.5F, -0.5F, 0.0741F, 1F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-8.5232F, 0.2067F, 15.2981F, 0.0073F, 0.113F, 0F));
        PartDefinition p_seg9_242 = p_seg9.addOrReplaceChild("seg9_242", CubeListBuilder.create()
            .texOffs(79, 490).addBox(-5.5F, -0.5F, 0.0917F, 11F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, -4.8983F, 15.2981F, -0.1258F, -0.0441F, 0F));
        PartDefinition p_seg9_243 = p_seg9.addOrReplaceChild("seg9_243", CubeListBuilder.create()
            .texOffs(130, 490).addBox(-5.5F, -0.5F, 0.1054F, 11F, 1F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.8606F, 5.3118F, 15.2981F, 0.1402F, -0.0441F, 0F));
        PartDefinition p_seg9_244 = p_seg9.addOrReplaceChild("seg9_244", CubeListBuilder.create()
            .texOffs(975, 302).addBox(-0.5F, -4.5F, 0.0741F, 1F, 9F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-7.965F, 0.2067F, 15.2981F, 0.0073F, 0.113F, 0F));
        PartDefinition p_seg9_245 = p_seg9.addOrReplaceChild("seg9_245", CubeListBuilder.create()
            .texOffs(0, 331).addBox(-0.5F, -4.5F, 0.1706F, 1F, 9F, 14F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.2439F, 0.2067F, 15.2981F, 0.0072F, -0.199F, 0F));
        PartDefinition p_seg10_246 = p_seg10.addOrReplaceChild("seg10_246", CubeListBuilder.create()
            .texOffs(851, 490).addBox(-0.5F, -0.5F, -0.0523F, 1F, 1F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.4477F, -3.7805F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_seg10_247 = p_seg10.addOrReplaceChild("seg10_247", CubeListBuilder.create()
            .texOffs(931, 490).addBox(-0.5F, -0.5F, -0.2195F, 1F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.4477F, -3.7805F, 0F, -1.5708F, 0F, 0F));
        PartDefinition p_seg10_248 = p_seg10.addOrReplaceChild("seg10_248", CubeListBuilder.create()
            .texOffs(872, 490).addBox(-0.5F, -0.5F, -0.0523F, 1F, 1F, 9F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.4477F, 3.7805F, 0F, 0F, -1.5708F, 0F));
        PartDefinition p_seg10_249 = p_seg10.addOrReplaceChild("seg10_249", CubeListBuilder.create()
            .texOffs(950, 490).addBox(-0.5F, -0.5F, -0.2195F, 1F, 1F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.4477F, 3.7805F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_seg10_250 = p_seg10.addOrReplaceChild("seg10_250", CubeListBuilder.create()
            .texOffs(759, 490).addBox(-0.5F, -0.5F, -0.1216F, 1F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3.7805F, 0F, -0.0852F, -0.0319F, 0F));
        PartDefinition p_seg10_251 = p_seg10.addOrReplaceChild("seg10_251", CubeListBuilder.create()
            .texOffs(782, 490).addBox(-0.5F, -0.5F, -0.1118F, 1F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 3.7805F, 0F, 0.1063F, -0.0319F, 0F));
        PartDefinition p_seg10_252 = p_seg10.addOrReplaceChild("seg10_252", CubeListBuilder.create()
            .texOffs(805, 490).addBox(-0.5F, -0.5F, -0.0908F, 1F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(4.4477F, 0F, 0F, 0.0105F, -0.144F, 0F));
        PartDefinition p_seg10_253 = p_seg10.addOrReplaceChild("seg10_253", CubeListBuilder.create()
            .texOffs(828, 490).addBox(-0.5F, -0.5F, -0.1256F, 1F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-4.4477F, 0F, 0F, 0.0106F, 0.081F, 0F));
        PartDefinition p_seg10_254 = p_seg10.addOrReplaceChild("seg10_254", CubeListBuilder.create()
            .texOffs(689, 490).addBox(-3.5F, -0.5F, -0.1216F, 7F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3.2223F, 0F, -0.0852F, -0.0319F, 0F));
        PartDefinition p_seg10_255 = p_seg10.addOrReplaceChild("seg10_255", CubeListBuilder.create()
            .texOffs(724, 490).addBox(-3.5F, -0.5F, -0.1118F, 7F, 1F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 3.2223F, 0F, 0.1063F, -0.0319F, 0F));
        PartDefinition p_seg10_256 = p_seg10.addOrReplaceChild("seg10_256", CubeListBuilder.create()
            .texOffs(33, 490).addBox(-0.5F, -3F, -0.1256F, 1F, 6F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.8895F, 0F, 0F, 0.0106F, 0.081F, 0F));
        PartDefinition p_seg10_257 = p_seg10.addOrReplaceChild("seg10_257", CubeListBuilder.create()
            .texOffs(56, 490).addBox(-0.5F, -3F, -0.0908F, 1F, 6F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.8895F, 0F, 0F, 0.0105F, -0.144F, 0F));
        PartDefinition p_fin_l0 = p_seg2.addOrReplaceChild("fin_l0", CubeListBuilder.create()
            .texOffs(969, 490).addBox(-24.3269F, 51.5846F, 87.3077F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offset(-23.0845F, 6.822F, 16.9519F));
        PartDefinition p_fin_l0_258 = p_fin_l0.addOrReplaceChild("fin_l0_258", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-1F, -6F, -0.2019F, 2F, 12F, 54F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.6227F, -0.3948F, 0F));
        PartDefinition p_fin_l0_259 = p_fin_l0.addOrReplaceChild("fin_l0_259", CubeListBuilder.create()
            .texOffs(226, 0).addBox(-1F, -4F, 0.1217F, 2F, 8F, 54F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.7452F, 31.2577F, 40.1885F, -0.4242F, -0.1132F, 0F));
        PartDefinition p_fin_l1 = p_seg5.addOrReplaceChild("fin_l1", CubeListBuilder.create()
            .texOffs(986, 490).addBox(-24.3269F, 38.1885F, 64.9808F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offset(-24.8044F, 9.1262F, 16.7452F));
        PartDefinition p_fin_l1_261 = p_fin_l1.addOrReplaceChild("fin_l1_261", CubeListBuilder.create()
            .texOffs(452, 67).addBox(-1F, -6F, -0.1524F, 2F, 12F, 42F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.5971F, -0.5071F, 0F));
        PartDefinition p_fin_l1_262 = p_fin_l1.addOrReplaceChild("fin_l1_262", CubeListBuilder.create()
            .texOffs(276, 125).addBox(-1F, -4F, -0.0751F, 2F, 8F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-16.7452F, 23.4433F, 30.1414F, -0.4224F, -0.1504F, 0F));
        PartDefinition p_fin_r0 = p_seg2.addOrReplaceChild("fin_r0", CubeListBuilder.create()
            .texOffs(1003, 490).addBox(20.3269F, 51.5846F, 87.3077F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offset(29.2864F, 6.822F, 16.9519F));
        PartDefinition p_fin_r0_264 = p_fin_r0.addOrReplaceChild("fin_r0_264", CubeListBuilder.create()
            .texOffs(113, 0).addBox(-1F, -6F, -0.2019F, 2F, 12F, 54F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.6227F, 0.3948F, 0F));
        PartDefinition p_fin_r0_265 = p_fin_r0.addOrReplaceChild("fin_r0_265", CubeListBuilder.create()
            .texOffs(339, 0).addBox(-1F, -4F, 0.1217F, 2F, 8F, 54F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.7452F, 31.2577F, 40.1885F, -0.4242F, 0.1132F, 0F));
        PartDefinition p_fin_r1 = p_seg5.addOrReplaceChild("fin_r1", CubeListBuilder.create()
            .texOffs(0, 507).addBox(20.3269F, 38.1885F, 64.9808F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offset(22.9438F, 9.1262F, 16.7452F));
        PartDefinition p_fin_r1_267 = p_fin_r1.addOrReplaceChild("fin_r1_267", CubeListBuilder.create()
            .texOffs(541, 67).addBox(-1F, -6F, -0.1524F, 2F, 12F, 42F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.5971F, 0.5071F, 0F));
        PartDefinition p_fin_r1_268 = p_fin_r1.addOrReplaceChild("fin_r1_268", CubeListBuilder.create()
            .texOffs(363, 125).addBox(-1F, -4F, -0.0751F, 2F, 8F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(16.7452F, 23.4433F, 30.1414F, -0.4224F, 0.1504F, 0F));
        PartDefinition p_head = p_seg0.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(403, 268).addBox(-8.5F, -6.5F, -14.0817F, 17F, 13F, 17F, new CubeDeformation(0F))
            .texOffs(17, 507).addBox(-16.0125F, -8.1981F, -14.8962F, 3F, 3F, 3F, new CubeDeformation(0F))
            .texOffs(30, 507).addBox(13.0125F, -8.1981F, -14.8962F, 3F, 3F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_jaw_l = p_head.addOrReplaceChild("jaw_l", CubeListBuilder.create()
            .texOffs(43, 507).addBox(-15.3962F, -6.0236F, -28.9087F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(56, 507).addBox(-12.8844F, -6.0236F, -35.6067F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(69, 507).addBox(-10.3726F, -6.0236F, -42.3048F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(82, 507).addBox(-7.8608F, -6.0236F, -49.0029F, 4F, 2F, 2F, new CubeDeformation(0F)), PartPose.offset(-12.2798F, 6.6981F, 0F));
        PartDefinition p_jaw_l_272 = p_jaw_l.addOrReplaceChild("jaw_l_272", CubeListBuilder.create()
            .texOffs(0, 177).addBox(-2.5F, -2.5F, -0.1381F, 5F, 5F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0411F, -2.6718F, 0F));
        PartDefinition p_jaw_l_273 = p_jaw_l.addOrReplaceChild("jaw_l_273", CubeListBuilder.create()
            .texOffs(57, 302).addBox(-1.5F, -1.5F, 0.1977F, 3F, 3F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-18.4197F, 1.6745F, -36.2813F, -0.044F, 2.4497F, 0F));
        PartDefinition p_jaw_l_274 = p_jaw_l.addOrReplaceChild("jaw_l_274", CubeListBuilder.create()
            .texOffs(93, 177).addBox(-2.5F, -2.5F, -0.1381F, 5F, 5F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -10.0471F, 0F, -0.0411F, -2.6718F, 0F));
        PartDefinition p_jaw_l_275 = p_jaw_l.addOrReplaceChild("jaw_l_275", CubeListBuilder.create()
            .texOffs(114, 302).addBox(-1.5F, -1.5F, 0.1977F, 3F, 3F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-18.4197F, -8.3726F, -36.2813F, -0.044F, 2.4497F, 0F));
        PartDefinition p_jaw_r = p_head.addOrReplaceChild("jaw_r", CubeListBuilder.create()
            .texOffs(95, 507).addBox(11.3962F, -6.0236F, -28.9087F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(108, 507).addBox(8.8844F, -6.0236F, -35.6067F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(121, 507).addBox(6.3726F, -6.0236F, -42.3048F, 4F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(134, 507).addBox(3.8608F, -6.0236F, -49.0029F, 4F, 2F, 2F, new CubeDeformation(0F)), PartPose.offset(12.2798F, 6.6981F, 0F));
        PartDefinition p_jaw_r_281 = p_jaw_r.addOrReplaceChild("jaw_r_281", CubeListBuilder.create()
            .texOffs(186, 177).addBox(-2.5F, -2.5F, -0.1381F, 5F, 5F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.0411F, 2.6718F, 0F));
        PartDefinition p_jaw_r_282 = p_jaw_r.addOrReplaceChild("jaw_r_282", CubeListBuilder.create()
            .texOffs(171, 302).addBox(-1.5F, -1.5F, 0.1977F, 3F, 3F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(18.4197F, 1.6745F, -36.2813F, -0.044F, -2.4497F, 0F));
        PartDefinition p_jaw_r_283 = p_jaw_r.addOrReplaceChild("jaw_r_283", CubeListBuilder.create()
            .texOffs(279, 177).addBox(-2.5F, -2.5F, -0.1381F, 5F, 5F, 41F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -10.0471F, 0F, -0.0411F, 2.6718F, 0F));
        PartDefinition p_jaw_r_284 = p_jaw_r.addOrReplaceChild("jaw_r_284", CubeListBuilder.create()
            .texOffs(228, 302).addBox(-1.5F, -1.5F, 0.1977F, 3F, 3F, 25F, new CubeDeformation(0F)), PartPose.offsetAndRotation(18.4197F, -8.3726F, -36.2813F, -0.044F, -2.4497F, 0F));
        PartDefinition p_head_289 = p_head.addOrReplaceChild("head_289", CubeListBuilder.create()
            .texOffs(372, 177).addBox(-0.5F, -0.5F, -0.1731F, 1F, 1F, 45F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-22.3269F, -22.3269F, 0F, 0F, 1.5708F, 0F));
        PartDefinition p_head_290 = p_head.addOrReplaceChild("head_290", CubeListBuilder.create()
            .texOffs(134, 268).addBox(-0.5F, -0.5F, 0.0323F, 1F, 1F, 32F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-22.3269F, -22.3269F, 0F, -0.175F, 2.3562F, 0F));
        PartDefinition p_head_291 = p_head.addOrReplaceChild("head_291", CubeListBuilder.create()
            .texOffs(201, 268).addBox(-0.5F, -0.5F, 0.0323F, 1F, 1F, 32F, new CubeDeformation(0F)), PartPose.offsetAndRotation(22.3269F, -22.3269F, 0F, -0.175F, -2.3562F, 0F));
        return LayerDefinition.create(mesh, 1024, 1024);
    }

    private VoidLeviathanLayer() {
    }
}
