package dev.finisterrae.mixin;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** F3+B draws the Ender Dragon's body sections; this draws them for every other multipart mob too. */
@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {
    @Inject(method = "showHitboxes", at = @At("TAIL"))
    private void finisterrae$showParts(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci) {
        if (entity instanceof EnderDragon || !entity.isMultipartEntity() || entity.getParts() == null) {
            return;
        }
        for (PartEntity<?> part : entity.getParts()) {
            Vec3 offset = part.getPosition(partialTicks).subtract(part.position());
            Gizmos.cuboid(part.getBoundingBox().move(offset), GizmoStyle.stroke(ARGB.colorFromFloat(1.0F, 0.25F, 1.0F, 0.0F)));
        }
    }
}
