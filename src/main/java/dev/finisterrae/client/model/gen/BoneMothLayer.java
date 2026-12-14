package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BoneMothLayer {
    private BoneMothLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p_body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-1F, -6F, -4.2F, 2F, 2F, 1.6F, new CubeDeformation(0F))
                .texOffs(21, 1).addBox(-1.5F, -6.5F, -2.8F, 3F, 3F, 3F, new CubeDeformation(0.003F))
                .texOffs(41, 1).addBox(-1.1F, -5F, -3F, 2.2F, 0.6F, 0.5F, new CubeDeformation(0.006F))
                .texOffs(41, 1).addBox(-1.1F, -6F, 0.2F, 2.2F, 2.2F, 3F, new CubeDeformation(0.009F))
                .texOffs(1, 1).addBox(-0.7F, -5.6F, 3.2F, 1.4F, 1.4F, 2F, new CubeDeformation(0.012F)),
            PartPose.offset(0F, 24F, 0F));
        p_body.addOrReplaceChild("body_r0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 4.1146F, new CubeDeformation(0.015F)),
            PartPose.offsetAndRotation(0.5F, -5.8F, -4F, 0.684F, 2.4228F, 0F));
        p_body.addOrReplaceChild("body_r1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 4.1146F, new CubeDeformation(0.018F)),
            PartPose.offsetAndRotation(-0.5F, -5.8F, -4F, 0.684F, -2.4228F, 0F));
        p_body.addOrReplaceChild("body_r2", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.8F, -0.1F, 0F, 1.6F, 0.2F, 3.01F, new CubeDeformation(0.021F)),
            PartPose.offsetAndRotation(0.9F, -6.4F, -4.6F, 0.6831F, 2.3865F, 0F));
        p_body.addOrReplaceChild("body_r3", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.8F, -0.1F, 0F, 1.6F, 0.2F, 3.01F, new CubeDeformation(0.024F)),
            PartPose.offsetAndRotation(-0.9F, -6.4F, -4.6F, 0.6831F, -2.3865F, 0F));
        p_body.addOrReplaceChild("body_r4", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.099F)),
            PartPose.offsetAndRotation(1F, -3.6F, -2.2F, -0.9577F, 1.989F, 0F));
        p_body.addOrReplaceChild("body_r5", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.102F)),
            PartPose.offsetAndRotation(-1F, -3.6F, -2.2F, -0.9577F, -1.989F, 0F));
        p_body.addOrReplaceChild("body_r6", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.105F)),
            PartPose.offsetAndRotation(1F, -3.6F, -1F, -0.9577F, 1.989F, 0F));
        p_body.addOrReplaceChild("body_r7", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.108F)),
            PartPose.offsetAndRotation(-1F, -3.6F, -1F, -0.9577F, -1.989F, 0F));
        p_body.addOrReplaceChild("body_r8", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.111F)),
            PartPose.offsetAndRotation(1F, -3.6F, 0.2F, -0.9577F, 1.989F, 0F));
        p_body.addOrReplaceChild("body_r9", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.2F, -0.2F, 0F, 0.4F, 0.4F, 1.7117F, new CubeDeformation(0.114F)),
            PartPose.offsetAndRotation(-1F, -3.6F, 0.2F, -0.9577F, -1.989F, 0F));
        PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(21, 1).addBox(0.2F, -0.5F, -3F, 3.6F, 0.5F, 5F, new CubeDeformation(0.027F))
                .texOffs(21, 1).addBox(3.8F, -0.75F, -3.8F, 2.6F, 0.5F, 4.4F, new CubeDeformation(0.033F))
                .texOffs(21, 1).addBox(6.4F, -1F, -4.4F, 1.8F, 0.5F, 2.8F, new CubeDeformation(0.039F))
                .texOffs(21, 1).addBox(8.2F, -1.25F, -4.8F, 1F, 0.5F, 1.4F, new CubeDeformation(0.045F))
                .texOffs(1, 21).addBox(4.2F, -0.9F, -2.6F, 1.6F, 0.1F, 1.6F, new CubeDeformation(0.051F))
                .texOffs(21, 21).addBox(4.6F, -1F, -2.2F, 0.8F, 0.1F, 0.8F, new CubeDeformation(0.057F))
                .texOffs(41, 1).addBox(0F, -0.1F, 1F, 3.4F, 0.5F, 4F, new CubeDeformation(0.063F))
                .texOffs(41, 1).addBox(3.4F, -0.1F, 1.4F, 1.8F, 0.5F, 3.2F, new CubeDeformation(0.069F))
                .texOffs(41, 1).addBox(5.2F, -0.1F, 2F, 0.8F, 0.5F, 1.8F, new CubeDeformation(0.075F)),
            PartPose.offset(1.2F, -5.6F, 0F));
        p_wing_l.addOrReplaceChild("wing_l_r0", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.7F, -0.25F, 0F, 1.4F, 0.5F, 3.9446F, new CubeDeformation(0.081F)),
            PartPose.offsetAndRotation(1.8F, 0.2F, 4.4F, -0.2042F, 0.3709F, 0F));
        p_wing_l.addOrReplaceChild("wing_l_r1", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.5F, -0.25F, 0F, 1F, 0.5F, 4.01F, new CubeDeformation(0.087F)),
            PartPose.offsetAndRotation(3.2F, 1F, 8F, -0.4104F, 0.3906F, 0F));
        p_wing_l.addOrReplaceChild("wing_l_r2", CubeListBuilder.create()
                .texOffs(1, 21).addBox(-0.7F, -0.3F, 0F, 1.4F, 0.6F, 2.0494F, new CubeDeformation(0.093F)),
            PartPose.offsetAndRotation(4.6F, 2.6F, 11.4F, -0.5097F, 0.4636F, 0F));
        PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(21, 1).addBox(-3.8F, -0.5F, -3F, 3.6F, 0.5F, 5F, new CubeDeformation(0.03F))
                .texOffs(21, 1).addBox(-6.4F, -0.75F, -3.8F, 2.6F, 0.5F, 4.4F, new CubeDeformation(0.036F))
                .texOffs(21, 1).addBox(-8.2F, -1F, -4.4F, 1.8F, 0.5F, 2.8F, new CubeDeformation(0.042F))
                .texOffs(21, 1).addBox(-9.2F, -1.25F, -4.8F, 1F, 0.5F, 1.4F, new CubeDeformation(0.048F))
                .texOffs(1, 21).addBox(-5.8F, -0.9F, -2.6F, 1.6F, 0.1F, 1.6F, new CubeDeformation(0.054F))
                .texOffs(21, 21).addBox(-5.4F, -1F, -2.2F, 0.8F, 0.1F, 0.8F, new CubeDeformation(0.06F))
                .texOffs(41, 1).addBox(-3.4F, -0.1F, 1F, 3.4F, 0.5F, 4F, new CubeDeformation(0.066F))
                .texOffs(41, 1).addBox(-5.2F, -0.1F, 1.4F, 1.8F, 0.5F, 3.2F, new CubeDeformation(0.072F))
                .texOffs(41, 1).addBox(-6F, -0.1F, 2F, 0.8F, 0.5F, 1.8F, new CubeDeformation(0.078F)),
            PartPose.offset(-1.2F, -5.6F, 0F));
        p_wing_r.addOrReplaceChild("wing_r_r0", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.7F, -0.25F, 0F, 1.4F, 0.5F, 3.9446F, new CubeDeformation(0.084F)),
            PartPose.offsetAndRotation(-1.8F, 0.2F, 4.4F, -0.2042F, -0.3709F, 0F));
        p_wing_r.addOrReplaceChild("wing_r_r1", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.5F, -0.25F, 0F, 1F, 0.5F, 4.01F, new CubeDeformation(0.09F)),
            PartPose.offsetAndRotation(-3.2F, 1F, 8F, -0.4104F, -0.3906F, 0F));
        p_wing_r.addOrReplaceChild("wing_r_r2", CubeListBuilder.create()
                .texOffs(1, 21).addBox(-0.7F, -0.3F, 0F, 1.4F, 0.6F, 2.0494F, new CubeDeformation(0.096F)),
            PartPose.offsetAndRotation(-4.6F, 2.6F, 11.4F, -0.5097F, -0.4636F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
