package dev.finisterrae.gear;

import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.edge.Gear;
import dev.finisterrae.entity.RuneBolt;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Shared moves for the boss bag gear: picking a target, chain pulls and firing Orrery shards. */
public final class GearMoves {
    private GearMoves() {}

    /** Whether the player wears this item in a Fundamentum/Curios slot or carries it in their inventory. */
    public static boolean carries(Player player, Item item) {
        return com.fundamentum.slots.Slots.firstMatching(player, s -> s.is(item)).isPresent()
            || player.getInventory().contains((ItemStack s) -> s.is(item));
    }

    /** The living entity nearest the player's crosshair within range: inside a narrow cone and in plain sight. */
    public static @Nullable LivingEntity aimed(Player player, double range, double cone) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.0);
        LivingEntity best = null;
        double bestDot = cone;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, box,
            e -> e != player && e.isAlive() && !e.isSpectator() && e.isPickable())) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            double dist = to.length();
            if (dist > range || dist < 1.0E-4) {
                continue;
            }
            double dot = to.scale(1.0 / dist).dot(look);
            if (dot > bestDot && player.hasLineOfSight(e)) {
                bestDot = dot;
                best = e;
            }
        }
        return best;
    }

    /**
     * Moves who along a straight line toward the point, at most blocks, stopping gap short of it. Backs off in
     * half-block steps until who fits. Returns how far who moved.
     */
    public static double pullToward(ServerLevel level, Entity who, Vec3 point, double blocks, double gap) {
        Vec3 from = who.position();
        Vec3 line = point.subtract(from);
        double dist = Math.max(0.0, line.length() - gap);
        if (dist < 0.25) {
            return 0.0;
        }
        Vec3 dir = line.normalize();
        Vec3 land = null;
        double moved = 0.0;
        for (double s = Math.min(blocks, dist); s > 0.0; s -= 0.5) {
            Vec3 at = from.add(dir.scale(s));
            if (level.noCollision(who, who.getBoundingBox().move(at.subtract(from)))) {
                land = at;
                moved = s;
                break;
            }
        }
        if (land == null) {
            return 0.0;
        }
        for (int i = 0; i <= 10; i++) {
            Vec3 p = from.lerp(land, i / 10.0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y + who.getBbHeight() * 0.5, p.z, 2, 0.05, 0.05, 0.05, 0.0);
        }
        if (who instanceof ServerPlayer player) {
            player.teleportTo(level, land.x, land.y, land.z, Set.of(), player.getYRot(), player.getXRot(), true);
        } else {
            who.teleportTo(land.x, land.y, land.z);
        }
        who.setDeltaMovement(Vec3.ZERO);
        who.syncVelocity = true;
        who.resetFallDistance();
        level.playSound(null, land.x, land.y, land.z, FTSounds.ev("item.grapple_chain.pull"), SoundSource.PLAYERS, 0.8F, 1.0F);
        return moved;
    }

    /** Fires one Orrery shard (a Rune Bolt) from above the shooter's shoulder at the target. */
    public static void shard(ServerLevel level, LivingEntity shooter, Entity target, float damage, int levitation) {
        RuneBolt bolt = new RuneBolt(level, shooter, target, Direction.Axis.Y, damage, levitation);
        Vec3 at = shooter.getEyePosition().add(shooter.getViewVector(1.0F).scale(0.6)).add(0.0, 0.3, 0.0);
        bolt.snapTo(at.x, at.y, at.z, bolt.getYRot(), bolt.getXRot());
        level.addFreshEntity(bolt);
        level.playSound(null, at.x, at.y, at.z, FTSounds.ev("item.starshard.shoot"), SoundSource.PLAYERS, 1.5F, 1.0F);
    }

    static double num(String item, String field, double fallback) {
        return Gear.get(item, field, fallback);
    }

    static int ticks(String item, String field, int fallback) {
        return Gear.ticks(item, field, fallback);
    }
}
