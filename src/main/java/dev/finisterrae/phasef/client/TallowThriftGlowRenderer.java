package dev.finisterrae.phasef.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import dev.finisterrae.phasef.shore.FTShore;
import dev.finisterrae.phasef.shore.TallowThriftBlockEntity;
import dev.finisterrae.phasef.shore.TallowThriftGlowBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import dev.finisterrae.port.client.SubmitNodeCollector;
import dev.finisterrae.port.client.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a Tallow Thrift's bulb redder the closer the camera is: nothing past RANGE blocks, then one of five baked glow steps
 * laid just in front of the bulb. Only flowers within RANGE are touched each frame and nothing is scanned, so a cliff full of
 * thrift costs a handful of small block models at most.
 */
public class TallowThriftGlowRenderer implements BlockEntityRenderer<TallowThriftBlockEntity> {
    /** Blocks from the bulb where the glow starts. */
    static final double RANGE = 10.0;

    public static class State {
        @Nullable MovingBlockRenderState glow;
        Vec3 offset = Vec3.ZERO;
    }

    private State createRenderState() {
        return new State();
    }

    private void extractRenderState(TallowThriftBlockEntity be, State state, float partialTicks) {
        state.glow = null;
        if (!(be.getLevel() instanceof ClientLevel level)) {
            return;
        }
        BlockPos pos = be.getBlockPos();
        Vec3 camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double d = Math.sqrt(camera.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5));
        if (d >= RANGE) {
            return;
        }
        int steps = TallowThriftGlowBlock.STEPS;
        int step = Mth.clamp(steps - (int) (d / (RANGE / steps)), 1, steps);
        MovingBlockRenderState mb = new MovingBlockRenderState();
        mb.randomSeedPos = pos;
        mb.blockPos = pos;
        mb.blockState = FTShore.TALLOW_THRIFT_GLOW.get().defaultBlockState().setValue(TallowThriftGlowBlock.STEP, step);
        mb.biome = level.getBiome(pos);
        mb.level = level;
        mb.lightEngine = level.getLightEngine();
        state.glow = mb;
        // The flower sits at its random XZ offset; the glow block has none of its own, so it follows the flower here.
        state.offset = be.getBlockState().getOffset(level, pos);
    }

    @Override
    public void render(TallowThriftBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        State state = this.createRenderState();
        this.extractRenderState(be, state, partialTicks);
        this.submit(state, poseStack, new SubmitNodeCollector(buffers));
    }

    private void submit(State state, PoseStack poseStack, SubmitNodeCollector collector) {
        if (state.glow != null) {
            poseStack.pushPose();
            poseStack.translate(state.offset.x, state.offset.y, state.offset.z);
            collector.submitMovingBlock(poseStack, state.glow);
            poseStack.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return (int) RANGE + 2;
    }
}
