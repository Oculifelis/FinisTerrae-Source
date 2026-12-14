package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class MarrowMiteLayer {
    private MarrowMiteLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p_root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(),
            PartPose.offset(0F, 24F, 0F));
        p_root.addOrReplaceChild("leg0_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(1.0392F, -1.5F, 0.6F, 0.7083F, 1.0472F, 0F));
        p_root.addOrReplaceChild("leg0_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.003F)),
            PartPose.offsetAndRotation(3.0124F, -3.4516F, 1.7392F, -1.041F, 1.0472F, 0F));
        p_root.addOrReplaceChild("leg0_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.006F)),
            PartPose.offsetAndRotation(4.3255F, -0.8629F, 2.4973F, -1.041F, 1.0472F, 0F));
        p_root.addOrReplaceChild("leg1_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.009F)),
            PartPose.offsetAndRotation(0F, -1.5F, 1.2F, 0.7083F, 0F, 0F));
        p_root.addOrReplaceChild("leg1_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0F, -3.4516F, 3.4785F, -1.041F, 0F, 0F));
        p_root.addOrReplaceChild("leg1_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.015F)),
            PartPose.offsetAndRotation(0F, -0.8629F, 4.9946F, -1.041F, 0F, 0F));
        p_root.addOrReplaceChild("leg2_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.018F)),
            PartPose.offsetAndRotation(-1.0392F, -1.5F, 0.6F, 0.7083F, -1.0472F, 0F));
        p_root.addOrReplaceChild("leg2_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.021F)),
            PartPose.offsetAndRotation(-3.0124F, -3.4516F, 1.7392F, -1.041F, -1.0472F, 0F));
        p_root.addOrReplaceChild("leg2_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.024F)),
            PartPose.offsetAndRotation(-4.3255F, -0.8629F, 2.4973F, -1.041F, -1.0472F, 0F));
        p_root.addOrReplaceChild("leg3_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.027F)),
            PartPose.offsetAndRotation(-1.0392F, -1.5F, -0.6F, 0.7083F, -2.0944F, 0F));
        p_root.addOrReplaceChild("leg3_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.03F)),
            PartPose.offsetAndRotation(-3.0124F, -3.4516F, -1.7392F, -1.041F, -2.0944F, 0F));
        p_root.addOrReplaceChild("leg3_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.033F)),
            PartPose.offsetAndRotation(-4.3255F, -0.8629F, -2.4973F, -1.041F, -2.0944F, 0F));
        p_root.addOrReplaceChild("leg4_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.036F)),
            PartPose.offsetAndRotation(0F, -1.5F, -1.2F, 0.7083F, -3.1416F, 0F));
        p_root.addOrReplaceChild("leg4_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(0F, -3.4516F, -3.4785F, -1.041F, -3.1416F, 0F));
        p_root.addOrReplaceChild("leg4_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.042F)),
            PartPose.offsetAndRotation(0F, -0.8629F, -4.9946F, -1.041F, -3.1416F, 0F));
        p_root.addOrReplaceChild("leg5_0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.045F)),
            PartPose.offsetAndRotation(1.0392F, -1.5F, -0.6F, 0.7083F, 2.0944F, 0F));
        p_root.addOrReplaceChild("leg5_1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F, new CubeDeformation(0.048F)),
            PartPose.offsetAndRotation(3.0124F, -3.4516F, -1.7392F, -1.041F, 2.0944F, 0F));
        p_root.addOrReplaceChild("leg5_2", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 1F, new CubeDeformation(0.051F)),
            PartPose.offsetAndRotation(4.3255F, -0.8629F, -2.4973F, -1.041F, 2.0944F, 0F));
        PartDefinition p_body = p_root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-1.5F, -1F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.054F)),
            PartPose.offset(0F, -1F, 0F));
        p_body.addOrReplaceChild("plate_r", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-1.5F, -1.02F, -1.5F, 3F, 1F, 3F, new CubeDeformation(0.057F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.7854F, 0F));
        PartDefinition p_tube = p_body.addOrReplaceChild("tube", CubeListBuilder.create()
                .texOffs(29, 1).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.06F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_sheath = p_body.addOrReplaceChild("sheath", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0.063F)),
            PartPose.offset(0F, -1F, 0F));
        PartDefinition p_ring0 = p_body.addOrReplaceChild("ring0", CubeListBuilder.create()
                .texOffs(29, 1).addBox(-1F, -1F, -1F, 2F, 1F, 2F, new CubeDeformation(0.066F)),
            PartPose.offset(0F, -1F, 0F));
        PartDefinition p_ring1 = p_body.addOrReplaceChild("ring1", CubeListBuilder.create()
                .texOffs(29, 1).addBox(-1F, -1F, -1F, 2F, 1F, 2F, new CubeDeformation(0.069F)),
            PartPose.offset(0F, -3F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(15, 1).addBox(-1.5F, -1F, -1F, 3F, 1F, 2F, new CubeDeformation(0.072F))
                .texOffs(15, 1).addBox(-1F, -1F, -1.5F, 2F, 1F, 3F, new CubeDeformation(0.075F))
                .texOffs(1, 15).addBox(-1F, -2F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.078F))
                .texOffs(1, 15).addBox(-0.5F, -2F, -1F, 1F, 1F, 2F, new CubeDeformation(0.081F))
                .texOffs(15, 15).addBox(-1.5F, -4F, -1F, 3F, 2F, 2F, new CubeDeformation(0.084F))
                .texOffs(15, 15).addBox(-1F, -4F, -1.5F, 2F, 2F, 3F, new CubeDeformation(0.087F))
                .texOffs(1, 15).addBox(-1F, -5F, -0.5F, 2F, 1F, 1F, new CubeDeformation(0.09F))
                .texOffs(1, 15).addBox(-0.5F, -5F, -1F, 1F, 1F, 2F, new CubeDeformation(0.093F))
                .texOffs(15, 15).addBox(-0.5F, -6F, -0.5F, 1F, 1F, 1F, new CubeDeformation(0.096F)),
            PartPose.offset(0F, -4F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
