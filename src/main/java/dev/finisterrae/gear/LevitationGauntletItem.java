package dev.finisterrae.gear;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shulker Golem gear: lifts a struck mob into the air. Numbers: finisterrae/gear/levitation_gauntlet.json. */
public class LevitationGauntletItem extends GearItem {
    static final String KEY = "levitation_gauntlet";

    public LevitationGauntletItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(stack, mob, attacker);
        mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, GearMoves.ticks(KEY, "levitation_ticks", 30),
            GearMoves.ticks(KEY, "levitation_level", 2)), attacker);
    }
}
