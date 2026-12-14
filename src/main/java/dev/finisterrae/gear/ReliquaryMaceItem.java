package dev.finisterrae.gear;

import com.fundamentum.api.SoulFire;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Reliquary Warden gear: a heavy mace that ignites undead with Fundamentum Soul Fire. Numbers: finisterrae/gear/reliquary_mace.json. */
public class ReliquaryMaceItem extends GearItem {
    static final String KEY = "reliquary_mace";

    public ReliquaryMaceItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(stack, mob, attacker);
        if (mob.level() instanceof ServerLevel level) {
            int ticks = (int) Math.round(GearMoves.num(KEY, "fire_seconds", 5) * 20.0);
            if (mob.getType().is(EntityTypeTags.UNDEAD)) {
                SoulFire.ignite(mob, ticks * 2);
            } else {
                SoulFire.ignite(mob, ticks);
            }
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(),
                10, 0.3, 0.4, 0.3, 0.02);
        }
    }
}
