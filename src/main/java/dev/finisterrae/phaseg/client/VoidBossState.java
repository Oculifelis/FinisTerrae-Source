package dev.finisterrae.phaseg.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What a void creature's model needs each frame. */
public class VoidBossState extends LivingEntityRenderState {
    public int action;
    public int phase;
    /** bit i set when organ i is broken */
    public int organs;
    public float bodyScale = 1.0F;
    public float halfHeight;
    /** each segment's yaw and pitch relative to the segment in front of it, in degrees */
    public float[] yaw = new float[0];
    public float[] pitch = new float[0];
}
