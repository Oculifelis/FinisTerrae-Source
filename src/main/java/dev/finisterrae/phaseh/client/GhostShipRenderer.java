package dev.finisterrae.phaseh.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phaseh.GhostShip;
import dev.finisterrae.phaseh.ShipTemplate;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/**
 * Draws the ghost ship while it is not docked: every template block as a moving block (the way the giant clam draws its
 * lid), lit from where each block is now. Sailing in and leaving it rides a slow swell; sinking it goes down by the bow
 * and drops away. Docked, the real blocks are in the world and nothing is drawn here.
 */
public class GhostShipRenderer extends EntityRenderer<GhostShip, GhostShipRenderer.State> {
    public static class State extends EntityRenderState {
        final List<MovingBlockRenderState> blocks = new ArrayList<>();
        final List<Matrix4f> poses = new ArrayList<>();
    }

    public GhostShipRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(GhostShip ship, float partialTicks) {
        return ship.renderBox();
    }

    @Override
    public void extractRenderState(GhostShip ship, State state, float partialTicks) {
        super.extractRenderState(ship, state, partialTicks);
        state.blocks.clear();
        state.poses.clear();
        int mode = ship.mode();
        if (mode == GhostShip.DOCKED || !(ship.level() instanceof ClientLevel level)) {
            return;
        }
        ShipTemplate t = ShipTemplate.get();
        float age = ship.tickCount + partialTicks;
        float since = ship.tickCount - ship.clientModeStart + partialTicks;
        float cx = (t.minX + t.maxX) / 2.0F;
        // turn the whole ship about the centre of the origin block, the same turn BlockPos.rotate gives the placed blocks
        Matrix4f base = new Matrix4f().translate(0.5F, 0.0F, 0.5F).rotateY(-ship.heading() * ((float) Math.PI * 0.5F)).translate(-0.5F, 0.0F, -0.5F);
        if (mode == GhostShip.SINKING) {
            float p = Mth.clamp(since / Tuning.ticks("ghost_ship", "sink_ticks", 200), 0.0F, 1.0F);
            base.translate(0.0F, -30.0F * p * p, 0.0F)
                .translate(cx, 0.0F, 0.0F).rotateZ(-0.45F * p).rotateX(0.12F * Mth.sin(p * 6.0F)).translate(-cx, 0.0F, 0.0F);
        } else {
            base.translate(0.0F, Mth.sin(age * 0.05F) * 0.3F, 0.0F)
                .translate(cx, 0.0F, 0.0F).rotateX(Mth.sin(age * 0.037F) * 0.03F).translate(-cx, 0.0F, 0.0F);
        }
        int lit = Math.min(t.lanterns.size(), Tuning.ticks("ghost_ship", "lanterns", 6));
        BlockPos origin = BlockPos.containing(ship.getX(), ship.getY(), ship.getZ());
        for (int i = 0; i < t.size(); i++) {
            BlockPos off = t.offsets.get(i);
            Matrix4f m = new Matrix4f(base).translate(off.getX(), off.getY(), off.getZ());
            MovingBlockRenderState mb = new MovingBlockRenderState();
            mb.randomSeedPos = off;
            mb.blockPos = origin.offset(off.rotate(ship.rotation()));
            mb.blockState = t.placed(i, mode == GhostShip.SINKING ? 0 : lit);
            mb.biome = level.getBiome(mb.blockPos);
            mb.cardinalLighting = level.cardinalLighting();
            mb.lightEngine = level.getLightEngine();
            state.blocks.add(mb);
            state.poses.add(m);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        for (int i = 0; i < state.blocks.size(); i++) {
            poseStack.pushPose();
            poseStack.mulPose(state.poses.get(i));
            collector.submitMovingBlock(poseStack, state.blocks.get(i), state.outlineColor);
            poseStack.popPose();
        }
    }
}
