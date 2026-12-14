package dev.finisterrae.ashen.mob.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.ashen.mob.AshGrazer;
import dev.finisterrae.port.client.EntityModel;
import dev.finisterrae.port.client.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import dev.finisterrae.port.client.MobRenderer;
import dev.finisterrae.port.client.LivingEntityEmissiveLayer;
import dev.finisterrae.port.client.RenderTypes;
import dev.finisterrae.port.client.CameraRenderState;
import net.minecraft.resources.ResourceLocation;

/** Draws an ash grazer with the model and texture of its build (A or B), each with its own glow sheet. */
public class AshGrazerRenderer extends MobRenderer<AshGrazer, AshenState, EntityModel<AshenState>> {
    private final EntityModel<AshenState> modelA, modelB;
    private final ResourceLocation[] textures = {FinisTerrae.id("textures/entity/ash_grazer_a.png"), FinisTerrae.id("textures/entity/ash_grazer_b.png")};

    public AshGrazerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, AshGrazerModel.a(ctx.bakeLayer(AshGrazerModel.LAYER_A)), 0.9F);
        this.modelA = this.model;
        this.modelB = AshGrazerModel.b(ctx.bakeLayer(AshGrazerModel.LAYER_B));
        ResourceLocation glowA = FinisTerrae.id("textures/entity/ash_grazer_a_glow.png");
        ResourceLocation glowB = FinisTerrae.id("textures/entity/ash_grazer_b_glow.png");
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glowA, (s, age) -> s.variant == 0 ? 1.0F : 0.0F, this.modelA, RenderTypes::eyes, false));
        this.addLayer(new LivingEntityEmissiveLayer<>(this, s -> glowB, (s, age) -> s.variant == 1 ? 1.0F : 0.0F, this.modelB, RenderTypes::eyes, false));
    }

    @Override
    public void submit(AshenState s, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        this.model = s.variant == 1 ? this.modelB : this.modelA;
        super.submit(s, pose, nodes, camera);
    }

    @Override
    public ResourceLocation getTextureLocation(AshenState s) {
        return this.textures[s.variant == 1 ? 1 : 0];
    }

    @Override
    public AshenState createRenderState() {
        return new AshenState();
    }

    @Override
    public void extractRenderState(AshGrazer e, AshenState s, float pt) {
        super.extractRenderState(e, s, pt);
        s.pose = e.pose(pt);
        s.variant = e.variant();
        s.part = e.part();
    }
}
