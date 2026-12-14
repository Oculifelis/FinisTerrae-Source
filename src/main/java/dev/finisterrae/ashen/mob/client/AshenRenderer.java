package dev.finisterrae.ashen.mob.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.ashen.mob.AshenPose;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Draws an ashen mob: its painted texture plus the glowing eyes, seams and embers from &lt;name&gt;_glow.png. */
public class AshenRenderer<E extends Mob & AshenPose> extends MobRenderer<E, AshenState, EntityModel<AshenState>> {
    private final Identifier texture;

    public AshenRenderer(EntityRendererProvider.Context ctx, EntityModel<AshenState> model, String name, float shadow) {
        super(ctx, model, shadow);
        this.texture = FinisTerrae.id("textures/entity/" + name + ".png");
        Identifier glow = FinisTerrae.id("textures/entity/" + name + "_glow.png");
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glow, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(AshenState s) {
        return this.texture;
    }

    @Override
    public AshenState createRenderState() {
        return new AshenState();
    }

    @Override
    public void extractRenderState(E e, AshenState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.pose = e.pose(pt);
        s.variant = e.variant();
        s.part = e.part();
    }
}
