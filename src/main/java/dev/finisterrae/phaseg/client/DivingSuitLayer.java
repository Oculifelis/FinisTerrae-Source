package dev.finisterrae.phaseg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Draws the Void Diving Suit's raised parts, then the boot lamps' glow, on any humanoid wearing a piece of it. */
public class DivingSuitLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public static final ResourceLocation PARTS = FinisTerrae.id("textures/entity/equipment/void_diving_parts.png");
    public static final ResourceLocation GLOW = FinisTerrae.id("textures/entity/equipment/void_diving_parts_glow.png");
    private final DivingSuitModel model;

    public DivingSuitLayer(RenderLayerParent<T, M> parent, DivingSuitModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !DivingSuitModel.wearing(entity)) {
            return;
        }
        ((HumanoidModel) this.getParentModel()).copyPropertiesTo(this.model);
        this.model.showWorn(entity);
        this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(PARTS)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(GLOW)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
    }
}
