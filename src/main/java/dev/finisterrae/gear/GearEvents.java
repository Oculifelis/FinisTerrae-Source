package dev.finisterrae.gear;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.FinisTerrae;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;

/**
 * Effects of the boss bag gear that run outside the item itself: carried charms, the ring and belt, worn armour and
 * the Shell Shield's answer to a block. Carried pieces count once, however many are held.
 */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID)
public final class GearEvents {
    public static final UUID GOLEM_CORE_HEALTH = UUID.fromString("3e8b6f0c-52a1-4d7e-9c4b-8a2f1d6e0b57");

    /** Undead calmed by a Bonepriest Censer: who they leave alone, and until which game tick. */
    private static final Map<Mob, Calm> CALMED = new WeakHashMap<>();
    /** Game tick each player's Shell Shield may fire again. */
    private static final Map<Player, Long> SHIELD_READY = new WeakHashMap<>();

    private record Calm(UUID player, long until) {}

    private GearEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.isSpectator()) {
            return;
        }
        ringOfOrbits(player);
        if (player.tickCount % 10 == 0) {
            golemCore(player);
        }
        if (player.tickCount % 20 == 0) {
            wardensCowl(player);
        }
        orreryCharm(player);
    }

    /** Golem Core: extra hearts while carried. Public so the tests can apply it at once. */
    public static void golemCore(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        boolean has = GearMoves.carries(player, FTGear.GOLEM_CORE.get());
        double amount = GearMoves.num("golem_core", "hearts", 2) * 2.0;
        AttributeModifier current = health.getModifier(GOLEM_CORE_HEALTH);
        if (has && (current == null || current.getAmount() != amount)) {
            health.removeModifier(GOLEM_CORE_HEALTH);
            health.addPermanentModifier(new AttributeModifier(GOLEM_CORE_HEALTH, "finisterrae:golem_core", amount, AttributeModifier.Operation.ADDITION));
        } else if (!has && current != null) {
            health.removeModifier(GOLEM_CORE_HEALTH);
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
    }

    /** Ring of Orbits: slow falling while sneaking. Public so the tests can apply it at once. */
    public static void ringOfOrbits(Player player) {
        if (!player.isShiftKeyDown() || !GearMoves.carries(player, FTGear.RING_OF_ORBITS.get())) {
            return;
        }
        MobEffectInstance now = player.getEffect(MobEffects.SLOW_FALLING);
        int ticks = GearMoves.ticks("ring_of_orbits", "effect_ticks", 10);
        if (now == null || now.getDuration() < ticks / 2) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, ticks, 0, true, false, true));
        }
    }

    /** Warden's Cowl: nearby mobs glow with a violet Fundamentum outline through walls and even when invisible. */
    private static void wardensCowl(ServerPlayer player) {
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(FTGear.WARDENS_COWL.get())) {
            return;
        }
        double r = GearMoves.num("wardens_cowl", "radius", 24);
        int glow = GearMoves.ticks("wardens_cowl", "glow_ticks", 40);
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(r),
            e -> e != player && e.isAlive() && !(e instanceof Player) && e.distanceToSqr(player) <= r * r)) {
            com.fundamentum.glow.Glows.apply(e, 0x9B5DE5, glow);
        }
    }

    /** Orrery Charm: a shard at the nearest hostile mob on a fixed beat. */
    private static void orreryCharm(ServerPlayer player) {
        int every = Math.max(1, GearMoves.ticks("orrery_charm", "interval_ticks", 80));
        if (player.tickCount % every != 0 || !GearMoves.carries(player, FTGear.ORRERY_CHARM.get())) {
            return;
        }
        double r = GearMoves.num("orrery_charm", "range", 16);
        LivingEntity target = null;
        double best = r * r;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(r),
            e -> e instanceof Enemy && e.isAlive() && !e.isInvulnerable())) {
            double d = e.distanceToSqr(player);
            if (d < best && player.hasLineOfSight(e)) {
                best = d;
                target = e;
            }
        }
        if (target != null) {
            GearMoves.shard((ServerLevel) player.level(), player, target, (float) GearMoves.num("orrery_charm", "damage", 4), 0);
        }
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player player && GearMoves.carries(player, FTGear.WARDENS_LINKS.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEffect(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() == MobEffects.LEVITATION
            && event.getEntity().getItemBySlot(EquipmentSlot.CHEST).is(FTGear.GOLEM_PLATE.get())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0.0F) {
            return;
        }
        Entity source = event.getSource().getEntity();
        if (source instanceof LivingEntity attacker && attacker != player && GearMoves.carries(player, FTGear.SERPENT_COIL.get())) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, GearMoves.ticks("serpent_coil", "slow_ticks", 60),
                GearMoves.ticks("serpent_coil", "slow_level", 1)), player);
        }
        if (GearMoves.carries(player, FTGear.BONEPRIEST_CENSER.get())) {
            censer(player);
        }
    }

    /** Bonepriest Censer: undead nearby drop the player as a target and leave them alone for a few seconds. */
    public static int censer(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        double r = GearMoves.num("bonepriest_censer", "radius", 12);
        long until = level.getGameTime() + GearMoves.ticks("bonepriest_censer", "calm_ticks", 80);
        int calmed = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(r),
            m -> dev.finisterrae.port.Ent.undead(m) && m.isAlive())) {
            CALMED.put(mob, new Calm(player.getUUID(), until));
            if (mob.getTarget() == player) {
                mob.setTarget(null);
            }
            calmed++;
        }
        if (calmed > 0) {
            level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.6, 0.4, 0.6, 0.02);
        }
        return calmed;
    }

    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || event.getNewTarget() == null) {
            return;
        }
        Calm calm = CALMED.get(mob);
        if (calm == null) {
            return;
        }
        if (mob.level().getGameTime() > calm.until()) {
            CALMED.remove(mob);
        } else if (event.getNewTarget().getUUID().equals(calm.player())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)
            || !player.getUseItem().is(FTGear.SHELL_SHIELD.get())
            || !(event.getDamageSource().getEntity() instanceof LivingEntity attacker) || attacker == player) {
            return;
        }
        long now = player.level().getGameTime();
        if (now < SHIELD_READY.getOrDefault(player, 0L)) {
            return;
        }
        SHIELD_READY.put(player, now + GearMoves.ticks("shell_shield", "cooldown", 30));
        GearMoves.shard((ServerLevel) player.level(), player, attacker, (float) GearMoves.num("shell_shield", "damage", 4),
            GearMoves.ticks("shell_shield", "levitation_ticks", 40));
    }
}
