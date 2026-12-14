package dev.finisterrae.world.terrain;

/**
 * A small per-thread cache of sampled columns. The density function asks for the same column once per block of height,
 * and chunk filling walks x and z inside each cell, so a direct-mapped table keyed by (x, z) keeps nearly every lookup
 * a hit.
 */
final class ColumnCache {
    private static final int BITS = 11;
    private static final int SIZE = 1 << BITS;
    private static final int MASK = SIZE - 1;
    private static volatile int generation;

    private final long[] keys = new long[SIZE];
    private final TerrainField.Column[] cols = new TerrainField.Column[SIZE];
    private TerrainField owner;
    private int gen = -1;

    private static final ThreadLocal<ColumnCache> LOCAL = ThreadLocal.withInitial(ColumnCache::new);

    private ColumnCache() {
        for (int i = 0; i < SIZE; i++) {
            cols[i] = new TerrainField.Column();
            keys[i] = Long.MIN_VALUE;
        }
    }

    static void invalidate() {
        generation++;
    }

    static TerrainField.Column get(TerrainField field, int x, int z) {
        ColumnCache c = LOCAL.get();
        if (c.owner != field || c.gen != generation) {
            java.util.Arrays.fill(c.keys, Long.MIN_VALUE);
            c.owner = field;
            c.gen = generation;
        }
        long key = ((long) x << 32) | (z & 0xffffffffL);
        int h = (x * 0x9E3779B1 + z * 0x85EBCA77);
        int i = (h ^ (h >>> 15)) & MASK;
        TerrainField.Column col = c.cols[i];
        if (c.keys[i] != key) {
            field.sample(x, z, col);
            c.keys[i] = key;
        }
        return col;
    }
}
