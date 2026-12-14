package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RiftNarwhalLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5F, -5F, -10F, 10F, 9F, 18F, new CubeDeformation(0F))
            .texOffs(57, 0).addBox(-4F, 3F, -9F, 8F, 2F, 15F, new CubeDeformation(0F))
            .texOffs(76, 53).addBox(-1F, -6F, -8F, 2F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(87, 53).addBox(-1F, -6F, -4F, 2F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(98, 53).addBox(-1F, -6F, 0F, 2F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(109, 53).addBox(-0.5F, -6F, 4F, 1F, 1F, 2F, new CubeDeformation(0F)), PartPose.offset(0F, 14F, 0F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(33, 28).addBox(-4F, -4F, -6F, 8F, 8F, 6F, new CubeDeformation(0F))
            .texOffs(27, 44).addBox(-3F, -4.5F, -7F, 6F, 5F, 2F, new CubeDeformation(0F))
            .texOffs(44, 44).addBox(-3F, 3F, -5F, 6F, 1F, 5F, new CubeDeformation(0F))
            .texOffs(42, 53).addBox(-3.5F, 1F, -7F, 7F, 2F, 2F, new CubeDeformation(0F))
            .texOffs(116, 53).addBox(-4.5F, -1F, -4F, 1F, 1F, 1F, new CubeDeformation(0F))
            .texOffs(121, 53).addBox(3.5F, -1F, -4F, 1F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, -1F, -10F));
        PartDefinition p_tusk = p_head.addOrReplaceChild("tusk", CubeListBuilder.create()
            .texOffs(62, 28).addBox(-1F, -1F, -10F, 2F, 2F, 10F, new CubeDeformation(0F)), PartPose.offsetAndRotation(1F, -1F, -7F, 0.05F, 0.08F, 0F));
        PartDefinition p_tusk_tip = p_tusk.addOrReplaceChild("tusk_tip", CubeListBuilder.create()
            .texOffs(110, 28).addBox(-0.5F, -0.5F, -8F, 1F, 1F, 8F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, -10F));
        PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-3.5F, -3F, 0F, 7F, 6F, 9F, new CubeDeformation(0F))
            .texOffs(0, 44).addBox(-3F, 3F, 0F, 6F, 1F, 7F, new CubeDeformation(0F)), PartPose.offset(0F, -1F, 8F));
        PartDefinition p_tail2 = p_tail.addOrReplaceChild("tail2", CubeListBuilder.create()
            .texOffs(87, 28).addBox(-2F, -2F, 0F, 4F, 4F, 7F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 9F, 0.08F, 0F, 0F));
        PartDefinition p_fluke = p_tail2.addOrReplaceChild("fluke", CubeListBuilder.create()
            .texOffs(61, 53).addBox(-2F, -0.5F, 0F, 4F, 1F, 3F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 7F));
        PartDefinition p_fluke_l = p_fluke.addOrReplaceChild("fluke_l", CubeListBuilder.create()
            .texOffs(67, 44).addBox(0F, -0.5F, 0F, 6F, 1F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, 0F, 0F, 0F, -0.35F, 0F));
        PartDefinition p_fin_l = p_body.addOrReplaceChild("fin_l", CubeListBuilder.create()
            .texOffs(0, 53).addBox(0F, 0F, -2F, 6F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5F, 2F, -5F, 0.2F, 0F, -0.5F));
        PartDefinition p_fluke_r = p_fluke.addOrReplaceChild("fluke_r", CubeListBuilder.create()
            .texOffs(90, 44).addBox(-6F, -0.5F, 0F, 6F, 1F, 5F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-2F, 0F, 0F, 0F, 0.35F, 0F));
        PartDefinition p_fin_r = p_body.addOrReplaceChild("fin_r", CubeListBuilder.create()
            .texOffs(21, 53).addBox(-6F, 0F, -2F, 6F, 1F, 4F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5F, 2F, -5F, 0.2F, 0F, 0.5F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private RiftNarwhalLayer() {
    }
}
