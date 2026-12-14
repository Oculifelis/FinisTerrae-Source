package dev.finisterrae.gear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Chain Warden gear: a long-reach flail that yanks what it hits toward the wielder. Numbers: finisterrae/gear/chain_flail.json. */
public class ChainFlailItem extends GearItem {
    static final String KEY = "chain_flail";

    public ChainFlailItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(stack, mob, attacker);
        Vec3 line = attacker.position().subtract(mob.position());
        double h = Math.sqrt(line.x * line.x + line.z * line.z);
        if (h < 1.0E-3) {
            return;
        }
        double yank = GearMoves.num(KEY, "yank", 0.9) * (1.0 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        mob.setDeltaMovement(line.x / h * yank, Math.max(0.2, mob.getDeltaMovement().y), line.z / h * yank);
        mob.hurtMarked = true;
    }
}
