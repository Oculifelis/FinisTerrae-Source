package dev.finisterrae.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.edge.VoidBobber;
import dev.finisterrae.edge.VoidRodItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The vanilla bobber look with its own sprite and a dark violet line. */
public class VoidBobberRenderer extends EntityRenderer<VoidBobber, FishingHookRenderState> {
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(FinisTerrae.id("textures/entity/void_bobber.png"));
    private static final int LINE = 0xFF2A1240;

    public VoidBobberRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(VoidBobber entity, Frustum culler, double camX, double camY, double camZ, float partialTicks) {
        return super.shouldRender(entity, culler, camX, camY, camZ, partialTicks) && entity.getPlayerOwner() != null;
    }

    @Override
    public void submit(FishingHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.rotate(camera.orientation);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            vertex(buffer, pose, state.lightCoords, 0.0F, 0, 0, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 0, 1, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 1, 1, 0);
            vertex(buffer, pose, state.lightCoords, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();
        float xa = (float) state.lineOriginOffset.x;
        float ya = (float) state.lineOriginOffset.y;
        float za = (float) state.lineOriginOffset.z;
        float width = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
        collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) -> {
            for (int i = 0; i < 16; i++) {
                float a0 = i / 16.0F;
                float a1 = (i + 1) / 16.0F;
                line(xa, ya, za, buffer, pose, a0, a1, width);
                line(xa, ya, za, buffer, pose, a1, a0, width);
            }
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    static HumanoidArm holdingArm(Player owner) {
        return owner.getMainHandItem().getItem() instanceof VoidRodItem ? owner.getMainArm() : owner.getMainArm().getOpposite();
    }

    private Vec3 handPos(Player owner, float swing, float partialTicks) {
        int invert = holdingArm(owner) == HumanoidArm.RIGHT ? 1 : -1;
        if (entityRenderDispatcher.options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player) {
            float fov = entityRenderDispatcher.options.fov().get().intValue();
            double scale = 960.0 / fov;
            Vec3 view = entityRenderDispatcher.camera.getNearPlane(fov).getPointOnPlane(invert * 0.525F, -0.1F)
                .scale(scale).yRot(swing * 0.5F).xRot(-swing * 0.7F);
            return owner.getEyePosition(partialTicks).add(view);
        }
        float yRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yRot);
        double cos = Mth.cos(yRot);
        float s = owner.getScale();
        double right = invert * 0.35 * s;
        double forward = 0.8 * s;
        float yOff = owner.isCrouching() ? -0.1875F : 0.0F;
        return owner.getEyePosition(partialTicks).add(-cos * right - sin * forward, yOff - 0.45 * s, -sin * right + cos * forward);
    }

    private static void vertex(VertexConsumer b, PoseStack.Pose pose, int light, float x, int y, int u, int v) {
        b.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void line(float xa, float ya, float za, VertexConsumer b, PoseStack.Pose pose, float a, float next, float width) {
        float x = xa * a;
        float y = ya * (a * a + a) * 0.5F + 0.25F;
        float z = za * a;
        float nx = xa * next - x;
        float ny = ya * (next * next + next) * 0.5F + 0.25F - y;
        float nz = za * next - z;
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        b.addVertex(pose, x, y, z).setColor(LINE).setNormal(pose, nx / len, ny / len, nz / len).setLineWidth(width);
    }

    @Override
    public FishingHookRenderState createRenderState() {
        return new FishingHookRenderState();
    }

    @Override
    public void extractRenderState(VoidBobber entity, FishingHookRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Player owner = entity.getPlayerOwner();
        if (owner == null) {
            state.lineOriginOffset = Vec3.ZERO;
        } else {
            float swing = Mth.sin(Mth.sqrt(owner.getSwingAnimation(partialTicks)) * Mth.PI);
            state.lineOriginOffset = handPos(owner, swing, partialTicks).subtract(entity.getPosition(partialTicks).add(0.0, 0.25, 0.0));
        }
    }

    @Override
    protected boolean affectedByCulling(VoidBobber entity) {
        return false;
    }
}
