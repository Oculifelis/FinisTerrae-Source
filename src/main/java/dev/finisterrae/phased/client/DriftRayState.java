package dev.finisterrae.phased.client;

import dev.finisterrae.port.client.LivingEntityRenderState;

/** What the Drift Ray's model needs each frame. */
public class DriftRayState extends LivingEntityRenderState {
    /** wing beat phase, radians */
    public float flap;
}
