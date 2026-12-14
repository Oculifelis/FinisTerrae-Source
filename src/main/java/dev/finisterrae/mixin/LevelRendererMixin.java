package dev.finisterrae.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.client.sky.EndSkyRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the vanilla End sky for the per-biome one. Only reached when no dimension effect drew the sky itself. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "renderEndSky", at = @At("HEAD"), cancellable = true)
    private void finisterrae$endSky(PoseStack poseStack, CallbackInfo ci) {
        if (EndSkyRenderer.render(poseStack)) {
            ci.cancel();
        }
    }
}
