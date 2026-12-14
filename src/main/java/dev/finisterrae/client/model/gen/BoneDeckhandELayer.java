package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneDeckhandELayer {
    public static final int TEX_W = 64, TEX_H = 392;
    public static final boolean GLOW = true;
    /** flame chains: the part each hangs from, bone lengths in px root to tip, strand width px, strands, seed */
    public static final String[] FLAME_PARENT = {};
    public static final float[][] FLAME_LEN = {};
    public static final float[] FLAME_WIDTH = {};
    public static final int[] FLAME_STRANDS = {};
    public static final int[] FLAME_SEED = {};

    private BoneDeckhandELayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-3.5F, -2.2F, -1.7F, 7F, 2.2F, 3.4F, new CubeDeformation(0.0225F))
            .texOffs(1, 57).addBox(-0.8F, -11F, -0.3F, 1.6F, 10F, 1.6F, new CubeDeformation(0.0253F))
            .texOffs(1, 29).addBox(-2.9F, -4F, -2F, 5.8F, 1F, 0.8F, new CubeDeformation(0.0281F))
            .texOffs(1, 29).addBox(-2.9F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0309F))
            .texOffs(1, 29).addBox(2.1F, -4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0337F))
            .texOffs(1, 29).addBox(-3.3F, -6.2F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.0365F))
            .texOffs(1, 29).addBox(-3.3F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0393F))
            .texOffs(1, 29).addBox(2.5F, -6.2F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0421F))
            .texOffs(1, 29).addBox(-3.3F, -8.4F, -2F, 6.6F, 1F, 0.8F, new CubeDeformation(0.0449F))
            .texOffs(1, 29).addBox(-3.3F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0478F))
            .texOffs(1, 29).addBox(2.5F, -8.4F, -1.8F, 0.8F, 1F, 3.6F, new CubeDeformation(0.0506F))
            .texOffs(1, 1).addBox(-0.5F, -8.6F, -2.2F, 1F, 5.6F, 0.6F, new CubeDeformation(0.0534F))
            .texOffs(1, 85).addBox(-1.3F, -7F, -0.9F, 2.6F, 2.8F, 2F, new CubeDeformation(0.0562F))
            .texOffs(1, 29).addBox(-4.5F, -10.8F, -1.1F, 9F, 1.4F, 2.6F, new CubeDeformation(0.059F))
            .texOffs(1, 169).addBox(-5.2F, -11F, 1.9F, 10.4F, 14.4F, 1F, new CubeDeformation(0.132F))
            .texOffs(1, 253).addBox(-3.8F, -2F, -1.9F, 7.6F, 1.2F, 3.8F, new CubeDeformation(0.1742F)), PartPose.offset(0F, 12.6F, 0F));
        body.addOrReplaceChild("r68", CubeListBuilder.create().texOffs(1, 365).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 11.1589F, new CubeDeformation(0.191F)), PartPose.offsetAndRotation(2F, -2.6F, 4F, -0.2168F, -2.3951F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(1, 57).addBox(-0.8F, -1.6F, -0.7F, 1.6F, 1.6F, 1.6F, new CubeDeformation(0.0618F))
            .texOffs(1, 29).addBox(-4F, -9.2F, -3.8F, 8F, 6F, 7.6F, new CubeDeformation(0.0646F))
            .texOffs(1, 1).addBox(-3.6F, -4.4F, -4.1F, 7.2F, 1.2F, 0.4F, new CubeDeformation(0.0674F))
            .texOffs(1, 1).addBox(-3.1F, -3F, -3.7F, 6.2F, 1.8F, 6.4F, new CubeDeformation(0.0702F))
            .texOffs(1, 113).addBox(-2.4F, -3.6F, -4.1F, 4.8F, 0.9F, 0.6F, new CubeDeformation(0.073F))
            .texOffs(1, 141).addBox(-2.4F, -2.75F, -4.15F, 4.8F, 0.35F, 0.6F, new CubeDeformation(0.0758F))
            .texOffs(1, 141).addBox(-0.6F, -5.4F, -4.15F, 1.2F, 1.3F, 0.4F, new CubeDeformation(0.0787F))
            .texOffs(1, 141).addBox(-3.1F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.0815F))
            .texOffs(1, 85).addBox(-2.5F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.0843F))
            .texOffs(1, 141).addBox(0.7F, -7.6F, -4.15F, 2.4F, 2.4F, 0.4F, new CubeDeformation(0.0871F))
            .texOffs(1, 85).addBox(1.3F, -6.9F, -4.3F, 1.2F, 1.2F, 0.3F, new CubeDeformation(0.0899F))
            .texOffs(1, 1).addBox(4.7F, -7.2F, -3.8F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.1011F))
            .texOffs(1, 169).addBox(-4.8F, -10.2F, 3.6F, 9.6F, 8.6F, 1F, new CubeDeformation(0.1152F))
            .texOffs(1, 169).addBox(-5.3F, -10.2F, -4.3F, 1F, 8.6F, 8.8F, new CubeDeformation(0.118F))
            .texOffs(1, 169).addBox(4.3F, -10.2F, -4.3F, 1F, 8.6F, 8.8F, new CubeDeformation(0.1208F))
            .texOffs(1, 169).addBox(-4.8F, -10.6F, -4.3F, 9.6F, 1.2F, 8.8F, new CubeDeformation(0.1236F))
            .texOffs(1, 197).addBox(-4.8F, -10.6F, -4.8F, 9.6F, 1.4F, 0.8F, new CubeDeformation(0.1264F)), PartPose.offset(0F, -10.8F, 0.3F));
        head.addOrReplaceChild("r46", CubeListBuilder.create().texOffs(1, 197).addBox(-1.1F, -1.1F, 0F, 2.2F, 2.2F, 5.2154F, new CubeDeformation(0.1292F)), PartPose.offsetAndRotation(0F, -9.6F, 2.7F, -0.5667F, 0F, 0F));
        head.addOrReplaceChild("r63", CubeListBuilder.create().texOffs(1, 309).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 23.1084F, new CubeDeformation(0.177F)), PartPose.offsetAndRotation(6F, -8.8F, 4.7F, -0.3078F, -3.0962F, 0F));
        head.addOrReplaceChild("r67", CubeListBuilder.create().texOffs(1, 365).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 17.4929F, new CubeDeformation(0.1882F)), PartPose.offsetAndRotation(6F, -8.8F, 4.7F, -1.3329F, -1.8158F, 0F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(0.7F, -4.2F, -0.7F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.0983F))
            .texOffs(1, 169).addBox(0.1F, -1.2F, -1.5F, 1F, 11.4F, 3.8F, new CubeDeformation(0.1404F))
            .texOffs(1, 197).addBox(-1.4F, -1F, -2.1F, 2.8F, 1.6F, 4.6F, new CubeDeformation(0.1433F)), PartPose.offset(4.8F, -9.8F, 0.2F));
        left_arm.addOrReplaceChild("r33", CubeListBuilder.create().texOffs(1, 29).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 3.8678F, new CubeDeformation(0.0927F)), PartPose.offsetAndRotation(0F, 0F, 0F, 1.0739F, 1.3521F, 0F));
        left_arm.addOrReplaceChild("r34", CubeListBuilder.create().texOffs(1, 29).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.9071F, new CubeDeformation(0.0955F)), PartPose.offsetAndRotation(1.8F, -3.4F, 0.4F, 0.8857F, -2.881F, 0F));
        left_arm.addOrReplaceChild("r64", CubeListBuilder.create().texOffs(1, 337).addBox(-0.7F, -0.7F, 0F, 1.4F, 1.4F, 4.1809F, new CubeDeformation(0.1798F)), PartPose.offsetAndRotation(0.2F, -2.8F, -17.2F, -0.2911F, -3.0916F, 0F));
        left_arm.addOrReplaceChild("r65", CubeListBuilder.create().texOffs(1, 337).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 2.3495F, new CubeDeformation(0.1826F)), PartPose.offsetAndRotation(0.1F, -2.2F, -19.2F, 0.4397F, -0.852F, 0F));
        left_arm.addOrReplaceChild("r66", CubeListBuilder.create().texOffs(1, 337).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 2.3495F, new CubeDeformation(0.1854F)), PartPose.offsetAndRotation(0.1F, -2.2F, -19.2F, 0.4397F, 0.852F, 0F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2.7F, 4F, -2.7F, 2.2F, 1.6F, 2.2F, new CubeDeformation(0.1096F))
            .texOffs(1, 1).addBox(-1.7F, 7F, -5.3F, 2.2F, 2.4F, 2.2F, new CubeDeformation(0.1124F))
            .texOffs(1, 169).addBox(-1.1F, -1.2F, -1.5F, 1F, 11.4F, 3.8F, new CubeDeformation(0.1348F))
            .texOffs(1, 197).addBox(-1.4F, -1F, -2.1F, 2.8F, 1.6F, 4.6F, new CubeDeformation(0.1376F)), PartPose.offset(-4.8F, -9.8F, 0.2F));
        right_arm.addOrReplaceChild("r37", CubeListBuilder.create().texOffs(1, 29).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 5.3066F, new CubeDeformation(0.1039F)), PartPose.offsetAndRotation(0F, 0F, 0F, -1.1303F, -2.3562F, 0F));
        right_arm.addOrReplaceChild("r38", CubeListBuilder.create().texOffs(1, 29).addBox(-0.8F, -0.8F, 0F, 1.6F, 1.6F, 4.2426F, new CubeDeformation(0.1067F)), PartPose.offsetAndRotation(-1.6F, 4.8F, -1.6F, -0.8545F, 2.7744F, 0F));
        right_arm.addOrReplaceChild("r69", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.1938F)), PartPose.offsetAndRotation(-1.4F, 8.6F, -4.6F, -0.3342F, 0.1651F, 0F));
        right_arm.addOrReplaceChild("r70", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.1966F)), PartPose.offsetAndRotation(-1.1649F, 9.0966F, -3.1893F, -0.9737F, 0.1651F, 0F));
        right_arm.addOrReplaceChild("r78", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2191F)), PartPose.offsetAndRotation(-1.6351F, 9.0966F, -6.0107F, 0.3342F, 0.1651F, 0F));
        right_arm.addOrReplaceChild("r79", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2219F)), PartPose.offsetAndRotation(-1.4F, 9.3F, -4.6F, -0.3342F, 0.1651F, 0F));
        right_arm.addOrReplaceChild("r80", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2247F)), PartPose.offsetAndRotation(-1.1649F, 9.7966F, -3.1893F, -0.9737F, 0.1651F, 0F));
        right_arm.addOrReplaceChild("r88", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2472F)), PartPose.offsetAndRotation(-1.6351F, 9.7966F, -6.0107F, 0.3342F, 0.1651F, 0F));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0.0112F))
            .texOffs(1, 29).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.014F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.0169F))
            .texOffs(1, 29).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.0197F))
            .texOffs(1, 197).addBox(-1.8F, 3.4F, 1.9F, 2F, 1.8F, 1F, new CubeDeformation(0.1517F))
            .texOffs(1, 197).addBox(0.8F, 3.4F, 1.9F, 2F, 3.4F, 1F, new CubeDeformation(0.1545F))
            .texOffs(1, 225).addBox(-1.5F, 4.8F, -2F, 3F, 6.6F, 3.2F, new CubeDeformation(0.1657F))
            .texOffs(1, 253).addBox(-1.7F, 4.4F, -2.2F, 3.4F, 1F, 3.6F, new CubeDeformation(0.1685F))
            .texOffs(1, 281).addBox(-1.3F, -0.6F, -1.3F, 2.6F, 4F, 2.6F, new CubeDeformation(0.1713F)), PartPose.offset(2F, 12.6F, 0F));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-1.3F, 10.2F, -2.6F, 2.6F, 1.2F, 4F, new CubeDeformation(0F))
            .texOffs(1, 29).addBox(-0.9F, 4.6F, -0.9F, 1.8F, 5.6F, 1.8F, new CubeDeformation(0.0028F))
            .texOffs(1, 1).addBox(-1.2F, 3.4F, -1.2F, 2.4F, 1.4F, 2.4F, new CubeDeformation(0.0056F))
            .texOffs(1, 29).addBox(-0.9F, -0.6F, -0.9F, 1.8F, 4F, 1.8F, new CubeDeformation(0.0084F))
            .texOffs(1, 197).addBox(-3.2F, 3.4F, 1.9F, 2F, 2.4F, 1F, new CubeDeformation(0.1461F))
            .texOffs(1, 197).addBox(-0.6F, 3.4F, 1.9F, 2F, 4F, 1F, new CubeDeformation(0.1489F))
            .texOffs(1, 225).addBox(-1.5F, 4.8F, -2F, 3F, 6.6F, 3.2F, new CubeDeformation(0.1573F))
            .texOffs(1, 253).addBox(-1.7F, 4.4F, -2.2F, 3.4F, 1F, 3.6F, new CubeDeformation(0.1601F))
            .texOffs(1, 281).addBox(-1.3F, -0.6F, -1.3F, 2.6F, 4F, 2.6F, new CubeDeformation(0.1629F)), PartPose.offset(-2F, 12.6F, 0F));
        right_leg.addOrReplaceChild("r71", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.6069F, new CubeDeformation(0.1994F)), PartPose.offsetAndRotation(-3.8196F, 0.5966F, -2.1175F, -1.5708F, 0F, 0F));
        right_leg.addOrReplaceChild("r72", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2022F)), PartPose.offsetAndRotation(-3.8196F, 2.2034F, -2.1175F, -0.9737F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r73", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2051F)), PartPose.offsetAndRotation(-3.9649F, 3.5034F, -2.9893F, -0.3342F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r74", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2079F)), PartPose.offsetAndRotation(-4.2F, 4F, -4.4F, 0.3342F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r75", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2107F)), PartPose.offsetAndRotation(-4.4351F, 3.5034F, -5.8107F, 0.9737F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r76", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.6069F, new CubeDeformation(0.2135F)), PartPose.offsetAndRotation(-4.5804F, 2.2034F, -6.6825F, 1.5708F, 3.1416F, 0F));
        right_leg.addOrReplaceChild("r77", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2163F)), PartPose.offsetAndRotation(-4.5804F, 0.5966F, -6.6825F, 0.9737F, 0.1651F, 0F));
        right_leg.addOrReplaceChild("r81", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.6069F, new CubeDeformation(0.2275F)), PartPose.offsetAndRotation(-3.8196F, 1.2966F, -2.1175F, -1.5708F, 0F, 0F));
        right_leg.addOrReplaceChild("r82", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2303F)), PartPose.offsetAndRotation(-3.8196F, 2.9034F, -2.1175F, -0.9737F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r83", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.2331F)), PartPose.offsetAndRotation(-3.9649F, 4.2034F, -2.9893F, -0.3342F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r84", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.5139F, new CubeDeformation(0.236F)), PartPose.offsetAndRotation(-4.2F, 4.7F, -4.4F, 0.3342F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r85", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2388F)), PartPose.offsetAndRotation(-4.4351F, 4.2034F, -5.8107F, 0.9737F, -2.9764F, 0F));
        right_leg.addOrReplaceChild("r86", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.6069F, new CubeDeformation(0.2416F)), PartPose.offsetAndRotation(-4.5804F, 2.9034F, -6.6825F, 1.5708F, 3.1416F, 0F));
        right_leg.addOrReplaceChild("r87", CubeListBuilder.create().texOffs(1, 365).addBox(-0.4F, -0.4F, 0F, 0.8F, 0.8F, 1.572F, new CubeDeformation(0.2444F)), PartPose.offsetAndRotation(-4.5804F, 1.2966F, -6.6825F, 0.9737F, 0.1651F, 0F));
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
