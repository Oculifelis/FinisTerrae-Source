package dev.finisterrae.client;

import dev.finisterrae.client.model.VoidSerpentModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Void Serpent's model needs each frame. */
public class VoidSerpentState extends LivingEntityRenderState {
    public int phase;
    /** 0 = idle clip, 1 = swim clip */
    public float swim;
    /** each spine bone's yaw and pitch relative to the bone in front of it, in degrees, so the body trails its path */
    public final float[] spineYaw = new float[VoidSerpentModel.SPINES];
    public final float[] spinePitch = new float[VoidSerpentModel.SPINES];
}
