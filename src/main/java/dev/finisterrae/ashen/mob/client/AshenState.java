package dev.finisterrae.ashen.mob.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What an ashen mob model needs each frame: the walk and age from the base state, plus the mob's one pose number. */
public class AshenState extends LivingEntityRenderState {
    /** 0 at rest, up to 1 for a lunge, a puff or a flight */
    public float pose;
    /** body variant, for mobs with more than one */
    public int variant;
    /** whether the mob's removable part (back grass, ember ball) is there */
    public boolean part = true;
}
