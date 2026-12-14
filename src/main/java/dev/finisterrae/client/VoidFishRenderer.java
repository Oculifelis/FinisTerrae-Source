package dev.finisterrae.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.finisterrae.entity.VoidFish;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws a free void fish as its own raw fish item, turned side-on along its heading with a tail wag. */
public class VoidFishRenderer extends EntityRenderer<VoidFish, VoidFishRenderer.State> {
    private final ItemModelResolver items;

    public VoidFishRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemModelResolver();
        this.shadowRadius = 0.15F;
    }

    public static class State extends EntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VoidFish fish, State state, float partial) {
        super.extractRenderState(fish, state, partial);
        state.yaw = Mth.rotLerp(partial, fish.yBodyRotO, fish.yBodyRot);
        this.items.updateForNonLiving(state.item, fish.look(), ItemDisplayContext.GROUND, fish);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, 0.2F, 0.0F);
        // the item faces +Z: turn it side-on to the heading, then level the diagonal fish sprite (head to the upper right)
        pose.mulPose(Axis.YP.rotationDegrees(-state.yaw + 90.0F + Mth.sin(state.ageInTicks * 0.6F) * 8.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
        pose.scale(0.9F, 0.9F, 0.9F);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
