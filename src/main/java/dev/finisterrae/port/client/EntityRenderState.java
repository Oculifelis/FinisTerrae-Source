package dev.finisterrae.port.client;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Per-frame snapshot of an entity, filled before drawing, as the newer renderers expect. */
public class EntityRenderState {
    public EntityType<?> entityType;
    public double x;
    public double y;
    public double z;
    public float ageInTicks;
    public float boundingBoxWidth;
    public float boundingBoxHeight;
    public float eyeHeight;
    public double distanceToCameraSq;
    public boolean isInvisible;
    public boolean isDiscrete;
    public boolean displayFireAnimation;
    public int lightCoords = 15728880;
    public int outlineColor = 0;
    public @Nullable Component nameTag;
    public float shadowRadius;
    public float partialTick;
    /** entity id, kept for layers that look the entity up again */
    public int id;

    public boolean appearsGlowing() {
        return this.outlineColor != 0;
    }
}
