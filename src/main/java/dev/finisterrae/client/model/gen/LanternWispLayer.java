package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class LanternWispLayer {
    public static final int TEX_W = 64, TEX_H = 48;
    public static final boolean GLOW = true;
    /** the candle ring: candle i sits at angle CANDLE_ANGLE[i] + spin, RING_R out, and RING_Y - RING_TILT * sin(angle + RING_TILT_PHASE) below the body pivot */
    public static final int CANDLES = 5;
    public static final float[] CANDLE_ANGLE = {0.35F, 1.6066F, 2.8633F, 4.1199F, 5.3765F};
    public static final float RING_R = 9.5F, RING_Y = 1.5F, RING_TILT = 2.6F, RING_TILT_PHASE = 0.9F;
    /** flame chains: the part path each hangs from (dots between children of body), bone lengths in px root to tip, strand width px, strands, seed, frame sheet */
    public static final String[] FLAME_PARENT = {"head", "head.jaw", "candle0", "candle1", "candle2", "candle3", "candle4"};
    public static final float[][] FLAME_LEN = {{2.7074F, 3.1113F}, {3.544F, 3.6056F, 2.8792F}, {2.7295F, 3.1113F}, {2.7295F, 3.1113F}, {2.7295F, 3.1113F}, {2.7295F, 3.1113F}, {2.7295F, 3.1113F}};
    public static final float[] FLAME_WIDTH = {4F, 6F, 4F, 4F, 4F, 4F, 4F};
    public static final int[] FLAME_STRANDS = {1, 2, 1, 1, 1, 1, 1};
    public static final int[] FLAME_SEED = {21, 17, 30, 31, 32, 33, 34};
    public static final String[] FLAME_SHEET = {"lantern_wisp_flame_small", "lantern_wisp_flame_tail", "lantern_wisp_flame_small", "lantern_wisp_flame_small", "lantern_wisp_flame_small", "lantern_wisp_flame_small", "lantern_wisp_flame_small"};

    private LanternWispLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 3F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -3.5F, -3.5F, 8F, 6F, 7F, new CubeDeformation(0F))
            .texOffs(30, 0).addBox(-3F, 2.5F, -3.5F, 6F, 1F, 5F, new CubeDeformation(0.002F))
            .texOffs(22, 13).addBox(-3F, -1.5F, -3.56F, 2F, 2F, 1F, new CubeDeformation(0.004F))
            .texOffs(28, 13).addBox(1F, -1.5F, -3.56F, 2F, 2F, 1F, new CubeDeformation(0.006F))
            .texOffs(34, 13).addBox(-3F, -4.5F, -2.5F, 6F, 1F, 6F, new CubeDeformation(0.008F))
            .texOffs(58, 13).addBox(-4.5F, -3.5F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.01F))
            .texOffs(0, 20).addBox(3.5F, -3.5F, 0.5F, 1F, 2F, 1F, new CubeDeformation(0.012F))
            .texOffs(4, 20).addBox(0F, -7.5F, -0.5F, 2F, 3F, 2F, new CubeDeformation(0.014F)), PartPose.offset(0F, -0.5F, 0.5F));
        PartDefinition f0_0 = head.addOrReplaceChild("flame0_0", CubeListBuilder.create(), PartPose.offsetAndRotation(1F, -7.8F, 0.5F, 3.0677F, 0F, 0F));
        PartDefinition f0_1 = f0_0.addOrReplaceChild("flame0_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7074F, 0F, -0.2108F, -0.4844F, 0.0339F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(0, 13).addBox(-3F, 0F, -5F, 6F, 2F, 5F, new CubeDeformation(0F)), PartPose.offset(0F, 3.5F, 1.5F));
        PartDefinition f1_0 = jaw.addOrReplaceChild("flame1_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 1.6F, -1.6F, 0.2861F, 0F, 0F));
        PartDefinition f1_1 = f1_0.addOrReplaceChild("flame1_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3.544F, 0F, 0.302F, 0F, 0F));
        PartDefinition f1_2 = f1_1.addOrReplaceChild("flame1_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3.6056F, 0F, 0.5471F, -0.0025F, -0.1238F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        PartDefinition candle0 = body.addOrReplaceChild("candle0", CubeListBuilder.create()
            .texOffs(12, 20).addBox(-2F, 0F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(28, 20).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.002F))
            .texOffs(32, 20).addBox(-1F, -5F, -1F, 2F, 5F, 2F, new CubeDeformation(0.004F))
            .texOffs(40, 20).addBox(0.25F, -5F, -1.25F, 1F, 2F, 1F, new CubeDeformation(0.006F)), PartPose.offset(8.924F, -0.9674F, 3.2575F));
        PartDefinition f2_0 = candle0.addOrReplaceChild("flame2_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -5.3F, 0F, 2.9945F, 0F, 0F));
        PartDefinition f2_1 = f2_0.addOrReplaceChild("flame2_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7295F, 0F, -0.1282F, -0.4854F, -0.0047F));
        PartDefinition candle1 = body.addOrReplaceChild("candle1", CubeListBuilder.create()
            .texOffs(44, 20).addBox(-2F, 0F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(60, 20).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.002F))
            .texOffs(0, 27).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0.004F))
            .texOffs(8, 27).addBox(0.25F, -3F, -1.25F, 1F, 2F, 1F, new CubeDeformation(0.006F)), PartPose.offset(-0.3404F, -0.0422F, 9.4939F));
        PartDefinition f3_0 = candle1.addOrReplaceChild("flame3_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -3.3F, 0F, 2.9945F, 0F, 0F));
        PartDefinition f3_1 = f3_0.addOrReplaceChild("flame3_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7295F, 0F, -0.1282F, -0.4854F, -0.0047F));
        PartDefinition candle2 = body.addOrReplaceChild("candle2", CubeListBuilder.create()
            .texOffs(12, 27).addBox(-2F, 0F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(28, 27).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.002F))
            .texOffs(32, 27).addBox(-1F, -6F, -1F, 2F, 6F, 2F, new CubeDeformation(0.004F))
            .texOffs(40, 27).addBox(0.25F, -6F, -1.25F, 1F, 2F, 1F, new CubeDeformation(0.006F)), PartPose.offset(-9.1344F, 3.0142F, 2.61F));
        PartDefinition f4_0 = candle2.addOrReplaceChild("flame4_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -6.3F, 0F, 2.9945F, 0F, 0F));
        PartDefinition f4_1 = f4_0.addOrReplaceChild("flame4_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7295F, 0F, -0.1282F, -0.4854F, -0.0047F));
        PartDefinition candle3 = body.addOrReplaceChild("candle3", CubeListBuilder.create()
            .texOffs(44, 27).addBox(-2F, 0F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(60, 27).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.002F))
            .texOffs(0, 35).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.004F))
            .texOffs(8, 35).addBox(0.25F, -4F, -1.25F, 1F, 2F, 1F, new CubeDeformation(0.006F)), PartPose.offset(-5.305F, 3.978F, -7.8808F));
        PartDefinition f5_0 = candle3.addOrReplaceChild("flame5_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4.3F, 0F, 2.9945F, 0F, 0F));
        PartDefinition f5_1 = f5_0.addOrReplaceChild("flame5_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7295F, 0F, -0.1282F, -0.4854F, -0.0047F));
        PartDefinition candle4 = body.addOrReplaceChild("candle4", CubeListBuilder.create()
            .texOffs(12, 35).addBox(-2F, 0F, -2F, 4F, 1F, 4F, new CubeDeformation(0F))
            .texOffs(28, 35).addBox(-0.5F, 1F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.002F))
            .texOffs(32, 35).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0.004F))
            .texOffs(40, 35).addBox(0.25F, -4F, -1.25F, 1F, 2F, 1F, new CubeDeformation(0.006F)), PartPose.offset(5.8558F, 1.5173F, -7.4806F));
        PartDefinition f6_0 = candle4.addOrReplaceChild("flame6_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4.3F, 0F, 2.9945F, 0F, 0F));
        PartDefinition f6_1 = f6_0.addOrReplaceChild("flame6_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 2.7295F, 0F, -0.1282F, -0.4854F, -0.0047F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
