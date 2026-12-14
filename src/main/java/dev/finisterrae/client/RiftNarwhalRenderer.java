package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.RiftNarwhalModel;
import dev.finisterrae.entity.RiftNarwhal;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the Rift Narwhal with its glowing rift seams and eyes. */
public class RiftNarwhalRenderer extends MobRenderer<RiftNarwhal, RiftNarwhalState, RiftNarwhalModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/rift_narwhal.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/rift_narwhal_glow.png");

    public RiftNarwhalRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RiftNarwhalModel(ctx.bakeLayer(RiftNarwhalModel.LAYER)), 0.0F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(RiftNarwhalState s) {
        return BODY;
    }

    @Override
    public RiftNarwhalState createRenderState() {
        return new RiftNarwhalState();
    }

    @Override
    public void extractRenderState(RiftNarwhal e, RiftNarwhalState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.charge = e.charge(pt);
    }
}
