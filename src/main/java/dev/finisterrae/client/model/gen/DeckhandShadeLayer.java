package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class DeckhandShadeLayer {
    public static final int TEX_W = 64, TEX_H = 220;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {"body", "head", "right_arm"};
    public static final float[][] FLAME_LEN = {{5.0249F, 3.891F, 3.618F, 3.5819F}, {5.099F, 4.4721F, 3.9256F}, {4.0324F, 3.3601F}};
    public static final float[] FLAME_WIDTH = {11F, 9F, 5F};
    public static final int[] FLAME_STRANDS = {3, 2, 1};
    public static final int[] FLAME_SEED = {7, 2, 11};

    private DeckhandShadeLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 21).addBox(-4F, -2F, -2.1F, 8F, 3F, 4.2F, new CubeDeformation(0.006F))
            .texOffs(1, 41).addBox(-4F, -5F, -2F, 8F, 3F, 4F, new CubeDeformation(0.009F))
            .texOffs(1, 61).addBox(-4F, -8F, -2F, 8F, 3F, 4F, new CubeDeformation(0.012F))
            .texOffs(1, 41).addBox(-4F, -11F, -2F, 8F, 3F, 4F, new CubeDeformation(0.015F))
            .texOffs(1, 61).addBox(-4F, -14F, -2F, 8F, 3F, 4F, new CubeDeformation(0.018F)), PartPose.offset(0F, 11F, 0F));
        PartDefinition f0_0 = body.addOrReplaceChild("flame0_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 1F, 0.3F, 0.0997F, 0F, 0F));
        PartDefinition f0_1 = f0_0.addOrReplaceChild("flame0_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5.0249F, 0F, 0.3525F, 0F, 0F));
        PartDefinition f0_2 = f0_1.addOrReplaceChild("flame0_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3.891F, 0F, 0.5286F, 0.0036F, -0.0941F));
        PartDefinition f0_3 = f0_2.addOrReplaceChild("flame0_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3.618F, 0F, 0.7798F, 0.0311F, -0.0485F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 81).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(0.021F))
            .texOffs(1, 101).addBox(-2.9F, -5.4F, -4.3F, 2.2F, 1.8F, 0.4F, new CubeDeformation(0.024F))
            .texOffs(1, 121).addBox(-2.35F, -4.9F, -4.45F, 1.1F, 1F, 0.3F, new CubeDeformation(0.027F))
            .texOffs(1, 101).addBox(0.7F, -5.4F, -4.3F, 2.2F, 1.8F, 0.4F, new CubeDeformation(0.03F))
            .texOffs(1, 121).addBox(1.25F, -4.9F, -4.45F, 1.1F, 1F, 0.3F, new CubeDeformation(0.033F))
            .texOffs(1, 101).addBox(-1.8F, -2.2F, -4.3F, 3.6F, 1.2F, 0.4F, new CubeDeformation(0.036F))
            .texOffs(1, 141).addBox(-4.3F, -8.6F, -4.3F, 8.6F, 2.6F, 8.6F, new CubeDeformation(0.039F))
            .texOffs(1, 141).addBox(-1F, -8F, 4.1F, 2F, 3F, 1F, new CubeDeformation(0.042F))
            .texOffs(1, 161).addBox(-0.1F, -5F, 4.9F, 1.4F, 3F, 0.6F, new CubeDeformation(0.045F)), PartPose.offset(0F, -14F, 0F));
        PartDefinition f1_0 = head.addOrReplaceChild("flame1_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -6F, 1.5F, 2.9442F, 0F, 0F));
        PartDefinition f1_1 = f1_0.addOrReplaceChild("flame1_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5.099F, 0F, -0.2663F, 0F, 0F));
        PartDefinition f1_2 = f1_1.addOrReplaceChild("flame1_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4.4721F, 0F, -0.423F, -0.2397F, -0.0049F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 181).addBox(-1F, 8F, -5.5F, 3F, 2F, 1F, new CubeDeformation(0.051F)), PartPose.offset(6F, -13F, 0F));
        left_arm.addOrReplaceChild("r16", CubeListBuilder.create().texOffs(1, 1).addBox(-1.8F, -1.8F, 0F, 3.6F, 3.6F, 9.8615F, new CubeDeformation(0.048F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.1497F, 3.0172F, 0F));
        left_arm.addOrReplaceChild("r18", CubeListBuilder.create().texOffs(1, 201).addBox(-0.35F, -1F, 0F, 0.7F, 2F, 14.163F, new CubeDeformation(0.054F)), PartPose.offsetAndRotation(0.5F, 9.5F, -5.5F, 0.8351F, 3.11F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-6F, -13F, 0F));
        right_arm.addOrReplaceChild("r19", CubeListBuilder.create().texOffs(1, 1).addBox(-1.8F, -1.8F, 0F, 3.6F, 3.6F, 9.0277F, new CubeDeformation(0.057F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.4924F, -0.7854F, 0F));
        PartDefinition f2_0 = right_arm.addOrReplaceChild("flame2_0", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.5F, 9F, 0.5F, 0.1243F, -0.0015F, 0.0248F));
        PartDefinition f2_1 = f2_0.addOrReplaceChild("flame2_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4.0324F, 0F, 0.3386F, -0.0081F, 0.036F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2F, 0F, -2F, 4F, 4F, 4F, new CubeDeformation(0.003F)), PartPose.offset(2F, 11F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2F, 0F, -2F, 4F, 4F, 4F, new CubeDeformation(0F)), PartPose.offset(-2F, 11F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
