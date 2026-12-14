package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class NacreCrabLayer {
    private NacreCrabLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p_body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -3F, -5F, 1F, 1F, 1F, new CubeDeformation(0F))
                .texOffs(23, 1).addBox(-1.5F, -4F, -5F, 3F, 1F, 1F, new CubeDeformation(0.003F))
                .texOffs(1, 1).addBox(-1.5F, -3F, -4F, 3F, 1F, 1F, new CubeDeformation(0.006F))
                .texOffs(23, 1).addBox(-2.5F, -4F, -4F, 5F, 1F, 1F, new CubeDeformation(0.009F))
                .texOffs(1, 1).addBox(-2.5F, -3F, -3F, 5F, 1F, 1F, new CubeDeformation(0.012F))
                .texOffs(23, 1).addBox(-3.5F, -4F, -3F, 7F, 1F, 1F, new CubeDeformation(0.015F))
                .texOffs(1, 1).addBox(-3.5F, -3F, -2F, 7F, 1F, 1F, new CubeDeformation(0.018F))
                .texOffs(23, 1).addBox(-4.5F, -4F, -2F, 9F, 1F, 1F, new CubeDeformation(0.021F))
                .texOffs(1, 1).addBox(-3.5F, -3F, -1F, 7F, 1F, 1F, new CubeDeformation(0.024F))
                .texOffs(23, 1).addBox(-4.5F, -4F, -1F, 9F, 1F, 1F, new CubeDeformation(0.027F))
                .texOffs(1, 1).addBox(-3.5F, -3F, 0F, 7F, 1F, 1F, new CubeDeformation(0.03F))
                .texOffs(23, 1).addBox(-4.5F, -4F, 0F, 9F, 1F, 1F, new CubeDeformation(0.033F))
                .texOffs(1, 1).addBox(-3.5F, -3F, 1F, 7F, 1F, 1F, new CubeDeformation(0.036F))
                .texOffs(23, 1).addBox(-4.5F, -4F, 1F, 9F, 1F, 1F, new CubeDeformation(0.039F))
                .texOffs(1, 1).addBox(-2.5F, -3F, 2F, 5F, 1F, 1F, new CubeDeformation(0.042F))
                .texOffs(23, 1).addBox(-3.5F, -4F, 2F, 7F, 1F, 1F, new CubeDeformation(0.045F))
                .texOffs(1, 1).addBox(-1.5F, -3F, 3F, 3F, 1F, 1F, new CubeDeformation(0.048F))
                .texOffs(23, 1).addBox(-2.5F, -4F, 3F, 5F, 1F, 1F, new CubeDeformation(0.051F))
                .texOffs(45, 1).addBox(-1.5F, -5F, -3F, 3F, 1F, 1F, new CubeDeformation(0.054F))
                .texOffs(45, 1).addBox(-2.5F, -5F, -2F, 5F, 1F, 1F, new CubeDeformation(0.057F))
                .texOffs(45, 1).addBox(-2.5F, -5F, -1F, 5F, 1F, 1F, new CubeDeformation(0.06F))
                .texOffs(45, 1).addBox(-2.5F, -5F, 0F, 5F, 1F, 1F, new CubeDeformation(0.063F))
                .texOffs(45, 1).addBox(-2.5F, -5F, 1F, 5F, 1F, 1F, new CubeDeformation(0.066F))
                .texOffs(45, 1).addBox(-1.5F, -5F, 2F, 3F, 1F, 1F, new CubeDeformation(0.069F))
                .texOffs(45, 1).addBox(-0.5F, -6F, -2F, 1F, 1F, 4F, new CubeDeformation(0.072F))
                .texOffs(23, 1).addBox(0.5F, -4F, -7F, 1F, 1F, 2F, new CubeDeformation(0.075F))
                .texOffs(23, 1).addBox(-1.5F, -4F, -7F, 1F, 1F, 2F, new CubeDeformation(0.078F))
                .texOffs(1, 23).addBox(1.5F, -5F, -5F, 1F, 1F, 1F, new CubeDeformation(0.081F))
                .texOffs(1, 23).addBox(-2.5F, -5F, -5F, 1F, 1F, 1F, new CubeDeformation(0.084F))
                .texOffs(23, 1).addBox(2F, -3.5F, -9.5F, 1F, 1F, 2F, new CubeDeformation(0.114F))
                .texOffs(23, 23).addBox(2F, -4.5F, -9F, 1F, 1F, 1F, new CubeDeformation(0.117F))
                .texOffs(23, 1).addBox(-3F, -3.5F, -9.5F, 1F, 1F, 2F, new CubeDeformation(0.147F))
                .texOffs(23, 23).addBox(-3F, -4.5F, -9F, 1F, 1F, 1F, new CubeDeformation(0.15F)),
            PartPose.offset(0F, 24F, 0F));
        p_body.addOrReplaceChild("body_r0", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3.0414F, new CubeDeformation(0.111F)),
            PartPose.offsetAndRotation(2F, -3F, -4.5F, 0F, 2.9764F, 0F));
        p_body.addOrReplaceChild("body_r1", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3.0414F, new CubeDeformation(0.144F)),
            PartPose.offsetAndRotation(-2F, -3F, -4.5F, 0F, -2.9764F, 0F));
        PartDefinition p_leg0l = p_body.addOrReplaceChild("leg0l", CubeListBuilder.create(),
            PartPose.offset(3.5F, -3F, -2.5F));
        p_leg0l.addOrReplaceChild("leg0l_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.087F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, 2.5831F, 0F));
        p_leg0l.addOrReplaceChild("leg0l_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.09F)),
            PartPose.offsetAndRotation(2.6447F, -0.3028F, -4.2325F, -0.5829F, 2.5831F, 0F));
        PartDefinition p_leg1l = p_body.addOrReplaceChild("leg1l", CubeListBuilder.create(),
            PartPose.offset(4F, -3F, -0.5F));
        p_leg1l.addOrReplaceChild("leg1l_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.093F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, 1.9199F, 0F));
        p_leg1l.addOrReplaceChild("leg1l_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.096F)),
            PartPose.offsetAndRotation(4.6898F, -0.3028F, -1.707F, -0.5829F, 1.9199F, 0F));
        PartDefinition p_leg2l = p_body.addOrReplaceChild("leg2l", CubeListBuilder.create(),
            PartPose.offset(4F, -3F, 1.5F));
        p_leg2l.addOrReplaceChild("leg2l_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.099F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, 1.2566F, 0F));
        p_leg2l.addOrReplaceChild("leg2l_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.102F)),
            PartPose.offsetAndRotation(4.7466F, -0.3028F, 1.5422F, -0.5829F, 1.2566F, 0F));
        PartDefinition p_leg3l = p_body.addOrReplaceChild("leg3l", CubeListBuilder.create(),
            PartPose.offset(3.5F, -3F, 3F));
        p_leg3l.addOrReplaceChild("leg3l_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.105F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, 0.6283F, 0F));
        p_leg3l.addOrReplaceChild("leg3l_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.108F)),
            PartPose.offsetAndRotation(2.9335F, -0.3028F, 4.0377F, -0.5829F, 0.6283F, 0F));
        PartDefinition p_leg0r = p_body.addOrReplaceChild("leg0r", CubeListBuilder.create(),
            PartPose.offset(-3.5F, -3F, -2.5F));
        p_leg0r.addOrReplaceChild("leg0r_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.12F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, -2.5831F, 0F));
        p_leg0r.addOrReplaceChild("leg0r_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.123F)),
            PartPose.offsetAndRotation(-2.6447F, -0.3028F, -4.2325F, -0.5829F, -2.5831F, 0F));
        PartDefinition p_leg1r = p_body.addOrReplaceChild("leg1r", CubeListBuilder.create(),
            PartPose.offset(-4F, -3F, -0.5F));
        p_leg1r.addOrReplaceChild("leg1r_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.126F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, -1.9199F, 0F));
        p_leg1r.addOrReplaceChild("leg1r_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.129F)),
            PartPose.offsetAndRotation(-4.6898F, -0.3028F, -1.707F, -0.5829F, -1.9199F, 0F));
        PartDefinition p_leg2r = p_body.addOrReplaceChild("leg2r", CubeListBuilder.create(),
            PartPose.offset(-4F, -3F, 1.5F));
        p_leg2r.addOrReplaceChild("leg2r_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.132F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, -1.2566F, 0F));
        p_leg2r.addOrReplaceChild("leg2r_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.135F)),
            PartPose.offsetAndRotation(-4.7466F, -0.3028F, 1.5422F, -0.5829F, -1.2566F, 0F));
        PartDefinition p_leg3r = p_body.addOrReplaceChild("leg3r", CubeListBuilder.create(),
            PartPose.offset(-3.5F, -3F, 3F));
        p_leg3r.addOrReplaceChild("leg3r_thigh", CubeListBuilder.create()
                .texOffs(23, 23).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 5F, new CubeDeformation(0.138F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0.0606F, -0.6283F, 0F));
        p_leg3r.addOrReplaceChild("leg3r_shin", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F, new CubeDeformation(0.141F)),
            PartPose.offsetAndRotation(-2.9335F, -0.3028F, 4.0377F, -0.5829F, -0.6283F, 0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
