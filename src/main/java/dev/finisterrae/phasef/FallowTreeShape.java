package dev.finisterrae.phasef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The shape of the Fallow's giant tree, with no game types in it, so the world feature and the offline preview build the
 * very same tree.
 * <ul>
 * <li>Trunk: a lobed cross-section whose lobes twist round as it rises, a leaning, swaying centre line, bark burls, and a
 * foot that flares by degrees into tapering buttress fins.</li>
 * <li>Roots: one runs on from each fin along the ground, sinking in and arching out, and hangs where the ground ends.</li>
 * <li>Crown: grown by space colonisation toward a cloud of points in a domed, billowing envelope, so limbs fork over and
 * over down to single-block twigs. Limb thickness follows the pipe model (a limb is as thick as all it carries).</li>
 * <li>Under the crown: pale filaments and a few bare root tendrils hang from the limbs, and the pods hang among them in
 * clusters on short stalks.</li>
 * </ul>
 * Every size is a range picked per tree, so each seed grows a different tree. Every block goes through {@link Sink},
 * never further than {@code reach} from the centre column.
 */
public final class FallowTreeShape {
    public static final int WOOD = 0, POD = 1, FILAMENT = 2, FILAMENT_TIP = 3;

    /** First air block above the ground at a column, or {@link #NO_GROUND} where there is none. */
    public interface Ground {
        int top(int x, int z);
    }

    public static final int NO_GROUND = Integer.MIN_VALUE;

    public interface Rand {
        double next();

        int nextInt(int bound);
    }

    public interface Sink {
        /** Puts a block; axis is 'x', 'y' or 'z'. overGround lets it replace the ground, not only air. */
        void put(int x, int y, int z, int kind, char axis, boolean overGround);
    }

    /** A size picked once per tree, anywhere from min to max. */
    public record Range(double min, double max) {
        public double pick(Rand r) {
            return min + (max - min) * r.next();
        }

        public int pickInt(Rand r) {
            return (int) Math.round(pick(r));
        }
    }

    public record Trunk(Range height, Range radius, double taper, Range lean, Range lobes, double lobeDepth, Range twist,
                        double flare, double flareHeight, Range buttresses, double buttressHeight, Range buttressReach,
                        Range burls) {}

    public record Crown(Range spread, Range height, Range points, Range billows, double step, double influence,
                        double kill, double pipe, double droop, Range twigs) {}

    public record Roots(Range count, Range reach, double wander, Range hang, double arch) {}

    public record Hangs(Range filaments, Range length, Range tendrils) {}

    public record Pods(Range clusters, Range size, Range stalk) {}

    public record Params(Trunk trunk, Crown crown, Roots roots, Hangs hangs, Pods pods) {}

    private final Params p;
    private final Ground ground;
    private final Rand rand;
    private final int cx, cz, reach;
    /** packed position to kind | axis << 2 | overGround << 4, in the order put */
    private final Map<Long, Integer> cells = new LinkedHashMap<>();
    private final long noiseSeed;

    // trunk, resolved for this tree
    private int height, lobes, fins;
    private double radius, lean, twist, leanYaw, swayPhase, lobePhase, lobePhase2, twistPhase;
    private double[] finYaw, finReach;

    // crown skeleton
    private final List<double[]> node = new ArrayList<>();
    private final List<Integer> parent = new ArrayList<>();
    private double[] rad;
    private int trunkNodes;
    private double crownMidY, crownHalfY;

    private FallowTreeShape(Params p, int cx, int cz, int reach, Ground ground, Rand rand) {
        this.p = p;
        this.cx = cx;
        this.cz = cz;
        this.reach = reach;
        this.ground = ground;
        this.rand = rand;
        this.noiseSeed = (long) (rand.next() * (1L << 52));
    }

    /** Grows the tree with its trunk on column (cx, cz). Returns false where there is no ground to grow on. */
    public static boolean grow(Params p, int cx, int cz, int reach, Ground ground, Rand rand, Sink sink) {
        int g = ground.top(cx, cz);
        if (g == NO_GROUND) {
            return false;
        }
        FallowTreeShape s = new FallowTreeShape(p, cx, cz, reach, ground, rand);
        s.grow(g);
        for (Map.Entry<Long, Integer> e : s.cells.entrySet()) {
            long k = e.getKey();
            int v = e.getValue();
            sink.put(unX(k), unY(k), unZ(k), v & 3, "xyz".charAt((v >> 2) & 3), (v & 16) != 0);
        }
        return true;
    }

    private void grow(int g) {
        Trunk t = p.trunk;
        height = Math.max(4, t.height.pickInt(rand));
        radius = t.radius.pick(rand);
        lean = t.lean.pick(rand);
        lobes = Math.max(0, t.lobes.pickInt(rand));
        twist = t.twist.pick(rand) * (rand.next() < 0.5 ? -1 : 1);
        leanYaw = rand.next() * Math.PI * 2;
        swayPhase = rand.next() * Math.PI * 2;
        lobePhase = rand.next() * Math.PI * 2;
        lobePhase2 = rand.next() * Math.PI * 2;
        twistPhase = rand.next() * Math.PI * 2;
        fins = Math.max(0, t.buttresses.pickInt(rand));
        finYaw = new double[fins];
        finReach = new double[fins];
        for (int k = 0; k < fins; k++) {
            // on a lobe where there are lobes, spread evenly round with a little scatter where there are not
            double yaw = lobes > 0
                ? (Math.PI * 2 * Math.round((double) k * lobes / fins) - lobePhase) / lobes
                : Math.PI * 2 * k / fins + (rand.next() - 0.5) * 0.5;
            finYaw[k] = yaw + (rand.next() - 0.5) * 0.25;
            finReach[k] = t.buttressReach.pick(rand);
        }

        trunk(g);
        burls(g);
        roots(g);
        crown(g);
        hangs(g);
        pods(g);
    }

    // ---------------------------------------------------------------- trunk

    private void trunkCentre(double y, double[] out) {
        double h = Math.max(0, y) / height;
        double l = lean * Math.pow(h, 1.5);
        double sway = 0.4 * lean * Math.sin(h * Math.PI * 1.4 + swayPhase) * h;
        out[0] = cx + 0.5 + Math.cos(leanYaw) * l - Math.sin(leanYaw) * sway;
        out[1] = cz + 0.5 + Math.sin(leanYaw) * l + Math.cos(leanYaw) * sway;
    }

    /** Core radius: narrowing as it rises, flaring by degrees toward the foot. */
    private double core(double y) {
        Trunk t = p.trunk;
        double h = Math.max(0, y) / height;
        return radius * (1 - t.taper * h) + t.flare * Math.exp(-Math.max(0, y) / Math.max(0.5, t.flareHeight));
    }

    /** How far the lobes have turned round the trunk at this height: steady twist plus a slow wobble. */
    private double twistAt(double y) {
        double h = Math.max(0, y) / height;
        return twist * h + 0.35 * (Math.sin(h * Math.PI * 2.2 + twistPhase) - Math.sin(twistPhase));
    }

    private double lobeAmp(double y) {
        Trunk t = p.trunk;
        return t.lobeDepth * (0.45 + 0.55 * Math.exp(-Math.max(0, y) / (t.flareHeight * 2 + 0.01)));
    }

    /** -1..1 round the trunk: a few uneven bulges. */
    private double lobe(double a) {
        if (lobes <= 0) {
            return 0;
        }
        return 0.7 * Math.cos(lobes * a + lobePhase) + 0.3 * Math.cos((lobes + 2) * a + lobePhase2);
    }

    private void trunk(int g) {
        Trunk t = p.trunk;
        double[] c = new double[2];
        double maxFin = 0;
        for (double f : finReach) {
            maxFin = Math.max(maxFin, f);
        }
        for (int y = -2; y <= height + 1; y++) {
            trunkCentre(y, c);
            double r = core(y), amp = lobeAmp(y), tw = twistAt(y);
            double finH = Math.max(1, t.buttressHeight);
            double finF = y < finH ? Math.pow(1 - Math.max(0, y) / finH, 1.5) : 0;
            int box = (int) Math.ceil(r * (1 + amp) + finF * maxFin + 2);
            for (int dx = -box; dx <= box; dx++) {
                for (int dz = -box; dz <= box; dz++) {
                    int x = (int) Math.floor(c[0]) + dx, z = (int) Math.floor(c[1]) + dz;
                    double ox = x + 0.5 - c[0], oz = z + 0.5 - c[1];
                    double d = Math.sqrt(ox * ox + oz * oz);
                    double a = Math.atan2(oz, ox);
                    double rr = r * (1 + amp * lobe(a - tw)) + 0.45 * (noise(x / 3.0, y / 4.0, z / 3.0) - 0.5);
                    boolean in = d <= rr;
                    // buttress fins: thin wedges off the lobes, longest at the ground, sloping back into the trunk
                    for (int k = 0; k < fins && !in && finF > 0; k++) {
                        double fx = Math.cos(finYaw[k]), fz = Math.sin(finYaw[k]);
                        double along = ox * fx + oz * fz, perp = Math.abs(-ox * fz + oz * fx);
                        double len = r + finReach[k] * finF;
                        if (along > 0 && along <= len) {
                            double w = 0.55 + 1.3 * Math.pow(1 - along / len, 1.3) * (0.6 + 0.4 * finF);
                            in = perp <= w;
                        }
                    }
                    if (in) {
                        put(x, g + y, z, WOOD, 'y', y < 0);
                    }
                }
            }
        }
    }

    /** A few swollen knots on the bark. */
    private void burls(int g) {
        int n = p.trunk.burls.pickInt(rand);
        double[] c = new double[2];
        for (int k = 0; k < n; k++) {
            double y = 2 + rand.next() * height * 0.75;
            trunkCentre(y, c);
            double a = rand.next() * Math.PI * 2;
            double r = core(y) * (1 + lobeAmp(y) * lobe(a - twistAt(y)));
            double br = 0.9 + rand.next() * 0.9;
            ball(c[0] + Math.cos(a) * (r - 0.2), g + y, c[1] + Math.sin(a) * (r - 0.2), br, 'y');
        }
    }

    // ---------------------------------------------------------------- roots

    private void roots(int g) {
        Roots r = p.roots;
        int count = Math.max(fins, r.count.pickInt(rand));
        double[] c = new double[2];
        trunkCentre(0, c);
        double r0 = core(0);
        for (int k = 0; k < count; k++) {
            double yaw;
            double start;
            boolean fin = k < fins;
            if (fin) {
                yaw = finYaw[k];
                start = r0 + finReach[k] * 0.85;
            } else {
                yaw = Math.PI * 2 * (k - fins + 0.5) / Math.max(1, count - fins) + rand.next() * 0.8;
                start = r0 * 0.9;
            }
            root(c[0] + Math.cos(yaw) * start, c[1] + Math.sin(yaw) * start, yaw, g, fin ? 1.4 : 0.6, r.reach.pick(rand),
                r.hang.pick(rand));
        }
    }

    /** A surface root: wanders off along the ground, sunk in and now and then arching out, and hangs where it ends. */
    private void root(double x, double z, double yaw, int g, double width, double total, double hangLen) {
        Roots r = p.roots;
        int lastTop = g;
        int px = Integer.MIN_VALUE, pz = 0;
        double dist = 0;
        while (dist < total) {
            dist += 0.5;
            yaw += (rand.next() - 0.5) * r.wander;
            x += Math.cos(yaw) * 0.5;
            z += Math.sin(yaw) * 0.5;
            int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
            if (bx == px && bz == pz) {
                continue;
            }
            if (Math.abs(bx - cx) > reach || Math.abs(bz - cz) > reach) {
                return;
            }
            char along = Math.abs(Math.cos(yaw)) >= Math.abs(Math.sin(yaw)) ? 'x' : 'z';
            int top = ground.top(bx, bz);
            if (top == NO_GROUND || top < lastTop - 3) {
                hang(bx, lastTop - 1, bz, along, hangLen);
                return;
            }
            if (px != Integer.MIN_VALUE && Math.abs(bx - px) + Math.abs(bz - pz) == 2) {
                put(bx, top - 1, pz, WOOD, along, true);               // keep the root joined on a diagonal step
            }
            double f = dist / total;
            boolean arch = Math.sin(dist * 0.8 + yaw * 3) > 1 - r.arch;
            put(bx, top - 1, bz, WOOD, along, true);
            if (arch || f < 0.25 * width) {
                put(bx, top, bz, WOOD, along, false);
            }
            if (width * (1 - f * 2.2) > 0.5) {                        // thick near the trunk, two blocks wide
                int sx = along == 'x' ? 0 : 1, sz = along == 'x' ? 1 : 0;
                int side = ((int) (dist * 2)) % 2 == 0 ? 1 : -1;
                put(bx + sx * side, top - 1, bz + sz * side, WOOD, along, true);
            }
            lastTop = top;
            px = bx;
            pz = bz;
        }
    }

    /** A curtain of root strands spilling over an edge at (x, y, z) and hanging down. */
    private void hang(int x, int y, int z, char along, double len) {
        put(x, y, z, WOOD, along, false);
        int strands = 1 + (rand.next() < 0.5 ? 1 : 0);
        for (int s = 0; s < strands; s++) {
            int sx = x, sz = z;
            if (s > 0) {
                if (along == 'x') sz += rand.next() < 0.5 ? -1 : 1;
                else sx += rand.next() < 0.5 ? -1 : 1;
                put(sx, y, sz, WOOD, along, false);
            }
            strand(sx, y - 1, sz, (int) Math.round(len * (0.55 + 0.45 * rand.next())), rand, this::put);
        }
    }

    /** One hanging root strand: straight down with an odd kink sideways, thinning to its end. */
    static void strand(int x, int y, int z, int len, Rand rand, Sink sink) {
        for (int d = 0; d < len; d++) {
            sink.put(x, y - d, z, WOOD, 'y', false);
            if (d > 2 && d < len - 2 && rand.next() < 0.12) {
                int k = rand.nextInt(4);
                int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), nz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
                sink.put(nx, y - d, nz, WOOD, k < 2 ? 'x' : 'z', false);
                x = nx;
                z = nz;
            }
        }
    }

    // ---------------------------------------------------------------- crown

    private void crown(int g) {
        Crown cr = p.crown;
        double spread = cr.spread.pick(rand), ch = cr.height.pick(rand);
        double[] c = new double[2];
        trunkCentre(height, c);
        double topY = g + height;
        double lx = Math.cos(leanYaw), lz = Math.sin(leanYaw);
        double mx = c[0] + lx * spread * 0.08, mz = c[1] + lz * spread * 0.08;
        crownHalfY = ch * 0.5;
        crownMidY = topY + ch * 0.42;
        double ax = spread * (0.9 + 0.2 * rand.next()), az = spread * (0.9 + 0.2 * rand.next());
        double axYaw = rand.next() * Math.PI;

        // billows: round heads on the upper half of the dome, so the outline is lumpy, not an egg
        int nb = Math.max(0, cr.billows.pickInt(rand));
        double[][] bill = new double[nb][4];
        for (int k = 0; k < nb; k++) {
            double yaw = Math.PI * 2 * (k + rand.next() * 0.7) / Math.max(1, nb), el = 0.15 + rand.next() * 0.85;
            double ex = Math.cos(yaw) * Math.cos(el), ey = Math.sin(el), ez = Math.sin(yaw) * Math.cos(el);
            bill[k][0] = mx + ex * ax * 0.72;
            bill[k][1] = crownMidY + ey * crownHalfY * 0.72;
            bill[k][2] = mz + ez * az * 0.72;
            bill[k][3] = spread * (0.3 + rand.next() * 0.16);
        }

        // the cloud of points the limbs grow toward, thinner inside so the limbs reach out to the shell
        int want = Math.max(50, cr.points.pickInt(rand));
        List<double[]> pts = new ArrayList<>();
        double bw = Math.max(ax, az) * 1.25, bh = crownHalfY * 1.3;
        for (int tries = 0; pts.size() < want && tries < want * 60; tries++) {
            double x = mx + (rand.next() * 2 - 1) * bw, y = crownMidY + (rand.next() * 2 - 1) * bh;
            double z = mz + (rand.next() * 2 - 1) * bw;
            double ox = x - mx, oz = z - mz;
            double ux = ox * Math.cos(axYaw) + oz * Math.sin(axYaw), uz = -ox * Math.sin(axYaw) + oz * Math.cos(axYaw);
            double ny = (y - crownMidY) / crownHalfY;
            double d = Math.sqrt(sq(ux / ax) + sq(ny) + sq(uz / az));
            d *= 1 + 0.16 * (noise(x / 7.0 + 31, y / 7.0, z / 7.0) - 0.5) * 2;
            boolean in = d <= 1 && ny > -0.62 + 0.15 * Math.sqrt(sq(ux / ax) + sq(uz / az));
            for (int k = 0; k < nb && !in; k++) {
                in = sq(x - bill[k][0]) + sq(y - bill[k][1]) + sq(z - bill[k][2]) <= sq(bill[k][3]) && ny > -0.4;
            }
            if (!in || (d < 0.5 && rand.next() < 0.7)) {
                continue;
            }
            pts.add(new double[] {x, y, z});
        }

        // seed nodes: up the top of the trunk, so limbs can leave it at several heights
        int fromY = (int) Math.round(height * 0.58);
        for (int y = fromY; y <= height; y += 2) {
            trunkCentre(y, c);
            addNode(c[0], g + y + 0.5, c[1], node.isEmpty() ? -1 : node.size() - 1);
        }
        trunkNodes = node.size();

        colonise(pts, cr);
        thicken(cr);
        droop(spread, cr.droop);
        drawCrown(cr);
    }

    private int addNode(double x, double y, double z, int par) {
        node.add(new double[] {x, y, z});
        parent.add(par);
        return node.size() - 1;
    }

    /** Space colonisation: each node grows one step toward the points nearest to it; points it reaches are used up. */
    private void colonise(List<double[]> pts, Crown cr) {
        double inf = cr.influence, kill = cr.kill, step = cr.step;
        Map<Long, List<Integer>> grid = new HashMap<>();
        for (int i = 0; i < node.size(); i++) {
            gridAdd(grid, i, inf);
        }
        boolean[] dead = new boolean[pts.size()];
        int live = pts.size();
        for (int iter = 0; iter < 500 && live > 0; iter++) {
            int n = node.size();
            double[] sx = new double[n], sy = new double[n], sz = new double[n];
            int[] cnt = new int[n];
            for (int i = 0; i < pts.size(); i++) {
                if (dead[i]) {
                    continue;
                }
                double[] q = pts.get(i);
                int best = -1;
                double bd = inf * inf;
                int gx = (int) Math.floor(q[0] / inf), gy = (int) Math.floor(q[1] / inf), gz = (int) Math.floor(q[2] / inf);
                for (int ox = -1; ox <= 1; ox++) {
                    for (int oy = -1; oy <= 1; oy++) {
                        for (int oz = -1; oz <= 1; oz++) {
                            List<Integer> l = grid.get(key(gx + ox, gy + oy, gz + oz));
                            if (l == null) {
                                continue;
                            }
                            for (int j : l) {
                                double[] v = node.get(j);
                                double d = sq(q[0] - v[0]) + sq(q[1] - v[1]) + sq(q[2] - v[2]);
                                if (d < bd) {
                                    bd = d;
                                    best = j;
                                }
                            }
                        }
                    }
                }
                if (best < 0) {
                    continue;
                }
                if (bd < kill * kill) {
                    dead[i] = true;
                    live--;
                    continue;
                }
                double[] v = node.get(best);
                double d = Math.sqrt(bd);
                sx[best] += (q[0] - v[0]) / d;
                sy[best] += (q[1] - v[1]) / d;
                sz[best] += (q[2] - v[2]) / d;
                cnt[best]++;
            }
            int grown = 0;
            for (int j = 0; j < n; j++) {
                if (cnt[j] == 0) {
                    continue;
                }
                double[] v = node.get(j);
                double dx = sx[j], dy = sy[j] + 0.18 * cnt[j], dz = sz[j];   // a little lift toward the light
                double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (l < 1e-6) {
                    continue;
                }
                dx = dx / l + (rand.next() - 0.5) * 0.25;
                dy = dy / l + (rand.next() - 0.5) * 0.25;
                dz = dz / l + (rand.next() - 0.5) * 0.25;
                l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double nx = v[0] + dx / l * step, ny = v[1] + dy / l * step, nz = v[2] + dz / l * step;
                if (tooClose(grid, nx, ny, nz, step * 0.45, inf)) {
                    continue;
                }
                gridAdd(grid, addNode(nx, ny, nz, j), inf);
                grown++;
            }
            if (grown == 0) {
                // nothing in reach yet: the leader climbs straight on toward the crown
                if (iter < 12) {
                    int top = trunkNodes - 1;
                    double[] v = node.get(node.size() - 1);
                    gridAdd(grid, addNode(v[0], v[1] + step, v[2], iter == 0 ? top : node.size() - 1), inf);
                } else {
                    break;
                }
            }
        }
    }

    private boolean tooClose(Map<Long, List<Integer>> grid, double x, double y, double z, double min, double inf) {
        int gx = (int) Math.floor(x / inf), gy = (int) Math.floor(y / inf), gz = (int) Math.floor(z / inf);
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                for (int oz = -1; oz <= 1; oz++) {
                    List<Integer> l = grid.get(key(gx + ox, gy + oy, gz + oz));
                    if (l == null) {
                        continue;
                    }
                    for (int j : l) {
                        double[] v = node.get(j);
                        if (sq(x - v[0]) + sq(y - v[1]) + sq(z - v[2]) < min * min) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private void gridAdd(Map<Long, List<Integer>> grid, int i, double inf) {
        double[] v = node.get(i);
        grid.computeIfAbsent(key((int) Math.floor(v[0] / inf), (int) Math.floor(v[1] / inf), (int) Math.floor(v[2] / inf)),
            k -> new ArrayList<>()).add(i);
    }

    /** Pipe model: a limb's thickness^e is the sum of its children's; scaled so the trunk top keeps the trunk's girth. */
    private void thicken(Crown cr) {
        int n = node.size();
        double e = Math.max(1.5, cr.pipe);
        double[] flow = new double[n];
        boolean[] hasChild = new boolean[n];
        for (int i = 1; i < n; i++) {
            hasChild[parent.get(i)] = true;
        }
        for (int i = n - 1; i >= 0; i--) {
            if (!hasChild[i]) {
                flow[i] += 1;
            }
            if (parent.get(i) >= 0) {
                flow[parent.get(i)] += flow[i];
            }
        }
        rad = new double[n];
        double topFlow = flow[Math.max(0, trunkNodes - 1)];
        double scale = core(height) * 0.95 / Math.pow(Math.max(1, topFlow), 1 / e);
        for (int i = 0; i < n; i++) {
            rad[i] = scale * Math.pow(flow[i], 1 / e);
        }
    }

    /** Outer limbs sag a little under their own spread, like an old open-grown tree. */
    private void droop(double spread, double droop) {
        double[] c = new double[2];
        trunkCentre(height, c);
        for (int i = trunkNodes; i < node.size(); i++) {
            double[] v = node.get(i);
            double hd = Math.sqrt(sq(v[0] - c[0]) + sq(v[2] - c[1])) / Math.max(1, spread);
            v[1] -= droop * hd * hd * 3 * (rad[i] < 0.5 ? 1.2 : 0.7);
        }
    }

    private void drawCrown(Crown cr) {
        for (int i = trunkNodes; i < node.size(); i++) {
            int par = parent.get(i);
            double[] a = node.get(par), b = node.get(i);
            double r1 = rad[i], r0 = par < trunkNodes ? Math.min(rad[i] * 1.25, core(height)) : rad[i];
            segment(a, b, r0, r1);
        }
        // twigs off every tip, angled out and a little down
        for (int i = trunkNodes; i < node.size(); i++) {
            if (hasChildren(i)) {
                continue;
            }
            double[] b = node.get(i), a = node.get(parent.get(i));
            double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            int n = cr.twigs.pickInt(rand);
            for (int k = 0; k < n; k++) {
                double yaw = Math.atan2(dz, dx) + (rand.next() - 0.5) * 2.2;
                double pitch = Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 0.5 + (rand.next() - 0.6) * 0.9;
                double len = 1.5 + rand.next() * 2;
                double[] e = {b[0] + Math.cos(yaw) * Math.cos(pitch) * len, b[1] + Math.sin(pitch) * len,
                    b[2] + Math.sin(yaw) * Math.cos(pitch) * len};
                segment(b, e, 0, 0);
            }
        }
    }

    private boolean[] childMark;

    private boolean hasChildren(int i) {
        if (childMark == null) {
            childMark = new boolean[node.size()];
            for (int j = 1; j < node.size(); j++) {
                if (parent.get(j) >= 0) {
                    childMark[parent.get(j)] = true;
                }
            }
        }
        return childMark[i];
    }

    /** A limb piece from a to b: tapered balls, or below about half a block a single face-joined line of blocks. */
    private void segment(double[] a, double[] b, double r0, double r1) {
        double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        char axis = Math.abs(dy) >= Math.max(Math.abs(dx), Math.abs(dz)) * 0.8 ? 'y' : Math.abs(dx) >= Math.abs(dz) ? 'x' : 'z';
        if (Math.max(r0, r1) < 0.55) {
            line(a, b, axis);
            return;
        }
        int steps = Math.max(1, (int) Math.ceil(len / 0.35));
        for (int s = 0; s <= steps; s++) {
            double t = (double) s / steps;
            double r = r0 + (r1 - r0) * t;
            if (r < 0.55) {
                put((int) Math.floor(a[0] + dx * t), (int) Math.floor(a[1] + dy * t), (int) Math.floor(a[2] + dz * t), WOOD,
                    axis, false);
            } else {
                ball(a[0] + dx * t, a[1] + dy * t, a[2] + dz * t, r, axis);
            }
        }
    }

    /** A one-block line, every block joined face to face to the one before. */
    private void line(double[] a, double[] b, char axis) {
        int ix = (int) Math.floor(a[0]), iy = (int) Math.floor(a[1]), iz = (int) Math.floor(a[2]);
        int bx = (int) Math.floor(b[0]), by = (int) Math.floor(b[1]), bz = (int) Math.floor(b[2]);
        put(ix, iy, iz, WOOD, axis, false);
        double len = Math.max(1e-6, Math.sqrt(sq(b[0] - a[0]) + sq(b[1] - a[1]) + sq(b[2] - a[2])));
        int steps = (int) Math.ceil(len * 3);
        for (int s = 1; s <= steps; s++) {
            double t = (double) s / steps;
            int tx = (int) Math.floor(a[0] + (b[0] - a[0]) * t), ty = (int) Math.floor(a[1] + (b[1] - a[1]) * t);
            int tz = (int) Math.floor(a[2] + (b[2] - a[2]) * t);
            while (ix != tx || iy != ty || iz != tz) {                 // walk one axis at a time
                double ex = Math.abs(tx - ix), ey = Math.abs(ty - iy), ez = Math.abs(tz - iz);
                if (ey >= ex && ey >= ez) iy += Integer.signum(ty - iy);
                else if (ex >= ez) ix += Integer.signum(tx - ix);
                else iz += Integer.signum(tz - iz);
                put(ix, iy, iz, WOOD, axis, false);
            }
        }
        if (ix != bx || iy != by || iz != bz) {
            put(bx, by, bz, WOOD, axis, false);
        }
    }

    private void ball(double x, double y, double z, double r, char axis) {
        int box = (int) Math.ceil(r) + 1;
        int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
        for (int ox = -box; ox <= box; ox++) {
            for (int oy = -box; oy <= box; oy++) {
                for (int oz = -box; oz <= box; oz++) {
                    double ex = bx + ox + 0.5 - x, ey = by + oy + 0.5 - y, ez = bz + oz + 0.5 - z;
                    if (ex * ex + ey * ey + ez * ez <= r * r + 0.25) {
                        put(bx + ox, by + oy, bz + oz, WOOD, axis, false);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- under the crown

    /** Limb nodes in the lower crown with open air under them, for things to hang from. */
    private List<Integer> hangPoints(double minR, double maxR) {
        List<Integer> out = new ArrayList<>();
        for (int i = trunkNodes; i < node.size(); i++) {
            double[] v = node.get(i);
            if (rad[i] >= minR && rad[i] <= maxR && v[1] < crownMidY + crownHalfY * 0.35) {
                out.add(i);
            }
        }
        return out;
    }

    /** The lowest wood block at or just under a node's column, so a strand starts right under the limb. */
    private int underside(int x, int y, int z) {
        int yy = y;
        if (!isWood(x, yy, z)) {
            for (int k = 1; k <= 2 && !isWood(x, yy, z); k++) {
                yy = y - k;
            }
            if (!isWood(x, yy, z)) {
                return Integer.MIN_VALUE;
            }
        }
        while (isWood(x, yy - 1, z)) {
            yy--;
        }
        return yy;
    }

    private void hangs(int g) {
        Hangs h = p.hangs;
        List<Integer> pts = hangPoints(0, 9);
        if (pts.isEmpty()) {
            return;
        }
        int n = h.filaments.pickInt(rand);
        for (int k = 0; k < n; k++) {
            double[] v = node.get(pts.get(rand.nextInt(pts.size())));
            int x = (int) Math.floor(v[0]) + rand.nextInt(3) - 1, z = (int) Math.floor(v[2]) + rand.nextInt(3) - 1;
            int u = underside(x, (int) Math.floor(v[1]), z);
            if (u == Integer.MIN_VALUE) {
                continue;
            }
            filament(x, u - 1, z, h.length.pickInt(rand));
        }
        // a few bare root tendrils let down from the thicker limbs
        List<Integer> thick = hangPoints(0.55, 9);
        int tn = thick.isEmpty() ? 0 : h.tendrils.pickInt(rand);
        for (int k = 0; k < tn; k++) {
            double[] v = node.get(thick.get(rand.nextInt(thick.size())));
            int x = (int) Math.floor(v[0]), z = (int) Math.floor(v[2]);
            int u = underside(x, (int) Math.floor(v[1]), z);
            if (u == Integer.MIN_VALUE) {
                continue;
            }
            int len = (int) Math.round(h.length.max() * (0.8 + rand.next() * 0.5));
            int gy = ground.top(x, z);
            if (gy != NO_GROUND) {
                len = Math.min(len, u - 1 - gy - 2);
            }
            if (len >= 3) {
                strand(x, u - 1, z, len, rand, (bx, by, bz, kind, axis, over) -> {
                    if (!cells.containsKey(pack(bx, by, bz))) {
                        put(bx, by, bz, kind, axis, false);
                    }
                });
            }
        }
    }

    /** A pale strand straight down from (x, y, z), stopping short of anything in the way; its last block is the tip. */
    private int filament(int x, int y, int z, int len) {
        int gy = ground.top(x, z);
        int made = 0;
        for (int d = 0; d < len; d++) {
            int yy = y - d;
            if (cells.containsKey(pack(x, yy, z)) || cells.containsKey(pack(x, yy - 1, z)) || (gy != NO_GROUND && yy <= gy)) {
                break;
            }
            made++;
        }
        for (int d = 0; d < made; d++) {
            put(x, y - d, z, d == made - 1 ? FILAMENT_TIP : FILAMENT, 'y', false);
        }
        return made;
    }

    /** Pods hang in clusters under the limbs, each on its own short pale stalk. */
    private void pods(int g) {
        Pods pd = p.pods;
        List<Integer> pts = hangPoints(0.3, 2.5);
        if (pts.isEmpty()) {
            return;
        }
        int clusters = pd.clusters.pickInt(rand);
        for (int c = 0; c < clusters; c++) {
            double[] v = node.get(pts.get(rand.nextInt(pts.size())));
            int size = Math.max(1, pd.size.pickInt(rand));
            int vx = (int) Math.floor(v[0]), vy = (int) Math.floor(v[1]), vz = (int) Math.floor(v[2]);
            for (int k = 0, tries = 0; k < size && tries < size * 6; tries++) {
                int x = vx + (tries == 0 ? 0 : rand.nextInt(5) - 2), z = vz + (tries == 0 ? 0 : rand.nextInt(5) - 2);
                int u = underside(x, vy, z);
                if (u == Integer.MIN_VALUE) {
                    continue;
                }
                int stalk = Math.max(0, pd.stalk.pickInt(rand));
                int y = u - 1;
                int gy = ground.top(x, z);
                if (gy != NO_GROUND && y - stalk - 1 <= gy + 2) {
                    continue;
                }
                boolean clear = true;
                for (int d = 0; d <= stalk + 1 && clear; d++) {
                    clear = !cells.containsKey(pack(x, y - d, z));
                }
                if (!clear) {
                    continue;
                }
                for (int d = 0; d < stalk; d++) {
                    put(x, y - d, z, d == stalk - 1 ? FILAMENT_TIP : FILAMENT, 'y', false);
                }
                put(x, y - stalk, z, POD, 'y', false);
                k++;
            }
        }
    }

    // ---------------------------------------------------------------- blocks

    private boolean isWood(int x, int y, int z) {
        Integer v = cells.get(pack(x, y, z));
        return v != null && (v & 3) == WOOD;
    }

    private void put(int x, int y, int z, int kind, char axis, boolean overGround) {
        if (Math.abs(x - cx) > reach || Math.abs(z - cz) > reach) {
            return;
        }
        long k = pack(x, y, z);
        int ax = axis == 'x' ? 0 : axis == 'y' ? 1 : 2;
        int v = kind | ax << 2 | (overGround ? 16 : 0);
        Integer old = cells.get(k);
        if (old == null) {
            cells.put(k, v);
        } else if (overGround && (old & 16) == 0 && (old & 3) == WOOD && kind == WOOD) {
            cells.put(k, old | 16);                                    // a root may still sink this block into the ground
        }
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x + (1 << 20)) << 42) | ((long) (y + (1 << 20)) << 21) | (long) (z + (1 << 20));
    }

    private static int unX(long k) {
        return (int) (k >>> 42) - (1 << 20);
    }

    private static int unY(long k) {
        return (int) ((k >>> 21) & 0x1FFFFF) - (1 << 20);
    }

    private static int unZ(long k) {
        return (int) (k & 0x1FFFFF) - (1 << 20);
    }

    private static long key(int x, int y, int z) {
        return ((long) (x & 0x1FFFFF) << 42) | ((long) (y & 0x1FFFFF) << 21) | (long) (z & 0x1FFFFF);
    }

    private static double sq(double v) {
        return v * v;
    }

    /** Smooth value noise, 0..1. */
    private double noise(double x, double y, double z) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y), z0 = (int) Math.floor(z);
        double fx = smooth(x - x0), fy = smooth(y - y0), fz = smooth(z - z0);
        double v = 0;
        for (int i = 0; i < 8; i++) {
            int ox = i & 1, oy = (i >> 1) & 1, oz = (i >> 2) & 1;
            double w = (ox == 1 ? fx : 1 - fx) * (oy == 1 ? fy : 1 - fy) * (oz == 1 ? fz : 1 - fz);
            v += w * hash(x0 + ox, y0 + oy, z0 + oz);
        }
        return v;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private double hash(int x, int y, int z) {
        long h = noiseSeed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return (h >>> 11) * 0x1.0p-53;
    }
}
