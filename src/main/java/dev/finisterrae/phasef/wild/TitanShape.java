package dev.finisterrae.phasef.wild;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The void titan's bones as a list of simple solids (capsules and ellipsoids), built the same way every time from a few
 * anchor points and a seed, so a structure piece only has to save those. Three looks: a spine bridge arching between two
 * islands under a cage of ribs with the skull on the far island; a huge skull cave with broken ribs standing round it; and a
 * buried giant whose rib tips, spine ridge and one finger break the ground, with fossil stone round the bones below.
 */
public final class TitanShape {
    public static final int BONE = 0, FOSSIL = 1, CORAL = 2, HORN_CORAL = 3;
    /** Into air only; into anything but air; fossil only replaces end stone; carve clears anything; carve_bone clears bone. */
    public static final int MODE_AIR = 0, MODE_ALL = 1, MODE_FOSSIL = 2, MODE_CARVE = 3, MODE_CARVE_BONE = 4, MODE_FLOOR = 5;

    /** One solid. Capsule: segment a-b of radius r. Ellipsoid: centre a, radii b, shell thickness t (0 is solid). */
    public record Prim(boolean capsule, int mode, int block, double ax, double ay, double az, double bx, double by, double bz,
                       double r, double t, double minY) {
        public BoundingBox box() {
            if (capsule) {
                return new BoundingBox(Mth.floor(Math.min(ax, bx) - r), Mth.floor(Math.max(minY, Math.min(ay, by) - r)),
                    Mth.floor(Math.min(az, bz) - r), Mth.ceil(Math.max(ax, bx) + r), Mth.ceil(Math.max(ay, by) + r),
                    Mth.ceil(Math.max(az, bz) + r));
            }
            return new BoundingBox(Mth.floor(ax - bx), Mth.floor(Math.max(minY, ay - by)), Mth.floor(az - bz), Mth.ceil(ax + bx),
                Mth.ceil(ay + by), Mth.ceil(az + bz));
        }

        public boolean contains(double x, double y, double z) {
            if (y < minY) {
                return false;
            }
            if (capsule) {
                double dx = bx - ax, dy = by - ay, dz = bz - az;
                double len = dx * dx + dy * dy + dz * dz;
                double k = len <= 0 ? 0 : Mth.clamp(((x - ax) * dx + (y - ay) * dy + (z - az) * dz) / len, 0.0, 1.0);
                double px = ax + dx * k - x, py = ay + dy * k - y, pz = az + dz * k - z;
                return px * px + py * py + pz * pz <= r * r;
            }
            double ex = (x - ax) / bx, ey = (y - ay) / by, ez = (z - az) / bz;
            double outer = ex * ex + ey * ey + ez * ez;
            if (outer > 1.0) {
                return false;
            }
            if (t <= 0) {
                return true;
            }
            double ix = (x - ax) / Math.max(0.5, bx - t), iy = (y - ay) / Math.max(0.5, by - t), iz = (z - az) / Math.max(0.5, bz - t);
            return ix * ix + iy * iy + iz * iz > 1.0;
        }

        /** The main axis of a capsule, for bone pillars: 0 x, 1 y, 2 z. */
        public int axis() {
            if (!capsule) {
                return 1;
            }
            double dx = Math.abs(bx - ax), dy = Math.abs(by - ay), dz = Math.abs(bz - az);
            return dy >= dx && dy >= dz ? 1 : dx >= dz ? 0 : 2;
        }
    }

    private final List<Prim> prims = new ArrayList<>();
    private final double minY;

    private TitanShape(double minY) {
        this.minY = minY;
    }

    public List<Prim> prims() {
        return prims;
    }

    public BoundingBox box() {
        BoundingBox b = null;
        for (Prim p : prims) {
            b = b == null ? p.box() : dev.finisterrae.port.Port.encapsulating(b, p.box());
        }
        return b == null ? new BoundingBox(0, 0, 0, 0, 0, 0) : b;
    }

    private void capsule(int mode, int block, double[] a, double[] b, double r) {
        prims.add(new Prim(true, mode, block, a[0], a[1], a[2], b[0], b[1], b[2], r, 0, minY));
    }

    private void ellipsoid(int mode, int block, double[] c, double rx, double ry, double rz, double t) {
        prims.add(new Prim(false, mode, block, c[0], c[1], c[2], rx, ry, rz, 0, t, minY));
    }

    private void ellipsoidAbove(int mode, double[] c, double rx, double ry, double rz, double floorY) {
        prims.add(new Prim(false, mode, BONE, c[0], c[1], c[2], rx, ry, rz, 0, 0, Math.max(minY, floorY)));
    }

    private static double[] v(double x, double y, double z) {
        return new double[] {x, y, z};
    }

    private static double[] add(double[] a, double[] d, double k) {
        return v(a[0] + d[0] * k, a[1] + d[1] * k, a[2] + d[2] * k);
    }

    private static double[] centre(BlockPos p) {
        return v(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
    }

    private static final double[] UP = {0, 1, 0};

    /** Bridge: spine from a to b (both island tops), ribs arching over it, skull on b's island looking away from a. */
    public static TitanShape bridge(BlockPos a, BlockPos b, long seed, double scale, int minY) {
        TitanShape s = new TitanShape(minY);
        RandomSource rnd = RandomSource.create(seed);
        double[] pa = centre(a), pb = centre(b);
        double hx = pb[0] - pa[0], hz = pb[2] - pa[2];
        double len = Math.max(1.0, Math.sqrt(hx * hx + hz * hz));
        double[] dir = v(hx / len, 0, hz / len);
        double[] side = v(-dir[2], 0, dir[0]);
        double arch = 4 + len * 0.12;
        int n = (int) Math.ceil(len);
        double[] prev = null;
        for (int i = -6; i <= n + 2; i++) {
            double t = Mth.clamp(i / (double) n, 0.0, 1.0);
            double lift = i < 0 ? i * 0.6 : i > n ? -(i - n) * 0.8 : 1 + arch * Math.sin(Math.PI * t);
            double[] p = add(add(pa, dir, i), UP, 0);
            p[1] = Mth.lerp(t, pa[1], pb[1]) + lift;
            double r = (i < 0 ? 1.1 : 1.7) * scale;
            if (prev != null) {
                s.capsule(i < 1 || i > n - 1 ? MODE_ALL : MODE_AIR, BONE, prev, p, r);
            }
            prev = p;
            if (i >= 0 && i <= n && i % 3 == 0) {
                s.capsule(MODE_AIR, BONE, add(p, side, -2.4 * scale), add(p, side, 2.4 * scale), 0.9 * scale);
                s.capsule(MODE_AIR, BONE, p, add(p, UP, -3.0 * scale), 0.8 * scale);
            }
            if (i > n * 0.1 && i < n * 0.9 && i % 4 == 0) {
                double rr = (4.5 + 2.0 * Math.sin(Math.PI * t)) * scale;
                for (int sgn = -1; sgn <= 1; sgn += 2) {
                    double max = rnd.nextFloat() < 0.2 ? 55 + rnd.nextInt(30) : 115 + rnd.nextInt(35);
                    rib(s, MODE_AIR, p, add(v(0, 0, 0), side, sgn), dir, rr, max, 0.95 * scale, rnd.nextFloat() * 0.25);
                }
            }
        }
        double[] head = add(pb, dir, 7 * scale * 0.6);
        skull(s, BlockPos.containing(head[0], pb[1], head[2]), dir, scale * 0.6, rnd, false, MODE_ALL);
        return s;
    }

    /** One rib: an arc leaving p sideways along out, rising and curling back over the top up to max degrees. */
    private static void rib(TitanShape s, int mode, double[] p, double[] out, double[] along, double r, double max, double thick,
                            double lean) {
        double[] prev = p;
        for (double a = 15; a <= max + 0.1; a += 15) {
            double rad = Math.toRadians(a);
            double[] q = add(add(add(p, out, r * Math.sin(rad)), UP, r * (1 - Math.cos(rad)) * 0.95), along, -lean * r * (a / 180.0));
            double th = thick * (1.0 - 0.3 * a / 180.0);
            s.capsule(mode, BONE, prev, q, th);
            prev = q;
        }
    }

    /** A skull standing on ground at g (its jaw at ground level), facing f. Hollow when cave, with coral on its floor. */
    static void skull(TitanShape s, BlockPos g, double[] f, double scale, RandomSource rnd, boolean cave, int mode) {
        double[] side = v(-f[2], 0, f[0]);
        double rx = 8 * scale, ry = 7 * scale, rz = 10 * scale;
        double[] base = centre(g);
        double[] cranium = add(add(base, UP, ry * 0.45), f, -1.0 * scale);
        // Orient the ellipsoid along the facing: radii are given in world x/z.
        double wx = Math.abs(f[0]) > 0.7 ? rz : rx, wz = Math.abs(f[0]) > 0.7 ? rx : rz;
        s.ellipsoid(mode, BONE, cranium, wx, ry, wz, 1.7 * Math.max(1.0, scale));
        if (cave) {
            double floorY = g.getY() + 1;
            s.ellipsoidAbove(MODE_CARVE, cranium, wx - 1.8, ry - 1.8, wz - 1.8, floorY);
        }
        double[] snout = add(add(cranium, f, rz * 0.72), UP, -ry * 0.3);
        double sx = Math.abs(f[0]) > 0.7 ? rz * 0.5 : rx * 0.55, sz = Math.abs(f[0]) > 0.7 ? rx * 0.55 : rz * 0.5;
        s.ellipsoid(MODE_AIR, BONE, snout, sx, ry * 0.45, sz, 1.4);
        for (int sgn = -1; sgn <= 1; sgn += 2) {
            double[] eye = add(add(add(cranium, f, rz * 0.78), UP, ry * 0.18), side, sgn * rx * 0.42);
            s.ellipsoid(MODE_CARVE_BONE, BONE, eye, 2.3 * scale + 0.4, 2.0 * scale + 0.4, 2.3 * scale + 0.4, 0);
        }
        double[] nose = add(add(snout, f, sz > sx ? sz * 0.85 : sx * 0.85), UP, ry * 0.12);
        s.ellipsoid(MODE_CARVE_BONE, BONE, nose, 1.3 * scale + 0.3, 1.6 * scale + 0.3, 1.3 * scale + 0.3, 0);
        if (cave) {
            double[] mouth = add(add(cranium, f, rz * 0.85), UP, -ry * 0.38);
            s.ellipsoid(MODE_CARVE_BONE, BONE, mouth, rx * 0.45, ry * 0.32, rx * 0.45, 0);
        }
        // Teeth hang from the upper jaw's front rim; the lower jaw lies open on the ground.
        double[] jawFront = add(add(snout, f, rz * 0.35), UP, -ry * 0.42);
        for (int k = -3; k <= 3; k++) {
            double[] tooth = add(jawFront, side, k * 1.6 * scale);
            tooth = add(tooth, f, -Math.abs(k) * 0.5 * scale);
            s.capsule(MODE_AIR, BONE, tooth, add(tooth, UP, -2.4 * scale), 0.6 * Math.max(1.0, scale));
        }
        for (int sgn = -1; sgn <= 1; sgn += 2) {
            double[] back = add(add(add(cranium, side, sgn * rx * 0.75), UP, -ry * 0.45), f, rz * 0.1);
            double[] front = add(add(add(base, f, rz * 1.35), side, sgn * rx * 0.3), UP, 0.3);
            s.capsule(MODE_AIR, BONE, back, front, 1.3 * Math.max(1.0, scale));
        }
        double[] chinL = add(add(add(base, f, rz * 1.35), side, -rx * 0.3), UP, 0.3);
        double[] chinR = add(add(add(base, f, rz * 1.35), side, rx * 0.3), UP, 0.3);
        s.capsule(MODE_AIR, BONE, chinL, chinR, 1.3 * Math.max(1.0, scale));
        if (cave) {
            int count = (int) (14 * scale * scale) + 6;
            for (int k = 0; k < count; k++) {
                double ang = rnd.nextDouble() * Math.PI * 2, dist = Math.sqrt(rnd.nextDouble()) * Math.min(rx, rz) * 0.7;
                double[] at = add(add(base, v(Math.cos(ang), 0, Math.sin(ang)), dist), f, -1.0 * scale);
                s.prims.add(new Prim(true, MODE_FLOOR, rnd.nextBoolean() ? CORAL : HORN_CORAL, at[0], g.getY() + 4, at[2], at[0],
                    g.getY() - 3, at[2], 0.4, 0, s.minY));
            }
        }
    }

    /** Skull cave at g facing f; broken ribs rise from the ground at each of sites. */
    public static TitanShape skullCave(BlockPos g, Direction f, List<BlockPos> sites, long seed, double scale, int minY) {
        TitanShape s = new TitanShape(minY);
        RandomSource rnd = RandomSource.create(seed);
        double[] dir = v(f.getStepX(), 0, f.getStepZ());
        skull(s, g, dir, scale, rnd, true, MODE_ALL);
        for (BlockPos site : sites) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double[] lean = v(Math.cos(ang), 0, Math.sin(ang));
            double[] along = v(-lean[2], 0, lean[0]);
            int pair = rnd.nextFloat() < 0.5 ? 2 : 1;
            for (int k = 0; k < pair; k++) {
                double[] root = add(add(centre(site), UP, -2.5), along, k * 3.5 * scale);
                double r = (8 + rnd.nextInt(5)) * scale;
                double max = 60 + rnd.nextInt(45);
                rib(s, MODE_ALL, root, lean, along, r, max, 1.1 * scale, 0.1);
                s.capsule(MODE_FOSSIL, FOSSIL, add(root, UP, -2), add(root, UP, 1), 3.0);
            }
        }
        return s;
    }

    /** Buried giant lying along axis with its back at ground level g: rib arches, a spine ridge and a finger break the ground. */
    public static TitanShape buried(BlockPos g, Direction axis, long seed, double scale, int minY) {
        TitanShape s = new TitanShape(minY);
        RandomSource rnd = RandomSource.create(seed);
        double[] dir = v(axis.getStepX(), 0, axis.getStepZ());
        double[] side = v(-dir[2], 0, dir[0]);
        double half = 17 * scale;
        double[] mid = add(centre(g), UP, -4);
        double[] tail = add(mid, dir, -half), neck = add(mid, dir, half);
        s.capsule(MODE_FOSSIL, FOSSIL, tail, neck, 4.5 * scale);
        s.capsule(MODE_ALL, BONE, tail, neck, 1.8 * scale);
        for (double d = -half; d <= half; d += 3) {
            double[] p = add(mid, dir, d);
            double rise = 4.5 + rnd.nextDouble() * 1.8 - Math.abs(d) / half * 2.5;
            s.capsule(MODE_ALL, BONE, p, add(p, UP, rise), 0.9 * Math.max(1.0, scale));
        }
        for (double d = -half * 0.65; d <= half * 0.75; d += 4) {
            double t = (d + half) / (2 * half);
            double rr = (8.5 + 2.5 * Math.sin(Math.PI * t)) * scale;
            double[] p = add(mid, dir, d);
            boolean broken = rnd.nextFloat() < 0.35;
            double[] prev = add(p, side, rr);
            for (double a = 10; a <= 180.1; a += 10) {
                double rad = Math.toRadians(a);
                double[] q = add(add(p, side, rr * Math.cos(rad)), UP, rr * Math.sin(rad) * 0.8);
                if (!(broken && a > 70 && a < 120)) {
                    s.capsule(MODE_ALL, BONE, prev, q, 1.0 * Math.max(1.0, scale));
                }
                prev = q;
            }
            s.capsule(MODE_FOSSIL, FOSSIL, add(p, side, -rr), add(p, side, rr), 3.0 * scale);
        }
        // One finger of a hand that lies by the giant's chest, crooked up out of the ground.
        int sgn = rnd.nextBoolean() ? 1 : -1;
        double[] hand = add(add(mid, dir, half * 0.35), side, sgn * 15 * scale);
        double[] f0 = add(hand, UP, 1);
        double[] f1 = add(add(f0, UP, 6 * scale), side, sgn * 1.0);
        double[] f2 = add(add(f1, UP, 4 * scale), side, sgn * 3.0 * scale);
        double[] f3 = add(add(f2, UP, 0.5 * scale), side, sgn * 3.5 * scale);
        double[] f4 = add(add(f3, UP, -2.5 * scale), side, sgn * 1.5 * scale);
        s.capsule(MODE_FOSSIL, FOSSIL, add(hand, UP, -2), f0, 3.2 * scale);
        s.capsule(MODE_ALL, BONE, f0, f1, 1.6 * scale);
        s.capsule(MODE_ALL, BONE, f1, f2, 1.4 * scale);
        s.capsule(MODE_ALL, BONE, f2, f3, 1.2 * scale);
        s.capsule(MODE_ALL, BONE, f3, f4, 1.0 * scale);
        double[] head = add(neck, dir, 7 * scale);
        skull(s, BlockPos.containing(head[0], g.getY() - 3, head[2]), dir, 0.55 * scale, rnd, false, MODE_ALL);
        return s;
    }
}
