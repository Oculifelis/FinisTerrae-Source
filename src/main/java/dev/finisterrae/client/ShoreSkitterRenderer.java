package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.ShoreSkitterModel;
import dev.finisterrae.entity.ShoreSkitter;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the Shore Skitter: the painted body with its glowing eyes and cup, the sucker down as far as the entity says. */
public class ShoreSkitterRenderer extends MobRenderer<ShoreSkitter, ShoreSkitterState, ShoreSkitterModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/shore_skitter.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/shore_skitter_glow.png");

    public ShoreSkitterRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ShoreSkitterModel(ctx.bakeLayer(ShoreSkitterModel.LAYER)), 0.45F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(ShoreSkitterState s) {
        return BODY;
    }

    @Override
    public ShoreSkitterState createRenderState() {
        return new ShoreSkitterState();
    }

    @Override
    public void extractRenderState(ShoreSkitter e, ShoreSkitterState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.feed = e.feed(pt);
    }
}
