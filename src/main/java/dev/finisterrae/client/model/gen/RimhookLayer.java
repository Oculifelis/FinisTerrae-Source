package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RimhookLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-7F, -7F, -7F, 14F, 7F, 14F, new CubeDeformation(0F))
            .texOffs(57, 0).addBox(-5F, -12F, -5F, 10F, 5F, 10F, new CubeDeformation(0F))
            .texOffs(68, 22).addBox(-3.5F, -13F, -3.5F, 7F, 1F, 7F, new CubeDeformation(0F))
            .texOffs(32, 42).addBox(-2.5F, -10F, -5.4F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(37, 42).addBox(1.5F, -10F, -5.4F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 24F, 0F));
        PartDefinition p_plate0 = p_body.addOrReplaceChild("plate0", CubeListBuilder.create()
            .texOffs(98, 0).addBox(-2.5F, -8F, -1F, 5F, 8F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, -6.6F, 0.3F, 0F, 0F));
        PartDefinition p_plate1 = p_body.addOrReplaceChild("plate1", CubeListBuilder.create()
            .texOffs(97, 22).addBox(-2.5F, -6F, -1F, 5F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.37F, 0F, -5.37F, 0.42F, -0.7854F, 0F));
        PartDefinition p_plate2 = p_body.addOrReplaceChild("plate2", CubeListBuilder.create()
            .texOffs(113, 0).addBox(-2.5F, -8F, -1F, 5F, 8F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(6.6F, 0F, 0F, 0.3F, -1.5708F, 0F));
        PartDefinition p_plate3 = p_body.addOrReplaceChild("plate3", CubeListBuilder.create()
            .texOffs(112, 22).addBox(-2.5F, -6F, -1F, 5F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.37F, 0F, 5.37F, 0.42F, -2.3562F, 0F));
        PartDefinition p_plate4 = p_body.addOrReplaceChild("plate4", CubeListBuilder.create()
            .texOffs(0, 22).addBox(-2.5F, -8F, -1F, 5F, 8F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 6.6F, 0.3F, -3.1416F, 0F));
        PartDefinition p_plate5 = p_body.addOrReplaceChild("plate5", CubeListBuilder.create()
            .texOffs(0, 33).addBox(-2.5F, -6F, -1F, 5F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.37F, 0F, 5.37F, 0.42F, -3.927F, 0F));
        PartDefinition p_plate6 = p_body.addOrReplaceChild("plate6", CubeListBuilder.create()
            .texOffs(15, 22).addBox(-2.5F, -8F, -1F, 5F, 8F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-6.6F, 0F, 0F, 0.3F, -4.7124F, 0F));
        PartDefinition p_plate7 = p_body.addOrReplaceChild("plate7", CubeListBuilder.create()
            .texOffs(15, 33).addBox(-2.5F, -6F, -1F, 5F, 6F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.37F, 0F, -5.37F, 0.42F, -5.4978F, 0F));
        PartDefinition p_valve_l = p_body.addOrReplaceChild("valve_l", CubeListBuilder.create()
            .texOffs(30, 22).addBox(-3F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(3.5F, -12F, 0F, 0F, 0F, 0.45F));
        PartDefinition p_valve_r = p_body.addOrReplaceChild("valve_r", CubeListBuilder.create()
            .texOffs(49, 22).addBox(0F, -3F, -3F, 3F, 3F, 6F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-3.5F, -12F, 0F, 0F, 0F, -0.45F));
        PartDefinition p_cirrus0 = p_body.addOrReplaceChild("cirrus0", CubeListBuilder.create()
            .texOffs(69, 33).addBox(-2F, -7F, 0F, 4F, 7F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.77F, -12F, -1.77F, 0.55F, -0.7854F, 0F));
        PartDefinition p_cirrus1 = p_body.addOrReplaceChild("cirrus1", CubeListBuilder.create()
            .texOffs(78, 33).addBox(-2F, -7F, 0F, 4F, 7F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1.77F, -12F, 1.77F, 0.55F, -2.3562F, 0F));
        PartDefinition p_cirrus2 = p_body.addOrReplaceChild("cirrus2", CubeListBuilder.create()
            .texOffs(87, 33).addBox(-2F, -7F, 0F, 4F, 7F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.77F, -12F, 1.77F, 0.55F, -3.927F, 0F));
        PartDefinition p_cirrus3 = p_body.addOrReplaceChild("cirrus3", CubeListBuilder.create()
            .texOffs(96, 33).addBox(-2F, -7F, 0F, 4F, 7F, 0F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-1.77F, -12F, -1.77F, 0.55F, -5.4978F, 0F));
        PartDefinition p_tongue0 = p_body.addOrReplaceChild("tongue0", CubeListBuilder.create()
            .texOffs(30, 33).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, -13F, 0F));
        PartDefinition p_tongue1 = p_tongue0.addOrReplaceChild("tongue1", CubeListBuilder.create()
            .texOffs(43, 33).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -4F, 0F, 0.12F, 0F, 0F));
        PartDefinition p_tongue2 = p_tongue1.addOrReplaceChild("tongue2", CubeListBuilder.create()
            .texOffs(56, 33).addBox(-1.5F, -4F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -4F, 0F, 0.12F, 0F, 0F));
        PartDefinition p_tongue3 = p_tongue2.addOrReplaceChild("tongue3", CubeListBuilder.create()
            .texOffs(105, 33).addBox(-1F, -4F, -1F, 2F, 4F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -4F, 0F, 0.12F, 0F, 0F));
        PartDefinition p_tongue4 = p_tongue3.addOrReplaceChild("tongue4", CubeListBuilder.create()
            .texOffs(114, 33).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -4F, 0F, 0.12F, 0F, 0F));
        PartDefinition p_tongue5 = p_tongue4.addOrReplaceChild("tongue5", CubeListBuilder.create()
            .texOffs(0, 42).addBox(-1F, -3F, -1F, 2F, 3F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, 0F, 0.12F, 0F, 0F));
        PartDefinition p_hook = p_tongue5.addOrReplaceChild("hook", CubeListBuilder.create()
            .texOffs(9, 42).addBox(-1F, -2F, -1F, 2F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(23, 42).addBox(-1F, -2F, -3F, 2F, 1F, 2F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -3F, 0F, 0.5F, 0F, 0F));
        PartDefinition p_barb = p_hook.addOrReplaceChild("barb", CubeListBuilder.create()
            .texOffs(18, 42).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, -2F, -3F, -0.9F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private RimhookLayer() {
    }
}
