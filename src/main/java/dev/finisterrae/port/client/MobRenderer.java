package dev.finisterrae.port.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public abstract class MobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends LivingEntityRenderer<T, S, M> {
    public MobRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected boolean shouldShowName(T entity) {
        return super.shouldShowName(entity)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    protected float getShadowRadius(T entity) {
        return super.getShadowRadius(entity) * entity.getAgeScale();
    }

    protected static boolean checkMagicName(Entity entity, String magicName) {
        Component name = entity.getCustomName();
        return name != null && magicName.equals(name.getString());
    }
}
