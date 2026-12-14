package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class PaleWraithCaptainLayer {
    public static final int TEX_W = 128, TEX_H = 364;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {"body"};
    public static final float[][] FLAME_LEN = {{8.0623F, 7.6158F, 7.1063F, 5.8523F, 5.1235F}};
    public static final float[] FLAME_WIDTH = {18F};
    public static final int[] FLAME_STRANDS = {3};
    public static final int[] FLAME_SEED = {4};

    private PaleWraithCaptainLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-7.5F, -21F, -4.5F, 15F, 8F, 9F, new CubeDeformation(0F))
            .texOffs(1, 1).addBox(-8F, -13F, -4.5F, 16F, 13F, 9.6F, new CubeDeformation(0.0026F))
            .texOffs(1, 27).addBox(-8.2F, -1.2F, -4.7F, 16.4F, 1.2F, 10F, new CubeDeformation(0.0052F))
            .texOffs(1, 53).addBox(-8.08F, 0F, -5.3F, 2.16F, 3.85F, 1.2F, new CubeDeformation(0.0077F))
            .texOffs(1, 79).addBox(-7.72F, 3.85F, -5.4F, 1.44F, 3.15F, 1F, new CubeDeformation(0.0103F))
            .texOffs(1, 53).addBox(-5.68F, 0F, -5.3F, 2.16F, 6.05F, 1.2F, new CubeDeformation(0.0129F))
            .texOffs(1, 79).addBox(-5.32F, 6.05F, -5.4F, 1.44F, 4.95F, 1F, new CubeDeformation(0.0155F))
            .texOffs(1, 53).addBox(-3.28F, 0F, -5.3F, 2.16F, 2.75F, 1.2F, new CubeDeformation(0.018F))
            .texOffs(1, 79).addBox(-2.92F, 2.75F, -5.4F, 1.44F, 2.25F, 1F, new CubeDeformation(0.0206F))
            .texOffs(1, 53).addBox(-0.88F, 0F, -5.3F, 2.16F, 4.95F, 1.2F, new CubeDeformation(0.0232F))
            .texOffs(1, 79).addBox(-0.52F, 4.95F, -5.4F, 1.44F, 4.05F, 1F, new CubeDeformation(0.0258F))
            .texOffs(1, 53).addBox(1.52F, 0F, -5.3F, 2.16F, 7.15F, 1.2F, new CubeDeformation(0.0284F))
            .texOffs(1, 79).addBox(1.88F, 7.15F, -5.4F, 1.44F, 5.85F, 1F, new CubeDeformation(0.0309F))
            .texOffs(1, 53).addBox(3.92F, 0F, -5.3F, 2.16F, 3.3F, 1.2F, new CubeDeformation(0.0335F))
            .texOffs(1, 79).addBox(4.28F, 3.3F, -5.4F, 1.44F, 2.7F, 1F, new CubeDeformation(0.0361F))
            .texOffs(1, 53).addBox(6.32F, 0F, -5.3F, 2.16F, 5.5F, 1.2F, new CubeDeformation(0.0387F))
            .texOffs(1, 79).addBox(6.68F, 5.5F, -5.4F, 1.44F, 4.5F, 1F, new CubeDeformation(0.0412F))
            .texOffs(1, 53).addBox(7.12F, 0F, -4.1F, 2.16F, 4.4F, 1.2F, new CubeDeformation(0.0438F))
            .texOffs(1, 79).addBox(7.48F, 4.4F, -4.152F, 1.44F, 3.6F, 1F, new CubeDeformation(0.0464F))
            .texOffs(1, 53).addBox(7.12F, 0F, -1.7F, 2.16F, 3.85F, 1.2F, new CubeDeformation(0.049F))
            .texOffs(1, 79).addBox(7.48F, 3.85F, -1.656F, 1.44F, 3.15F, 1F, new CubeDeformation(0.0515F))
            .texOffs(1, 53).addBox(7.12F, 0F, 0.7F, 2.16F, 6.05F, 1.2F, new CubeDeformation(0.0541F))
            .texOffs(1, 79).addBox(7.48F, 6.05F, 0.84F, 1.44F, 4.95F, 1F, new CubeDeformation(0.0567F))
            .texOffs(1, 53).addBox(7.12F, 0F, 3.1F, 2.16F, 2.75F, 1.2F, new CubeDeformation(0.0593F))
            .texOffs(1, 79).addBox(7.48F, 2.75F, 3.336F, 1.44F, 2.25F, 1F, new CubeDeformation(0.0619F))
            .texOffs(1, 53).addBox(6.32F, 0F, 4.7F, 2.16F, 4.95F, 1.2F, new CubeDeformation(0.0644F))
            .texOffs(1, 79).addBox(6.68F, 4.95F, 5F, 1.44F, 4.05F, 1F, new CubeDeformation(0.067F))
            .texOffs(1, 53).addBox(3.92F, 0F, 4.7F, 2.16F, 7.15F, 1.2F, new CubeDeformation(0.0696F))
            .texOffs(1, 79).addBox(4.28F, 7.15F, 5F, 1.44F, 5.85F, 1F, new CubeDeformation(0.0722F))
            .texOffs(1, 53).addBox(1.52F, 0F, 4.7F, 2.16F, 3.3F, 1.2F, new CubeDeformation(0.0747F))
            .texOffs(1, 79).addBox(1.88F, 3.3F, 5F, 1.44F, 2.7F, 1F, new CubeDeformation(0.0773F))
            .texOffs(1, 53).addBox(-0.88F, 0F, 4.7F, 2.16F, 5.5F, 1.2F, new CubeDeformation(0.0799F))
            .texOffs(1, 79).addBox(-0.52F, 5.5F, 5F, 1.44F, 4.5F, 1F, new CubeDeformation(0.0825F))
            .texOffs(1, 53).addBox(-3.28F, 0F, 4.7F, 2.16F, 4.4F, 1.2F, new CubeDeformation(0.0851F))
            .texOffs(1, 79).addBox(-2.92F, 4.4F, 5F, 1.44F, 3.6F, 1F, new CubeDeformation(0.0876F))
            .texOffs(1, 53).addBox(-5.68F, 0F, 4.7F, 2.16F, 3.85F, 1.2F, new CubeDeformation(0.0902F))
            .texOffs(1, 79).addBox(-5.32F, 3.85F, 5F, 1.44F, 3.15F, 1F, new CubeDeformation(0.0928F))
            .texOffs(1, 53).addBox(-8.08F, 0F, 4.7F, 2.16F, 6.05F, 1.2F, new CubeDeformation(0.0954F))
            .texOffs(1, 79).addBox(-7.72F, 6.05F, 5F, 1.44F, 4.95F, 1F, new CubeDeformation(0.0979F))
            .texOffs(1, 53).addBox(-9.28F, 0F, 3.1F, 2.16F, 2.75F, 1.2F, new CubeDeformation(0.1005F))
            .texOffs(1, 79).addBox(-8.92F, 2.75F, 3.336F, 1.44F, 2.25F, 1F, new CubeDeformation(0.1031F))
            .texOffs(1, 53).addBox(-9.28F, 0F, 0.7F, 2.16F, 4.95F, 1.2F, new CubeDeformation(0.1057F))
            .texOffs(1, 79).addBox(-8.92F, 4.95F, 0.84F, 1.44F, 4.05F, 1F, new CubeDeformation(0.1082F))
            .texOffs(1, 53).addBox(-9.28F, 0F, -1.7F, 2.16F, 7.15F, 1.2F, new CubeDeformation(0.1108F))
            .texOffs(1, 79).addBox(-8.92F, 7.15F, -1.656F, 1.44F, 5.85F, 1F, new CubeDeformation(0.1134F))
            .texOffs(1, 53).addBox(-9.28F, 0F, -4.1F, 2.16F, 3.3F, 1.2F, new CubeDeformation(0.116F))
            .texOffs(1, 79).addBox(-8.92F, 3.3F, -4.152F, 1.44F, 2.7F, 1F, new CubeDeformation(0.1186F))
            .texOffs(1, 105).addBox(-2.5F, -14F, -2F, 5F, 6F, 4F, new CubeDeformation(0.1211F))
            .texOffs(1, 131).addBox(-1.3F, -12.5F, -1.2F, 2.6F, 3F, 2.4F, new CubeDeformation(0.1237F))
            .texOffs(1, 209).addBox(-2.7F, -20F, -5.3F, 5.4F, 7F, 1.6F, new CubeDeformation(0.1521F))
            .texOffs(1, 209).addBox(-2F, -13F, -5.3F, 4F, 5F, 1.2F, new CubeDeformation(0.1546F))
            .texOffs(1, 79).addBox(-0.8F, -8F, -5.4F, 2.6F, 5F, 1F, new CubeDeformation(0.1572F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition f0_0 = body.addOrReplaceChild("flame0_0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -5F, 0.5F, 0.1244F, 0F, 0F));
        PartDefinition f0_1 = f0_0.addOrReplaceChild("flame0_1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 8.0623F, 0F, 0.2805F, 0F, 0F));
        PartDefinition f0_2 = f0_1.addOrReplaceChild("flame0_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7.6158F, 0F, 0.2808F, 0F, 0F));
        PartDefinition f0_3 = f0_2.addOrReplaceChild("flame0_3", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7.1063F, 0F, 0.3434F, -0.0168F, -0.0968F));
        PartDefinition f0_4 = f0_3.addOrReplaceChild("flame0_4", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5.8523F, 0F, 0.7305F, 0.0255F, -0.0668F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 157).addBox(-6.5F, -5F, -3.5F, 13F, 5F, 8.6F, new CubeDeformation(0.1263F))
            .texOffs(1, 157).addBox(-6.1F, -8F, -2F, 2.2F, 3F, 7F, new CubeDeformation(0.1289F))
            .texOffs(1, 157).addBox(-3.1F, -7.1F, -2F, 2.2F, 2.1F, 7F, new CubeDeformation(0.1314F))
            .texOffs(1, 157).addBox(0.9F, -7.1F, -2F, 2.2F, 2.1F, 7F, new CubeDeformation(0.134F))
            .texOffs(1, 157).addBox(3.9F, -8F, -2F, 2.2F, 3F, 7F, new CubeDeformation(0.1366F))
            .texOffs(1, 183).addBox(-3.8F, -9F, -3.8F, 7.6F, 8F, 7.6F, new CubeDeformation(0.1392F))
            .texOffs(1, 105).addBox(-2.9F, -6.6F, -4.1F, 2.2F, 1.6F, 0.4F, new CubeDeformation(0.1418F))
            .texOffs(1, 131).addBox(-2.3F, -6.2F, -4.25F, 1F, 0.9F, 0.3F, new CubeDeformation(0.1443F))
            .texOffs(1, 105).addBox(0.7F, -6.6F, -4.1F, 2.2F, 1.6F, 0.4F, new CubeDeformation(0.1469F))
            .texOffs(1, 131).addBox(1.3F, -6.2F, -4.25F, 1F, 0.9F, 0.3F, new CubeDeformation(0.1495F))
            .texOffs(1, 235).addBox(-10F, -10.5F, -7.5F, 20F, 1.5F, 15F, new CubeDeformation(0.1598F))
            .texOffs(1, 261).addBox(-10.2F, -9.2F, -6.5F, 1.6F, 1.2F, 11F, new CubeDeformation(0.1624F))
            .texOffs(1, 261).addBox(8.6F, -9.2F, -6.5F, 1.6F, 1.2F, 11F, new CubeDeformation(0.1649F))
            .texOffs(1, 235).addBox(-5.5F, -16.5F, -4F, 11F, 6F, 9F, new CubeDeformation(0.1675F))
            .texOffs(1, 287).addBox(-5.7F, -11.7F, -4.2F, 11.4F, 1.2F, 9.4F, new CubeDeformation(0.1701F)), PartPose.offset(0F, -19F, 0F));
        head.addOrReplaceChild("r67", CubeListBuilder.create().texOffs(1, 313).addBox(-0.9F, -1.5F, 0F, 1.8F, 3F, 7.5498F, new CubeDeformation(0.1727F)), PartPose.offsetAndRotation(4F, -15F, 2F, 0.5584F, 0.6747F, 0F));
        head.addOrReplaceChild("r68", CubeListBuilder.create().texOffs(1, 79).addBox(-0.7F, -1.2F, 0F, 1.4F, 2.4F, 5.4772F, new CubeDeformation(0.1753F)), PartPose.offsetAndRotation(8F, -19F, 7F, 0.1836F, 0.3805F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 27).addBox(0.3F, 13F, -6.7F, 5.4F, 3F, 5.4F, new CubeDeformation(0.201F))
            .texOffs(1, 53).addBox(0.7F, 16F, -2F, 1.4F, 2.5F, 0.8F, new CubeDeformation(0.2036F))
            .texOffs(1, 79).addBox(0.9F, 18.5F, -1.8F, 1F, 2.5F, 0.6F, new CubeDeformation(0.2062F))
            .texOffs(1, 53).addBox(2.3F, 16F, -2F, 1.4F, 4F, 0.8F, new CubeDeformation(0.2088F))
            .texOffs(1, 79).addBox(2.5F, 20F, -1.8F, 1F, 4F, 0.6F, new CubeDeformation(0.2113F))
            .texOffs(1, 53).addBox(3.9F, 16F, -2F, 1.4F, 2F, 0.8F, new CubeDeformation(0.2139F))
            .texOffs(1, 79).addBox(4.1F, 18F, -1.8F, 1F, 2F, 0.6F, new CubeDeformation(0.2165F))
            .texOffs(1, 209).addBox(1.3F, 16F, -5.7F, 3.4F, 5F, 3.4F, new CubeDeformation(0.2191F))
            .texOffs(1, 287).addBox(2.2F, 21F, -4.8F, 1.6F, 4F, 1.6F, new CubeDeformation(0.2216F)), PartPose.offset(9F, -18F, 0F));
        left_arm.addOrReplaceChild("r77", CubeListBuilder.create().texOffs(1, 1).addBox(-2.3F, -2.3F, 0F, 4.6F, 4.6F, 13.9284F, new CubeDeformation(0.1985F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.2036F, 2.4981F, 0F));
        left_arm.addOrReplaceChild("r87", CubeListBuilder.create().texOffs(1, 287).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.4721F, new CubeDeformation(0.2242F)), PartPose.offsetAndRotation(3F, 25F, -4F, -0.4636F, 3.1416F, 0F));
        left_arm.addOrReplaceChild("r88", CubeListBuilder.create().texOffs(1, 287).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 3.6056F, new CubeDeformation(0.2268F)), PartPose.offsetAndRotation(3F, 27F, -8F, 0.9828F, 3.1416F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 27).addBox(-5.7F, 13F, -5.7F, 5.4F, 3F, 5.4F, new CubeDeformation(0.1804F))
            .texOffs(1, 53).addBox(-5.3F, 16F, -1F, 1.4F, 2.5F, 0.8F, new CubeDeformation(0.183F))
            .texOffs(1, 79).addBox(-5.1F, 18.5F, -0.8F, 1F, 2.5F, 0.6F, new CubeDeformation(0.1856F))
            .texOffs(1, 53).addBox(-3.7F, 16F, -1F, 1.4F, 4F, 0.8F, new CubeDeformation(0.1881F))
            .texOffs(1, 79).addBox(-3.5F, 20F, -0.8F, 1F, 4F, 0.6F, new CubeDeformation(0.1907F))
            .texOffs(1, 53).addBox(-2.1F, 16F, -1F, 1.4F, 2F, 0.8F, new CubeDeformation(0.1933F))
            .texOffs(1, 79).addBox(-1.9F, 18F, -0.8F, 1F, 2F, 0.6F, new CubeDeformation(0.1959F))
            .texOffs(1, 209).addBox(-4.8F, 16F, -4.8F, 3.6F, 4F, 3.6F, new CubeDeformation(0.2294F))
            .texOffs(1, 339).addBox(-4.1F, 20F, -3.7F, 2.2F, 3F, 1.4F, new CubeDeformation(0.232F))
            .texOffs(1, 339).addBox(-3.7F, 23F, -4.5F, 1.4F, 3F, 2.2F, new CubeDeformation(0.2345F))
            .texOffs(1, 339).addBox(-4.1F, 26F, -4.5F, 2.2F, 3F, 1.4F, new CubeDeformation(0.2371F))
            .texOffs(1, 339).addBox(-3.7F, 29F, -5.3F, 1.4F, 3F, 2.2F, new CubeDeformation(0.2397F))
            .texOffs(1, 339).addBox(-4.1F, 32F, -5.3F, 2.2F, 3F, 1.4F, new CubeDeformation(0.2423F))
            .texOffs(1, 339).addBox(-3.7F, 35F, -6.1F, 1.4F, 3F, 2.2F, new CubeDeformation(0.2448F))
            .texOffs(1, 339).addBox(-4.1F, 38F, -6.1F, 2.2F, 3F, 1.4F, new CubeDeformation(0.2474F)), PartPose.offset(-9F, -18F, 0F));
        right_arm.addOrReplaceChild("r69", CubeListBuilder.create().texOffs(1, 1).addBox(-2.3F, -2.3F, 0F, 4.6F, 4.6F, 13.6748F, new CubeDeformation(0.1778F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.2553F, -2.3562F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
