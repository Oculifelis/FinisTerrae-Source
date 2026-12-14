package dev.finisterrae.phaseh.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/** The glowing eyes, souls and lantern flames, drawn full bright on whichever model the renderer is using. */
public class CrewGlowLayer extends RenderLayer<CrewRenderState, ShipCrewModel> {
    private final Function<CrewRenderState, Identifier> texture;

    public CrewGlowLayer(RenderLayerParent<CrewRenderState, ShipCrewModel> parent, Function<CrewRenderState, Identifier> texture) {
        super(parent);
        this.texture = texture;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CrewRenderState state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.eyes(this.texture.apply(state)), light,
            LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(1.0F), null, state.outlineColor, null);
    }
}
