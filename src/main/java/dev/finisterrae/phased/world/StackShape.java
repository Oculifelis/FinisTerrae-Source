package dev.finisterrae.phased.world;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;

public final class StackShape {
    private static final int[][] DIRS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    public record Params(int minHeight, int maxHeight, int minRadius, int maxRadius, int twinChance, int archChance,
                         int seamSpacing, int leanEvery) {
        public static final Params DEFAULT = new Params(30, 52, 4, 6, 55, 60, 7, 16);
    }

    private StackShape() {}

    static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static long hash3(long seed, int x, int y, int z) {
        long v = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
        return mix(v) >>> 1;
    }

    private static final class Rng {
        private long s;

        Rng(long seed) {
            this.s = seed;
        }

        long next() {
            this.s += 0x9E3779B97F4A7C15L;
            return mix(this.s);
        }

        int nxt(int n) {
            return (int) ((this.next() >>> 1) % n);
        }
    }

    /** Builds one stack; seed must be a non-negative 63-bit value (as the python side draws it). */
    public static Map<BlockPos, Boolean> shape(long seed, Params p) {
        Rng r = new Rng(seed);
        int h = p.minHeight() + r.nxt(p.maxHeight() - p.minHeight() + 1);
        int r0 = p.minRadius() + r.nxt(p.maxRadius() - p.minRadius() + 1);
        int under = r0 * 2 + r.nxt(4);
        int leanX = r.nxt(3) - 1;
        int leanZ = r.nxt(3) - 1;
        Map<BlockPos, Boolean> cells = new HashMap<>();
        needle(cells, seed, 0, 0, h, r0, under, leanX, leanZ, p);
        if (r.nxt(100) < p.twinChance()) {
            int[] d = DIRS[r.nxt(8)];
            int dist = 8 + r.nxt(4);
            if (d[0] != 0 && d[1] != 0) {
                dist = dist * 7 / 10;
            }
            int tx = d[0] * dist, tz = d[1] * dist;
            int h2 = h * (50 + r.nxt(21)) / 100;
            int r2 = Math.max(2, r0 - 1);
            int u2 = r2 * 2 + r.nxt(3);
            long seed2 = mix(seed ^ 0x5DEECE66DL) >>> 1;
            needle(cells, seed2, tx, tz, h2, r2, u2, -leanX, -leanZ, p);
            if (r.nxt(100) < p.archChance()) {
                arch(cells, seed, 0, 0, tx, tz, h2 * 55 / 100, Math.max(3, dist / 3), p);
            }
        }
        return cells;
    }

    private static void needle(Map<BlockPos, Boolean> cells, long seed, int cx, int cz, int h, int r0, int under,
                               int leanX, int leanZ, Params p) {
        int seamOff = (int) ((seed >>> 8) % p.seamSpacing());
        for (int y = -under; y <= h; y++) {
            int rad;
            if (y >= 0) {
                rad = y < h - 1 ? 1 + (r0 - 1) * ((h - y) * h + (h * h - y * y)) / (2 * h * h) : 0;
            } else {
                rad = r0 * (under + y) / under;
            }
            int ox = cx + Math.floorDiv(leanX * y, p.leanEvery());
            int oz = cz + Math.floorDiv(leanZ * y, p.leanEvery());
            int big = rad + 1;
            for (int dx = -big; dx <= big; dx++) {
                for (int dz = -big; dz <= big; dz++) {
                    long hv = hash3(seed, ox + dx, y, oz + dz);
                    int d2 = dx * dx + dz * dz;
                    if (d2 <= rad * rad + Math.floorDiv(((int) (hv % 3) - 1) * rad, 2)) {
                        boolean seam = Math.floorMod(y + seamOff, p.seamSpacing()) == 0 && hv % 5 != 0;
                        cells.put(new BlockPos(ox + dx, y, oz + dz), seam);
                    }
                }
            }
        }
    }

    private static void arch(Map<BlockPos, Boolean> cells, long seed, int ax, int az, int bx, int bz, int ya, int rise, Params p) {
        int steps = Math.max(Math.abs(bx - ax), Math.abs(bz - az));
        int perpX = -Integer.signum(bz - az), perpZ = Integer.signum(bx - ax);
        for (int s = 0; s <= steps; s++) {
            int x = ax + Math.floorDiv((bx - ax) * s, steps);
            int z = az + Math.floorDiv((bz - az) * s, steps);
            int bump = 4 * rise * s * (steps - s) / (steps * steps);
            int y0 = ya + bump;
            for (int t = -1; t <= 1; t++) {
                int px = x + t * perpX, pz = z + t * perpZ;
                for (int dy = 0; dy < 3; dy++) {
                    long hv = hash3(seed, px, y0 + dy, pz);
                    if (dy == 2 && hv % 4 == 0) {
                        continue;
                    }
                    boolean seam = Math.floorMod(y0 + dy, p.seamSpacing()) == 0 && hv % 5 != 0;
                    cells.putIfAbsent(new BlockPos(px, y0 + dy, pz), seam);
                }
            }
        }
    }
}
