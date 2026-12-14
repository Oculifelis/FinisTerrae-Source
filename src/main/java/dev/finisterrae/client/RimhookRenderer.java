package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.RimhookModel;
import dev.finisterrae.entity.Rimhook;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the Rimhook hanging from the block above, with glowing eyes. */
public class RimhookRenderer extends MobRenderer<Rimhook, RimhookState, RimhookModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/rimhook.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/rimhook_glow.png");

    public RimhookRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RimhookModel(ctx.bakeLayer(RimhookModel.LAYER)), 0.0F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(RimhookState s) {
        return BODY;
    }

    @Override
    public RimhookState createRenderState() {
        return new RimhookState();
    }

    @Override
    public void extractRenderState(Rimhook e, RimhookState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.open = e.open(pt);
        s.grab = e.grab(pt);
    }
}
