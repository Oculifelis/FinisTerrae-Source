package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Shore Skitter's model needs each frame. */
public class ShoreSkitterState extends LivingEntityRenderState {
    /** 0 sucker carried .. 1 pressed to the ground */
    public float feed;
}
