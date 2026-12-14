package dev.finisterrae.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * Draws straight into the frame's buffers. Stands in for the newer deferred collector: calls keep their order,
 * and order(n) is accepted but does nothing, since buffers here sort by render type themselves.
 */
public final class SubmitNodeCollector {
    private final MultiBufferSource buffers;

    public SubmitNodeCollector(MultiBufferSource buffers) {
        this.buffers = buffers;
    }

    public MultiBufferSource buffers() {
        return this.buffers;
    }

    public SubmitNodeCollector order(int order) {
        return this;
    }

    public void submitCustomGeometry(PoseStack poseStack, RenderType type, CustomGeometryRenderer renderer) {
        renderer.render(poseStack.last(), this.buffers.getBuffer(type));
    }

    public <S extends EntityRenderState> void submitModel(EntityModel<? super S> model, S state, PoseStack poseStack, RenderType type,
                                                          int light, int overlay, int outlineColor, @Nullable Object crumbling) {
        this.submitModel(model, state, poseStack, type, light, overlay, -1, null, outlineColor, crumbling);
    }

    public <S extends EntityRenderState> void submitModel(EntityModel<? super S> model, S state, PoseStack poseStack, RenderType type,
                                                          int light, int overlay, int color, @Nullable Object sprite, int outlineColor,
                                                          @Nullable Object crumbling) {
        model.setupAnim(state);
        model.renderToBuffer(poseStack, this.buffers.getBuffer(type), light, overlay, color);
    }

    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState mb) {
        Level level = mb.level != null ? mb.level : Minecraft.getInstance().level;
        if (level == null || mb.blockState == null) {
            return;
        }
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel model = dispatcher.getBlockModel(mb.blockState);
        long seed = mb.blockState.getSeed(mb.randomSeedPos);
        RandomSource random = RandomSource.create(seed);
        for (RenderType type : model.getRenderTypes(mb.blockState, random, ModelData.EMPTY)) {
            dispatcher.getModelRenderer().tesselateBlock(level, model, mb.blockState, mb.blockPos, poseStack,
                this.buffers.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(mb.blockState)), false, random, seed,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
        }
    }

    @FunctionalInterface
    public interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer buffer);
    }
}
