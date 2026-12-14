package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

@SuppressWarnings("unused")
public final class VoidSerpentLayer {
    private VoidSerpentLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create(),
            PartPose.offset(0F, 18F, 6F));
        PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -3F, -9F, 8F, 6F, 9F, new CubeDeformation(0F))
            .texOffs(47, 38).addBox(-3F, -2F, -14F, 6F, 3F, 5F, new CubeDeformation(0F))
            .texOffs(18, 38).addBox(-4F, -4.5F, -6F, 8F, 2F, 6F, new CubeDeformation(0F))
            .texOffs(45, 69).addBox(-4.5F, -2.5F, -7F, 1F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(52, 69).addBox(3.5F, -2.5F, -7F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
            .texOffs(35, 0).addBox(-3F, 0F, -10F, 6F, 2F, 10F, new CubeDeformation(0F)),
            PartPose.offset(0F, 1F, -3F));
        PartDefinition p_eyes = p_head.addOrReplaceChild("eyes", CubeListBuilder.create(),
            PartPose.offset(0F, -2F, -7F));
        PartDefinition p_spine1 = p_head.addOrReplaceChild("spine1", CubeListBuilder.create()
            .texOffs(68, 0).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 4F, new CubeDeformation(0F))
            .texOffs(108, 57).addBox(-1.5F, -4.5F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(95, 28).addBox(0F, -8.5F, 0F, 0F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 0F));
        PartDefinition p_spine2 = p_spine1.addOrReplaceChild("spine2", CubeListBuilder.create()
            .texOffs(91, 0).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 4F, new CubeDeformation(0F))
            .texOffs(0, 65).addBox(-1.5F, -4.5F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(104, 28).addBox(0F, -8.5F, 0F, 0F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine3 = p_spine2.addOrReplaceChild("spine3", CubeListBuilder.create()
            .texOffs(0, 16).addBox(-3.5F, -3.5F, 0F, 7F, 7F, 4F, new CubeDeformation(0F))
            .texOffs(11, 65).addBox(-1.5F, -4.5F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(113, 28).addBox(0F, -8.5F, 0F, 0F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine4 = p_spine3.addOrReplaceChild("spine4", CubeListBuilder.create()
            .texOffs(23, 16).addBox(-3F, -3F, 0F, 6F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(22, 65).addBox(-1.5F, -4F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(0, 38).addBox(0F, -8F, 0F, 0F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine5 = p_spine4.addOrReplaceChild("spine5", CubeListBuilder.create()
            .texOffs(44, 16).addBox(-3F, -3F, 0F, 6F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(33, 65).addBox(-1.5F, -4F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(9, 38).addBox(0F, -8F, 0F, 0F, 5F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine6 = p_spine5.addOrReplaceChild("spine6", CubeListBuilder.create()
            .texOffs(65, 16).addBox(-3F, -3F, 0F, 6F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(44, 65).addBox(-1.5F, -4F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(34, 48).addBox(0F, -7F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine7 = p_spine6.addOrReplaceChild("spine7", CubeListBuilder.create()
            .texOffs(86, 16).addBox(-3F, -3F, 0F, 6F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(55, 65).addBox(-1.5F, -4F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(43, 48).addBox(0F, -7F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine8 = p_spine7.addOrReplaceChild("spine8", CubeListBuilder.create()
            .texOffs(107, 16).addBox(-3F, -3F, 0F, 6F, 6F, 4F, new CubeDeformation(0F))
            .texOffs(66, 65).addBox(-1.5F, -4F, 1F, 3F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(52, 48).addBox(0F, -7F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine9 = p_spine8.addOrReplaceChild("spine9", CubeListBuilder.create()
            .texOffs(0, 28).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F))
            .texOffs(77, 65).addBox(-1F, -3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(61, 48).addBox(0F, -6.5F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine10 = p_spine9.addOrReplaceChild("spine10", CubeListBuilder.create()
            .texOffs(19, 28).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F))
            .texOffs(86, 65).addBox(-1F, -3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(70, 48).addBox(0F, -6.5F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine11 = p_spine10.addOrReplaceChild("spine11", CubeListBuilder.create()
            .texOffs(38, 28).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F))
            .texOffs(95, 65).addBox(-1F, -3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(79, 48).addBox(0F, -6.5F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine12 = p_spine11.addOrReplaceChild("spine12", CubeListBuilder.create()
            .texOffs(57, 28).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F))
            .texOffs(104, 65).addBox(-1F, -3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(88, 48).addBox(0F, -6.5F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine13 = p_spine12.addOrReplaceChild("spine13", CubeListBuilder.create()
            .texOffs(76, 28).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 4F, new CubeDeformation(0F))
            .texOffs(113, 65).addBox(-1F, -3.5F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(97, 48).addBox(0F, -6.5F, 0F, 0F, 4F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine14 = p_spine13.addOrReplaceChild("spine14", CubeListBuilder.create()
            .texOffs(70, 38).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(0, 69).addBox(-1F, -3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F))
            .texOffs(60, 57).addBox(0F, -5F, 0F, 0F, 3F, 4F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine15 = p_spine14.addOrReplaceChild("spine15", CubeListBuilder.create()
            .texOffs(87, 38).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(9, 69).addBox(-1F, -3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine16 = p_spine15.addOrReplaceChild("spine16", CubeListBuilder.create()
            .texOffs(104, 38).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(18, 69).addBox(-1F, -3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine17 = p_spine16.addOrReplaceChild("spine17", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(27, 69).addBox(-1F, -3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine18 = p_spine17.addOrReplaceChild("spine18", CubeListBuilder.create()
            .texOffs(17, 48).addBox(-2F, -2F, 0F, 4F, 4F, 4F, new CubeDeformation(0F))
            .texOffs(36, 69).addBox(-1F, -3F, 1F, 2F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine19 = p_spine18.addOrReplaceChild("spine19", CubeListBuilder.create()
            .texOffs(106, 48).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(59, 69).addBox(-0.5F, -2.5F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine20 = p_spine19.addOrReplaceChild("spine20", CubeListBuilder.create()
            .texOffs(0, 57).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(66, 69).addBox(-0.5F, -2.5F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine21 = p_spine20.addOrReplaceChild("spine21", CubeListBuilder.create()
            .texOffs(15, 57).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(73, 69).addBox(-0.5F, -2.5F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine22 = p_spine21.addOrReplaceChild("spine22", CubeListBuilder.create()
            .texOffs(30, 57).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(80, 69).addBox(-0.5F, -2.5F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine23 = p_spine22.addOrReplaceChild("spine23", CubeListBuilder.create()
            .texOffs(45, 57).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(87, 69).addBox(-0.5F, -2.5F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine24 = p_spine23.addOrReplaceChild("spine24", CubeListBuilder.create()
            .texOffs(69, 57).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(94, 69).addBox(-0.5F, -2F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine25 = p_spine24.addOrReplaceChild("spine25", CubeListBuilder.create()
            .texOffs(82, 57).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(101, 69).addBox(-0.5F, -2F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        PartDefinition p_spine26 = p_spine25.addOrReplaceChild("spine26", CubeListBuilder.create()
            .texOffs(95, 57).addBox(-1F, -1F, 0F, 2F, 2F, 4F, new CubeDeformation(0F))
            .texOffs(108, 69).addBox(-0.5F, -2F, 1F, 1F, 1F, 2F, new CubeDeformation(0F)),
            PartPose.offset(0F, 0F, 4F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
