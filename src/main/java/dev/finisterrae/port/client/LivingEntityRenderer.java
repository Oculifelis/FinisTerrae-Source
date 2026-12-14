package dev.finisterrae.port.client;

import dev.finisterrae.port.ARGB;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;

/** The living-entity renderer of the newer versions: pose from the state, draw the body, then each layer. */
public abstract class LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
        extends EntityRenderer<T, S> implements RenderLayerParent<S, M> {
    protected M model;
    protected final List<RenderLayer<S, M>> layers = Lists.newArrayList();

    public LivingEntityRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context);
        this.model = model;
        this.shadowRadius = shadow;
    }

    public final boolean addLayer(RenderLayer<S, M> layer) {
        return this.layers.add(layer);
    }

    @Override
    public M getModel() {
        return this.model;
    }

    @Override
    public void submit(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        if (state.hasPose(Pose.SLEEPING)) {
            Direction bed = state.bedOrientation;
            if (bed != null) {
                float headOffset = state.eyeHeight - 0.1F;
                poseStack.translate(-bed.getStepX() * headOffset, 0.0F, -bed.getStepZ() * headOffset);
            }
        }
        float scale = state.scale;
        poseStack.scale(scale, scale, scale);
        this.setupRotations(state, poseStack, state.bodyRot, scale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(state, poseStack);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        boolean bodyVisible = this.isBodyVisible(state);
        boolean forceTransparent = !bodyVisible && !state.isInvisibleToPlayer;
        RenderType type = this.getRenderType(state, bodyVisible, forceTransparent, state.appearsGlowing());
        if (type != null) {
            int overlay = getOverlayCoords(state, this.getWhiteOverlayProgress(state));
            int base = forceTransparent ? 654311423 : -1;
            int tint = ARGB.multiply(base, this.getModelTint(state));
            collector.submitModel(this.model, state, poseStack, type, state.lightCoords, overlay, tint, null, state.outlineColor, null);
        }
        if (this.shouldRenderLayers(state) && !this.layers.isEmpty()) {
            this.model.setupAnim(state);
            for (RenderLayer<S, M> layer : this.layers) {
                layer.submit(poseStack, collector, state.lightCoords, state, state.yRot, state.xRot);
            }
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    protected boolean shouldRenderLayers(S state) {
        return true;
    }

    protected int getModelTint(S state) {
        return -1;
    }

    public abstract ResourceLocation getTextureLocation(S state);

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.getTextureLocation(this.createRenderState(entity, 1.0F));
    }

    protected @Nullable RenderType getRenderType(S state, boolean bodyVisible, boolean forceTransparent, boolean glowing) {
        ResourceLocation texture = this.getTextureLocation(state);
        if (forceTransparent) {
            return RenderType.itemEntityTranslucentCull(texture);
        } else if (bodyVisible) {
            return this.model.renderType(texture);
        } else {
            return glowing ? RenderType.outline(texture) : null;
        }
    }

    public static int getOverlayCoords(LivingEntityRenderState state, float whiteOverlayProgress) {
        return OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), OverlayTexture.v(state.hasRedOverlay));
    }

    protected boolean isBodyVisible(S state) {
        return !state.isInvisible;
    }

    private static float sleepDirectionToRotation(Direction direction) {
        return switch (direction) {
            case SOUTH -> 90.0F;
            case NORTH -> 270.0F;
            case EAST -> 180.0F;
            default -> 0.0F;
        };
    }

    protected boolean isShaking(S state) {
        return state.isFullyFrozen;
    }

    protected void setupRotations(S state, PoseStack poseStack, float bodyRot, float entityScale) {
        if (this.isShaking(state)) {
            bodyRot += (float) (Math.cos(Mth.floor(state.ageInTicks) * 3.25F) * Math.PI * 0.4F);
        }
        if (!state.hasPose(Pose.SLEEPING)) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        }
        if (state.deathTime > 0.0F) {
            float fall = (state.deathTime - 1.0F) / 20.0F * 1.6F;
            fall = Mth.sqrt(fall);
            if (fall > 1.0F) {
                fall = 1.0F;
            }
            poseStack.mulPose(Axis.ZP.rotationDegrees(fall * this.getFlipDegrees()));
        } else if (state.isAutoSpinAttack) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - state.xRot));
            poseStack.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * -75.0F));
        } else if (state.hasPose(Pose.SLEEPING)) {
            Direction bed = state.bedOrientation;
            float angle = bed != null ? sleepDirectionToRotation(bed) : bodyRot;
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.mulPose(Axis.ZP.rotationDegrees(this.getFlipDegrees()));
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        } else if (state.isUpsideDown) {
            poseStack.translate(0.0F, (state.boundingBoxHeight + 0.1F) / entityScale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    protected float getFlipDegrees() {
        return 90.0F;
    }

    protected float getWhiteOverlayProgress(S state) {
        return 0.0F;
    }

    protected void scale(S state, PoseStack poseStack) {
    }

    @Override
    protected boolean shouldShowName(T entity) {
        double dist = this.entityRenderDispatcher.distanceToSqr(entity);
        float max = entity.isDiscrete() ? 32.0F : 64.0F;
        if (dist >= max * max) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean visible = !entity.isInvisibleTo(player);
        if (entity != player) {
            Team team = entity.getTeam();
            Team mine = player.getTeam();
            if (team != null) {
                return switch (team.getNameTagVisibility()) {
                    case ALWAYS -> visible;
                    case NEVER -> false;
                    case HIDE_FOR_OTHER_TEAMS -> mine == null ? visible : team.isAlliedTo(mine) && (team.canSeeFriendlyInvisibles() || visible);
                    case HIDE_FOR_OWN_TEAM -> mine == null ? visible : !team.isAlliedTo(mine) && visible;
                };
            }
        }
        return Minecraft.renderNames() && entity != minecraft.getCameraEntity() && visible && !entity.isVehicle();
    }

    public boolean isEntityUpsideDown(T mob) {
        Component name = mob.getCustomName();
        return name != null && ("Dinnerbone".equals(name.getString()) || "Grumm".equals(name.getString()));
    }


    /** Baby scale as newer versions report it: 0.5 for babies, 1 otherwise. */
    protected static float ageScale(LivingEntity entity) {
        return entity.isBaby() ? 0.5F : 1.0F;
    }

    @Override
    public void extractRenderState(T entity, S state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        float headRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        state.bodyRot = solveBodyRot(entity, headRot, partialTicks);
        state.yRot = Mth.wrapDegrees(headRot - state.bodyRot);
        state.xRot = entity.getViewXRot(partialTicks);
        state.isUpsideDown = this.isEntityUpsideDown(entity);
        if (state.isUpsideDown) {
            state.xRot *= -1.0F;
            state.yRot *= -1.0F;
        }
        if (!entity.isPassenger() && entity.isAlive()) {
            state.walkAnimationPos = entity.walkAnimation.position(partialTicks);
            state.walkAnimationSpeed = entity.walkAnimation.speed(partialTicks);
        } else {
            state.walkAnimationPos = 0.0F;
            state.walkAnimationSpeed = 0.0F;
        }
        state.scale = entity.getScale();
        state.ageScale = ageScale(entity);
        state.pose = entity.getPose();
        state.bedOrientation = entity.getBedOrientation();
        if (state.bedOrientation != null) {
            state.eyeHeight = entity.getEyeHeight(Pose.STANDING);
        }
        state.isFullyFrozen = entity.isFullyFrozen();
        state.isBaby = entity.isBaby();
        state.isInWater = entity.isInWater();
        state.isAutoSpinAttack = entity.isAutoSpinAttack();
        state.hasRedOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
        state.deathTime = entity.deathTime > 0 ? entity.deathTime + partialTicks : 0.0F;
        Minecraft minecraft = Minecraft.getInstance();
        state.isInvisibleToPlayer = state.isInvisible && entity.isInvisibleTo(minecraft.player);
    }

    private static float solveBodyRot(LivingEntity entity, float headRot, float partialTicks) {
        if (entity.getVehicle() instanceof LivingEntity riding) {
            float bodyRot = Mth.rotLerp(partialTicks, riding.yBodyRotO, riding.yBodyRot);
            float headDiff = Mth.clamp(Mth.wrapDegrees(headRot - bodyRot), -85.0F, 85.0F);
            bodyRot = headRot - headDiff;
            if (Math.abs(headDiff) > 50.0F) {
                bodyRot += headDiff * 0.2F;
            }
            return bodyRot;
        }
        return Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
    }
}
