package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.RuneWispModel;
import dev.finisterrae.entity.RuneWisp;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the Rune Wisp: the lantern and tablets, their glow, and the spirit flame hanging from the lantern. */
public class RuneWispRenderer extends MobRenderer<RuneWisp, LivingEntityRenderState, RuneWispModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/rune_wisp.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/rune_wisp_glow.png");
    /** the r5 flame: three strands 24 px wide over the two 15 px tail bones, 8 frames */
    public static final SpiritFlame.Spec FLAME = new SpiritFlame.Spec(
        FinisTerrae.id("textures/entity/rune_wisp_flame.png"), FinisTerrae.id("textures/entity/rune_wisp_flame_glow.png"),
        3, 8, 2.0F, 24.0F, 4, 2.5F, 0.12F, 1.0F, 0.85F);

    public RuneWispRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new RuneWispModel(ctx.bakeLayer(RuneWispModel.LAYER)), 0.0F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
        this.addLayer(new SpiritFlameLayer<>(this,
            m -> SpiritFlameLayer.path(m.root(), "root", "core"),
            m -> SpiritFlameLayer.path(m.root(), "root", "core", "tail0", "tail1").subList(3, 5),
            new float[] {15.0F, 15.0F}, FLAME, 0));
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState s) {
        return BODY;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }
}
