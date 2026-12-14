package dev.finisterrae.entity;

import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.dungeon.DungeonData;
import dev.finisterrae.dungeon.Spawning;
import dev.finisterrae.registry.FTEntities;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Citadel minibosses' special moves. Every number comes from data/finisterrae/finisterrae/boss_tuning/&lt;id&gt;.json:
 * the Reliquary Warden raises Husk Knights and tethers players in, the Orrery's shard rings shield its core and fire
 * shards, and the Chain Warden yanks players in and calls Thralls once at half health.
 */
public final class BossMoves {
    private BossMoves() {}

    static double num(CitadelMob m, String field, double fallback) {
        return DungeonData.boss(m.kind.key(), field, fallback);
    }

    static int seconds(CitadelMob m, String field, double fallback) {
        return Math.max(1, (int) Math.round(num(m, field, fallback) * 20.0));
    }

    /**
     * Runs once a tick on the server for the three minibosses. Every special move aims only at the boss's own target,
     * inside range and in clear sight; a move that comes ready while the target is out of sight waits for it.
     */
    public static void tick(CitadelMob m, ServerLevel level) {
        if (m.kind == CitadelMob.ORRERY) {
            m.initRings();
        }
        LivingEntity target = target(m, level);
        if (target == null) {
            m.moveTimerA = 0;
            m.moveTimerB = 0;
            return;
        }
        boolean sees = m.getSensing().hasLineOfSight(target);
        if (m.kind == CitadelMob.RELIQUARY_WARDEN) {
            if (++m.moveTimerA >= seconds(m, "raise_interval_seconds", 20)) {
                m.moveTimerA = 0;
                raise(m, level);
            }
            if (m.moveTimerB < seconds(m, "tether_interval_seconds", 12)) {
                m.moveTimerB++;
            } else if (sees) {
                m.moveTimerB = 0;
                pull(m, level, target, num(m, "tether_pull", 6));
            }
        } else if (m.kind == CitadelMob.ORRERY) {
            int every = seconds(m, "shard_interval_seconds", 4);
            if (++m.moveTimerA >= every) {
                m.moveTimerA = 0;
            }
            int rings = m.rings();
            for (int i = 0; i < rings; i++) {
                // the rings fire in turn, spread evenly over one interval; a ring with no clear shot holds its shard
                if (sees && m.moveTimerA == i * every / Math.max(1, rings)) {
                    shard(m, level, target, i);
                }
            }
            if (m.tickCount % 5 == 0) {
                ringParticles(m, level);
            }
        } else if (m.kind == CitadelMob.CHAIN_WARDEN) {
            // once the yank is ready it waits for the target to be in sight and get some distance, so it is never
            // spent on a player already in bite range
            if (m.moveTimerA < seconds(m, "yank_interval_seconds", 10)) {
                m.moveTimerA++;
            } else if (sees && target.distanceTo(m) > num(m, "yank_min_distance", 5)) {
                m.moveTimerA = 0;
                pull(m, level, target, num(m, "yank_pull", 8));
            }
            if (!m.called && m.getHealth() <= m.getMaxHealth() * num(m, "call_at", 0.5)) {
                callThralls(m, level);
            }
        }
    }

    /**
     * The boss's current target when it is alive, inside the boss's range and not a creative or spectator player.
     * A player in sight who comes within close_threat_distance while the target is farther off becomes the target.
     */
    static @Nullable LivingEntity target(CitadelMob m, ServerLevel level) {
        LivingEntity target = m.getTarget();
        Player close = closeThreat(m, level, target);
        if (close != null) {
            m.setTarget(close);
            target = close;
        }
        double range = num(m, "range", 28);
        if (target == null || !target.isAlive() || target.level() != level || target.distanceToSqr(m) > range * range
            || target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return null;
        }
        return target;
    }

    /** The nearest survival or adventure player in sight inside close_threat_distance, if it is not the target already. */
    static @Nullable Player closeThreat(CitadelMob m, ServerLevel level, @Nullable LivingEntity target) {
        double close = num(m, "close_threat_distance", 4);
        if (close <= 0.0 || target != null && target.isAlive() && target.distanceTo(m) <= close) {
            return null;
        }
        Player best = null;
        double bestD = close * close;
        for (Player p : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(close),
            EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            double d = p.distanceToSqr(m);
            if (p != target && d <= bestD && m.getSensing().hasLineOfSight(p)) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    /** Raises Husk Knights under the Reliquary Warden, never past max_raised alive nearby. Returns how many rose. */
    public static int raise(CitadelMob m, ServerLevel level) {
        EntityType<?> knight = FTEntities.HUSK_KNIGHT.get();
        double range = num(m, "range", 24);
        int alive = level.getEntitiesOfClass(Entity.class, m.getBoundingBox().inflate(range + 8),
            e -> e.getType() == knight && e.isAlive()).size();
        int count = Math.min((int) num(m, "raise_count", 2), (int) num(m, "max_raised", 4) - alive);
        if (count <= 0) {
            return 0;
        }
        List<Entity> raised = Spawning.summon(level, knight, count, floorBelow(m, level), 4, e ->
            level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1.0, e.getZ(), 20, 0.4, 1.0, 0.4, 0.02));
        if (!raised.isEmpty()) {
            m.playSound(FTSounds.ev("entity.citadel.summon"), 2.0F, 1.0F);
        }
        return raised.size();
    }

    /**
     * Pulls a player straight toward the boss by up to {@code blocks}, stopping two blocks short of it. The pull is cut
     * short where a wall is in the way. Returns how far the player moved.
     */
    public static double pull(CitadelMob m, ServerLevel level, LivingEntity who, double blocks) {
        Vec3 from = who.position();
        Vec3 to = m.position().add(0.0, Math.max(0.0, m.getBbHeight() * 0.5 - 1.0), 0.0);
        Vec3 line = to.subtract(from);
        double dist = Math.max(0.0, line.length() - 2.0);
        if (dist < 0.25) {
            return 0.0;
        }
        Vec3 dir = line.normalize();
        double go = Math.min(blocks, dist);
        // stop at the first wall between the player and the boss, so no one is dragged through blocks
        Vec3 mid = new Vec3(0.0, who.getBbHeight() * 0.5, 0.0);
        BlockHitResult wall = level.clip(new ClipContext(from.add(mid), from.add(dir.scale(go)).add(mid),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who));
        if (wall.getType() != HitResult.Type.MISS) {
            go = Math.min(go, wall.getLocation().distanceTo(from.add(mid)) - who.getBbWidth());
        }
        // back off in half-block steps until the player fits
        Vec3 land = null;
        for (double s = go; s > 0.0; s -= 0.5) {
            Vec3 at = from.add(dir.scale(s));
            AABB box = who.getBoundingBox().move(at.subtract(from));
            if (level.noCollision(who, box)) {
                land = at;
                break;
            }
        }
        if (land == null) {
            return 0.0;
        }
        for (int i = 0; i <= 12; i++) {
            Vec3 p = from.lerp(to, i / 12.0);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y + 1.0, p.z, 2, 0.05, 0.05, 0.05, 0.0);
        }
        if (who instanceof ServerPlayer player) {
            player.teleportTo(level, land.x, land.y, land.z, Set.of(), player.getYRot(), player.getXRot());
        } else {
            who.teleportTo(land.x, land.y, land.z);
        }
        who.resetFallDistance();
        m.playSound(FTSounds.ev("entity.citadel.chain_snap"), 2.0F, 1.0F);
        return land.distanceTo(from);
    }

    /** Fires one shard from ring {@code ring}. Returns false when that ring is broken. */
    public static boolean shard(CitadelMob m, ServerLevel level, LivingEntity target, int ring) {
        if (ring >= m.rings()) {
            return false;
        }
        Vec3 at = ringPoint(m, ring, m.tickCount);
        RuneBolt bolt = new RuneBolt(level, m, target, Direction.Axis.Y, (float) num(m, "shard_damage", 4), 0);
        bolt.moveTo(at.x, at.y, at.z, bolt.getYRot(), bolt.getXRot());
        level.addFreshEntity(bolt);
        m.playSound(FTSounds.ev("entity.citadel.chime"), 2.0F, 1.0F);
        return true;
    }

    /** Where a ring's crystal sits this tick: rings orbit the core at growing radii, each on its own tilt. */
    static Vec3 ringPoint(CitadelMob m, int ring, int tick) {
        double r = 2.5 + ring * 1.5;
        double a = tick * (0.06 - ring * 0.012) + ring * 2.1;
        double tilt = 0.35 + ring * 0.5;
        Vec3 c = m.position().add(0.0, m.getBbHeight() * 0.5, 0.0);
        return c.add(Math.cos(a) * r, Math.sin(a) * r * Math.sin(tilt), Math.sin(a) * r * Math.cos(tilt));
    }

    private static void ringParticles(CitadelMob m, ServerLevel level) {
        for (int i = 0; i < m.rings(); i++) {
            Vec3 p = ringPoint(m, i, m.tickCount);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
        }
    }

    /** The Chain Warden's one-time call for Thralls. Returns how many came. */
    public static int callThralls(CitadelMob m, ServerLevel level) {
        m.called = true;
        List<Entity> came = Spawning.summon(level, FTEntities.CHAINED_THRALL.get(), (int) num(m, "call_count", 3),
            floorBelow(m, level), 5, e ->
                level.sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + 1.0, e.getZ(), 15, 0.4, 0.8, 0.4, 0.02));
        m.playSound(FTSounds.ev("entity.citadel.chain_call"), 2.0F, 1.0F);
        return came.size();
    }

    /** The first solid floor under a floating boss, so summons land on the arena floor. */
    static BlockPos floorBelow(CitadelMob m, ServerLevel level) {
        BlockPos.MutableBlockPos p = m.blockPosition().mutable();
        for (int i = 0; i < 24 && p.getY() > level.getMinBuildHeight(); i++) {
            if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
                return p.immutable();
            }
            p.move(Direction.DOWN);
        }
        return m.blockPosition();
    }
}
