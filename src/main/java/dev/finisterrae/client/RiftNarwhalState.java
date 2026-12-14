package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Rift Narwhal's model needs each frame. */
public class RiftNarwhalState extends LivingEntityRenderState {
    /** 0 swimming .. 1 charging (head down, tusk levelled) */
    public float charge;
}
