package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Citadel mobs' models need each frame. */
public class CitadelState extends LivingEntityRenderState {
    /** 0..1 through a melee swing */
    public float attack;
    /** a beam sentinel is firing */
    public boolean firing;
    /** Sentinel cape swing (spring, radians): back and sideways */
    public float capeX, capeZ;
}
