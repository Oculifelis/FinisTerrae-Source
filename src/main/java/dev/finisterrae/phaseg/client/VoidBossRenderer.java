package dev.finisterrae.phaseg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.VoidBodyData;
import dev.finisterrae.entity.VoidBoss;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * Draws a void creature at its true scale: the painted body, a breathing glow layer that flares while it strikes, and
 * for the Void Leviathan one glow layer per organ that goes dark when the organ breaks. The pose matches the server
 * hitbox placement (same scale, centre and segment bends).
 */
public class VoidBossRenderer<T extends VoidBoss> extends MobRenderer<T, VoidBossState, VoidBossModel> {
    private final Identifier body;

    public VoidBossRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation layer, VoidBodyData.Body data) {
        super(ctx, new VoidBossModel(ctx.bakeLayer(layer), data), 0.0F);
        String id = data.id();
        this.body = tex(id, "");
        Identifier glow = tex(id, "_glow");
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glow, VoidBossRenderer::glowAlpha, this.getModel(), RenderTypes::eyes, false));
        for (int i = 0; i < data.organSeg().length; i++) {
            int bit = 1 << i;
            float off = i * 1.3F;
            Identifier lit = tex(id, "_organ_" + i);
            Identifier dark = tex(id, "_organ_" + i + "_dark");
            this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> lit,
                (s, age) -> (s.organs & bit) != 0 ? 0.0F : 0.75F + 0.25F * Mth.sin(age * 0.12F + off), this.getModel(), RenderTypes::eyes, false));
            this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> dark,
                (s, age) -> (s.organs & bit) != 0 ? 1.0F : 0.0F, this.getModel(), RenderTypes::entityTranslucent, false));
        }
    }

    private static Identifier tex(String id, String suffix) {
        return FinisTerrae.id("textures/entity/" + id + "/" + id + suffix + ".png");
    }

    static float glowAlpha(VoidBossState s, float age) {
        float rest = 0.6F + 0.3F * (0.5F + 0.5F * Mth.sin(age * 0.07F));
        if (s.action == VoidBoss.WARN || s.action == VoidBoss.ATTACK || s.action == VoidBoss.DIVE) {
            return Math.max(rest, 0.8F + 0.2F * Mth.sin(age * 0.8F));
        }
        return rest;
    }

    @Override
    public Identifier getTextureLocation(VoidBossState s) {
        return this.body;
    }

    @Override
    public VoidBossState createRenderState() {
        return new VoidBossState();
    }

    @Override
    public void extractRenderState(T e, VoidBossState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.action = e.action();
        s.phase = e.phase();
        s.organs = e.brokenOrgans();
        s.bodyScale = e.body.scale();
        s.xRot = e.rootPitch(pt);
        s.halfHeight = e.getBbHeight() / 2.0F;
        int n = e.body.segments();
        if (s.yaw.length != n) {
            s.yaw = new float[n];
            s.pitch = new float[n];
        }
        e.trail.bends(e.tickCount - 1 + pt, s.yaw, s.pitch);
    }

    /** The same transform VoidBoss#placeParts uses: body scale, model origin at the entity's mid height. */
    @Override
    protected void scale(VoidBossState s, PoseStack pose) {
        pose.scale(s.bodyScale, s.bodyScale, s.bodyScale);
        pose.translate(0.0F, 1.501F - s.halfHeight / s.bodyScale, 0.0F);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    protected AABB getBoundingBoxForCulling(T e, float partialTicks) {
        AABB b = e.getBoundingBox();
        double x0 = b.minX, y0 = b.minY, z0 = b.minZ, x1 = b.maxX, y1 = b.maxY, z1 = b.maxZ;
        for (VoidBoss.Part p : e.parts()) {
            AABB q = p.getBoundingBox();
            x0 = Math.min(x0, q.minX);
            y0 = Math.min(y0, q.minY);
            z0 = Math.min(z0, q.minZ);
            x1 = Math.max(x1, q.maxX);
            y1 = Math.max(y1, q.maxY);
            z1 = Math.max(z1, q.maxZ);
        }
        return new AABB(x0, y0, z0, x1, y1, z1).inflate(2.0);
    }

    @Override
    protected int getBlockLightLevel(T e, BlockPos pos) {
        return Math.max(6, super.getBlockLightLevel(e, pos));
    }
}
