package dev.finisterrae.phased.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Drift Ray's model needs each frame. */
public class DriftRayState extends LivingEntityRenderState {
    /** wing beat phase, radians */
    public float flap;
}
