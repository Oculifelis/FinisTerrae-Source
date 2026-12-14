package dev.finisterrae.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

/**
 * State-driven entity renderer on top of this version's direct renderer: each frame it fills a fresh state from the
 * entity, then hands it to submit. Calling super.submit draws the leash and name tag as the base renderer does.
 */
public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> extends net.minecraft.client.renderer.entity.EntityRenderer<T> {
    private T frameEntity;
    private float frameYaw;
    private MultiBufferSource frameBuffers;

    protected EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public abstract S createRenderState();

    public final S createRenderState(T entity, float partialTicks) {
        S state = this.createRenderState();
        this.extractRenderState(entity, state, partialTicks);
        return state;
    }

    public void extractRenderState(T entity, S state, float partialTicks) {
        state.entityType = entity.getType();
        state.id = entity.getId();
        state.x = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        state.y = Mth.lerp(partialTicks, entity.yOld, entity.getY());
        state.z = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        state.isInvisible = entity.isInvisible();
        state.partialTick = partialTicks;
        state.ageInTicks = entity.tickCount + partialTicks;
        state.boundingBoxWidth = entity.getBbWidth();
        state.boundingBoxHeight = entity.getBbHeight();
        state.eyeHeight = entity.getEyeHeight();
        state.isDiscrete = entity.isDiscrete();
        state.displayFireAnimation = entity.displayFireAnimation();
        state.shadowRadius = this.shadowRadius;
        if (this.entityRenderDispatcher.camera != null) {
            state.distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr(entity);
        }
        state.outlineColor = entity.isCurrentlyGlowing() ? entity.getTeamColor() | 0xFF000000 : 0;
    }

    @Override
    public void render(T entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        S state = this.createRenderState(entity, partialTicks);
        state.lightCoords = light;
        T prevEntity = this.frameEntity;
        float prevYaw = this.frameYaw;
        MultiBufferSource prevBuffers = this.frameBuffers;
        this.frameEntity = entity;
        this.frameYaw = yaw;
        this.frameBuffers = buffers;
        try {
            this.submit(state, poseStack, new SubmitNodeCollector(buffers), CameraRenderState.of(this.entityRenderDispatcher.camera));
        } finally {
            this.frameEntity = prevEntity;
            this.frameYaw = prevYaw;
            this.frameBuffers = prevBuffers;
        }
    }

    /** Draws the leash and the name tag; subclasses draw their own geometry and then call this. */
    public void submit(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (this.frameEntity != null) {
            super.render(this.frameEntity, this.frameYaw, state.partialTick, poseStack, this.frameBuffers, state.lightCoords);
        }
    }

    @Override
    public boolean shouldRender(T entity, Frustum culler, double camX, double camY, double camZ) {
        if (!entity.shouldRender(camX, camY, camZ)) {
            return false;
        }
        if (!this.affectedByCulling(entity)) {
            return true;
        }
        AABB box = this.getBoundingBoxForCulling(entity).inflate(0.5);
        if (box.hasNaN() || box.getSize() == 0.0) {
            box = new AABB(entity.getX() - 2.0, entity.getY() - 2.0, entity.getZ() - 2.0, entity.getX() + 2.0, entity.getY() + 2.0, entity.getZ() + 2.0);
        }
        if (culler.isVisible(box)) {
            return true;
        }
        if (entity instanceof Leashable leashable) {
            Entity holder = leashable.getLeashHolder();
            if (holder != null) {
                return culler.isVisible(holder.getBoundingBoxForCulling());
            }
        }
        return false;
    }

    protected AABB getBoundingBoxForCulling(T entity) {
        return entity.getBoundingBoxForCulling();
    }

    protected boolean affectedByCulling(T entity) {
        return !entity.noCulling;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
