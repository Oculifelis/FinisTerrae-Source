package dev.finisterrae.phaseh.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the ghost ship crew and captain models need: the look, a per-mob phase so a crowd is out of step, and the move. */
public class CrewRenderState extends LivingEntityRenderState {
    public int variant;
    public float phase;
    public int attack;
    public float attackAge;
}
