package dev.finisterrae.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Hangs a {@link SpiritFlame} on a model's bones. Give it the bones from the model root down to the flame's parent
 * ({@code above}), the flame's own bones root to tip ({@code spine}) with each one's length in pixels, and a spec.
 * Add one layer per flame; the seed keeps several flames on one mob out of step.
 *
 * <pre>{@code
 * this.addLayer(new SpiritFlameLayer<>(this, m -> SpiritFlameLayer.path(m.root(), "root", "core"),
 *     m -> SpiritFlameLayer.path(m.root(), "root", "core", "tail0", "tail1").subList(3, 5), new float[] {15, 15}, SPEC, 0));
 * }</pre>
 */
public class SpiritFlameLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final Function<M, List<ModelPart>> above, spine;
    private final float[] lengthsPx;
    private final SpiritFlame.Spec spec;
    private final int seed;

    public SpiritFlameLayer(RenderLayerParent<S, M> parent, Function<M, List<ModelPart>> above, Function<M, List<ModelPart>> spine,
                            float[] lengthsPx, SpiritFlame.Spec spec, int seed) {
        super(parent);
        this.above = above;
        this.spine = spine;
        this.lengthsPx = lengthsPx;
        this.spec = spec;
        this.seed = seed;
    }

    /** The root part followed by each named child in turn. */
    public static List<ModelPart> path(ModelPart root, String... names) {
        List<ModelPart> out = new ArrayList<>(names.length + 1);
        out.add(root);
        ModelPart p = root;
        for (String n : names) {
            p = p.getChild(n);
            out.add(p);
        }
        return out;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        M model = this.getParentModel();
        poseStack.pushPose();
        for (ModelPart part : this.above.apply(model)) {
            part.translateAndRotate(poseStack);
        }
        SpiritFlame.submit(poseStack, collector, this.spec, this.spine.apply(model), this.lengthsPx, state.ageInTicks, this.seed);
        poseStack.popPose();
    }
}
