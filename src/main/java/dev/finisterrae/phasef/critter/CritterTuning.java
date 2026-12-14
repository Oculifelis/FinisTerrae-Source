package dev.finisterrae.phasef.critter;

import dev.finisterrae.entity.Tuning;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Shared bits for the Phase F critters: their stats come from data/finisterrae/finisterrae/mob_tuning/&lt;critter&gt;.json
 * (a missing field keeps the attribute's default), and the spawn checks for the End.
 */
public final class CritterTuning {
    private CritterTuning() {}

    /** Sets the tuned attributes, keeping the critter's health share when it is already tuned. */
    public static void apply(Mob mob, String key, boolean tuned) {
        float ratio = mob.getHealth() / Math.max(1.0F, mob.getMaxHealth());
        set(mob, key, "max_health", Attributes.MAX_HEALTH);
        set(mob, key, "movement_speed", Attributes.MOVEMENT_SPEED);
        set(mob, key, "flying_speed", Attributes.FLYING_SPEED);
        set(mob, key, "attack_damage", Attributes.ATTACK_DAMAGE);
        set(mob, key, "armor", Attributes.ARMOR);
        mob.setHealth(tuned ? ratio * mob.getMaxHealth() : mob.getMaxHealth());
    }

    private static void set(Mob mob, String key, String field, Holder<Attribute> attribute) {
        AttributeInstance a = mob.getAttribute(attribute);
        if (a == null) {
            return;
        }
        double v = Tuning.get(key, field, a.getBaseValue());
        if (a.getBaseValue() != v) {
            a.setBaseValue(v);
        }
    }

    public static boolean inEnd(LevelAccessor level) {
        return level instanceof ServerLevelAccessor s && s.getLevel().dimension() == Level.END;
    }

    /** Open air a block above and below: where the drifting critters may appear. */
    public static boolean openAir(LevelAccessor level, BlockPos pos) {
        for (int dy = -1; dy <= 1; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return false;
            }
        }
        return true;
    }
}
