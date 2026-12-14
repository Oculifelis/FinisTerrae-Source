package dev.finisterrae.phaseh.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.client.SpiritFlame;
import dev.finisterrae.client.SpiritFlameLayer;
import dev.finisterrae.phaseh.PaleWraithCaptain;
import dev.finisterrae.phaseh.ShipCrew;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelLayerLocation;
import dev.finisterrae.port.client.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import dev.finisterrae.port.client.MobRenderer;
import dev.finisterrae.port.client.CameraRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class ShipMobRenderer<T extends Mob> extends MobRenderer<T, CrewRenderState, ShipCrewModel> {
    /** placeholder flame look (the Rune Wisp's strands) until the crew get their own */
    static SpiritFlame.Spec flame(int strands, float width) {
        return new SpiritFlame.Spec(FinisTerrae.id("textures/entity/rune_wisp_flame.png"), FinisTerrae.id("textures/entity/rune_wisp_flame_glow.png"),
            Math.max(1, strands), 8, 2.0F, width, 4, 2.5F, 0.12F, 1.0F, 0.85F);
    }

    private final ShipCrewModel[] models;
    private final ResourceLocation[] textures, glows;

    public ShipMobRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation[] layers, String[] names, ShipCrewModel.Style style,
                           float shadow) {
        super(ctx, new ShipCrewModel(ctx.bakeLayer(layers[0]), style), shadow);
        this.models = new ShipCrewModel[layers.length];
        this.textures = new ResourceLocation[layers.length];
        this.glows = new ResourceLocation[layers.length];
        for (int i = 0; i < layers.length; i++) {
            this.models[i] = i == 0 ? this.model : new ShipCrewModel(ctx.bakeLayer(layers[i]), style);
            this.textures[i] = FinisTerrae.id("textures/entity/" + names[i] + ".png");
            this.glows[i] = FinisTerrae.id("textures/entity/" + names[i] + "_glow.png");
        }
        this.addLayer(new CrewGlowLayer(this, s -> this.glows[this.index(s)]));
    }

    /**
     * A flame drawn from its own frame sheet (textures/entity/NAME.png and NAME_glow.png, one row per strand), sized so
     * one sheet texel is one model pixel across; small flames sway less.
     */
    static SpiritFlame.Spec flame(String sheet, int strands, float width) {
        float k = Math.min(1.0F, width / 8.0F);
        return new SpiritFlame.Spec(FinisTerrae.id("textures/entity/" + sheet + ".png"), FinisTerrae.id("textures/entity/" + sheet + "_glow.png"),
            Math.max(1, strands), 8, 2.0F, width, 4, 2.5F * k, 0.14F, strands > 1 ? 1.0F : 0.0F, 0.85F);
    }

    /** Hangs one spirit flame per exported chain on the model (only for renderers with a single model). */
    public ShipMobRenderer<T> flames(String[] parent, float[][] lengths, float[] width, int[] strands, int[] seed) {
        return this.flames(parent, lengths, width, strands, seed, null);
    }

    /**
     * As above, with a frame sheet per flame ({@code sheet} may be null for the shared placeholder). A parent may be a
     * dotted path below body, such as "head.jaw".
     */
    public ShipMobRenderer<T> flames(String[] parent, float[][] lengths, float[] width, int[] strands, int[] seed, String[] sheet) {
        for (int k = 0; k < parent.length; k++) {
            List<String> above = new ArrayList<>(List.of("root", "body"));
            if (!"body".equals(parent[k])) {
                above.addAll(List.of(parent[k].split("\\.")));
            }
            List<String> chain = new ArrayList<>(above);
            for (int j = 0; j < lengths[k].length; j++) {
                chain.add("flame" + k + "_" + j);
            }
            String[] a = above.toArray(String[]::new);
            String[] c = chain.toArray(String[]::new);
            int from = a.length + 1;
            this.addLayer(new SpiritFlameLayer<>(this, m -> SpiritFlameLayer.path(m.root(), a),
                m -> SpiritFlameLayer.path(m.root(), c).subList(from, c.length + 1), lengths[k],
                sheet == null ? flame(strands[k], width[k]) : flame(sheet[k], strands[k], width[k]), seed[k]));
        }
        return this;
    }

    private int index(CrewRenderState s) {
        return Math.floorMod(s.variant, this.models.length);
    }

    @Override
    public ResourceLocation getTextureLocation(CrewRenderState s) {
        return this.textures[this.index(s)];
    }

    @Override
    public CrewRenderState createRenderState() {
        return new CrewRenderState();
    }

    @Override
    public void extractRenderState(T entity, CrewRenderState s, float partialTicks) {
        super.extractRenderState(entity, s, partialTicks);
        s.phase = (entity.getId() * 37) % 200;
        s.variant = entity instanceof ShipCrew c ? c.variant() : 0;
        if (entity instanceof PaleWraithCaptain cap) {
            s.attack = cap.attack();
            s.attackAge = cap.tickCount - cap.clientAttackStart + partialTicks;
        } else {
            s.attack = 0;
            s.attackAge = 0.0F;
        }
    }

    @Override
    public void submit(CrewRenderState s, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = this.models[this.index(s)];
        super.submit(s, poseStack, collector, camera);
    }
}
