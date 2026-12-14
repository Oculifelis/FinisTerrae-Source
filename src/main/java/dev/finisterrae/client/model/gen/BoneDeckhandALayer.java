package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneDeckhandALayer {
    public static final int TEX_W = 64, TEX_H = 270;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {};
    public static final float[][] FLAME_LEN = {};
    public static final float[] FLAME_WIDTH = {};
    public static final int[] FLAME_STRANDS = {};
    public static final int[] FLAME_SEED = {};

    private BoneDeckhandALayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-3.5F, -2.2F, -1.7F, 7F, 2.2F, 3.4F, new CubeDeformation(0.024F))
            .texOffs(1, 37).addBox(-0.8F, -11F, -0.3F, 1.6F, 10F, 1.6F, new CubeDeformation(0.027F))
            .texOffs(1, 19).addBox(-2.9F, -4F, -2F, 5.8F, 1F, 0.8F, new CubeDeformation(0.03F))
            .texOffs(1, 19).addBox(-2.9F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.033F))
            .texOffs(1, 19).addBox(2.1F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.036F))
            .texOffs(1, 19).addBox(-3.3F, -6.2F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.039F))
            .texOffs(1, 19).addBox(-3.3F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.042F))
            .texOffs(1, 19).addBox(2.5F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.045F))
            .texOffs(1, 19).addBox(-3.3F, -8.4F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.048F))
            .texOffs(1, 19).addBox(-3.3F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.051F))
            .texOffs(1, 19).addBox(2.5F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.054F))
            .texOffs(1, 1).addBox(-0.5F, -8.6F, -2.2F, 1F, 5.6F, 0.6F, new CubeDeformation(0.057F))
            .texOffs(1, 55).addBox(-1.3F, -7F, -0.9F, 2.6F, 2.8F, 2F, new CubeDeformation(0.06F))
            .texOffs(1, 19).addBox(-4.5F, -10.8F, -1.1F, 9F, 1.4F, 2.6F, new CubeDeformation(0.063F))
            .texOffs(1, 127).addBox(-4.5F, -10.8F, -2.65F, 1.8F, 9.6F, 0.8F, new CubeDeformation(0.126F))
            .texOffs(1, 145).addBox(-4.9F, -10.8F, -2F, 0.9F, 9.6F, 4.6F, new CubeDeformation(0.129F))
            .texOffs(1, 163).addBox(-4F, -11.2F, -2.7F, 2F, 1.6F, 0.8F, new CubeDeformation(0.141F))
            .texOffs(1, 163).addBox(-3.4F, -3.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.153F))
            .texOffs(1, 163).addBox(-3.4F, -6.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.156F))
            .texOffs(1, 163).addBox(-3.4F, -9.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.159F))
            .texOffs(1, 127).addBox(2.7F, -10.8F, -2.65F, 1.8F, 9.6F, 0.8F, new CubeDeformation(0.165F))
            .texOffs(1, 145).addBox(4F, -10.8F, -2F, 0.9F, 9.6F, 4.6F, new CubeDeformation(0.168F))
            .texOffs(1, 163).addBox(2F, -11.2F, -2.7F, 2F, 1.6F, 0.8F, new CubeDeformation(0.18F))
            .texOffs(1, 163).addBox(2.6F, -3.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.192F))
            .texOffs(1, 163).addBox(2.6F, -6.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.195F))
            .texOffs(1, 163).addBox(2.6F, -9.4F, -2.9F, 0.8F, 0.8F, 0.3F, new CubeDeformation(0.198F))
            .texOffs(1, 145).addBox(-4.4F, -10.8F, 2.15F, 8.8F, 9.6F, 0.9F, new CubeDeformation(0.201F))
            .texOffs(1, 181).addBox(-4.4F, -2.2F, -2.4F, 8.8F, 2.2F, 4.8F, new CubeDeformation(0.207F)), PartPose.offset(0F, 12.6F, 0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create().texOffs(1, 181).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.9193F, new CubeDeformation(0.21F)), PartPose.offsetAndRotation(-3.4F, -0.4F, -2.2F, -1.3501F, -1.9513F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 37).addBox(-0.8F, -1.6F, -0.7F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.066F))
            .texOffs(1, 19).addBox(-4F, -9.2F, -3.8F, 8F, 6F, 7.6F, new CubeDeformation(0.069F))
            .texOffs(1, 1).addBox(-3.6F, -4.4F, -4.1F, 7.2F, 1.2F, 0.4F, new CubeDeformation(0.072F))
            .texOffs(1, 1).addBox(-3.1F, -3F, -3.7F, 6.2F, 1.8F, 6.4F, new CubeDeformation(0.075F))
            .texOffs(1, 73).addBox(-2.4F, -3.6F, -4.1F, 4.8F, 0.9F, 0.6F, new CubeDeformation(0.078F))
            .texOffs(1, 91).addBox(-2.4F, -2.75F, -4.15F, 4.8F, 0.35F, 0.6F, new CubeDeformation(0.081F))
            .texOffs(1, 91).addBox(-0.6F, -5.4F, -4.15F, 1.2F, 1.3F, 0.4F, new CubeDeformation(0.084F))
            .texOffs(1, 91).addBox(-3.1F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.087F))
            .texOffs(1, 55).addBox(-2.5F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.09F))
            .texOffs(1, 91).addBox(0.7F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.093F))
            .texOffs(1, 55).addBox(1.3F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.096F))
            .texOffs(1, 199).addBox(-4.2F, -11.4F, -4.1F, 8.4F, 2.6F, 8.2F, new CubeDeformation(0.213F))
            .texOffs(1, 199).addBox(-5.8F, -9.2F, -5.5F, 11.6F, 0.8F, 11F, new CubeDeformation(0.216F)), PartPose.offset(0F, -10.8F, 0.3F));
        head.addOrReplaceChild("r73", CubeListBuilder.create().texOffs(1, 199).addBox(-0.5F, -1.7F, 0F, 1F, 3.4F, 7.4054F, new CubeDeformation(0.219F)), PartPose.offsetAndRotation(-5.8F, -8.8F, -1.3F, 0.027F, 2.2413F, 0F));
        head.addOrReplaceChild("r74", CubeListBuilder.create().texOffs(1, 163).addBox(-0.6F, -0.3F, 0F, 1.2F, 0.6F, 7.4054F, new CubeDeformation(0.222F)), PartPose.offsetAndRotation(-5.8F, -10.5F, -1.3F, 0.027F, 2.2413F, 0F));
        head.addOrReplaceChild("r75", CubeListBuilder.create().texOffs(1, 199).addBox(-0.5F, -1.7F, 0F, 1F, 3.4F, 7.4054F, new CubeDeformation(0.225F)), PartPose.offsetAndRotation(5.8F, -8.8F, -1.3F, 0.027F, -2.2413F, 0F));
        head.addOrReplaceChild("r76", CubeListBuilder.create().texOffs(1, 163).addBox(-0.6F, -0.3F, 0F, 1.2F, 0.6F, 7.4054F, new CubeDeformation(0.228F)), PartPose.offsetAndRotation(5.8F, -10.5F, -1.3F, 0.027F, -2.2413F, 0F));
        head.addOrReplaceChild("r77", CubeListBuilder.create().texOffs(1, 199).addBox(-0.5F, -1.7F, 0F, 1F, 3.4F, 11.2F, new CubeDeformation(0.231F)), PartPose.offsetAndRotation(-5.6F, -8.8F, 3.9F, 0F, 1.5708F, 0F));
        head.addOrReplaceChild("r78", CubeListBuilder.create().texOffs(1, 163).addBox(-0.6F, -0.3F, 0F, 1.2F, 0.6F, 11.2F, new CubeDeformation(0.234F)), PartPose.offsetAndRotation(-5.6F, -10.5F, 3.9F, 0F, 1.5708F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(0.7F, 1.9F, -3.5F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.105F))
            .texOffs(1, 1).addBox(1.3F, -3.3F, -7.8F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.108F))
            .texOffs(1, 163).addBox(1.1F, -2.2F, -8F, 2.6F, 0.8F, 2.6F, new CubeDeformation(0.237F)), PartPose.offset(4.8F, -9.8F, 0.2F));
        left_arm.addOrReplaceChild("r33", CubeListBuilder.create().texOffs(1, 19).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 4.0361F, new CubeDeformation(0.099F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.7328F, 2.4981F, 0F));
        left_arm.addOrReplaceChild("r34", CubeListBuilder.create().texOffs(1, 19).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 6.6219F, new CubeDeformation(0.102F)), PartPose.offsetAndRotation(1.8F, 2.7F, -2.4F, 0.8558F, 3.003F, 0F));
        left_arm.addOrReplaceChild("r61", CubeListBuilder.create().texOffs(1, 145).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 4.0361F, new CubeDeformation(0.183F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.7328F, 2.4981F, 0F));
        left_arm.addOrReplaceChild("r62", CubeListBuilder.create().texOffs(1, 145).addBox(-1.288F, -1.288F, 0F, 2.576F, 2.576F, 4.7678F, new CubeDeformation(0.186F)), PartPose.offsetAndRotation(1.8F, 2.7F, -2.4F, 0.8558F, 3.003F, 0F));
        left_arm.addOrReplaceChild("r63", CubeListBuilder.create().texOffs(1, 163).addBox(-1.512F, -1.512F, 0F, 3.024F, 3.024F, 1.1919F, new CubeDeformation(0.189F)), PartPose.offsetAndRotation(2.16F, -0.3F, -4.98F, 0.8558F, 3.003F, 0F));
        left_arm.addOrReplaceChild("r80", CubeListBuilder.create().texOffs(1, 217).addBox(-0.35F, -1.1F, 0F, 0.7F, 2.2F, 10.2157F, new CubeDeformation(0.24F)), PartPose.offsetAndRotation(2.4F, -2.2F, -6.8F, 1.2218F, 2.9105F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2.7F, 3F, -3.9F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.117F))
            .texOffs(1, 1).addBox(-2.7F, 3.2F, -9.5F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.12F)), PartPose.offset(-4.8F, -9.8F, 0.2F));
        right_arm.addOrReplaceChild("r37", CubeListBuilder.create().texOffs(1, 19).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 4.984F, new CubeDeformation(0.111F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.8671F, -2.6224F, 0F));
        right_arm.addOrReplaceChild("r38", CubeListBuilder.create().texOffs(1, 19).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 5.6143F, new CubeDeformation(0.114F)), PartPose.offsetAndRotation(-1.6F, 3.8F, -2.8F, -0.0713F, 3.1416F, 0F));
        right_arm.addOrReplaceChild("r48", CubeListBuilder.create().texOffs(1, 145).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 4.984F, new CubeDeformation(0.144F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.8671F, -2.6224F, 0F));
        right_arm.addOrReplaceChild("r49", CubeListBuilder.create().texOffs(1, 145).addBox(-1.288F, -1.288F, 0F, 2.576F, 2.576F, 4.0423F, new CubeDeformation(0.147F)), PartPose.offsetAndRotation(-1.6F, 3.8F, -2.8F, -0.0713F, 3.1416F, 0F));
        right_arm.addOrReplaceChild("r50", CubeListBuilder.create().texOffs(1, 163).addBox(-1.512F, -1.512F, 0F, 3.024F, 3.024F, 1.0106F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-1.6F, 4.04F, -6.16F, -0.0713F, 3.1416F, 0F));
        right_arm.addOrReplaceChild("r81", CubeListBuilder.create().texOffs(1, 235).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 1.8439F, new CubeDeformation(0.243F)), PartPose.offsetAndRotation(-1.6F, 4.8F, -9.2F, -0.7086F, 0F, 0F));
        right_arm.addOrReplaceChild("r82", CubeListBuilder.create().texOffs(1, 253).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5.8034F, new CubeDeformation(0.246F)), PartPose.offsetAndRotation(-1.6F, 3.8F, -8.8F, 0.0345F, 3.1416F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0.012F))
            .texOffs(1, 19).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.015F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.018F))
            .texOffs(1, 19).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.021F))
            .texOffs(1, 109).addBox(-1.4F, -0.6F, -1.4F, 2.8F, 3.6F, 2.8F, new CubeDeformation(0.162F))
            .texOffs(1, 145).addBox(2F, -1.2F, -0.8F, 1F, 5.2F, 3.6F, new CubeDeformation(0.171F))
            .texOffs(1, 127).addBox(0.4F, 4F, 2.2F, 1.2F, 2.5F, 0.8F, new CubeDeformation(0.174F))
            .texOffs(1, 127).addBox(1.6F, 4F, 2.2F, 1.2F, 4F, 0.8F, new CubeDeformation(0.177F)), PartPose.offset(2F, 12.6F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0F))
            .texOffs(1, 19).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.003F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.006F))
            .texOffs(1, 19).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.009F))
            .texOffs(1, 109).addBox(-1.4F, -0.6F, -1.4F, 2.8F, 3.6F, 2.8F, new CubeDeformation(0.123F))
            .texOffs(1, 145).addBox(-3F, -1.2F, -0.8F, 1F, 5.2F, 3.6F, new CubeDeformation(0.132F))
            .texOffs(1, 127).addBox(-1.6F, 4F, 2.2F, 1.2F, 2.5F, 0.8F, new CubeDeformation(0.135F))
            .texOffs(1, 127).addBox(-2.8F, 4F, 2.2F, 1.2F, 4F, 0.8F, new CubeDeformation(0.138F))
            .texOffs(1, 145).addBox(-1.5F, -1.2F, 2.35F, 7F, 7F, 0.9F, new CubeDeformation(0.204F)), PartPose.offset(-2F, 12.6F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
