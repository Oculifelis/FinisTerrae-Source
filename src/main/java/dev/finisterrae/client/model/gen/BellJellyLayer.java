package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class BellJellyLayer {
    private BellJellyLayer() {}

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p_bell = mesh.getRoot().addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(35, 1).addBox(-3.5F, -6.2F, -3.5F, 7F, 6F, 7F, new CubeDeformation(0.072F))
                .texOffs(35, 1).addBox(-3F, -7.2F, -3F, 6F, 1F, 6F, new CubeDeformation(0.075F))
                .texOffs(1, 35).addBox(-2F, -7.8F, -2F, 4F, 0.6F, 4F, new CubeDeformation(0.078F))
                .texOffs(1, 1).addBox(-3.7F, -0.6F, -3.7F, 7.4F, 0.8F, 7.4F, new CubeDeformation(0.081F))
                .texOffs(35, 35).addBox(-1F, -4.6F, -1F, 2F, 2.4F, 2F, new CubeDeformation(0.084F)),
            PartPose.offset(0F, 11.2F, 0F));
        PartDefinition p_tent_lb = p_bell.addOrReplaceChild("tent_lb", CubeListBuilder.create(),
            PartPose.offset(3F, 0F, 3F));
        p_tent_lb.addOrReplaceChild("tent_lb_r0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 5.9399F, new CubeDeformation(0.054F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, -1.3533F, 0.3588F, 0F));
        p_tent_lb.addOrReplaceChild("tent_lb_r1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.4778F, new CubeDeformation(0.057F)),
            PartPose.offsetAndRotation(0.45F, 5.8F, 1.2F, -1.1843F, 0.1853F, 0F));
        p_tent_lb.addOrReplaceChild("tent_lb_r2", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.9587F, new CubeDeformation(0.06F)),
            PartPose.offsetAndRotation(-0.8F, 0F, 0F, -1.3171F, 0.2684F, 0F));
        p_tent_lb.addOrReplaceChild("tent_lb_r3", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.0555F, new CubeDeformation(0.063F)),
            PartPose.offsetAndRotation(-0.47F, 4.8F, 1.2F, -0.9714F, 0.0968F, 0F));
        p_tent_lb.addOrReplaceChild("tent_lb_r4", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.2479F, new CubeDeformation(0.066F)),
            PartPose.offsetAndRotation(0F, 0F, -0.8F, -1.2643F, 0.3588F, 0F));
        p_tent_lb.addOrReplaceChild("tent_lb_r5", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.1339F, new CubeDeformation(0.069F)),
            PartPose.offsetAndRotation(0.45F, 4.05F, 0.4F, -0.7655F, 0.1019F, 0F));
        PartDefinition p_tent_lf = p_bell.addOrReplaceChild("tent_lf", CubeListBuilder.create(),
            PartPose.offset(3F, 0F, -3F));
        p_tent_lf.addOrReplaceChild("tent_lf_r0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 5.9399F, new CubeDeformation(0.036F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, -1.3533F, 0.3588F, 0F));
        p_tent_lf.addOrReplaceChild("tent_lf_r1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.4778F, new CubeDeformation(0.039F)),
            PartPose.offsetAndRotation(0.45F, 5.8F, 1.2F, -1.1843F, 0.1853F, 0F));
        p_tent_lf.addOrReplaceChild("tent_lf_r2", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.9587F, new CubeDeformation(0.042F)),
            PartPose.offsetAndRotation(-0.8F, 0F, 0F, -1.3171F, 0.2684F, 0F));
        p_tent_lf.addOrReplaceChild("tent_lf_r3", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.0555F, new CubeDeformation(0.045F)),
            PartPose.offsetAndRotation(-0.47F, 4.8F, 1.2F, -0.9714F, 0.0968F, 0F));
        p_tent_lf.addOrReplaceChild("tent_lf_r4", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.2479F, new CubeDeformation(0.048F)),
            PartPose.offsetAndRotation(0F, 0F, 0.8F, -1.2643F, 0.3588F, 0F));
        p_tent_lf.addOrReplaceChild("tent_lf_r5", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.1339F, new CubeDeformation(0.051F)),
            PartPose.offsetAndRotation(0.45F, 4.05F, 2F, -0.7655F, 0.1019F, 0F));
        PartDefinition p_tent_rb = p_bell.addOrReplaceChild("tent_rb", CubeListBuilder.create(),
            PartPose.offset(-3F, 0F, 3F));
        p_tent_rb.addOrReplaceChild("tent_rb_r0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 5.9399F, new CubeDeformation(0.018F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, -1.3533F, -0.3588F, 0F));
        p_tent_rb.addOrReplaceChild("tent_rb_r1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.4778F, new CubeDeformation(0.021F)),
            PartPose.offsetAndRotation(-0.45F, 5.8F, 1.2F, -1.1843F, -0.1853F, 0F));
        p_tent_rb.addOrReplaceChild("tent_rb_r2", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.9587F, new CubeDeformation(0.024F)),
            PartPose.offsetAndRotation(0.8F, 0F, 0F, -1.3171F, -0.2684F, 0F));
        p_tent_rb.addOrReplaceChild("tent_rb_r3", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.0555F, new CubeDeformation(0.027F)),
            PartPose.offsetAndRotation(0.47F, 4.8F, 1.2F, -0.9714F, -0.0968F, 0F));
        p_tent_rb.addOrReplaceChild("tent_rb_r4", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.2479F, new CubeDeformation(0.03F)),
            PartPose.offsetAndRotation(0F, 0F, -0.8F, -1.2643F, -0.3588F, 0F));
        p_tent_rb.addOrReplaceChild("tent_rb_r5", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.1339F, new CubeDeformation(0.033F)),
            PartPose.offsetAndRotation(-0.45F, 4.05F, 0.4F, -0.7655F, -0.1019F, 0F));
        PartDefinition p_tent_rf = p_bell.addOrReplaceChild("tent_rf", CubeListBuilder.create(),
            PartPose.offset(-3F, 0F, -3F));
        p_tent_rf.addOrReplaceChild("tent_rf_r0", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 5.9399F, new CubeDeformation(0F)),
            PartPose.offsetAndRotation(0F, 0F, 0F, -1.3533F, -0.3588F, 0F));
        p_tent_rf.addOrReplaceChild("tent_rf_r1", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.4778F, new CubeDeformation(0.003F)),
            PartPose.offsetAndRotation(-0.45F, 5.8F, 1.2F, -1.1843F, -0.1853F, 0F));
        p_tent_rf.addOrReplaceChild("tent_rf_r2", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.9587F, new CubeDeformation(0.006F)),
            PartPose.offsetAndRotation(0.8F, 0F, 0F, -1.3171F, -0.2684F, 0F));
        p_tent_rf.addOrReplaceChild("tent_rf_r3", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.0555F, new CubeDeformation(0.009F)),
            PartPose.offsetAndRotation(0.47F, 4.8F, 1.2F, -0.9714F, -0.0968F, 0F));
        p_tent_rf.addOrReplaceChild("tent_rf_r4", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.3F, -0.3F, 0F, 0.6F, 0.6F, 4.2479F, new CubeDeformation(0.012F)),
            PartPose.offsetAndRotation(0F, 0F, 0.8F, -1.2643F, -0.3588F, 0F));
        p_tent_rf.addOrReplaceChild("tent_rf_r5", CubeListBuilder.create()
                .texOffs(1, 1).addBox(-0.25F, -0.25F, 0F, 0.5F, 0.5F, 6.1339F, new CubeDeformation(0.015F)),
            PartPose.offsetAndRotation(-0.45F, 4.05F, 2F, -0.7655F, -0.1019F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
