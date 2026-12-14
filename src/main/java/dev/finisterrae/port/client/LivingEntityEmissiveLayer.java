package dev.finisterrae.port.client;

import dev.finisterrae.port.ARGB;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** A fullbright overlay drawn over the body with its own texture and alpha. */
public class LivingEntityEmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final Function<S, ResourceLocation> textureProvider;
    private final AlphaFunction<S> alphaFunction;
    private final M model;
    private final Function<ResourceLocation, RenderType> bufferProvider;
    private final boolean alwaysVisible;

    public LivingEntityEmissiveLayer(RenderLayerParent<S, M> renderer, Function<S, ResourceLocation> textureProvider,
                                     AlphaFunction<S> alphaFunction, M model, Function<ResourceLocation, RenderType> bufferProvider,
                                     boolean alwaysVisible) {
        super(renderer);
        this.textureProvider = textureProvider;
        this.alphaFunction = alphaFunction;
        this.model = model;
        this.bufferProvider = bufferProvider;
        this.alwaysVisible = alwaysVisible;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!state.isInvisible || this.alwaysVisible) {
            float alpha = this.alphaFunction.apply(state, state.ageInTicks);
            if (!(alpha <= 1.0E-5F)) {
                int color = ARGB.white(alpha);
                RenderType type = this.bufferProvider.apply(this.textureProvider.apply(state));
                collector.order(1).submitModel(this.model, state, poseStack, type, lightCoords,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), color, null, state.outlineColor, null);
            }
        }
    }

    public interface AlphaFunction<S extends LivingEntityRenderState> {
        float apply(S state, float ageInTicks);
    }
}
