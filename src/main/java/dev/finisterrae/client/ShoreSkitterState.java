package dev.finisterrae.client;

import dev.finisterrae.port.client.LivingEntityRenderState;

/** What the Shore Skitter's model needs each frame. */
public class ShoreSkitterState extends LivingEntityRenderState {
    /** 0 sucker carried .. 1 pressed to the ground */
    public float feed;
}
