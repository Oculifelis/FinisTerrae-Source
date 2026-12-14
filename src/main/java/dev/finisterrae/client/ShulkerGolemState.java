package dev.finisterrae.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the Shulker Golem's model needs each frame. */
public class ShulkerGolemState extends LivingEntityRenderState {
    public int state;
    /** ticks (with partial tick) since the current state began, counted on the client */
    public float stateTime;
    public int stateLength;
    public int stabLeg;
    public boolean arms;
    public boolean coreBare;
    public float beamYaw;
    public float beamPitch;
    public float beamLength;
    public float age;
}
