package dev.finisterrae.port.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** A model posed from a render state: setupAnim resets every part, then the subclass poses it. */
public abstract class EntityModel<S extends EntityRenderState> extends Model {
    public static final float MODEL_Y_OFFSET = -1.501F;
    protected final ModelPart root;
    private final List<ModelPart> allParts;

    protected EntityModel(ModelPart root) {
        this(root, RenderTypes::entityCutout);
    }

    protected EntityModel(ModelPart root, Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
        this.root = root;
        this.allParts = root.getAllParts().toList();
    }

    public final ModelPart root() {
        return this.root;
    }

    public final List<ModelPart> allParts() {
        return this.allParts;
    }

    public void setupAnim(S state) {
        this.resetPose();
    }

    public final void resetPose() {
        for (ModelPart part : this.allParts) {
            part.resetPose();
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(poseStack, buffer, light, overlay, r, g, b, a);
    }

    /** Packed ARGB colour, as the newer render call takes it. */
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.renderToBuffer(poseStack, buffer, light, overlay, ((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F,
            (color & 0xFF) / 255.0F, ((color >>> 24) & 0xFF) / 255.0F);
    }
}
