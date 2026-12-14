package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneDeckhandCLayer {
    public static final int TEX_W = 64, TEX_H = 252;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {};
    public static final float[][] FLAME_LEN = {};
    public static final float[] FLAME_WIDTH = {};
    public static final int[] FLAME_STRANDS = {};
    public static final int[] FLAME_SEED = {};

    private BoneDeckhandCLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-3.5F, -2.2F, -1.7F, 7F, 2.2F, 3.4F, new CubeDeformation(0.0202F))
            .texOffs(1, 43).addBox(-0.8F, -11F, -0.3F, 1.6F, 10F, 1.6F, new CubeDeformation(0.0227F))
            .texOffs(1, 22).addBox(-2.9F, -4F, -2F, 5.8F, 1F, 0.8F, new CubeDeformation(0.0253F))
            .texOffs(1, 22).addBox(-2.9F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0278F))
            .texOffs(1, 22).addBox(2.1F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0303F))
            .texOffs(1, 22).addBox(-3.3F, -6.2F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.0328F))
            .texOffs(1, 22).addBox(-3.3F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0354F))
            .texOffs(1, 22).addBox(2.5F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0379F))
            .texOffs(1, 22).addBox(-3.3F, -8.4F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.0404F))
            .texOffs(1, 22).addBox(-3.3F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0429F))
            .texOffs(1, 22).addBox(2.5F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0455F))
            .texOffs(1, 1).addBox(-0.5F, -8.6F, -2.2F, 1F, 5.6F, 0.6F, new CubeDeformation(0.048F))
            .texOffs(1, 64).addBox(-1.3F, -7F, -0.9F, 2.6F, 2.8F, 2F, new CubeDeformation(0.0505F))
            .texOffs(1, 22).addBox(-4.5F, -10.8F, -1.1F, 9F, 1.4F, 2.6F, new CubeDeformation(0.053F))
            .texOffs(1, 148).addBox(-3.35F, -1.6F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1162F))
            .texOffs(1, 148).addBox(0.65F, -1.6F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1338F))
            .texOffs(1, 169).addBox(-3.7F, -2.4F, -1.9F, 7.4F, 1.2F, 3.8F, new CubeDeformation(0.1389F)), PartPose.offset(0F, 12.6F, 0F));
        body.addOrReplaceChild("r61", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9254F, new CubeDeformation(0.154F)), PartPose.offsetAndRotation(-3.6651F, -10.5585F, 1.5011F, -0.7115F, 0.713F, 0F));
        body.addOrReplaceChild("r62", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4742F, new CubeDeformation(0.1566F)), PartPose.offsetAndRotation(-2.7113F, -9.3012F, 2.6042F, -0.8641F, 1.0942F, 0F));
        body.addOrReplaceChild("r63", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.798F, new CubeDeformation(0.1591F)), PartPose.offsetAndRotation(-1.2838F, -7.4196F, 3.3412F, -0.9162F, 1.4183F, 0F));
        body.addOrReplaceChild("r64", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.798F, new CubeDeformation(0.1616F)), PartPose.offsetAndRotation(0.4F, -5.2F, 3.6F, -0.9162F, 1.7233F, 0F));
        body.addOrReplaceChild("r65", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4742F, new CubeDeformation(0.1641F)), PartPose.offsetAndRotation(2.0838F, -2.9804F, 3.3412F, -0.8641F, 2.0474F, 0F));
        body.addOrReplaceChild("r66", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9254F, new CubeDeformation(0.1667F)), PartPose.offsetAndRotation(3.5113F, -1.0988F, 2.6042F, -0.7115F, 2.4286F, 0F));
        body.addOrReplaceChild("r67", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.4142F, new CubeDeformation(0.1692F)), PartPose.offsetAndRotation(4.4651F, 0.1585F, 1.5011F, -0.3175F, 2.8896F, 0F));
        body.addOrReplaceChild("r69", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9254F, new CubeDeformation(0.1742F)), PartPose.offsetAndRotation(4.4651F, 0.1585F, -1.1011F, 0.7115F, -2.4286F, 0F));
        body.addOrReplaceChild("r70", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4742F, new CubeDeformation(0.1768F)), PartPose.offsetAndRotation(3.5113F, -1.0988F, -2.2042F, 0.8641F, -2.0474F, 0F));
        body.addOrReplaceChild("r71", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.798F, new CubeDeformation(0.1793F)), PartPose.offsetAndRotation(2.0838F, -2.9804F, -2.9412F, 0.9162F, -1.7233F, 0F));
        body.addOrReplaceChild("r72", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.798F, new CubeDeformation(0.1818F)), PartPose.offsetAndRotation(0.4F, -5.2F, -3.2F, 0.9162F, -1.4183F, 0F));
        body.addOrReplaceChild("r73", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4742F, new CubeDeformation(0.1843F)), PartPose.offsetAndRotation(-1.2838F, -7.4196F, -2.9412F, 0.8641F, -1.0942F, 0F));
        body.addOrReplaceChild("r74", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9254F, new CubeDeformation(0.1869F)), PartPose.offsetAndRotation(-2.7113F, -9.3012F, -2.2042F, 0.7115F, -0.713F, 0F));
        body.addOrReplaceChild("r75", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.4142F, new CubeDeformation(0.1894F)), PartPose.offsetAndRotation(-3.6651F, -10.5585F, -1.1011F, 0.3175F, -0.2519F, 0F));
        body.addOrReplaceChild("r78", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4985F, new CubeDeformation(0.197F)), PartPose.offsetAndRotation(-2.4413F, -9.4812F, 2.8587F, -0.8528F, 1.052F, 0F));
        body.addOrReplaceChild("r79", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.8006F, new CubeDeformation(0.1995F)), PartPose.offsetAndRotation(-1.0138F, -7.5996F, 3.6738F, -0.9149F, 1.4024F, 0F));
        body.addOrReplaceChild("r80", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.8006F, new CubeDeformation(0.202F)), PartPose.offsetAndRotation(0.67F, -5.38F, 3.96F, -0.9149F, 1.7392F, 0F));
        body.addOrReplaceChild("r81", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4985F, new CubeDeformation(0.2045F)), PartPose.offsetAndRotation(2.3538F, -3.1604F, 3.6738F, -0.8528F, 2.0896F, 0F));
        body.addOrReplaceChild("r82", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9946F, new CubeDeformation(0.2071F)), PartPose.offsetAndRotation(3.7813F, -1.2788F, 2.8587F, -0.682F, 2.478F, 0F));
        body.addOrReplaceChild("r86", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4985F, new CubeDeformation(0.2172F)), PartPose.offsetAndRotation(3.7813F, -1.2788F, -2.4587F, 0.8528F, -2.0896F, 0F));
        body.addOrReplaceChild("r87", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.8006F, new CubeDeformation(0.2197F)), PartPose.offsetAndRotation(2.3538F, -3.1604F, -3.2738F, 0.9149F, -1.7392F, 0F));
        body.addOrReplaceChild("r88", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.8006F, new CubeDeformation(0.2222F)), PartPose.offsetAndRotation(0.67F, -5.38F, -3.56F, 0.9149F, -1.4024F, 0F));
        body.addOrReplaceChild("r89", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 2.4985F, new CubeDeformation(0.2247F)), PartPose.offsetAndRotation(-1.0138F, -7.5996F, -3.2738F, 0.8528F, -1.052F, 0F));
        body.addOrReplaceChild("r90", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9946F, new CubeDeformation(0.2273F)), PartPose.offsetAndRotation(-2.4413F, -9.4812F, -2.4587F, 0.682F, -0.6636F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 43).addBox(-0.8F, -1.6F, -0.7F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.0556F))
            .texOffs(1, 22).addBox(-4F, -9.2F, -3.8F, 8F, 6F, 7.6F, new CubeDeformation(0.0581F))
            .texOffs(1, 1).addBox(-3.6F, -4.4F, -4.1F, 7.2F, 1.2F, 0.4F, new CubeDeformation(0.0606F))
            .texOffs(1, 1).addBox(-3.1F, -3F, -3.7F, 6.2F, 1.8F, 6.4F, new CubeDeformation(0.0631F))
            .texOffs(1, 85).addBox(-2.4F, -3.6F, -4.1F, 4.8F, 0.9F, 0.6F, new CubeDeformation(0.0657F))
            .texOffs(1, 106).addBox(-2.4F, -2.75F, -4.15F, 4.8F, 0.35F, 0.6F, new CubeDeformation(0.0682F))
            .texOffs(1, 106).addBox(-0.6F, -5.4F, -4.15F, 1.2F, 1.3F, 0.4F, new CubeDeformation(0.0707F))
            .texOffs(1, 106).addBox(-3.1F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.0732F))
            .texOffs(1, 64).addBox(-2.5F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.0758F))
            .texOffs(1, 106).addBox(0.7F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.0783F))
            .texOffs(1, 64).addBox(1.3F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.0808F))
            .texOffs(1, 1).addBox(-6.9F, -7.8F, -3F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.101F))
            .texOffs(1, 190).addBox(-4.3F, -9.8F, -3.8F, 8.6F, 3F, 8.2F, new CubeDeformation(0.1414F))
            .texOffs(1, 190).addBox(-3.9F, -9.6F, -3.2F, 7.8F, 1F, 7.4F, new CubeDeformation(0.1439F))
            .texOffs(1, 211).addBox(-3.5F, -7.4F, 3.7F, 7F, 4F, 0.6F, new CubeDeformation(0.1465F))
            .texOffs(1, 211).addBox(3.8F, -8F, 0.9F, 1.2F, 1.6F, 1.6F, new CubeDeformation(0.149F)), PartPose.offset(0F, -10.8F, 0.3F));
        head.addOrReplaceChild("r60", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.4142F, new CubeDeformation(0.1515F)), PartPose.offsetAndRotation(-4F, -0.2F, -0.1F, -0.3175F, 0.2519F, 0F));
        head.addOrReplaceChild("r76", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.5419F, new CubeDeformation(0.1919F)), PartPose.offsetAndRotation(-3.73F, -0.38F, -0.1F, -0.2904F, 0.2287F, 0F));
        head.addOrReplaceChild("r77", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9946F, new CubeDeformation(0.1944F)), PartPose.offsetAndRotation(-3.3951F, 0.0615F, 1.3389F, -0.682F, 0.6636F, 0F));
        head.addOrReplaceChild("r91", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.5419F, new CubeDeformation(0.2298F)), PartPose.offsetAndRotation(-3.3951F, 0.0615F, -1.5389F, 0.2904F, -0.2287F, 0F));
        head.addOrReplaceChild("r92", CubeListBuilder.create().texOffs(1, 169).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 17.0003F, new CubeDeformation(0.2323F)), PartPose.offsetAndRotation(-5.8F, -14.8F, -1.9F, -1.5649F, 3.1416F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(0.7F, 4F, -1.1F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.0884F))
            .texOffs(1, 1).addBox(0.5F, 8.8F, -2.7F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.0909F)), PartPose.offset(4.8F, -9.8F, 0.2F));
        left_arm.addOrReplaceChild("r33", CubeListBuilder.create().texOffs(1, 22).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 5.1264F, new CubeDeformation(0.0833F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.212F, 1.5708F, 0F));
        left_arm.addOrReplaceChild("r34", CubeListBuilder.create().texOffs(1, 22).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 5.2536F, new CubeDeformation(0.0859F)), PartPose.offsetAndRotation(1.8F, 4.8F, 0F, -1.2588F, -3.0172F, 0F));
        left_arm.addOrReplaceChild("r83", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.5419F, new CubeDeformation(0.2096F)), PartPose.offsetAndRotation(-0.0649F, 9.7785F, 1.4389F, -0.2904F, 2.9129F, 0F));
        left_arm.addOrReplaceChild("r85", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.9946F, new CubeDeformation(0.2146F)), PartPose.offsetAndRotation(-0.0649F, 9.7785F, -1.4389F, 0.682F, -2.478F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2.7F, -4.2F, -2.1F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.0985F)), PartPose.offset(-4.8F, -9.8F, 0.2F));
        right_arm.addOrReplaceChild("r37", CubeListBuilder.create().texOffs(1, 22).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 3.8884F, new CubeDeformation(0.0934F)), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0642F, -2.1294F, 0F));
        right_arm.addOrReplaceChild("r38", CubeListBuilder.create().texOffs(1, 22).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.5122F, new CubeDeformation(0.096F)), PartPose.offsetAndRotation(-1.6F, -3.4F, -1F, 1.3473F, 2.4981F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0.0101F))
            .texOffs(1, 22).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.0126F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.0152F))
            .texOffs(1, 22).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.0177F))
            .texOffs(1, 127).addBox(-1.35F, 5.4F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1212F))
            .texOffs(1, 148).addBox(-1.35F, 4F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1237F))
            .texOffs(1, 127).addBox(-1.35F, 2.6F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1263F))
            .texOffs(1, 148).addBox(-1.35F, 1.2F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1288F))
            .texOffs(1, 127).addBox(-1.35F, -0.2F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1313F))
            .texOffs(1, 127).addBox(0.1F, 6.8F, -1.4F, 1F, 1F, 0.6F, new CubeDeformation(0.1364F))
            .texOffs(1, 232).addBox(4.1F, 6.2F, -2.5F, 1F, 3.6F, 1F, new CubeDeformation(0.2374F)), PartPose.offset(2F, 12.6F, 0F));
        left_leg.addOrReplaceChild("r68", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.4142F, new CubeDeformation(0.1717F)), PartPose.offsetAndRotation(2.8F, 0.6F, 0.2F, 0.3175F, -2.8896F, 0F));
        left_leg.addOrReplaceChild("r84", CubeListBuilder.create().texOffs(1, 169).addBox(-0.6F, -0.6F, 0F, 1.2F, 1.2F, 1.5419F, new CubeDeformation(0.2121F)), PartPose.offsetAndRotation(3.07F, 0.42F, 0.2F, 0.2904F, -2.9129F, 0F));
        left_leg.addOrReplaceChild("r93", CubeListBuilder.create().texOffs(1, 169).addBox(-0.35F, -0.35F, 0F, 0.7F, 0.7F, 5.4369F, new CubeDeformation(0.2348F)), PartPose.offsetAndRotation(4.4F, 1F, -1.4F, -1.4542F, 2.8198F, 0F));
        left_leg.addOrReplaceChild("r95", CubeListBuilder.create().texOffs(1, 232).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 2.9732F, new CubeDeformation(0.2399F)), PartPose.offsetAndRotation(4.6F, 9.8F, -2F, 0.7378F, 1.5708F, 0F));
        left_leg.addOrReplaceChild("r96", CubeListBuilder.create().texOffs(1, 232).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 2.9732F, new CubeDeformation(0.2424F)), PartPose.offsetAndRotation(4.6F, 9.8F, -2F, 0.7378F, -1.5708F, 0F));
        left_leg.addOrReplaceChild("r97", CubeListBuilder.create().texOffs(1, 232).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 3.1241F, new CubeDeformation(0.2449F)), PartPose.offsetAndRotation(4.6F, 9.8F, -2F, 0.6947F, 3.1416F, 0F));
        left_leg.addOrReplaceChild("r98", CubeListBuilder.create().texOffs(1, 232).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 3.1241F, new CubeDeformation(0.2475F)), PartPose.offsetAndRotation(4.6F, 9.8F, -2F, 0.6947F, 0F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0F))
            .texOffs(1, 22).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.0025F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.0051F))
            .texOffs(1, 22).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.0076F))
            .texOffs(1, 127).addBox(-1.35F, 5.4F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1035F))
            .texOffs(1, 148).addBox(-1.35F, 4F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1061F))
            .texOffs(1, 127).addBox(-1.35F, 2.6F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1086F))
            .texOffs(1, 148).addBox(-1.35F, 1.2F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1111F))
            .texOffs(1, 127).addBox(-1.35F, -0.2F, -1.35F, 2.7F, 1.4F, 2.7F, new CubeDeformation(0.1136F))
            .texOffs(1, 127).addBox(-1.1F, 6.8F, -1.4F, 1F, 1F, 0.6F, new CubeDeformation(0.1187F)), PartPose.offset(-2F, 12.6F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
