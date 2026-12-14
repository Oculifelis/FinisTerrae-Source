package dev.finisterrae.phased.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phased.DriftRay;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class DriftRayRenderer extends MobRenderer<DriftRay, DriftRayState, DriftRayModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/drift_ray.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/drift_ray_glow.png");

    public DriftRayRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DriftRayModel(ctx.bakeLayer(DriftRayModel.LAYER)), 1.6F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(DriftRayState s) {
        return BODY;
    }

    @Override
    public DriftRayState createRenderState() {
        return new DriftRayState();
    }

    @Override
    public void extractRenderState(DriftRay e, DriftRayState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.flap = e.flap(pt);
    }
}
