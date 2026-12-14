package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneDeckhandBLayer {
    public static final int TEX_W = 64, TEX_H = 289;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {};
    public static final float[][] FLAME_LEN = {};
    public static final float[] FLAME_WIDTH = {};
    public static final int[] FLAME_STRANDS = {};
    public static final int[] FLAME_SEED = {};

    private BoneDeckhandBLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-3.5F, -2.2F, -1.7F, 7F, 2.2F, 3.4F, new CubeDeformation(0.024F))
            .texOffs(1, 35).addBox(-0.8F, -11F, -0.3F, 1.6F, 10F, 1.6F, new CubeDeformation(0.027F))
            .texOffs(1, 18).addBox(-2.9F, -4F, -2F, 5.8F, 1F, 0.8F, new CubeDeformation(0.03F))
            .texOffs(1, 18).addBox(-2.9F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.033F))
            .texOffs(1, 18).addBox(2.1F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.036F))
            .texOffs(1, 18).addBox(-3.3F, -6.2F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.039F))
            .texOffs(1, 18).addBox(-3.3F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.042F))
            .texOffs(1, 18).addBox(2.5F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.045F))
            .texOffs(1, 18).addBox(-3.3F, -8.4F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.048F))
            .texOffs(1, 18).addBox(-3.3F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.051F))
            .texOffs(1, 18).addBox(2.5F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.054F))
            .texOffs(1, 1).addBox(-0.5F, -8.6F, -2.2F, 1F, 5.6F, 0.6F, new CubeDeformation(0.057F))
            .texOffs(1, 52).addBox(-1.3F, -7F, -0.9F, 2.6F, 2.8F, 2F, new CubeDeformation(0.06F))
            .texOffs(1, 18).addBox(-4.5F, -10.8F, -1.1F, 9F, 1.4F, 2.6F, new CubeDeformation(0.063F))
            .texOffs(1, 1).addBox(-3.7F, -5.2F, -9.1F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.12F))
            .texOffs(1, 103).addBox(-2.3F, -8.2F, -2.8F, 4.6F, 4.6F, 0.8F, new CubeDeformation(0.126F))
            .texOffs(1, 120).addBox(-3.7F, -2F, -1.9F, 7.4F, 1F, 3.8F, new CubeDeformation(0.138F))
            .texOffs(1, 256).addBox(0.4F, -3.4F, -7F, 1.6F, 0.8F, 1.6F, new CubeDeformation(0.183F)), PartPose.offset(0F, 12.6F, 0F));
        body.addOrReplaceChild("r44", CubeListBuilder.create().texOffs(1, 120).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 4.0112F, new CubeDeformation(0.132F)), PartPose.offsetAndRotation(-2.1F, -8F, -2.4F, 0.5805F, -0.4636F, 0F));
        body.addOrReplaceChild("r45", CubeListBuilder.create().texOffs(1, 120).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 4.0112F, new CubeDeformation(0.135F)), PartPose.offsetAndRotation(2.1F, -8F, -2.4F, 0.5805F, 0.4636F, 0F));
        body.addOrReplaceChild("r47", CubeListBuilder.create().texOffs(1, 120).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 4.0262F, new CubeDeformation(0.141F)), PartPose.offsetAndRotation(0F, -1.5F, 2F, -1.3198F, 0.9273F, 0F));
        body.addOrReplaceChild("r59", CubeListBuilder.create().texOffs(1, 239).addBox(-0.65F, -0.65F, 0F, 1.3F, 1.3F, 9.8874F, new CubeDeformation(0.177F)), PartPose.offsetAndRotation(2.6F, -3.2F, -4.4F, 0.2037F, -2.4733F, 0F));
        body.addOrReplaceChild("r60", CubeListBuilder.create().texOffs(1, 239).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 1.6882F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-3.4F, -5.2F, -12F, 0.1187F, -2.8387F, 0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create().texOffs(1, 120).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 12.4595F, new CubeDeformation(0.186F)), PartPose.offsetAndRotation(4.2F, -10F, -2.4F, -0.8307F, -1.5946F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 35).addBox(-0.8F, -1.6F, -0.7F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.066F))
            .texOffs(1, 18).addBox(-4F, -9.2F, -3.8F, 8F, 6F, 7.6F, new CubeDeformation(0.069F))
            .texOffs(1, 1).addBox(-3.6F, -4.4F, -4.1F, 7.2F, 1.2F, 0.4F, new CubeDeformation(0.072F))
            .texOffs(1, 1).addBox(-3.1F, -3F, -3.7F, 6.2F, 1.8F, 6.4F, new CubeDeformation(0.075F))
            .texOffs(1, 69).addBox(-2.4F, -3.6F, -4.1F, 4.8F, 0.9F, 0.6F, new CubeDeformation(0.078F))
            .texOffs(1, 86).addBox(-2.4F, -2.75F, -4.15F, 4.8F, 0.35F, 0.6F, new CubeDeformation(0.081F))
            .texOffs(1, 86).addBox(-0.6F, -5.4F, -4.15F, 1.2F, 1.3F, 0.4F, new CubeDeformation(0.084F))
            .texOffs(1, 86).addBox(-3.1F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.087F))
            .texOffs(1, 52).addBox(-2.5F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.09F))
            .texOffs(1, 86).addBox(0.7F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.093F))
            .texOffs(1, 52).addBox(1.3F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.096F))
            .texOffs(1, 188).addBox(-4.3F, -10F, -4.1F, 8.6F, 2.8F, 8.2F, new CubeDeformation(0.162F))
            .texOffs(1, 188).addBox(-4F, -9.8F, -3.6F, 8F, 1F, 7.6F, new CubeDeformation(0.165F)), PartPose.offset(0F, -10.8F, 0.3F));
        head.addOrReplaceChild("r56", CubeListBuilder.create().texOffs(1, 188).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 4.0988F, new CubeDeformation(0.168F)), PartPose.offsetAndRotation(0F, -7.4F, 4.1F, -0.8958F, 0.6747F, 0F));
        head.addOrReplaceChild("r57", CubeListBuilder.create().texOffs(1, 205).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 4.2426F, new CubeDeformation(0.171F)), PartPose.offsetAndRotation(0F, -7.4F, 4.1F, -1.1099F, -0.5586F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(0.3F, 4.4F, -0.9F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.105F))
            .texOffs(1, 1).addBox(-1.3F, 6.8F, -4.5F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.108F)), PartPose.offset(4.8F, -9.8F, 0.2F));
        left_arm.addOrReplaceChild("r33", CubeListBuilder.create().texOffs(1, 18).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 5.3889F, new CubeDeformation(0.099F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.3053F, 1.4289F, 0F));
        left_arm.addOrReplaceChild("r34", CubeListBuilder.create().texOffs(1, 18).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.7202F, new CubeDeformation(0.102F)), PartPose.offsetAndRotation(1.4F, 5.2F, 0.2F, -0.5834F, -2.7234F, 0F));
        left_arm.addOrReplaceChild("r53", CubeListBuilder.create().texOffs(1, 171).addBox(-1.2F, -1.2F, 0F, 2.4F, 2.4F, 5.3889F, new CubeDeformation(0.159F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.3053F, 1.4289F, 0F));
        left_arm.addOrReplaceChild("r58", CubeListBuilder.create().texOffs(1, 222).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 6.8993F, new CubeDeformation(0.174F)), PartPose.offsetAndRotation(0.4F, 8.8F, 1.4F, 0.3245F, -2.7327F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2.3F, 3.6F, -4.1F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.117F))
            .texOffs(1, 256).addBox(-0.8F, 8.4F, -3.6F, 2F, 0.8F, 2F, new CubeDeformation(0.192F)), PartPose.offset(-4.8F, -9.8F, 0.2F));
        right_arm.addOrReplaceChild("r37", CubeListBuilder.create().texOffs(1, 18).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 5.4589F, new CubeDeformation(0.111F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.9374F, -2.7611F, 0F));
        right_arm.addOrReplaceChild("r38", CubeListBuilder.create().texOffs(1, 18).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 6.3277F, new CubeDeformation(0.114F)), PartPose.offsetAndRotation(-1.2F, 4.4F, -3F, -0.1908F, 2.5625F, 0F));
        right_arm.addOrReplaceChild("r50", CubeListBuilder.create().texOffs(1, 171).addBox(-1.2F, -1.2F, 0F, 2.4F, 2.4F, 5.4589F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(0F, 0F, 0F, -0.9374F, -2.7611F, 0F));
        right_arm.addOrReplaceChild("r63", CubeListBuilder.create().texOffs(1, 273).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 4.0939F, new CubeDeformation(0.189F)), PartPose.offsetAndRotation(0.2F, 8.8F, -2.6F, -0.98F, -0.661F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0.012F))
            .texOffs(1, 18).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.015F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.018F))
            .texOffs(1, 18).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.021F))
            .texOffs(1, 137).addBox(-1.3F, -0.6F, -1.3F, 2.6F, 3.4F, 2.6F, new CubeDeformation(0.153F))
            .texOffs(1, 154).addBox(-1.5F, 8.4F, -2.1F, 3F, 3F, 3.4F, new CubeDeformation(0.156F)), PartPose.offset(2F, 12.6F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0F))
            .texOffs(1, 18).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.003F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.006F))
            .texOffs(1, 18).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.009F))
            .texOffs(1, 103).addBox(-1.6F, -3.6F, -2.7F, 7.2F, 8.6F, 0.8F, new CubeDeformation(0.123F))
            .texOffs(1, 120).addBox(0.4F, 0F, -3F, 3.2F, 2.4F, 0.4F, new CubeDeformation(0.129F))
            .texOffs(1, 137).addBox(-1.3F, -0.6F, -1.3F, 2.6F, 3.4F, 2.6F, new CubeDeformation(0.144F))
            .texOffs(1, 154).addBox(-1.5F, 8.4F, -2.1F, 3F, 3F, 3.4F, new CubeDeformation(0.147F)), PartPose.offset(-2F, 12.6F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
