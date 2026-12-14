package dev.finisterrae.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the End sky draw the vanilla End flash inside its own render pass. */
@Mixin(SkyRenderer.class)
public interface SkyRendererInvoker {
    @Invoker("renderEndFlash")
    void finisterrae$renderEndFlash(RenderPass pass, PoseStack poseStack, float intensity, float xAngle, float yAngle);
}
