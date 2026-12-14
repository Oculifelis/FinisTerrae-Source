package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class ChainedThrallLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_hips = root.addOrReplaceChild("hips", CubeListBuilder.create()
            .texOffs(0, 19).addBox(-4.5F, -2F, -3F, 9F, 5F, 6F, new CubeDeformation(0F)), PartPose.offset(0F, 10F, 0F));
        PartDefinition p_leg_l = p_hips.addOrReplaceChild("leg_l", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2F, 0F, -2F, 4F, 14F, 4F, new CubeDeformation(0F))
            .texOffs(29, 31).addBox(-2.5F, 9F, -2.5F, 5F, 2F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2.5F, 0F, 0F, 0.2F, 0F, 0F));
        PartDefinition p_leg_r = p_hips.addOrReplaceChild("leg_r", CubeListBuilder.create()
            .texOffs(17, 0).addBox(-2F, 0F, -2F, 4F, 14F, 4F, new CubeDeformation(0F))
            .texOffs(29, 39).addBox(-2.5F, 9F, -2.5F, 5F, 2F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2.5F, 0F, 0F, -0.2F, 0F, 0F));
        PartDefinition p_torso = p_hips.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(34, 0).addBox(-4.5F, -12F, -2.5F, 9F, 12F, 5F, new CubeDeformation(0F))
            .texOffs(0, 49).addBox(-4F, -10F, -3F, 8F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(50, 50).addBox(-4F, -6F, -3F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1F, 0F, 0.7F, 0F, 0F));
        PartDefinition p_yoke = p_torso.addOrReplaceChild("yoke", CubeListBuilder.create()
            .texOffs(51, 30).addBox(-14F, -3F, -3F, 28F, 5F, 6F, new CubeDeformation(0F))
            .texOffs(92, 0).addBox(-15F, -4F, -3.5F, 3F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(92, 15).addBox(12F, -4F, -3.5F, 3F, 7F, 7F, new CubeDeformation(0F))
            .texOffs(98, 48).addBox(-2F, -2F, -4F, 4F, 3F, 1F, new CubeDeformation(0F))
            .texOffs(43, 47).addBox(-12F, -1.5F, -4F, 2F, 2F, 1F, new CubeDeformation(0F))
            .texOffs(109, 48).addBox(10F, -1.5F, -4F, 2F, 2F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -12F, 0F, -0.4F, 0F, 0F));
        PartDefinition p_yc_m11 = p_yoke.addOrReplaceChild("yc-11", CubeListBuilder.create()
            .texOffs(100, 42).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(120, 26).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(109, 42).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(-13.2F, 2F, 0F));
        PartDefinition p_yc11 = p_yoke.addOrReplaceChild("yc11", CubeListBuilder.create()
            .texOffs(118, 42).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(120, 34).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(25, 47).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F)), PartPose.offset(13.2F, 2F, 0F));
        PartDefinition p_arm_l = p_yoke.addOrReplaceChild("arm_l", CubeListBuilder.create()
            .texOffs(113, 0).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 1.4F));
        PartDefinition p_arm_r = p_yoke.addOrReplaceChild("arm_r", CubeListBuilder.create()
            .texOffs(113, 13).addBox(-1.5F, -1F, -1.5F, 3F, 9F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, -1.4F));
        PartDefinition p_head = p_yoke.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(63, 0).addBox(-3.5F, -7F, -6F, 7F, 8F, 7F, new CubeDeformation(0F))
            .texOffs(50, 42).addBox(-2.5F, -9F, -5F, 5F, 2F, 5F, new CubeDeformation(0F))
            .texOffs(116, 48).addBox(-2.5F, -4F, -6.5F, 2F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(69, 50).addBox(0.5F, -4F, -6.5F, 2F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(0, 31).addBox(-3.5F, 0F, -6F, 7F, 1F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -1F, -3F, -0.3F, 0F, 0F));
        PartDefinition p_ball_ch = root.addOrReplaceChild("ball_ch", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 21F, 2F, 1.6F, 0F, 0F));
        PartDefinition p_bch = p_ball_ch.addOrReplaceChild("bch", CubeListBuilder.create()
            .texOffs(34, 47).addBox(-1.5F, 0F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(71, 42).addBox(-0.5F, 3F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F))
            .texOffs(89, 48).addBox(-1.5F, 6F, -0.5F, 3F, 4F, 1F, new CubeDeformation(0F))
            .texOffs(80, 42).addBox(-0.5F, 9F, -1.5F, 1F, 4F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_ball = root.addOrReplaceChild("ball", CubeListBuilder.create()
            .texOffs(0, 40).addBox(-4F, -2F, -2F, 8F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(34, 18).addBox(-2F, -4F, -2F, 4F, 8F, 4F, new CubeDeformation(0F))
            .texOffs(63, 16).addBox(-2F, -2F, -4F, 4F, 4F, 8F, new CubeDeformation(0F))
            .texOffs(89, 42).addBox(-1F, -2F, -4.5F, 2F, 2F, 3F, new CubeDeformation(0F)), PartPose.offset(2.5F, 20F, 16F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private ChainedThrallLayer() {
    }
}
