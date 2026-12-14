package dev.finisterrae.phasef.wild;

import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/** Small helpers for features that sit on island rims: open void lookups and the write reach round a chunk. */
final class Rim {
    /** How far from the chunk centre a feature may write (the generation region is three chunks wide). */
    static final int REACH = 23;

    private Rim() {}

    static int top(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
    }

    static boolean isVoid(WorldGenLevel level, int x, int z) {
        return top(level, x, z) <= level.getMinBuildHeight();
    }

    static boolean inReach(int originX, int originZ, int x, int z) {
        int cx = ((originX >> 4) << 4) + 8, cz = ((originZ >> 4) << 4) + 8;
        return Math.abs(x - cx) <= REACH && Math.abs(z - cz) <= REACH;
    }

    /** The nearest cardinal direction with open void within search blocks, packed as distance * 4 + direction index, or -1. */
    static int nearestVoid(WorldGenLevel level, int x, int z, int from, int search) {
        for (int d = from; d <= search; d++) {
            for (int i = 0; i < 4; i++) {
                Direction dir = Direction.from2DDataValue(i);
                if (isVoid(level, x + dir.getStepX() * d, z + dir.getStepZ() * d)) {
                    return d * 4 + i;
                }
            }
        }
        return -1;
    }
}
