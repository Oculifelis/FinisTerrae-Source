package dev.finisterrae.phasef.critter.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.critter.MarrowMite;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import dev.finisterrae.port.client.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Draws one of the walking or drifting critters with its own model and texture. */
public class CritterRenderer<E extends Mob> extends MobRenderer<E, CritterState, EntityModel<CritterState>> {
    private final ResourceLocation texture;

    public CritterRenderer(EntityRendererProvider.Context ctx, EntityModel<CritterState> model, String name, float shadow) {
        super(ctx, model, shadow);
        this.texture = FinisTerrae.id("textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(CritterState s) {
        return this.texture;
    }

    @Override
    public CritterState createRenderState() {
        return new CritterState();
    }

    @Override
    public void extractRenderState(E e, CritterState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.drill = e instanceof MarrowMite m ? m.drillProgress(pt) : -1.0F;
    }
}
