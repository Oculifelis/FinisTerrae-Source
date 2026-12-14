package dev.finisterrae.gear;

import dev.finisterrae.sound.FTSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * The Chorus Crook: hitting a mob swaps the places of the wielder and the mob, like a chorus fruit jump. A short
 * cooldown (gear table chorus_crook, cooldown_ticks) keeps it from firing on every swing. Bosses stay put.
 */
public class ChorusCrookItem extends GearItem {
    public ChorusCrookItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.postHurtEnemy(stack, mob, attacker);
        if (!(attacker.level() instanceof ServerLevel level) || !mob.isAlive()
            || mob.getType().is(Tags.EntityTypes.BOSSES) || mob.isPassenger() || mob.isVehicle()) {
            return;
        }
        if (attacker instanceof Player player) {
            if (player.getCooldowns().isOnCooldown(stack.getItem())) {
                return;
            }
            player.getCooldowns().addCooldown(stack.getItem(), GearMoves.ticks("chorus_crook", "cooldown_ticks", 60));
        }
        Vec3 a = attacker.position();
        Vec3 b = mob.position();
        attacker.teleportTo(b.x, b.y, b.z);
        mob.teleportTo(a.x, a.y, a.z);
        attacker.resetFallDistance();
        mob.resetFallDistance();
        level.playSound(null, a.x, a.y, a.z, FTSounds.ev("item.chorus_crook.swap"), SoundSource.PLAYERS, 1.0F, 1.0F);
        level.playSound(null, b.x, b.y, b.z, FTSounds.ev("item.chorus_crook.swap"), SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
