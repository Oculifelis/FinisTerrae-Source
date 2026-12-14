package dev.finisterrae.client.model.gen;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RuneWispLayer {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4F, -4F, -4F, 8F, 8F, 8F, new CubeDeformation(0F))
            .texOffs(33, 0).addBox(-6F, -7F, -6F, 12F, 3F, 12F, new CubeDeformation(0F))
            .texOffs(33, 16).addBox(-6F, 4F, -6F, 12F, 3F, 12F, new CubeDeformation(0F))
            .texOffs(117, 0).addBox(-6F, -4F, -6F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(117, 11).addBox(-6F, -4F, 4F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(117, 22).addBox(4F, -4F, -6F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(117, 33).addBox(4F, -4F, 4F, 2F, 8F, 2F, new CubeDeformation(0F))
            .texOffs(98, 52).addBox(-2F, -10.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F))
            .texOffs(117, 44).addBox(-1F, -16F, -1F, 2F, 6F, 2F, new CubeDeformation(0F))
            .texOffs(98, 60).addBox(-2F, 7.5F, -2F, 4F, 3F, 4F, new CubeDeformation(0F)), PartPose.offset(0F, -12F, 0F));
        PartDefinition p_orbit = p_core.addOrReplaceChild("orbit", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.35F, 0F, 0.2F));
        PartDefinition p_orbit_ring = p_orbit.addOrReplaceChild("orbit_ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 1.5708F, 0F, 0F));
        PartDefinition p_orbit_ring_s0 = p_orbit_ring.addOrReplaceChild("orbit_ring_s0", CubeListBuilder.create()
            .texOffs(0, 85).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offset(0F, 0F, 0F));
        PartDefinition p_orbit_ring_s1 = p_orbit_ring.addOrReplaceChild("orbit_ring_s1", CubeListBuilder.create()
            .texOffs(19, 85).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0.5236F));
        PartDefinition p_orbit_ring_s2 = p_orbit_ring.addOrReplaceChild("orbit_ring_s2", CubeListBuilder.create()
            .texOffs(38, 85).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.0472F));
        PartDefinition p_orbit_ring_s3 = p_orbit_ring.addOrReplaceChild("orbit_ring_s3", CubeListBuilder.create()
            .texOffs(57, 85).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 1.5708F));
        PartDefinition p_orbit_ring_s4 = p_orbit_ring.addOrReplaceChild("orbit_ring_s4", CubeListBuilder.create()
            .texOffs(0, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.0944F));
        PartDefinition p_orbit_ring_s5 = p_orbit_ring.addOrReplaceChild("orbit_ring_s5", CubeListBuilder.create()
            .texOffs(19, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 2.618F));
        PartDefinition p_orbit_ring_s6 = p_orbit_ring.addOrReplaceChild("orbit_ring_s6", CubeListBuilder.create()
            .texOffs(38, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.1416F));
        PartDefinition p_orbit_ring_s7 = p_orbit_ring.addOrReplaceChild("orbit_ring_s7", CubeListBuilder.create()
            .texOffs(57, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 3.6652F));
        PartDefinition p_orbit_ring_s8 = p_orbit_ring.addOrReplaceChild("orbit_ring_s8", CubeListBuilder.create()
            .texOffs(76, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.1888F));
        PartDefinition p_orbit_ring_s9 = p_orbit_ring.addOrReplaceChild("orbit_ring_s9", CubeListBuilder.create()
            .texOffs(95, 88).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 4.7124F));
        PartDefinition p_orbit_ring_s10 = p_orbit_ring.addOrReplaceChild("orbit_ring_s10", CubeListBuilder.create()
            .texOffs(0, 91).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.236F));
        PartDefinition p_orbit_ring_s11 = p_orbit_ring.addOrReplaceChild("orbit_ring_s11", CubeListBuilder.create()
            .texOffs(19, 91).addBox(-4.1513F, 13.5F, -0.5F, 8F, 1F, 1F, new CubeDeformation(0F)), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 5.7596F));
        PartDefinition p_tab0 = p_orbit.addOrReplaceChild("tab0", CubeListBuilder.create()
            .texOffs(98, 0).addBox(-3.5F, -5F, -1F, 7F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(98, 68).addBox(-4F, -6F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(98, 73).addBox(-4F, 5F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(5.4519F, 0F, 12.8949F, 0F, 0.4F, 0F));
        PartDefinition p_tab1 = p_orbit.addOrReplaceChild("tab1", CubeListBuilder.create()
            .texOffs(98, 13).addBox(-3.5F, -5F, -1F, 7F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(98, 78).addBox(-4F, -6F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(0, 80).addBox(-4F, 5F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(12.8949F, 0F, -5.4519F, 0F, 1.9708F, 0F));
        PartDefinition p_tab2 = p_orbit.addOrReplaceChild("tab2", CubeListBuilder.create()
            .texOffs(98, 26).addBox(-3.5F, -5F, -1F, 7F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(23, 80).addBox(-4F, -6F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(46, 80).addBox(-4F, 5F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-5.4519F, 0F, -12.8949F, 0F, 3.5416F, 0F));
        PartDefinition p_tab3 = p_orbit.addOrReplaceChild("tab3", CubeListBuilder.create()
            .texOffs(98, 39).addBox(-3.5F, -5F, -1F, 7F, 10F, 2F, new CubeDeformation(0F))
            .texOffs(69, 80).addBox(-4F, -6F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F))
            .texOffs(92, 83).addBox(-4F, 5F, -1.5F, 8F, 1F, 3F, new CubeDeformation(0F)), PartPose.offsetAndRotation(-12.8949F, 0F, 5.4519F, 0F, 5.1124F, 0F));
        PartDefinition p_tail0 = p_core.addOrReplaceChild("tail0", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 9.5F, 0F, 0.45F, 0F, 0F));
        PartDefinition p_tail1 = p_tail0.addOrReplaceChild("tail1", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 15F, 0F, 0.12F, 0F, 0.072F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private RuneWispLayer() {
    }
}
