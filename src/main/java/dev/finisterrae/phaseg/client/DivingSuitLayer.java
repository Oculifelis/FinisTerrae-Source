package dev.finisterrae.phaseg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Draws the Void Diving Suit's raised parts, then the boot lamps' glow, on any humanoid wearing a piece of it. */
public class DivingSuitLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    public static final Identifier PARTS = FinisTerrae.id("textures/entity/equipment/void_diving_parts.png");
    public static final Identifier GLOW = FinisTerrae.id("textures/entity/equipment/void_diving_parts_glow.png");
    private final DivingSuitModel model;

    public DivingSuitLayer(RenderLayerParent<S, M> parent, DivingSuitModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible || !DivingSuitModel.wearing(state)) {
            return;
        }
        collector.order(1).submitModel(this.model, state, pose, RenderTypes.armorCutoutNoCull(PARTS), light, OverlayTexture.NO_OVERLAY,
            -1, null, state.outlineColor, null);
        collector.order(2).submitModel(this.model, state, pose, RenderTypes.eyes(GLOW), light, OverlayTexture.NO_OVERLAY,
            -1, null, state.outlineColor, null);
    }
}
