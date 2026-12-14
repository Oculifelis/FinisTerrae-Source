package dev.finisterrae.phasef.landmark;

import dev.finisterrae.phasef.shore.HangingHeadBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * The sculpting kit every landmark is built with: shapes (tubes along curves, spires, floating islands) are worked out
 * first as sets of positions, then filled with blocks into a pending map, written in one go, and dressed with plants,
 * hanging plants and strands. Every write stays within REACH blocks of the chunk centre, inside the generation region.
 * Edges are carved with two noise fields, a coarse notch field and a block-scale chip field, so nothing comes out smooth.
 */
final class Sculpt {
    static final int REACH = 23;
    static final int NONE = Integer.MIN_VALUE;

    final WorldGenLevel level;
    final RandomSource r;
    final int cx;
    final int cz;
    private final SimplexNoise coarse;
    private final SimplexNoise fine;
    private final SimplexNoise aux;
    final Long2ObjectOpenHashMap<BlockState> map = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<Direction.Axis> axes = new Long2ObjectOpenHashMap<>();
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

    Sculpt(WorldGenLevel level, RandomSource r, BlockPos o) {
        this.level = level;
        this.r = r;
        this.cx = ((o.getX() >> 4) << 4) + 8;
        this.cz = ((o.getZ() >> 4) << 4) + 8;
        long seed = r.nextLong();
        this.coarse = new SimplexNoise(new LegacyRandomSource(seed));
        this.fine = new SimplexNoise(new LegacyRandomSource(seed ^ 0x9E3779B97F4A7C15L));
        this.aux = new SimplexNoise(new LegacyRandomSource(seed * 31L + 7L));
    }

    // ---------------- reading the world ----------------

    boolean in(int x, int z) {
        return Math.abs(x - cx) <= REACH && Math.abs(z - cz) <= REACH;
    }

    boolean inY(int y) {
        return y > level.getMinBuildHeight() && y < level.getMaxBuildHeight() - 1 - 1;
    }

    BlockState get(int x, int y, int z) {
        BlockState s = map.get(BlockPos.asLong(x, y, z));
        return s != null ? s : level.getBlockState(m.set(x, y, z));
    }

    BlockState world(int x, int y, int z) {
        return level.getBlockState(m.set(x, y, z));
    }

    boolean air(int x, int y, int z) {
        return world(x, y, z).isAir();
    }

    /** The solid ground top of a column (walking down through plants), or NONE over the void. */
    int ground(int x, int z) {
        int t = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        if (t <= level.getMinBuildHeight() + 2) {
            return NONE;
        }
        for (int i = 0; i < 6 && !world(x, t, z).isSolid(); i++) {
            t--;
        }
        return world(x, t, z).isSolid() ? t : NONE;
    }

    /** Whether the ground round a centre is there and roughly level: at least 6 of 8 spokes at radius rad. */
    boolean footing(int x, int z, int g, double rad) {
        int ok = 0;
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            int gx = (int) Math.floor(x + Math.cos(a) * rad), gz = (int) Math.floor(z + Math.sin(a) * rad);
            int gg = ground(gx, gz);
            if (gg != NONE && Math.abs(gg - g) <= 12) {
                ok++;
            }
        }
        return ok >= 6;
    }

    double chip(double x, double y, double z, double coarseAmp, double fineAmp) {
        return coarse.getValue(x / 6.0, y / 6.0, z / 6.0) * coarseAmp + fine.getValue(x / 1.6, y / 1.6, z / 1.6) * fineAmp;
    }

    double noise(double x, double y, double z, double scale) {
        return aux.getValue(x / scale, y / scale, z / scale);
    }

    double noise2(double x, double z, double scale) {
        return aux.getValue(x / scale, z / scale);
    }

    // ---------------- shapes ----------------

    /**
     * A tube along sampled points with a radius per point (arches, ribs, coils, trunks, roots). Blocks near the
     * surface are carved by the chip fields: coarseAmp for broad bites, fineAmp for block-scale chips.
     */
    LongSet tube(double[][] p, double[] rad, double fineAmp, double coarseAmp) {
        LongOpenHashSet out = new LongOpenHashSet();
        double band = Math.abs(fineAmp) + Math.abs(coarseAmp);
        for (int i = 0; i < p.length; i++) {
            double rr = rad[i];
            int reach = (int) Math.ceil(rr + band + 1);
            int bx = (int) Math.floor(p[i][0]), by = (int) Math.floor(p[i][1]), bz = (int) Math.floor(p[i][2]);
            Direction.Axis ax = axisOf(p, i);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dy = -reach; dy <= reach; dy++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        int x = bx + dx, y = by + dy, z = bz + dz;
                        double ex = x + 0.5 - p[i][0], ey = y + 0.5 - p[i][1], ez = z + 0.5 - p[i][2];
                        double sdf = Math.sqrt(ex * ex + ey * ey + ez * ez) - rr;
                        if (sdf > band) {
                            continue;
                        }
                        long k = BlockPos.asLong(x, y, z);
                        if (out.contains(k)) {
                            continue;
                        }
                        if (sdf < -band || sdf + chip(x, y, z, coarseAmp, fineAmp) < 0) {
                            out.add(k);
                            axes.putIfAbsent(k, ax);
                        }
                    }
                }
            }
        }
        return out;
    }

    LongSet tube(double[][] p, double r0, double r1, double fineAmp, double coarseAmp) {
        double[] rad = new double[p.length];
        for (int i = 0; i < p.length; i++) {
            double t = p.length == 1 ? 0 : i / (double) (p.length - 1);
            rad[i] = r0 + (r1 - r0) * t;
        }
        return tube(p, rad, fineAmp, coarseAmp);
    }

    private static Direction.Axis axisOf(double[][] p, int i) {
        int a = Math.max(0, i - 1), b = Math.min(p.length - 1, i + 1);
        if (a == b) {
            return Direction.Axis.Y;
        }
        double dx = Math.abs(p[b][0] - p[a][0]), dy = Math.abs(p[b][1] - p[a][1]), dz = Math.abs(p[b][2] - p[a][2]);
        return dy >= dx && dy >= dz ? Direction.Axis.Y : dx >= dz ? Direction.Axis.X : Direction.Axis.Z;
    }

    /** A rising spire from base y by, radius r0 at the foot to r1 at the top, lobed and twisted, with carved edges. */
    LongSet spire(double x0, int by, double z0, double r0, int h, double r1, double leanX, double leanZ, double twist,
                  double coarseAmp, double fineAmp) {
        LongOpenHashSet out = new LongOpenHashSet();
        double band = coarseAmp + fineAmp;
        for (int y = by; y <= by + h; y++) {
            double t = (y - by) / (double) h;
            double ox = x0 + leanX * (y - by), oz = z0 + leanZ * (y - by);
            double base = r0 * (1 - t) + r1 * t;
            int reach = (int) Math.ceil(base * 1.45 + band + 1);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    int x = (int) Math.floor(ox) + dx, z = (int) Math.floor(oz) + dz;
                    double ex = x + 0.5 - ox, ez = z + 0.5 - oz;
                    double ang = Math.atan2(ez, ex);
                    double rad = base * (1 + 0.22 * Math.sin(4 * ang + twist * t * Math.PI * 2)) * (1 + 0.15 * Math.sin(t * 17));
                    double sdf = Math.sqrt(ex * ex + ez * ez) - rad;
                    if (sdf > band) {
                        continue;
                    }
                    if (sdf < -band || sdf + chip(x, y, z, coarseAmp, fineAmp) < 0) {
                        long k = BlockPos.asLong(x, y, z);
                        out.add(k);
                        axes.putIfAbsent(k, Direction.Axis.Y);
                    }
                }
            }
        }
        return out;
    }

    /**
     * A floating landmass: a terraced, notched top dropping toward a lobed rim, the underside tapering to a crumbling
     * point. cy is the rim height; top the dome height above it, quantised in steps; depth how far the cone hangs.
     */
    LongSet island(double x0, double cy, double z0, double rad, double depth, double top, double steps) {
        LongOpenHashSet out = new LongOpenHashSet();
        double k0 = r.nextDouble() * 6.28, k1 = r.nextDouble() * 6.28, k2 = r.nextDouble() * 6.28;
        int reach = (int) Math.ceil(rad * 1.4 + 2);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = (int) Math.floor(x0) + dx, z = (int) Math.floor(z0) + dz;
                double ex = x + 0.5 - x0, ez = z + 0.5 - z0;
                double ang = Math.atan2(ez, ex);
                double redge = rad * (1 + 0.18 * Math.sin(3 * ang + k0) + 0.1 * Math.sin(5 * ang + k1) + 0.07 * Math.sin(8 * ang + k2));
                double rho = Math.sqrt(ex * ex + ez * ez) / redge;
                if (rho > 1.15) {
                    continue;
                }
                double n = noise2(x, z, 5.0);
                double h = top * (1 - rho * rho) + n * 2.2;
                h = Math.floor(h / steps) * steps + (n > 0.9 ? 1 : 0);
                double ytop = cy + h;
                double ybot = cy - depth * Math.pow(Math.max(0, 1 - rho), 0.8) * (1 + 0.35 * n) - 1;
                for (int y = (int) Math.floor(ybot) - 2; y <= (int) Math.ceil(ytop) + 1; y++) {
                    double d = Math.max(y - ytop, ybot - y);
                    d = Math.max(d, (rho - 1) * rad);
                    double sdf = d + fine.getValue(x / 1.4, y / 1.4, z / 1.4) * 1.1 + (y < cy ? noise(x, y, z, 3.0) * 1.8 : 0);
                    if (sdf < 0) {
                        out.add(BlockPos.asLong(x, y, z));
                    }
                }
            }
        }
        return out;
    }

    /** Positions of a shape whose block below is not part of it: the underside faces. */
    static LongArrayList undersides(LongSet shape) {
        LongArrayList out = new LongArrayList();
        for (long k : shape) {
            if (!shape.contains(BlockPos.offset(k, 0, -1, 0))) {
                out.add(k);
            }
        }
        return out;
    }

    /** Positions of a shape whose block above is not part of it: the top faces. */
    static LongArrayList tops(LongSet shape) {
        LongArrayList out = new LongArrayList();
        for (long k : shape) {
            if (!shape.contains(BlockPos.offset(k, 0, 1, 0))) {
                out.add(k);
            }
        }
        return out;
    }

    // ---------------- pending blocks ----------------

    void set(int x, int y, int z, BlockState s) {
        if (in(x, z) && inY(y)) {
            map.put(BlockPos.asLong(x, y, z), DriftBlock.shade(s, x, y, z));
        }
    }

    void setRaw(int x, int y, int z, BlockState s) {
        if (in(x, z) && inY(y)) {
            map.put(BlockPos.asLong(x, y, z), s);
        }
    }

    /** Fills a shape, turning logs and pillars along the curve that made each block. */
    void fill(LongSet shape, BlockState s) {
        for (long k : shape) {
            set(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k), axed(s, k));
        }
    }

    /** Fills only the parts of a shape nothing else has claimed yet. */
    void fillNew(LongSet shape, BlockState s) {
        for (long k : shape) {
            if (!map.containsKey(k)) {
                set(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k), axed(s, k));
            }
        }
    }

    private BlockState axed(BlockState s, long k) {
        if (s.hasProperty(BlockStateProperties.AXIS)) {
            Direction.Axis a = axes.get(k);
            if (a != null) {
                return s.setValue(BlockStateProperties.AXIS, a);
            }
        }
        return s;
    }

    /** Paints the top depth blocks of a shape with another block (turf on stone). */
    void topLayer(LongSet shape, BlockState top, int depth) {
        if (top == null) {
            return;
        }
        for (long k : tops(shape)) {
            for (int i = 0; i < depth; i++) {
                long kk = BlockPos.offset(k, 0, -i, 0);
                if (shape.contains(kk)) {
                    set(BlockPos.getX(kk), BlockPos.getY(kk), BlockPos.getZ(kk), top);
                }
            }
        }
    }

    /**
     * Re-skins the ground round a centre within a noisy radius: the top block becomes top, the next depth - 1 blocks
     * become under. Only blocks in replace change.
     */
    void skin(int x0, int z0, double rad, BlockState top, BlockState under, int depth, HolderSet<Block> replace) {
        int reach = (int) Math.ceil(rad + 4);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = x0 + dx, z = z0 + dz;
                if (!in(x, z) || Math.sqrt(dx * dx + dz * dz) > rad + noise2(x, z, 6.0) * 3.0) {
                    continue;
                }
                int g = ground(x, z);
                if (g == NONE) {
                    continue;
                }
                for (int i = 0; i < depth; i++) {
                    BlockState at = get(x, g - i, z);
                    if (replace == null ? !at.isSolid() || at.hasBlockEntity() : !at.is(replace)) {
                        break;
                    }
                    BlockState s = i == 0 ? top : under;
                    if (s != null) {
                        set(x, g - i, z, s);
                    }
                }
            }
        }
    }

    /** Writes every pending block. Block entities and unbreakable blocks are left alone. */
    int commit() {
        int n = 0;
        for (Long2ObjectOpenHashMap.Entry<BlockState> e : map.long2ObjectEntrySet()) {
            long k = e.getLongKey();
            m.set(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k));
            BlockState at = level.getBlockState(m);
            if (at.hasBlockEntity() || at.getDestroySpeed(level, m) < 0) {
                continue;
            }
            level.setBlock(m, e.getValue(), 2);
            n++;
        }
        return n;
    }

    // ---------------- dressing ----------------

    /**
     * Scatters ground plants over a disc: in each column, chance of one plant on the first surface found scanning down
     * from fromY. A column whose scan starts inside a block is skipped (under a canopy, inside a trunk). Each plant only
     * goes where it can grow (its soil), and two block plants need room for both halves.
     */
    void plants(List<BlockState> plants, float chance, int x0, int z0, int rad, int fromY) {
        plants(plants, chance, x0, z0, rad, fromY, 96);
    }

    void plants(List<BlockState> plants, float chance, int x0, int z0, int rad, int fromY, int drop) {
        if (plants.isEmpty() || chance <= 0) {
            return;
        }
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                int x = x0 + dx, z = z0 + dz;
                if (dx * dx + dz * dz > rad * rad || !in(x, z) || r.nextFloat() >= chance) {
                    continue;
                }
                if (!air(x, fromY, z)) {
                    continue;
                }
                int y = fromY;
                int stop = Math.max(level.getMinBuildHeight() + 1, fromY - drop);
                while (y > stop && air(x, y, z)) {
                    y--;
                }
                if (y <= stop) {
                    continue;
                }
                plant(plants.get(r.nextInt(plants.size())), x, y + 1, z);
            }
        }
    }

    boolean plant(BlockState s, int x, int y, int z) {
        if (!in(x, z) || !inY(y + 1)) {
            return false;
        }
        m.set(x, y, z);
        if (!level.getBlockState(m).isAir() || !s.canSurvive(level, m)) {
            return false;
        }
        if (s.getBlock() instanceof DoublePlantBlock) {
            if (!air(x, y + 1, z)) {
                return false;
            }
            DoublePlantBlock.placeAt(level, s, m.immutable(), 2);
            return true;
        }
        level.setBlock(m, s, 2);
        return true;
    }

    /** Hangs plants under the given underside blocks, at chance each, 1 to maxLen long where the plant has a body. */
    void hangUnder(LongArrayList under, List<BlockState> hanging, float chance, int maxLen) {
        if (hanging.isEmpty() || chance <= 0) {
            return;
        }
        for (long k : under) {
            if (r.nextFloat() < chance) {
                hang(BlockPos.getX(k), BlockPos.getY(k) - 1, BlockPos.getZ(k), hanging.get(r.nextInt(hanging.size())),
                    1 + r.nextInt(Math.max(1, maxLen)));
            }
        }
    }

    /**
     * Hangs something down from (x, y, z), which must be air under a solid block: a hanging plant becomes body blocks
     * ending in its tip, a lichen-like block clings to the underside, and any other block walks down as a wandering
     * strand of whole blocks.
     */
    void hang(int x, int y, int z, BlockState s, int len) {
        if (!in(x, z) || !inY(y) || !air(x, y, z)) {
            return;
        }
        Block b = s.getBlock();
        if (b instanceof HangingHeadBlock head) {
            BlockState body = head.bodyBlock().defaultBlockState();
            int n = 0;
            while (n < len - 1 && inY(y - n - 1) && air(x, y - n - 1, z)) {
                n++;
            }
            // n body blocks fit under the first; the tip goes at the lowest free spot
            for (int i = 0; i < n; i++) {
                level.setBlock(m.set(x, y - i, z), body, 2);
            }
            level.setBlock(m.set(x, y - n, z), s, 2);
            return;
        }
        if (b instanceof MultifaceBlock) {
            BlockState up = s.trySetValue(MultifaceBlock.getFaceProperty(Direction.UP), true);
            level.setBlock(m.set(x, y, z), up, 2);
            return;
        }
        int px = x, pz = z;
        for (int i = 0; i < len; i++) {
            int py = y - i;
            if (!in(px, pz) || !inY(py) || !air(px, py, pz)) {
                return;
            }
            level.setBlock(m.set(px, py, pz), DriftBlock.shade(s, px, py, pz), 2);
            if (r.nextFloat() < 0.25F) {
                px += r.nextInt(3) - 1;
            }
            if (r.nextFloat() < 0.25F) {
                pz += r.nextInt(3) - 1;
            }
            // a sideways step needs the block above it to keep the strand joined
            if (!air(px, py - 1, pz) || !in(px, pz)) {
                px = x;
                pz = z;
            }
        }
    }

    /** Lays a thin cover block (ash layers) on top of the ground over a disc, in noisy patches. */
    void cover(BlockState s, int x0, int z0, int rad, double share, int fromY) {
        if (s == null) {
            return;
        }
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                int x = x0 + dx, z = z0 + dz;
                if (dx * dx + dz * dz > rad * rad || !in(x, z)) {
                    continue;
                }
                if (noise2(x, z, 5.0) * 0.5 + 0.5 > share || !air(x, fromY, z)) {
                    continue;
                }
                int y = fromY;
                int stop = Math.max(level.getMinBuildHeight() + 1, fromY - 96);
                while (y > stop && air(x, y, z)) {
                    y--;
                }
                if (y <= stop || !world(x, y, z).isSolid()) {
                    continue;
                }
                BlockState c = s;
                if (c.hasProperty(BlockStateProperties.LAYERS)) {
                    c = c.setValue(BlockStateProperties.LAYERS, 1 + r.nextInt(2));
                }
                m.set(x, y + 1, z);
                if (c.canSurvive(level, m)) {
                    level.setBlock(m, c, 2);
                }
            }
        }
    }

    static BlockState airState() {
        return Blocks.AIR.defaultBlockState();
    }
}
