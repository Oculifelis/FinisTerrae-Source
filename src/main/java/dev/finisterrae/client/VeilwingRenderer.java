package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.model.VeilwingModel;
import dev.finisterrae.entity.Veilwing;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Draws the Veilwing: the painted body plus a fullbright glow layer (eyes, fin spots, streamer tips) that slowly
 * breathes. The body noses up and down with its climb and banks into turns, both smoothed per entity.
 */
public class VeilwingRenderer extends MobRenderer<Veilwing, VeilwingState, VeilwingModel> {
    private static final Identifier BODY = FinisTerrae.id("textures/entity/veilwing/veilwing.png");
    private static final Identifier GLOW = FinisTerrae.id("textures/entity/veilwing/veilwing_glow.png");

    private final Map<Veilwing, Smooth> smooth = new WeakHashMap<>();

    public VeilwingRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VeilwingModel(ctx.bakeLayer(VeilwingModel.LAYER)), 0.6F);
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> GLOW,
            (s, age) -> 0.7F + 0.3F * (0.5F + 0.5F * Mth.sin(age * 0.07F)), this.getModel(), RenderTypes::eyes, false));
    }

    @Override
    public Identifier getTextureLocation(VeilwingState s) {
        return BODY;
    }

    @Override
    public VeilwingState createRenderState() {
        return new VeilwingState();
    }

    @Override
    public void extractRenderState(Veilwing e, VeilwingState s, float pt) {
        super.extractRenderState(e, s, pt);
        Smooth sm = this.smooth.computeIfAbsent(e, k -> new Smooth());
        if (sm.tick != e.tickCount) {
            double dx = e.getX() - e.xo, dy = e.getY() - e.yo, dz = e.getZ() - e.zo;
            float horiz = (float) Math.sqrt(dx * dx + dz * dz);
            float speed = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float wantPitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(dy, Math.max(horiz, 0.05F))), -35.0F, 35.0F);
            float yawRate = Mth.wrapDegrees(e.getYRot() - e.yRotO);
            float wantBank = Mth.clamp(yawRate * 2.5F, -35.0F, 35.0F);
            sm.fly += (Mth.clamp(speed / 0.25F, 0.0F, 1.0F) - sm.fly) * 0.1F;
            sm.pitch += (wantPitch - sm.pitch) * 0.15F;
            sm.bank += (wantBank - sm.bank) * 0.12F;
            sm.tick = e.tickCount;
        }
        s.fly = sm.fly;
        s.pitch = sm.pitch;
        s.bank = sm.bank;
    }

    @Override
    protected int getBlockLightLevel(Veilwing e, BlockPos pos) {
        return Math.max(5, super.getBlockLightLevel(e, pos));
    }

    private static final class Smooth {
        int tick = Integer.MIN_VALUE;
        float fly, pitch, bank;
    }
}
