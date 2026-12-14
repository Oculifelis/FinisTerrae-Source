package dev.finisterrae.client;

import dev.finisterrae.port.client.LivingEntityRenderState;

/** What the Rimhook's model needs each frame. */
public class RimhookState extends LivingEntityRenderState {
    /** 0 shut .. 1 open */
    public float open;
    /** 0 tongue loose .. 1 curled round a held player */
    public float grab;
}
