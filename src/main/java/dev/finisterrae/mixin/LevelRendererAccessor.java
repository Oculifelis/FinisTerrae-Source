package dev.finisterrae.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the End sky draw the vanilla End flash after its own sky. */
@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
    @Accessor("skyRenderer")
    @Nullable SkyRenderer finisterrae$skyRenderer();
}
