package dev.finisterrae.phasef.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.phasef.FTPhaseF;
import dev.finisterrae.phasef.wild.ClamCoreBlockEntity;
import dev.finisterrae.phasef.wild.ClamMotion;
import dev.finisterrae.phasef.wild.ClamShape;
import dev.finisterrae.phasef.wild.GiantPearlBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Draws a giant clam's lid, mantle and pearl while they move, with the real block models and the world's light at each
 * block's current spot, the way a piston draws the blocks it pushes. The lid swings about its hinge as one piece, the mantle
 * rises out of the bowl, and the pearl rises a block and lights. Shutting plays the same motion backwards. Once the move ends
 * the server places the blocks again; the parts keep drawing a few ticks more so there is no gap while the chunk redraws.
 */
public class ClamCoreRenderer implements BlockEntityRenderer<ClamCoreBlockEntity, ClamCoreRenderer.State> {
    /** Ticks the parts keep drawing after the move ends. */
    private static final int LINGER = 3;

    public static class State extends BlockEntityRenderState {
        final List<MovingBlockRenderState> blocks = new ArrayList<>();
        final List<Matrix4f> poses = new ArrayList<>();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Override
    public void extractRenderState(ClamCoreBlockEntity be, State state, float partialTicks, Vec3 camera,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, breakProgress);
        state.blocks.clear();
        state.poses.clear();
        if (!(be.getLevel() instanceof ClientLevel level) || be.start == Long.MIN_VALUE) {
            return;
        }
        BlockState core = be.getBlockState();
        if (!(core.getBlock() instanceof GiantPearlBlock) || !core.getValue(GiantPearlBlock.CORE)) {
            return;
        }
        float age = (float) (level.getGameTime() - be.start) + partialTicks;
        boolean moving = core.getValue(GiantPearlBlock.MOVING);
        if (age < 0.0F || (!moving && age > ClamShape.MOVE_TICKS + LINGER)) {
            return;
        }
        float p = Mth.clamp(age / ClamShape.MOVE_TICKS, 0.0F, 1.0F);
        float t = be.opening ? p : 1.0F - p;
        Direction facing = core.getValue(GiantPearlBlock.FACING);
        int size = core.getValue(GiantPearlBlock.SIZE);
        BlockPos origin = be.getBlockPos();

        // Lid: every shut lid block turns about the hinge line as one rigid piece.
        BlockState shell = FTPhaseF.NACRE_SHELL.get().defaultBlockState();
        float angle = (float) Math.toRadians(ClamShape.OPEN_ANGLE) * ease(t / 0.6F);
        double[] hinge = ClamShape.hinge(size);
        float px = 0.5F + facing.getStepX() * (float) hinge[0];
        float py = 0.5F + (float) hinge[1];
        float pz = 0.5F + facing.getStepZ() * (float) hinge[0];
        Quaternionf turn = new Quaternionf().rotationAxis(angle, -facing.getStepZ(), 0.0F, facing.getStepX());
        double sin = Math.sin(angle), cos = Math.cos(angle);
        for (BlockPos off : ClamShape.lid(size, facing, false)) {
            Matrix4f m = new Matrix4f().translate(px, py, pz).rotate(turn).translate(-px, -py, -pz)
                .translate(off.getX(), off.getY(), off.getZ());
            double a = off.getX() * facing.getStepX() + off.getZ() * facing.getStepZ() - hinge[0];
            double b = off.getY() - hinge[1];
            double du = a * cos - b * sin - a, dy = a * sin + b * cos - b;
            BlockPos now = off.offset((int) Math.round(du * facing.getStepX()), (int) Math.round(dy),
                (int) Math.round(du * facing.getStepZ()));
            add(state, level, origin, off, now, shell, m);
        }

        // Mantle: rises out of the bowl wall onto the rim.
        float rise = ease((t - 0.25F) / 0.55F);
        if (rise > 0.0F) {
            BlockState mantle = FTPhaseF.CLAM_MANTLE.get().defaultBlockState();
            for (BlockPos off : ClamShape.mantle(size, facing)) {
                Matrix4f m = new Matrix4f().translate(off.getX(), off.getY() - 1.0F + rise, off.getZ());
                add(state, level, origin, off, off.below(rise < 0.5F ? 1 : 0), mantle, m);
            }
        }

        // Pearl: rises one block and lights near the top.
        float lift = ease((t - 0.5F) / 0.45F);
        BlockState pearl = core.getBlock().defaultBlockState().setValue(GiantPearlBlock.OPEN, t > 0.9F);
        for (BlockPos off : ClamShape.pearl(false)) {
            Matrix4f m = new Matrix4f().translate(off.getX(), off.getY() + lift, off.getZ());
            add(state, level, origin, off, off.above(lift < 0.5F ? 0 : 1), pearl, m);
        }
    }

    /** Adds one moving block, lit from where it is now, or from where it came from when that spot is filled. */
    private static void add(State state, ClientLevel level, BlockPos origin, BlockPos from, BlockPos now, BlockState block,
        Matrix4f pose) {
        BlockPos at = origin.offset(now);
        if (!level.getBlockState(at).isAir() && !at.equals(origin)) {
            at = origin.offset(from);
        }
        MovingBlockRenderState mb = new MovingBlockRenderState();
        mb.randomSeedPos = origin.offset(from);
        mb.blockPos = at;
        mb.blockState = block;
        mb.biome = level.getBiome(at);
        mb.cardinalLighting = level.cardinalLighting();
        mb.lightEngine = level.getLightEngine();
        state.blocks.add(mb);
        state.poses.add(pose);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.blocks.size(); i++) {
            poseStack.pushPose();
            poseStack.mulPose(state.poses.get(i));
            collector.submitMovingBlock(poseStack, state.blocks.get(i), 0);
            poseStack.popPose();
        }
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(ClamCoreBlockEntity be) {
        int r = ClamMotion.reach(be.getBlockState().getValue(GiantPearlBlock.SIZE));
        return new AABB(be.getBlockPos()).inflate(r);
    }
}
