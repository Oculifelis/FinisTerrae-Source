package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.VoidLouseModel;
import dev.finisterrae.entity.VoidLouse;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the Void Louse: the painted body with its glowing eyes, rolled up as far as the entity says. */
public class VoidLouseRenderer extends MobRenderer<VoidLouse, VoidLouseState, VoidLouseModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/void_louse.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/void_louse_glow.png");

    public VoidLouseRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VoidLouseModel(ctx.bakeLayer(VoidLouseModel.LAYER)), 0.3F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(VoidLouseState s) {
        return BODY;
    }

    @Override
    public VoidLouseState createRenderState() {
        return new VoidLouseState();
    }

    @Override
    public void extractRenderState(VoidLouse e, VoidLouseState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.roll = e.roll(pt);
    }
}
