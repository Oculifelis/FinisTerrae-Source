package dev.finisterrae.phaseh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * A landmark as a sparse block map in its own local space (x along its length, y up, z across, origin at the ground's top
 * centre), plus the shape helpers the designs are drawn with: noise, a rotate-and-place transform, rasterised solids, lines,
 * big chains, floating islands and hanging drift roots. Built the same way every time from its design, size and seed.
 */
public final class LandmarkVox {
    public static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** Every cell: a block, or AIR to carve. */
    public final Map<BlockPos, BlockState> m = new HashMap<>();
    /** Island and root cells; these only go into air so the landmark blends into the ground it lands on. */
    public final Set<BlockPos> ground = new HashSet<>();
    /** Hull and other built cells (roots hang from these). */
    public final Set<BlockPos> hull = new HashSet<>();
    /** Containers and the loot role each one rolls from. */
    public final Map<BlockPos, String> loot = new LinkedHashMap<>();

    public void put(int x, int y, int z, BlockState s) {
        m.put(new BlockPos(x, y, z), s);
    }

    public void soft(int x, int y, int z, BlockState s) {
        m.putIfAbsent(new BlockPos(x, y, z), s);
    }

    public BlockState get(int x, int y, int z) {
        return m.get(new BlockPos(x, y, z));
    }

    public boolean solid(int x, int y, int z) {
        BlockState s = get(x, y, z);
        return s != null && !s.isAir() && s.isSolid();
    }

    public void chest(int x, int y, int z, Direction facing, String role) {
        if (!solid(x, y - 1, z)) {
            put(x, y - 1, z, b("bleached_chorus_tangle_planks"));
            ground.remove(new BlockPos(x, y - 1, z));
        }
        put(x, y, z, with(Blocks.CHEST.defaultBlockState(), "facing", facing.getSerializedName()));
        ground.remove(new BlockPos(x, y, z));
        put(x, y + 1, z, AIR);
        ground.remove(new BlockPos(x, y + 1, z));
        loot.put(new BlockPos(x, y, z), role);
    }

    public void barrel(int x, int y, int z, String facing, String role) {
        put(x, y, z, with(Blocks.BARREL.defaultBlockState(), "facing", facing));
        ground.remove(new BlockPos(x, y, z));
        if (role != null) {
            loot.put(new BlockPos(x, y, z), role);
        }
    }

    // ---------------------------------------------------------------- blocks

    private static final Map<String, BlockState> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    /** A block by id (bare ids are this mod's); stone if it is missing. */
    public static BlockState b(String id) {
        return CACHE.computeIfAbsent(id, i -> {
            ResourceLocation key = ResourceLocation.parse(i.contains(":") ? i : "finisterrae:" + i);
            return BuiltInRegistries.BLOCK.containsKey(key) ? BuiltInRegistries.BLOCK.get(key).defaultBlockState()
                : Blocks.STONE.defaultBlockState();
        });
    }

    public static BlockState with(BlockState s, String name, String value) {
        for (Property<?> p : s.getProperties()) {
            if (p.getName().equals(name)) {
                return set(s, p, value);
            }
        }
        return s;
    }

    private static <T extends Comparable<T>> BlockState set(BlockState s, Property<T> p, String v) {
        return p.getValue(v).map(x -> s.setValue(p, x)).orElse(s);
    }

    // ---------------------------------------------------------------- noise

    public static double hash(int x, int y, int z, int seed) {
        long h = x * 73856093L ^ y * 19349663L ^ z * 83492791L ^ seed * 2654435761L;
        h ^= h >>> 13;
        h *= 0x5bd1e995L;
        h ^= h >>> 15;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    public static double noise(double x, double y, double z, int seed) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y), z0 = (int) Math.floor(z);
        double fx = x - x0, fy = y - y0, fz = z - z0;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        fz = fz * fz * (3 - 2 * fz);
        double r = 0;
        for (int i = 0; i < 8; i++) {
            int dx = i & 1, dy = (i >> 1) & 1, dz = (i >> 2) & 1;
            double w = (dx == 1 ? fx : 1 - fx) * (dy == 1 ? fy : 1 - fy) * (dz == 1 ? fz : 1 - fz);
            r += w * hash(x0 + dx, y0 + dy, z0 + dz, seed);
        }
        return r;
    }

    // ---------------------------------------------------------------- transform

    /** Local x along the length, y up, z across; rotations roll (about x), pitch (about z), yaw (about y), degrees. */
    public static final class Xf {
        final double ox, oy, oz, px, py, pz, cr, sr, cp, sp, cy, sy;

        public Xf(double px, double py, double pz, double ox, double oy, double oz, double roll, double pitch, double yaw) {
            this.px = px;
            this.py = py;
            this.pz = pz;
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
            cr = Math.cos(Math.toRadians(roll));
            sr = Math.sin(Math.toRadians(roll));
            cp = Math.cos(Math.toRadians(pitch));
            sp = Math.sin(Math.toRadians(pitch));
            cy = Math.cos(Math.toRadians(yaw));
            sy = Math.sin(Math.toRadians(yaw));
        }

        public static Xf flat() {
            return new Xf(0, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        public double[] fwd(double x, double y, double z) {
            x -= px;
            y -= py;
            z -= pz;
            double y1 = y * cr - z * sr, z1 = y * sr + z * cr;
            double x2 = x * cp - y1 * sp, y2 = x * sp + y1 * cp;
            double x3 = x2 * cy - z1 * sy, z3 = x2 * sy + z1 * cy;
            return new double[] {x3 + ox, y2 + oy, z3 + oz};
        }

        public double[] inv(double wx, double wy, double wz) {
            double x = wx - ox, y = wy - oy, z = wz - oz;
            double x2 = x * cy + z * sy, z1 = -x * sy + z * cy;
            double x1 = x2 * cp + y * sp, y1 = -x2 * sp + y * cp;
            double y0 = y1 * cr + z1 * sr, z0 = -y1 * sr + z1 * cr;
            return new double[] {x1 + px, y0 + py, z0 + pz};
        }

        public String axis(double dx, double dy, double dz) {
            double[] a = fwd(px + dx, py + dy, pz + dz), o = fwd(px, py, pz);
            double ax = Math.abs(a[0] - o[0]), ay = Math.abs(a[1] - o[1]), az = Math.abs(a[2] - o[2]);
            return ax >= ay && ax >= az ? "x" : ay >= az ? "y" : "z";
        }

        public BlockPos at(double x, double y, double z) {
            double[] w = fwd(x, y, z);
            return BlockPos.containing(w[0], w[1], w[2]);
        }
    }

    public interface Sampler {
        BlockState at(double x, double y, double z);
    }

    /** Fills every world cell whose centre maps into the local box and the sampler gives a block for. */
    public void raster(Xf xf, double[] lo, double[] hi, Sampler f, boolean softly, boolean isHull) {
        double minX = 1e9, minY = 1e9, minZ = 1e9, maxX = -1e9, maxY = -1e9, maxZ = -1e9;
        for (int i = 0; i < 8; i++) {
            double[] c = xf.fwd((i & 1) == 0 ? lo[0] : hi[0], (i & 2) == 0 ? lo[1] : hi[1], (i & 4) == 0 ? lo[2] : hi[2]);
            minX = Math.min(minX, c[0]);
            minY = Math.min(minY, c[1]);
            minZ = Math.min(minZ, c[2]);
            maxX = Math.max(maxX, c[0]);
            maxY = Math.max(maxY, c[1]);
            maxZ = Math.max(maxZ, c[2]);
        }
        for (int x = (int) Math.floor(minX) - 1; x <= (int) Math.ceil(maxX) + 1; x++) {
            for (int y = (int) Math.floor(minY) - 1; y <= (int) Math.ceil(maxY) + 1; y++) {
                for (int z = (int) Math.floor(minZ) - 1; z <= (int) Math.ceil(maxZ) + 1; z++) {
                    double[] l = xf.inv(x + 0.5, y + 0.5, z + 0.5);
                    if (l[0] < lo[0] || l[0] > hi[0] || l[1] < lo[1] || l[1] > hi[1] || l[2] < lo[2] || l[2] > hi[2]) {
                        continue;
                    }
                    BlockState s = f.at(l[0], l[1], l[2]);
                    if (s == null) {
                        continue;
                    }
                    if (softly) {
                        soft(x, y, z, s);
                    } else {
                        put(x, y, z, s);
                    }
                    if (isHull && !s.isAir()) {
                        hull.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
    }

    /** A straight local line of one block (a mast, a spar), log axis from its world direction. */
    public void line(Xf xf, double[] a, double[] c, BlockState s, boolean softly) {
        double dx = c[0] - a[0], dy = c[1] - a[1], dz = c[2] - a[2];
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        BlockState st = with(s, "axis", xf.axis(dx, dy, dz));
        for (double t = 0; t <= len; t += 0.25) {
            double[] w = xf.fwd(a[0] + dx * t / len, a[1] + dy * t / len, a[2] + dz * t / len);
            int x = (int) Math.floor(w[0]), y = (int) Math.floor(w[1]), z = (int) Math.floor(w[2]);
            if (softly) {
                soft(x, y, z, st);
            } else {
                put(x, y, z, st);
            }
            hull.add(new BlockPos(x, y, z));
        }
    }

    // ---------------------------------------------------------------- chains

    /** Heavy chain links along a polyline, each link a loop of blocks, alternating planes. */
    public void chain(double[][] pts, double linkLen, double linkHalfW, BlockState s) {
        int n = 0;
        for (int i = 0; i + 1 < pts.length; i++) {
            double[] a = pts[i], c = pts[i + 1];
            double dx = c[0] - a[0], dy = c[1] - a[1], dz = c[2] - a[2];
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1e-6) {
                continue;
            }
            double[] t = {dx / len, dy / len, dz / len};
            double[] up = Math.abs(t[1]) > 0.9 ? new double[] {1, 0, 0} : new double[] {0, 1, 0};
            double[] n1 = norm(cross(t, up)), n2 = norm(cross(t, n1));
            for (double d = 0; d < len; d += linkLen * 0.9) {
                double[] cen = {a[0] + t[0] * d, a[1] + t[1] * d, a[2] + t[2] * d};
                double[] nn = (n++ % 2 == 0) ? n1 : n2;
                for (double th = 0; th < Math.PI * 2; th += 0.12) {
                    double x = cen[0] + t[0] * Math.cos(th) * linkLen / 2 + nn[0] * Math.sin(th) * linkHalfW;
                    double y = cen[1] + t[1] * Math.cos(th) * linkLen / 2 + nn[1] * Math.sin(th) * linkHalfW;
                    double z = cen[2] + t[2] * Math.cos(th) * linkLen / 2 + nn[2] * Math.sin(th) * linkHalfW;
                    BlockPos p = new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
                    m.put(p, s);
                    ground.remove(p);
                    hull.add(p);
                }
            }
        }
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] norm(double[] a) {
        double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return new double[] {a[0] / l, a[1] / l, a[2] / l};
    }

    /** Points along a sagging curve from a to b (quadratic, the middle pulled down by sag). */
    public static double[][] sag(double[] a, double[] b, double sag, int steps) {
        double[][] out = new double[steps + 1][];
        double[] mid = {(a[0] + b[0]) / 2, (a[1] + b[1]) / 2 - sag, (a[2] + b[2]) / 2};
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps, u = 1 - t;
            out[i] = new double[] {u * u * a[0] + 2 * u * t * mid[0] + t * t * b[0], u * u * a[1] + 2 * u * t * mid[1] + t * t * b[1],
                u * u * a[2] + 2 * u * t * mid[2] + t * t * b[2]};
        }
        return out;
    }

    // ---------------------------------------------------------------- islands and roots

    /** A floating Drift Isles rock: pearlgrass top, end stone body tapering down, drift roots hanging under it. */
    public void island(int cx, int cy, int cz, double rx, double rz, double depth, int seed, boolean sandTop) {
        BlockState turf = b("pearlgrass_block"), stone = Blocks.END_STONE.defaultBlockState(), sand = b("void_sand");
        BlockState grass = b("pearlgrass"), vein = b("glowvein_end_stone");
        int r = (int) Math.ceil(Math.max(rx, rz)) + 3;
        for (int a = -r; a <= r; a++) {
            for (int c = -r; c <= r; c++) {
                double ang = Math.atan2(c, a);
                double wob = 1 + 0.18 * (noise(Math.cos(ang) * 2 + seed, Math.sin(ang) * 2, 0, seed) - 0.5) * 2;
                double e = (a * a) / (rx * rx * wob * wob) + (c * c) / (rz * rz * wob * wob);
                if (e > 1) {
                    continue;
                }
                int top = cy + (int) Math.round((noise(a / 5.0, 0, c / 5.0, seed + 1) - 0.5) * 1.6 * (1 - e));
                if (e > 0.82) {
                    top -= 1;
                }
                int bottom = cy - (int) Math.round(depth * Math.pow(1 - e, 0.65) * (0.75 + 0.5 * noise(a / 3.0, 7, c / 3.0, seed + 2))) - 1;
                for (int y = bottom; y <= top; y++) {
                    BlockState s;
                    if (sandTop && y > top - 3 && e < 0.78) {
                        s = sand;
                    } else if (y == top) {
                        s = turf;
                    } else if (hash(cx + a, y, cz + c, seed) < 0.035) {
                        s = vein;
                    } else {
                        s = stone;
                    }
                    BlockPos p = new BlockPos(cx + a, y, cz + c);
                    if (m.putIfAbsent(p, s) == null) {
                        ground.add(p);
                    }
                }
                if (!sandTop && e < 0.9 && hash(cx + a, top + 1, cz + c, seed + 3) < 0.22) {
                    BlockPos p = new BlockPos(cx + a, top + 1, cz + c);
                    if (m.putIfAbsent(p, grass) == null) {
                        ground.add(p);
                    }
                }
                if (hash(cx + a, bottom, cz + c, seed + 4) < 0.35) {
                    roots(cx + a, bottom - 1, cz + c, 2 + (int) (hash(a, c, 1, seed) * 6));
                }
            }
        }
    }

    /** Drift roots hanging down from (x, y, z), stopping above anything already placed. */
    public void roots(int x, int y, int z, int len) {
        BlockState body = b("drift_roots_plant"), head = with(b("drift_roots"), "age", "22");
        int k = 0;
        while (k < len && get(x, y - k, z) == null) {
            k++;
        }
        for (int i = 0; i < k; i++) {
            put(x, y - i, z, i == k - 1 ? head : body);
            ground.add(new BlockPos(x, y - i, z));
        }
    }

    /** Drift roots grown down from the underside of built cells, where nothing is below. */
    public void hullRoots(int seed, double chance) {
        for (BlockPos p : new ArrayList<>(hull)) {
            BlockState s = get(p.getX(), p.getY(), p.getZ());
            if (s == null || !s.isSolid() || get(p.getX(), p.getY() - 1, p.getZ()) != null) {
                continue;
            }
            if (hash(p.getX(), p.getY(), p.getZ(), seed) < chance) {
                roots(p.getX(), p.getY() - 1, p.getZ(), 1 + (int) (hash(p.getZ(), p.getX(), 3, seed) * 4));
            }
        }
    }

    /** The bounds of every non-air cell: min x, y, z, max x, y, z. */
    public int[] bounds() {
        int[] b = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        for (Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
            BlockPos p = e.getKey();
            b[0] = Math.min(b[0], p.getX());
            b[1] = Math.min(b[1], p.getY());
            b[2] = Math.min(b[2], p.getZ());
            b[3] = Math.max(b[3], p.getX());
            b[4] = Math.max(b[4], p.getY());
            b[5] = Math.max(b[5], p.getZ());
        }
        return b;
    }

    /** Containers in this landmark, local positions. */
    public List<BlockPos> containers() {
        return new ArrayList<>(loot.keySet());
    }
}
