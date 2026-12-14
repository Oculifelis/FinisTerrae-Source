package dev.finisterrae.phasee.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.SpiritFlame;
import dev.finisterrae.phasee.Lenses;
import dev.finisterrae.phasee.Rift;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * A rift is two camera-facing see-through planes in the additive core pass that spirit flames use: a tall outer tear
 * that breathes, and a smaller spinning core. It swells open over its first second and narrows as a closer works on it.
 * While the local player's Shard Lens shows it, a pulsing copy of the tear is also drawn in the see-through text pass, so
 * it shows through walls.
 */
public class RiftRenderer extends EntityRenderer<Rift, RiftRenderState> {
    private static final RenderType TEAR = SpiritFlame.core(FinisTerrae.id("textures/entity/rift.png"));
    private static final RenderType CORE = SpiritFlame.core(FinisTerrae.id("textures/entity/rift_core.png"));
    /** rift.png and rift_core.png are vertical strips of this many frames, 2 ticks each. */
    private static final int FRAMES = 8;
    private static final RenderType MARK = RenderTypes.textSeeThrough(FinisTerrae.id("textures/entity/rift.png"));
    private static final int FULL_BRIGHT = 0xF000F0;

    public RiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RiftRenderState createRenderState() {
        return new RiftRenderState();
    }

    @Override
    public void extractRenderState(Rift rift, RiftRenderState state, float partialTicks) {
        super.extractRenderState(rift, state, partialTicks);
        state.channel = rift.channel();
        state.tint = rift.tint();
        state.width = rift.getBbWidth();
        state.height = rift.getBbHeight();
        Player me = Minecraft.getInstance().player;
        state.lensed = me != null && Lenses.active(me) && Lenses.inRange(me.getEyePosition(partialTicks), rift);
    }

    @Override
    public void submit(RiftRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float t = state.ageInTicks;
        int frame = ((int) (t / 2.0F)) % FRAMES;
        float open = Mth.clamp(t / 20.0F, 0.0F, 1.0F) * (1.0F - 0.8F * state.channel);
        if (open <= 0.01F) {
            return;
        }
        float breathe = 1.0F + 0.06F * Mth.sin(t * 0.15F);
        poseStack.pushPose();
        poseStack.translate(0.0F, state.height * 0.5F, 0.0F);
        poseStack.mulPose(camera.orientation);
        poseStack.pushPose();
        poseStack.scale(state.width * 1.1F * open * breathe, state.height * 1.1F * open, 1.0F);
        submitQuad(poseStack, collector, TEAR, 230, frame, state.tint);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(t * 4.0F));
        float core = state.width * 0.6F * open * (1.0F + 0.12F * Mth.sin(t * 0.4F));
        poseStack.scale(core, core, 1.0F);
        submitQuad(poseStack, collector, CORE, 255, frame, state.tint);
        poseStack.popPose();
        if (state.lensed) {
            float pulse = 0.5F + 0.5F * Mth.sin(t * 0.2F);
            poseStack.pushPose();
            poseStack.scale(state.width * 1.25F * breathe, state.height * 1.2F, 1.0F);
            submitQuad(poseStack, collector, MARK, (int) (110 + 100 * pulse), frame, state.tint);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void submitQuad(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, int alpha, int frame, int tint) {
        float v0 = frame / (float) FRAMES;
        float v1 = (frame + 1) / (float) FRAMES;
        collector.submitCustomGeometry(poseStack, type, (pose, b) -> {
            vertex(b, pose, -0.5F, -0.5F, 0.0F, v1, alpha, tint);
            vertex(b, pose, 0.5F, -0.5F, 1.0F, v1, alpha, tint);
            vertex(b, pose, 0.5F, 0.5F, 1.0F, v0, alpha, tint);
            vertex(b, pose, -0.5F, 0.5F, 0.0F, v0, alpha, tint);
        });
    }

    private static void vertex(VertexConsumer b, PoseStack.Pose pose, float x, float y, float u, float v, int alpha, int tint) {
        b.addVertex(pose, x, y, 0.0F).setColor((tint >> 16) & 0xFF, (tint >> 8) & 0xFF, tint & 0xFF, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
