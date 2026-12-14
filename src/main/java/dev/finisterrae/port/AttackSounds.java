package dev.finisterrae.port;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

/**
 * Newer versions play a mob's attack sound after each landed melee hit (Mob#playAttackSound from doHurtTarget).
 * This version has no such hook, so a damage listener plays it when a mob-attack hit lands.
 */
public final class AttackSounds {
    private AttackSounds() {}

    public interface Source {
        void playAttackSound();
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(AttackSounds::onDamage);
    }

    private static void onDamage(LivingDamageEvent event) {
        Entity attacker = event.getSource().getDirectEntity();
        if (attacker instanceof Source source && event.getSource().is(DamageTypes.MOB_ATTACK) && !attacker.level().isClientSide) {
            source.playAttackSound();
        }
    }

    /** LivingEntity#makeSound: plays the sound when there is one. */
    public static void make(Entity entity, SoundEvent sound, float volume, float pitch) {
        if (sound != null) {
            entity.playSound(sound, volume, pitch);
        }
    }
}
