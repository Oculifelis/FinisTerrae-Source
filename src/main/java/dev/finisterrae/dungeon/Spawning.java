package dev.finisterrae.dungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** Puts dungeon mobs on free floor near a point. */
public final class Spawning {
    private Spawning() {}

    /**
     * Spawns {@code count} of {@code type} on open floor within {@code spread} blocks of {@code at} (same height give or
     * take three). Falls back to {@code at} itself when no free spot turns up.
     */
    public static List<Entity> summon(ServerLevel level, EntityType<?> type, int count, BlockPos at, int spread,
                                      @Nullable Consumer<Entity> after) {
        List<Entity> out = new ArrayList<>();
        RandomSource r = level.getRandom();
        for (int i = 0; i < count; i++) {
            BlockPos spot = findSpot(level, type, at, spread, r);
            Entity e = type.create(level, EntitySpawnReason.TRIGGERED);
            if (e == null) {
                return out;
            }
            e.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, r.nextFloat() * 360.0F, 0.0F);
            if (e instanceof Mob mob) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), EntitySpawnReason.TRIGGERED, null);
                mob.setPersistenceRequired();
            }
            if (after != null) {
                after.accept(e);
            }
            level.addFreshEntity(e);
            out.add(e);
        }
        return out;
    }

    private static BlockPos findSpot(ServerLevel level, EntityType<?> type, BlockPos at, int spread, RandomSource r) {
        for (int tries = 0; tries < 24; tries++) {
            int dx = spread <= 0 ? 0 : r.nextInt(spread * 2 + 1) - spread;
            int dz = spread <= 0 ? 0 : r.nextInt(spread * 2 + 1) - spread;
            for (int dy = 0; dy <= 6; dy++) {
                int y = at.getY() + (dy % 2 == 0 ? dy / 2 : -(dy + 1) / 2);
                BlockPos p = new BlockPos(at.getX() + dx, y, at.getZ() + dz);
                if (level.getBlockState(p.below()).isSolid()
                    && level.noCollision(type.getSpawnAABB(p.getX() + 0.5, p.getY(), p.getZ() + 0.5))) {
                    return p;
                }
            }
        }
        return at;
    }
}
