package dev.finisterrae.phasef.critter.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What a critter model needs each frame. */
public class CritterState extends LivingEntityRenderState {
    /** marrow mite only: 0..1 through a drill, or -1 when not drilling */
    public float drill = -1.0F;
}
