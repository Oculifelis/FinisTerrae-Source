package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneDeckhandDLayer {
    public static final int TEX_W = 128, TEX_H = 748;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {};
    public static final float[][] FLAME_LEN = {};
    public static final float[] FLAME_WIDTH = {};
    public static final int[] FLAME_STRANDS = {};
    public static final int[] FLAME_SEED = {};

    private BoneDeckhandDLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 177).addBox(-3.5F, -2.2F, -1.7F, 7F, 2.2F, 3.4F, new CubeDeformation(0.024F))
            .texOffs(1, 221).addBox(-0.8F, -11F, -0.3F, 1.6F, 10F, 1.6F, new CubeDeformation(0.027F))
            .texOffs(1, 133).addBox(-2.9F, -4F, -2F, 5.8F, 1F, 0.8F, new CubeDeformation(0.03F))
            .texOffs(1, 133).addBox(-2.9F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.033F))
            .texOffs(1, 133).addBox(2.1F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.036F))
            .texOffs(1, 133).addBox(-3.3F, -6.2F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.039F))
            .texOffs(1, 133).addBox(-3.3F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.042F))
            .texOffs(1, 133).addBox(2.5F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.045F))
            .texOffs(1, 133).addBox(-3.3F, -8.4F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.048F))
            .texOffs(1, 133).addBox(-3.3F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.051F))
            .texOffs(1, 133).addBox(2.5F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.054F))
            .texOffs(1, 177).addBox(-0.5F, -8.6F, -2.2F, 1F, 5.6F, 0.6F, new CubeDeformation(0.057F))
            .texOffs(1, 265).addBox(-1.3F, -7F, -0.9F, 2.6F, 2.8F, 2F, new CubeDeformation(0.06F))
            .texOffs(1, 133).addBox(-4.5F, -10.8F, -1.1F, 9F, 1.4F, 2.6F, new CubeDeformation(0.063F))
            .texOffs(1, 397).addBox(-4.4F, -7F, -2.1F, 8.8F, 8.4F, 4.8F, new CubeDeformation(0.123F))
            .texOffs(1, 397).addBox(-4.4F, -10F, 2F, 8.8F, 3F, 0.8F, new CubeDeformation(0.126F))
            .texOffs(1, 397).addBox(-4.4F, -10F, -2.1F, 2.2F, 3F, 4.8F, new CubeDeformation(0.129F))
            .texOffs(1, 485).addBox(-2.15F, -0.9F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.135F))
            .texOffs(1, 485).addBox(-2.15F, -3.3F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.138F))
            .texOffs(1, 485).addBox(-2.15F, -5.7F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.141F))
            .texOffs(1, 397).addBox(2.2F, -10F, -2.1F, 2.2F, 3F, 4.8F, new CubeDeformation(0.153F))
            .texOffs(1, 485).addBox(1.25F, -0.9F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.159F))
            .texOffs(1, 485).addBox(1.25F, -3.3F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.162F))
            .texOffs(1, 485).addBox(1.25F, -5.7F, -2.45F, 0.9F, 0.9F, 0.4F, new CubeDeformation(0.165F)), PartPose.offset(0F, 12.6F, 0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create().texOffs(1, 441).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 3.629F, new CubeDeformation(0.132F)), PartPose.offsetAndRotation(-1F, -7F, -2.3F, 0.8813F, -1.2627F, 0F));
        body.addOrReplaceChild("r52", CubeListBuilder.create().texOffs(1, 441).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 3.629F, new CubeDeformation(0.156F)), PartPose.offsetAndRotation(1F, -7F, -2.3F, 0.8813F, 1.2627F, 0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create().texOffs(1, 705).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 4.6141F, new CubeDeformation(0.201F)), PartPose.offsetAndRotation(-2F, -10F, -2F, -0.7664F, 1.845F, 0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create().texOffs(1, 705).addBox(-0.45F, -0.45F, 0F, 0.9F, 0.9F, 1.6155F, new CubeDeformation(0.204F)), PartPose.offsetAndRotation(1.2F, -6.8F, -2.9F, -0.5181F, 1.6421F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 221).addBox(-0.8F, -1.6F, -0.7F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.066F))
            .texOffs(1, 133).addBox(-4F, -9.2F, -3.8F, 8F, 6F, 7.6F, new CubeDeformation(0.069F))
            .texOffs(1, 177).addBox(-3.6F, -4.4F, -4.1F, 7.2F, 1.2F, 0.4F, new CubeDeformation(0.072F))
            .texOffs(1, 177).addBox(-3.1F, -3F, -3.7F, 6.2F, 1.8F, 6.4F, new CubeDeformation(0.075F))
            .texOffs(1, 309).addBox(-2.4F, -3.6F, -4.1F, 4.8F, 0.9F, 0.6F, new CubeDeformation(0.078F))
            .texOffs(1, 353).addBox(-2.4F, -2.75F, -4.15F, 4.8F, 0.35F, 0.6F, new CubeDeformation(0.081F))
            .texOffs(1, 353).addBox(-0.6F, -5.4F, -4.15F, 1.2F, 1.3F, 0.4F, new CubeDeformation(0.084F))
            .texOffs(1, 353).addBox(-3.1F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.087F))
            .texOffs(1, 265).addBox(-2.5F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.09F))
            .texOffs(1, 353).addBox(0.7F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.093F))
            .texOffs(1, 265).addBox(1.3F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.096F))
            .texOffs(1, 617).addBox(-4.4F, -10.4F, -4.3F, 8.8F, 2.2F, 8.6F, new CubeDeformation(0.189F))
            .texOffs(1, 617).addBox(-4F, -11F, -3.9F, 8F, 0.8F, 7.8F, new CubeDeformation(0.192F))
            .texOffs(1, 661).addBox(-4F, -8.8F, -6.8F, 8F, 0.6F, 2.6F, new CubeDeformation(0.195F))
            .texOffs(1, 485).addBox(-4.45F, -9F, -4.85F, 8.9F, 0.6F, 0.3F, new CubeDeformation(0.198F))
            .texOffs(1, 89).addBox(-7.6F, -18.4F, -3.5F, 1.6F, 1F, 1.6F, new CubeDeformation(0.216F)), PartPose.offset(0F, -10.8F, 0.3F));
        head.addOrReplaceChild("r70", CubeListBuilder.create().texOffs(1, 89).addBox(-0.8F, -0.3F, 0F, 1.6F, 0.6F, 4.6F, new CubeDeformation(0.21F)), PartPose.offsetAndRotation(-6.8F, -17.8F, -2.7F, 1.5708F, 0F, 0F));
        head.addOrReplaceChild("r71", CubeListBuilder.create().texOffs(1, 89).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 2.5612F, new CubeDeformation(0.213F)), PartPose.offsetAndRotation(-6.8F, -18.4F, -2.7F, 0.6747F, 0F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 177).addBox(1.1F, 3.8F, -0.3F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.105F))
            .texOffs(1, 177).addBox(-1.1F, 7.4F, -2.5F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.108F)), PartPose.offset(4.8F, -9.8F, 0.2F));
        left_arm.addOrReplaceChild("r33", CubeListBuilder.create().texOffs(1, 133).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 5.1614F, new CubeDeformation(0.099F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.1001F, 1.222F, 0F));
        left_arm.addOrReplaceChild("r34", CubeListBuilder.create().texOffs(1, 133).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.9112F, new CubeDeformation(0.102F)), PartPose.offsetAndRotation(2.2F, 4.6F, 0.8F, -0.8847F, -2.3562F, 0F));
        left_arm.addOrReplaceChild("r56", CubeListBuilder.create().texOffs(1, 397).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 5.1614F, new CubeDeformation(0.168F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.1001F, 1.222F, 0F));
        left_arm.addOrReplaceChild("r57", CubeListBuilder.create().texOffs(1, 397).addBox(-1.38F, -1.38F, 0F, 2.76F, 2.76F, 3.5361F, new CubeDeformation(0.171F)), PartPose.offsetAndRotation(2.2F, 4.6F, 0.8F, -0.8847F, -2.3562F, 0F));
        left_arm.addOrReplaceChild("r58", CubeListBuilder.create().texOffs(1, 441).addBox(-1.62F, -1.62F, 0F, 3.24F, 3.24F, 0.884F, new CubeDeformation(0.174F)), PartPose.offsetAndRotation(0.88F, 6.88F, -0.52F, -0.8847F, -2.3562F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 177).addBox(-2.9F, 3F, -0.9F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.117F))
            .texOffs(1, 177).addBox(-3.1F, 5.2F, -3.7F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.12F)), PartPose.offset(-4.8F, -9.8F, 0.2F));
        right_arm.addOrReplaceChild("r37", CubeListBuilder.create().texOffs(1, 133).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 4.2095F, new CubeDeformation(0.111F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.126F, -1.4601F, 0F));
        right_arm.addOrReplaceChild("r38", CubeListBuilder.create().texOffs(1, 133).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 3.6932F, new CubeDeformation(0.114F)), PartPose.offsetAndRotation(-1.8F, 3.8F, 0.2F, -0.7074F, -3.0703F, 0F));
        right_arm.addOrReplaceChild("r48", CubeListBuilder.create().texOffs(1, 397).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4.2095F, new CubeDeformation(0.144F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.126F, -1.4601F, 0F));
        right_arm.addOrReplaceChild("r49", CubeListBuilder.create().texOffs(1, 397).addBox(-1.38F, -1.38F, 0F, 2.76F, 2.76F, 2.6591F, new CubeDeformation(0.147F)), PartPose.offsetAndRotation(-1.8F, 3.8F, 0.2F, -0.7074F, -3.0703F, 0F));
        right_arm.addOrReplaceChild("r50", CubeListBuilder.create().texOffs(1, 441).addBox(-1.62F, -1.62F, 0F, 3.24F, 3.24F, 0.6648F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(-1.92F, 5.24F, -1.48F, -0.7074F, -3.0703F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 177).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0.012F))
            .texOffs(1, 133).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.015F))
            .texOffs(1, 177).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.018F))
            .texOffs(1, 133).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.021F))
            .texOffs(1, 529).addBox(-1.4F, 1.2F, -1.4F, 2.8F, 3F, 2.8F, new CubeDeformation(0.18F))
            .texOffs(1, 573).addBox(-1.5F, 8.8F, -2.1F, 3F, 2.6F, 3.4F, new CubeDeformation(0.186F)), PartPose.offset(2F, 12.6F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-0.7F, 4.8F, -0.7F, 1.4F, 6.6F, 1.4F, new CubeDeformation(0F))
            .texOffs(1, 45).addBox(-1.2F, 4.4F, -1.2F, 2.4F, 1.2F, 2.4F, new CubeDeformation(0.003F))
            .texOffs(1, 89).addBox(-1.1F, 3.4F, -1.1F, 2.2F, 1F, 2.2F, new CubeDeformation(0.006F))
            .texOffs(1, 133).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.009F))
            .texOffs(1, 441).addBox(-2.5F, 0.8F, -2.2F, 9F, 1F, 5F, new CubeDeformation(0.177F))
            .texOffs(1, 529).addBox(-1.4F, 1.2F, -1.4F, 2.8F, 2.2F, 2.8F, new CubeDeformation(0.183F)), PartPose.offset(-2F, 12.6F, 0F));
        right_leg.addOrReplaceChild("r69", CubeListBuilder.create().texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 40F, new CubeDeformation(0.207F)), PartPose.offsetAndRotation(-4.8F, 11.4F, -2.4F, 1.5708F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
