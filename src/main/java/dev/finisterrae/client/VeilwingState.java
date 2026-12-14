package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Veilwing's model needs each frame. */
public class VeilwingState extends LivingEntityRenderState {
    /** 0 = idle clip, 1 = fly clip */
    public float fly;
    /** nose up or down with its climb, degrees */
    public float pitch;
    /** roll into turns, degrees, positive = left wing down */
    public float bank;
}
