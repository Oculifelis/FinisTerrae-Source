package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class VertebraCrabLayer {
    private VertebraCrabLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p_body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-3F, -3F, -5F, 6F, 2F, 11F, new CubeDeformation(0F))
                .texOffs(37, 1).addBox(2F, -3F, -7F, 2F, 2F, 2F, new CubeDeformation(0.027F))
                .texOffs(37, 1).addBox(-4F, -3F, -7F, 2F, 2F, 2F, new CubeDeformation(0.03F))
                .texOffs(1, 37).addBox(1F, -4.5F, -5.5F, 1F, 1.5F, 1F, new CubeDeformation(0.033F))
                .texOffs(1, 37).addBox(-2F, -4.5F, -5.5F, 1F, 1.5F, 1F, new CubeDeformation(0.036F))
                .texOffs(37, 37).addBox(-2.5F, -4.5F, -4F, 5F, 1.5F, 2F, new CubeDeformation(0.039F))
                .texOffs(37, 1).addBox(-0.5F, -6.5F, -3.5F, 1F, 2F, 1F, new CubeDeformation(0.042F))
                .texOffs(37, 37).addBox(-2.5F, -4.5F, -1.4F, 5F, 1.5F, 2F, new CubeDeformation(0.045F))
                .texOffs(37, 1).addBox(-0.5F, -7.5F, -0.9F, 1F, 3F, 1F, new CubeDeformation(0.048F))
                .texOffs(37, 37).addBox(-2.5F, -4.5F, 1.2F, 5F, 1.5F, 2F, new CubeDeformation(0.051F))
                .texOffs(37, 1).addBox(-0.5F, -6.5F, 1.7F, 1F, 2F, 1F, new CubeDeformation(0.054F))
                .texOffs(37, 37).addBox(-2.5F, -4.5F, 3.8F, 5F, 1.5F, 2F, new CubeDeformation(0.057F))
                .texOffs(37, 1).addBox(-0.5F, -7.5F, 4.3F, 1F, 3F, 1F, new CubeDeformation(0.06F)),
            PartPose.offset(0F, 24F, 0F));
        PartDefinition p_leg0l = mesh.getRoot().addOrReplaceChild("leg0l", CubeListBuilder.create()
                .texOffs(37, 1).addBox(0F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.003F)),
            PartPose.offset(3F, 22.5F, -3.5F));
        PartDefinition p_leg0r = mesh.getRoot().addOrReplaceChild("leg0r", CubeListBuilder.create()
                .texOffs(37, 1).addBox(-2F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.006F)),
            PartPose.offset(-3F, 22.5F, -3.5F));
        PartDefinition p_leg1l = mesh.getRoot().addOrReplaceChild("leg1l", CubeListBuilder.create()
                .texOffs(37, 1).addBox(0F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.009F)),
            PartPose.offset(3F, 22.5F, -1F));
        PartDefinition p_leg1r = mesh.getRoot().addOrReplaceChild("leg1r", CubeListBuilder.create()
                .texOffs(37, 1).addBox(-2F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.012F)),
            PartPose.offset(-3F, 22.5F, -1F));
        PartDefinition p_leg2l = mesh.getRoot().addOrReplaceChild("leg2l", CubeListBuilder.create()
                .texOffs(37, 1).addBox(0F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.015F)),
            PartPose.offset(3F, 22.5F, 1.5F));
        PartDefinition p_leg2r = mesh.getRoot().addOrReplaceChild("leg2r", CubeListBuilder.create()
                .texOffs(37, 1).addBox(-2F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.018F)),
            PartPose.offset(-3F, 22.5F, 1.5F));
        PartDefinition p_leg3l = mesh.getRoot().addOrReplaceChild("leg3l", CubeListBuilder.create()
                .texOffs(37, 1).addBox(0F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.021F)),
            PartPose.offset(3F, 22.5F, 4F));
        PartDefinition p_leg3r = mesh.getRoot().addOrReplaceChild("leg3r", CubeListBuilder.create()
                .texOffs(37, 1).addBox(-2F, 0F, -0.5F, 2F, 1.5F, 1F, new CubeDeformation(0.024F)),
            PartPose.offset(-3F, 22.5F, 4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
