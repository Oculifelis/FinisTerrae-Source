package dev.finisterrae.gear;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.compat.Curios;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

/**
 * Effects of the rare gear that run outside the items: the Keeper's Lantern's glow on void mobs, the Fallow Longbow's
 * and Mandible Scythe's root, the Captain's Cutlass's ghost slash, the Leviathan Harpoon's hook and reel, and the
 * Veilwing Cape's glide. Void mobs are the entity tag #finisterrae:void_mobs; every number is in the gear table
 * (data/finisterrae/finisterrae/gear/&lt;item&gt;.json). Bosses (#c:bosses) are never rooted, swapped or reeled.
 */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID)
public final class RareGearEvents {
    public static final TagKey<EntityType<?>> VOID_MOBS = TagKey.create(Registries.ENTITY_TYPE, FinisTerrae.id("void_mobs"));

    /** Cutlass hits since the last ghost slash. */
    private static final Map<Player, Integer> CUTLASS_HITS = new WeakHashMap<>();
    /** The mob each player's harpoon hooked, and until which game tick the line holds. */
    private static final Map<Player, Hook> HOOKS = new WeakHashMap<>();

    private record Hook(LivingEntity mob, long until) {}

    private RareGearEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.isSpectator()) {
            return;
        }
        veilwingGlide(player);
        if (player instanceof ServerPlayer server) {
            if (server.tickCount % 10 == 0) {
                keepersLantern(server);
            }
            reel(server);
        }
    }

    // ------------------------------------------------------------------ Keeper's Lantern
    public static boolean holdsLantern(Player player) {
        Item lantern = FTRareGear.KEEPERS_LANTERN_ITEM.get();
        return player.getMainHandItem().is(lantern) || player.getOffhandItem().is(lantern);
    }

    /** Void mobs near a player holding the lantern glow (seen through walls) for as long as it stays in hand. */
    public static void keepersLantern(ServerPlayer player) {
        if (!holdsLantern(player)) {
            return;
        }
        double r = GearMoves.num("keepers_lantern", "radius", 16);
        AABB box = player.getBoundingBox().inflate(r);
        for (LivingEntity mob : player.level().getEntitiesOfClass(LivingEntity.class, box,
            e -> e.isAlive() && e.getType().is(VOID_MOBS))) {
            com.fundamentum.glow.Glows.apply(mob, 0x3AD6B5, 30);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player && holdsLantern(player)
            && event.getEntity().getType().is(VOID_MOBS)) {
            event.setAmount(event.getAmount() * (float) (1.0 + GearMoves.num("keepers_lantern", "void_damage_bonus", 0.25)));
        }
    }

    // ------------------------------------------------------------------ roots, hooks (ranged hits)
    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Entity direct = event.getSource().getDirectEntity();
        if (target.level().isClientSide() || direct == null || direct == event.getSource().getEntity()) {
            return;
        }
        // Newer versions read the projectile's weapon stack. Here: the longbow flags its arrows, and a thrown spear
        // carries its own stack.
        boolean longbowArrow = direct instanceof AbstractArrow && direct.getPersistentData().getBoolean(FallowLongbowItem.FIRED_TAG);
        ItemStack weapon = direct instanceof com.fundamentum.spear.ThrownSpear spear
            ? ((net.minecraft.world.entity.projectile.ItemSupplier) spear).getItem() : ItemStack.EMPTY;
        if (!longbowArrow && weapon.isEmpty()) {
            return;
        }
        if (longbowArrow) {
            root(target, GearMoves.ticks("fallow_longbow", "root_ticks", 40));
        } else if (weapon.is(FTRareGear.LEVIATHAN_HARPOON.get()) && event.getSource().getEntity() instanceof ServerPlayer owner
            && target != owner && !target.getType().is(Tags.EntityTypes.BOSSES)) {
            HOOKS.put(owner, new Hook(target, owner.level().getGameTime() + GearMoves.ticks("leviathan_harpoon", "hook_ticks", 200)));
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), FTSounds.ev("item.leviathan_harpoon.hook"), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** Holds a mob in place: no walking, no pathing, a stop to its sideways motion. */
    public static void root(LivingEntity mob, int ticks) {
        if (mob.getType().is(Tags.EntityTypes.BOSSES) || !mob.isAlive()) {
            return;
        }
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, true));
        Vec3 v = mob.getDeltaMovement();
        mob.setDeltaMovement(0.0, Math.min(v.y, 0.0), 0.0);
        mob.hurtMarked = true;
        if (mob instanceof Mob m) {
            m.getNavigation().stop();
        }
        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, mob.getX(), mob.getY() + 0.2, mob.getZ(), 12,
                mob.getBbWidth() * 0.5, 0.1, mob.getBbWidth() * 0.5, 0.0);
        }
    }

    /** While the line holds, the hooked mob is reeled toward the thrower by itself until it is close or the line runs out. */
    public static void reel(ServerPlayer player) {
        Hook hook = HOOKS.get(player);
        if (hook == null) {
            return;
        }
        LivingEntity mob = hook.mob();
        double range = GearMoves.num("leviathan_harpoon", "line_length", 32);
        if (!mob.isAlive() || mob.level() != player.level() || player.level().getGameTime() > hook.until()
            || mob.distanceToSqr(player) > range * range) {
            HOOKS.remove(player);
            return;
        }
        Vec3 pull = player.position().subtract(mob.position());
        if (pull.length() < 2.5) {
            HOOKS.remove(player);
            return;
        }
        Vec3 v = pull.normalize().scale(GearMoves.num("leviathan_harpoon", "reel_speed", 0.6));
        mob.setDeltaMovement(v.x, Math.max(v.y, 0.0) + 0.08, v.z);
        mob.hurtMarked = true;
        mob.resetFallDistance();
        if (player.tickCount % 8 == 0) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.leviathan_harpoon.reel"), SoundSource.PLAYERS, 0.7F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        }
        if (player.tickCount % 4 == 0 && player.level() instanceof ServerLevel level) {
            Vec3 a = player.getEyePosition().subtract(0, 0.4, 0);
            Vec3 b = mob.position().add(0, mob.getBbHeight() * 0.5, 0);
            for (int i = 1; i < 8; i++) {
                Vec3 p = a.lerp(b, i / 8.0);
                level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
    }

    // ------------------------------------------------------------------ melee: scythe hold, cutlass ghost slash
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer server) || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        boolean full = player.getAttackStrengthScale(0.5F) >= 0.9F;
        if (held.is(FTRareGear.MANDIBLE_SCYTHE.get()) && full) {
            root(target, GearMoves.ticks("mandible_scythe", "hold_ticks", 20));
        } else if (held.is(FTRareGear.CAPTAINS_CUTLASS.get()) && full) {
            int hits = CUTLASS_HITS.merge(player, 1, Integer::sum);
            if (hits >= (int) GearMoves.num("captains_cutlass", "every_hits", 3)) {
                CUTLASS_HITS.put(player, 0);
                ghostSlash(server);
            }
        }
    }

    /** A pale slash that runs straight ahead from the eyes, hurting each mob in its path once. */
    public static void ghostSlash(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        double range = GearMoves.num("captains_cutlass", "slash_range", 6);
        float damage = (float) GearMoves.num("captains_cutlass", "slash_damage", 5);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Set<LivingEntity> hit = new HashSet<>();
        for (double d = 1.0; d <= range; d += 0.5) {
            Vec3 p = eye.add(look.scale(d));
            if (d % 1.0 == 0.0) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y - 0.3, p.z, 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.SOUL, p.x, p.y - 0.3, p.z, 2, 0.2, 0.2, 0.2, 0.01);
            }
            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(0.8),
                e -> e != player && e.isAlive() && !e.isAlliedTo(player))) {
                if (hit.add(mob)) {
                    mob.hurt(player.damageSources().playerAttack(player), damage);
                }
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.captains_cutlass.ghost_slash"),
            SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    // ------------------------------------------------------------------ Veilwing Cape
    public static boolean wearsCape(LivingEntity entity) {
        Item cape = FTRareGear.VEILWING_CAPE.get();
        return !Curios.find(entity, s -> s.is(cape)).isEmpty();
    }

    /**
     * Sneaking in mid-air with the cape worn caps the fall speed. Runs on both sides: the client moves its own player,
     * the server clears the fall distance so the landing does no harm.
     */
    public static void veilwingGlide(Player player) {
        if (player.onGround() || !player.isShiftKeyDown() || player.getAbilities().flying || player.isFallFlying()
            || player.isInWater() || player.isPassenger() || !wearsCape(player)) {
            return;
        }
        double max = -GearMoves.num("veilwing_cape", "glide_fall_speed", 0.12);
        Vec3 v = player.getDeltaMovement();
        if (v.y < max) {
            player.setDeltaMovement(v.x, max, v.z);
        }
        player.resetFallDistance();
    }
}
