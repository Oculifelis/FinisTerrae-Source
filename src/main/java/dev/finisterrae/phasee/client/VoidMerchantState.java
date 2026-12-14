package dev.finisterrae.phasee.client;

import dev.finisterrae.port.client.LivingEntityRenderState;

/** What the void merchant's model needs each frame. */
public class VoidMerchantState extends LivingEntityRenderState {
    /** how far through the offer clip he is, in seconds (0 = not offering) */
    public float offerSeconds;
}
