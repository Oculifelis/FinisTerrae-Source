package dev.finisterrae.phasee.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasee.VoidMerchant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Draws the void merchant: his painted skin, a fullbright glow layer, and the offer clip while he trades. */
public class VoidMerchantRenderer extends MobRenderer<VoidMerchant, VoidMerchantState, VoidMerchantModel> {
    public static final Identifier SKIN = FinisTerrae.id("textures/entity/void_merchant.png");
    public static final Identifier GLOW = FinisTerrae.id("textures/entity/void_merchant_glow.png");

    public VoidMerchantRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VoidMerchantModel(ctx.bakeLayer(VoidMerchantModel.LAYER)), 0.5F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW, (s, age) -> 1.0F, this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(VoidMerchantState s) {
        return SKIN;
    }

    @Override
    public VoidMerchantState createRenderState() {
        return new VoidMerchantState();
    }

    @Override
    public void extractRenderState(VoidMerchant e, VoidMerchantState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.offerSeconds = e.offer == 0 ? 0.0F : Mth.lerp(pt, e.offerO, e.offer) / 20.0F;
    }

    /** the wares circle wider than his hitbox */
    @Override
    protected AABB getBoundingBoxForCulling(VoidMerchant e, float partialTicks) {
        return super.getBoundingBoxForCulling(e, partialTicks).inflate(0.6);
    }
}
