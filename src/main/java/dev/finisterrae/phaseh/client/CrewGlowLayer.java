package dev.finisterrae.phaseh.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import dev.finisterrae.port.client.SubmitNodeCollector;
import dev.finisterrae.port.client.LivingEntityRenderer;
import dev.finisterrae.port.client.RenderLayerParent;
import dev.finisterrae.port.client.RenderLayer;
import dev.finisterrae.port.client.RenderTypes;
import net.minecraft.resources.ResourceLocation;
import dev.finisterrae.port.ARGB;

/** The glowing eyes, souls and lantern flames, drawn full bright on whichever model the renderer is using. */
public class CrewGlowLayer extends RenderLayer<CrewRenderState, ShipCrewModel> {
    private final Function<CrewRenderState, ResourceLocation> texture;

    public CrewGlowLayer(RenderLayerParent<CrewRenderState, ShipCrewModel> parent, Function<CrewRenderState, ResourceLocation> texture) {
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
