package dev.finisterrae.phased.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.phased.WickBlockEntity;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the lighthouse wick beam with the vanilla beacon beam, one band per lens colour. */
public final class WickBeamRenderer implements BlockEntityRenderer<WickBlockEntity> {
    private static final int MAX_RENDER_Y = 1024;

    public WickBeamRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(WickBlockEntity wick, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (wick.getLevel() == null) {
            return;
        }
        long time = wick.getLevel().getGameTime();
        List<WickBlockEntity.Section> sections = wick.getBeamSections();
        int y = 0;
        for (int k = 0; k < sections.size(); k++) {
            WickBlockEntity.Section s = sections.get(k);
            int h = k == sections.size() - 1 ? MAX_RENDER_Y : s.getHeight();
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, time, y, h,
                new float[] {(s.getColor() >> 16 & 255) / 255F, (s.getColor() >> 8 & 255) / 255F, (s.getColor() & 255) / 255F}, 0.2F, 0.25F);
            y += s.getHeight();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(WickBlockEntity wick) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }

    @Override
    public boolean shouldRender(WickBlockEntity wick, Vec3 camera) {
        return Vec3.atCenterOf(wick.getBlockPos()).multiply(1.0, 0.0, 1.0).closerThan(camera.multiply(1.0, 0.0, 1.0), this.getViewDistance());
    }

}
