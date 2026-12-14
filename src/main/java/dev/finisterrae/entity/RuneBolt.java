package dev.finisterrae.entity;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.EntityHitResult;

/**
 * The Rune Wisp's levitation bolt: a homing shulker bullet whose damage and levitation time come from the wisp's
 * tuning. It flies as a plain shulker bullet on the client and is not saved with the chunk.
 */
public class RuneBolt extends ShulkerBullet {
    private final float damage;
    private final int levitation;

    public RuneBolt(ServerLevel level, LivingEntity owner, Entity target, Direction.Axis axis, float damage, int levitation) {
        super(level, owner, target, axis);
        // 1.20.1 starts a shulker bullet at the owner's feet block; newer versions start it at the owner's middle
        net.minecraft.world.phys.Vec3 mid = owner.getBoundingBox().getCenter();
        this.moveTo(mid.x, mid.y, mid.z, this.getYRot(), this.getXRot());
        this.damage = damage;
        this.levitation = levitation;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Entity target = hit.getEntity();
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null);
        if (target.hurt(source, this.damage)) {
            if (target instanceof LivingEntity hit2 && owner instanceof LivingEntity shooter) {
                EnchantmentHelper.doPostHurtEffects(hit2, shooter);
                EnchantmentHelper.doPostDamageEffects(shooter, hit2);
            }
            if (target instanceof LivingEntity living && this.levitation > 0) {
                living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, this.levitation), owner != null ? owner : this);
            }
        }
    }
}
