package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Void Louse's model needs each frame. */
public class VoidLouseState extends LivingEntityRenderState {
    /** 0 walking .. 1 rolled into a ball */
    public float roll;
}
