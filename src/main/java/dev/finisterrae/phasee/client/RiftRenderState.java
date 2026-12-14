package dev.finisterrae.phasee.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** What the rift renderer needs from a rift each frame. */
public class RiftRenderState extends EntityRenderState {
    public float channel;
    /** 0xRRGGBB colour of the tear. */
    public int tint = 0xC896FF;
    public float width;
    public float height;
    /** True when the local player's Shard Lens shows this rift: it is then also drawn through walls. */
    public boolean lensed;
}
