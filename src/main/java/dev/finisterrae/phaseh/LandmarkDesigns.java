package dev.finisterrae.phaseh;

import static dev.finisterrae.phaseh.LandmarkVox.AIR;
import static dev.finisterrae.phaseh.LandmarkVox.b;
import static dev.finisterrae.phaseh.LandmarkVox.hash;
import static dev.finisterrae.phaseh.LandmarkVox.noise;
import static dev.finisterrae.phaseh.LandmarkVox.with;

import com.mojang.serialization.Codec;
import dev.finisterrae.phaseh.LandmarkVox.Sampler;
import dev.finisterrae.phaseh.LandmarkVox.Xf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The six Drift Isles landmarks, drawn into a {@link LandmarkVox}. Wrecks scale with the hull length (30 blocks = 1.0); anchor
 * stones scale with their own size factor. Every position is in the landmark's local space: the ground's top centre is the
 * origin, +x is the landmark's main axis.
 */
public final class LandmarkDesigns {
    /** Loot roles; each landmark's JSON maps them to loot tables. */
    public static final String CAPTAIN = "captain", HOLD = "hold", CARGO = "cargo", CACHE = "cache";

    public enum Design implements StringRepresentable {
        /** Hull rammed nose-first into an island's flank, stern raised over the void. Local +x points inland. */
        WRECK_WEDGED("wreck_wedged", true),
        /** Hull snapped in two: bow on the rim, stern on a lower rock out in the void. Local +x points inland. */
        WRECK_BROKEN("wreck_broken", true),
        /** Hull sunk upright to its deck in a void sand island just off the rim, masts and sails standing. Local +z points out. */
        WRECK_SUNK("wreck_sunk", true),
        /** A giant anchor driven crown-first into an island, its chain running off the edge. Local +x points out. */
        ANCHOR_PLANTED("anchor_planted", false),
        /** A carved mooring stone with a ring, chained to a small islet out in the void. Local +x points out. */
        ANCHOR_MOORING("anchor_mooring", false),
        /** A boulder floating over an island, chained down to four bollards, a cache room hidden inside. */
        ANCHOR_CHAINED("anchor_chained", false);

        public static final Codec<Design> CODEC = StringRepresentable.fromEnum(Design::values);
        private final String name;
        public final boolean wreck;

        Design(String name, boolean wreck) {
            this.name = name;
            this.wreck = wreck;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    private LandmarkDesigns() {}

    /** Draws a design. k: hull scale (wrecks) or size scale (anchor stones). sd: per-placement seed. */
    public static LandmarkVox build(Design d, double k, int sd) {
        LandmarkVox v = new LandmarkVox();
        switch (d) {
            case WRECK_WEDGED -> wreckWedged(v, k, sd);
            case WRECK_BROKEN -> wreckBroken(v, k, sd);
            case WRECK_SUNK -> wreckSunk(v, k, sd);
            case ANCHOR_PLANTED -> anchorPlanted(v, k, sd);
            case ANCHOR_MOORING -> anchorMooring(v, k, sd);
            case ANCHOR_CHAINED -> anchorChained(v, k, sd);
        }
        return v;
    }

    static int r(double x) {
        return (int) Math.round(x);
    }

    // ---------------------------------------------------------------- the hull

    /**
     * One ship hull, one block thick, at scale k (k 1 = 30 long, 11 wide). Hold, main deck, raised stern cabin with windows,
     * raised forecastle, rails, a dark lower wale and a pale upper one, ribs, a rudder, holes and an optional torn breach.
     */
    public static final class Hull {
        public final double k, L, B, H;
        public final int cab;
        public double smin = -1, smax = 2, holes = 0.12;
        public int seed = 1;
        /** Forced breach: u range, w range, side sign (0 = none). */
        public double bu0, bu1, bw0, bw1;
        public int bside;
        final BlockState plank = b("chorus_tangle_planks"), deckB = b("bleached_chorus_tangle_planks");
        final BlockState rib = b("stripped_bleached_chorus_tangle_log"), keelB = b("chorus_tangle_log");
        final BlockState rail = b("bleached_chorus_tangle_fence"), wall = b("chorus_tangle_planks"), glass = b("void_glass");
        String ribAxis = "y", waleAxis = "x";

        public Hull(double k) {
            this.k = k;
            this.L = 30 * k;
            this.B = 5 * Math.pow(k, 0.85);
            this.H = 7 * Math.pow(k, 0.85);
            this.cab = k > 1.25 ? 4 : 3;
        }

        void axes(Xf xf) {
            this.waleAxis = xf.axis(1, 0, 0);
            this.ribAxis = xf.axis(0, 1, 0);
        }

        double hb(double s) {
            if (s < 0.55) {
                return B * (0.78 + 0.22 * Math.sin(s / 0.55 * Math.PI / 2));
            }
            double t = (s - 0.55) / 0.45;
            return B * Math.sqrt(Math.max(0, 1 - t * t));
        }

        public double keel(double s) {
            if (s > 0.8) {
                return H * 1.15 * Math.pow((s - 0.8) / 0.2, 2);
            }
            return s < 0.05 ? (0.05 - s) / 0.05 * 1.2 * H / 7 : 0;
        }

        public double deck(double s) {
            return H + 1.4 * H / 7 * Math.pow((s - 0.45) * 2, 2);
        }

        boolean aft(double s) {
            return s < 0.24;
        }

        boolean fore(double s) {
            return s > 0.86;
        }

        double top(double s) {
            return aft(s) ? deck(s) + cab : fore(s) ? deck(s) + 2 : deck(s);
        }

        BlockState at(double u, double w, double v) {
            double av = Math.abs(v);
            if (u < 0) {
                // rudder
                return smin <= 0 && u >= -1.2 && av < 0.5 && w >= 1.5 * H / 7 && w <= H * 0.8 ? with(keelB, "axis", ribAxis) : null;
            }
            double s = u / L;
            if (s > 1) {
                return null;
            }
            double jag = (noise(w / 1.5, v / 1.5, seed, seed) - 0.5) * 0.08;
            if (s < smin + jag || s > smax + jag) {
                return null;
            }
            double kl = keel(s), dk = deck(s), top = top(s);
            if (w < kl || w > top + 1.0) {
                return null;
            }
            double hbs = hb(s);
            if (hbs <= 0.4) {
                return null;
            }
            double hw;
            if (w < H) {
                double f = Math.max(0, Math.min(1, (w - kl) / Math.max(0.6, H - kl)));
                hw = hbs * (0.30 + 0.70 * Math.sqrt(f));
            } else {
                hw = hbs * (1 - 0.03 * (w - H));
            }
            if (av > hw) {
                return null;
            }
            boolean edge = av > hw - 1.0;
            if (w > top) {
                if (!edge) {
                    return null;
                }
                return hash((int) Math.floor(u), 9, (int) Math.signum(v), seed) < 0.3 ? null : rail;
            }
            boolean bottom = w < kl + 1.0, transom = u < 1.0;
            if (edge || bottom || transom) {
                if (bside != 0 && Math.signum(v) == bside && u > bu0 && u < bu1 && w > bw0 && w < bw1) {
                    double cu = (bu0 + bu1) / 2, cw = (bw0 + bw1) / 2;
                    double rr = Math.pow((u - cu) / ((bu1 - bu0) / 2), 2) + Math.pow((w - cw) / ((bw1 - bw0) / 2), 2);
                    if (rr + (noise(u, w, 3, seed) - 0.5) * 0.6 < 1) {
                        return AIR;
                    }
                }
                if (noise(u / 2.2, w / 2.2, v / 2.2, seed + 5) < holes) {
                    return AIR;
                }
                int fu = (int) Math.floor(u);
                if (aft(s) && w > dk + 0.8 && w < dk + cab - 0.8 && !bottom) {
                    // stern windows across the transom, side windows along the cabin
                    if (transom && av < hw - 1.0 && Math.floorMod((int) Math.floor(v + 0.5), 2) == 0) {
                        return glass;
                    }
                    if (edge && !transom && Math.floorMod(fu, 3) == 1) {
                        return glass;
                    }
                }
                if (bottom && av < 0.75) {
                    return with(keelB, "axis", waleAxis);
                }
                if (w > H - 1.5 && w < H - 0.5 && edge) {
                    return with(rib, "axis", waleAxis);
                }
                if (w > H * 0.42 && w < H * 0.42 + 1 && edge && !transom) {
                    return with(keelB, "axis", waleAxis);
                }
                if (fu % 4 == 0 && !transom) {
                    return with(rib, "axis", ribAxis);
                }
                return plank;
            }
            int fw = (int) Math.floor(w);
            if (fw == (int) Math.floor(dk)) {
                if (s > 0.55 && s < 0.61 && av < 1.6) {
                    return AIR;
                }
                if (noise(u / 2, 4, v / 2, seed + 9) < holes * 0.8) {
                    return AIR;
                }
                return deckB;
            }
            if (aft(s) && fw == (int) Math.floor(dk + cab)) {
                return deckB;
            }
            if (fore(s) && fw == (int) Math.floor(dk + 2)) {
                return deckB;
            }
            double cabinFront = 0.24 * L;
            if (aft(s) && u > cabinFront - 1 && w > dk && w < dk + cab) {
                if (av < 1.0 && w < dk + 2.99) {
                    return AIR;
                }
                return wall;
            }
            if (fw == (int) Math.floor(kl) + 1 && kl < 1) {
                return deckB;
            }
            return AIR;
        }

        double[] lo() {
            return new double[] {-1.5, 0, -B - 1};
        }

        double[] hi() {
            return new double[] {L, H + cab + 6, B + 1};
        }

        void draw(LandmarkVox v, Xf xf, boolean softly) {
            axes(xf);
            v.raster(xf, lo(), hi(), this::at, softly, true);
            if (smax >= 1) {
                double dk = deck(0.97);
                v.line(xf, new double[] {L - 2.5, dk + 0.5, 0.01}, new double[] {L + 5 * k, dk + 3.5 * k, 0.01},
                    b("stripped_bleached_chorus_tangle_log"), softly);
            }
        }
    }

    /** A mast at length u from the keel up to height up above the deck; with a yard and a torn sail if sail > 0. */
    static void mast(LandmarkVox v, Xf xf, Hull h, double u, double up, double yardAt, double yardHalf, double sail, int seed,
                     boolean softly) {
        double s = u / h.L, base = h.keel(s) + 1, dk = h.deck(s);
        BlockState log = b("stripped_bleached_chorus_tangle_log");
        v.line(xf, new double[] {u + 0.5, base, 0.01}, new double[] {u + 0.5, dk + up, 0.01}, log, softly);
        if (yardAt <= 0) {
            return;
        }
        double yy = dk + yardAt;
        v.line(xf, new double[] {u + 0.5, yy, -yardHalf}, new double[] {u + 0.5, yy, yardHalf}, b("chorus_tangle_log"), softly);
        if (sail <= 0) {
            return;
        }
        BlockState mem = b("membrane");
        for (double z = -yardHalf + 0.5; z <= yardHalf - 0.5; z += 0.45) {
            double drop = sail * (0.55 + 0.45 * noise(z / 1.7, 0, 0, seed));
            for (double d = 0.6; d <= drop; d += 0.45) {
                if (noise(z / 1.3, d / 1.3, 2, seed + 1) < 0.33) {
                    continue;
                }
                double belly = 0.6 * Math.sin(Math.PI * d / Math.max(1, sail));
                double[] w = xf.fwd(u + 0.5 + belly + 1.0, yy - d, z);
                v.soft((int) Math.floor(w[0]), (int) Math.floor(w[1]), (int) Math.floor(w[2]), mem);
            }
        }
    }

    // ---------------------------------------------------------------- the anchor

    /**
     * The Rift Anchor's shape at scale k in local (x across the arms, y up from the crown, z thickness): void iron shank,
     * voidslate stock with amethyst ends, ring, curved arms and spade flukes with glowing tips. Returns the local ring centre.
     */
    static double[] anchor(LandmarkVox v, Xf xf, double k, boolean softly) {
        BlockState iron = b("void_iron_block"), dark = b("voidslate_bricks"), glow = b("minecraft:pearlescent_froglight");
        BlockState tip = b("minecraft:amethyst_block");
        double ringY = 19.5 * k;
        Sampler f = (x, y, z) -> {
            double ax = Math.abs(x), az = Math.abs(z);
            double sh = Math.max(1.0, 1.5 * k);
            if (y >= 0 && y <= 17.5 * k && ax <= sh && az <= sh && !(ax > sh - 0.6 && az > sh - 0.6 && k > 0.7)) {
                return iron;
            }
            if (y >= 13.5 * k && y <= 13.5 * k + Math.max(1.0, 2 * k) && ax <= Math.max(0.6, 1.0 * k) && az <= 5.5 * k + 0.5) {
                return az > 5.5 * k - 0.6 ? tip : dark;
            }
            double rd = Math.hypot(x, y - ringY);
            if (rd >= 2.6 * k - 0.5 && rd <= 2.6 * k + 0.7 && az <= Math.max(0.55, 0.6 * k) && y > ringY - 2.6 * k + 0.6) {
                return iron;
            }
            if (y >= 0 && y <= 2 * k + 0.5 && ax <= 2.5 * k + 0.5 && az <= sh) {
                return dark;
            }
            double cy0 = 8.5 * k, rad = Math.hypot(x, y - cy0);
            if (y <= cy0 && rad >= 7.2 * k - 0.4 && rad <= 8.6 * k + 0.4 && az <= Math.max(0.6, 1.2 * k)) {
                return iron;
            }
            double fx = ax - 8.4 * k, fy = y - 9.6 * k;
            if (Math.abs(fx) / (2.3 * k + 0.5) + Math.abs(fy) / (3.2 * k + 0.5) <= 1 && az <= Math.max(0.55, 0.7 * k)) {
                return fy > 1.8 * k ? glow : iron;
            }
            return null;
        };
        double rr = 12 * k + 2;
        v.raster(xf, new double[] {-rr, -1, -6 * k - 1}, new double[] {rr, 23 * k + 1, 6 * k + 1}, f, softly, true);
        return new double[] {0, ringY, 0};
    }

    // ---------------------------------------------------------------- wrecks

    static void wreckWedged(LandmarkVox v, double k, int sd) {
        v.island(r(15 * k), 0, 0, 13 * k, 10 * k, 15 * k, 11 + sd, false);
        Hull h = new Hull(k);
        h.seed = 21 + sd;
        h.holes = 0.13;
        h.bu0 = 0.5 * h.L;
        h.bu1 = 0.73 * h.L;
        h.bw0 = 0.21 * h.H;
        h.bw1 = 0.93 * h.H;
        h.bside = 1;
        Xf xf = new Xf(h.L, 3 * k, 0, 9 * k, -4 * k, 0, 14, -22, 0);
        h.draw(v, xf, true);
        mast(v, xf, h, 5 * k, 13 * k, 10 * k, 4.5 * k, 6 * k, 31 + sd, true);
        mast(v, xf, h, 15 * k, 6 * k, 0, 0, 0, 32 + sd, true);
        // the snapped fore mast lies on the island
        Xf flat = Xf.flat();
        v.line(flat, new double[] {10.5 * k, 1.5, 5.5 * k}, new double[] {22.5 * k, 1.5, 8.5 * k}, b("stripped_bleached_chorus_tangle_log"), true);
        v.line(flat, new double[] {17.5 * k, 2.5, 3.5 * k}, new double[] {15.5 * k, 2.5, 11.5 * k}, b("chorus_tangle_log"), true);
        v.hullRoots(41 + sd, 0.18);
        BlockPos cab = xf.at(3.5 * k, h.deck(0.1) + 1, 1.5);
        v.chest(cab.getX(), cab.getY(), cab.getZ(), Direction.EAST, CAPTAIN);
        BlockPos hold = xf.at(18.5 * k, 2.2, 2.0);
        v.chest(hold.getX(), hold.getY(), hold.getZ(), Direction.SOUTH, HOLD);
        BlockPos bar = xf.at(20.5 * k, 2.2, 1.5);
        v.barrel(bar.getX(), bar.getY(), bar.getZ(), "up", CARGO);
    }

    static void wreckBroken(LandmarkVox v, double k, int sd) {
        v.island(r(11 * k), 0, 0, 12 * k, 9 * k, 12 * k, 12 + sd, false);
        int lx = r(-18 * k), ly = r(-11 * k), lz = r(5 * k);
        v.island(lx, ly, lz, 10 * k, 8 * k, 10 * k, 13 + sd, false);
        Hull bow = new Hull(k);
        bow.seed = 22 + sd;
        bow.smin = 0.52;
        bow.holes = 0.1;
        Xf xb = new Xf(0.52 * bow.L, 0, 0, 2 * k, -1 * k, 0, -9, 7, 0);
        bow.draw(v, xb, true);
        mast(v, xb, bow, 22 * k, 12 * k, 9 * k, 4 * k, 5 * k, 33 + sd, true);
        Hull stern = new Hull(k);
        stern.seed = 23 + sd;
        stern.smax = 0.46;
        stern.holes = 0.1;
        Xf xs = new Xf(0.46 * stern.L, 0, 0, -7 * k, -11 * k, 4 * k, 20, -11, 12);
        stern.draw(v, xs, true);
        mast(v, xs, stern, 5 * k, 7 * k, 0, 0, 0, 34 + sd, true);
        // the main mast fell across the gap
        Xf flat = Xf.flat();
        v.line(flat, new double[] {6.5 * k, 5.5 * k, -3.5 * k}, new double[] {-14.5 * k, -6.5 * k, 1.5 * k},
            b("stripped_bleached_chorus_tangle_log"), true);
        v.line(flat, new double[] {-1.5 * k, 0.5, -6.5 * k}, new double[] {-4.5 * k, 1.5 * k, 3.5 * k}, b("chorus_tangle_log"), true);
        v.hullRoots(42 + sd, 0.16);
        BlockPos cab = xs.at(3.5 * k, stern.deck(0.1) + 1, -1.5);
        v.chest(cab.getX(), cab.getY(), cab.getZ(), Direction.EAST, CAPTAIN);
        BlockPos hold = xb.at(19.5 * k, 2.2, 0.5);
        v.chest(hold.getX(), hold.getY(), hold.getZ(), Direction.WEST, HOLD);
        // spilled cargo on the lower rock
        v.barrel(lx + r(9 * k), ly + 1, lz + r(4 * k), "up", null);
        v.barrel(lx + r(9 * k), ly + 2, lz + r(4 * k), "up", CARGO);
        v.barrel(lx + r(7 * k), ly + 1, lz + r(5 * k), "east", null);
        v.chest(lx + r(5 * k), ly + 1, lz + r(6 * k), Direction.NORTH, CARGO);
    }

    static void wreckSunk(LandmarkVox v, double k, int sd) {
        Hull h = new Hull(k);
        h.seed = 24 + sd;
        h.holes = 0.05;
        Xf xf = new Xf(h.L / 2, h.H + 0.5, 0, 0, 1, 0, 7, 4, 0);
        h.draw(v, xf, false);
        mast(v, xf, h, 15 * k, 17 * k, 14 * k, 5.5 * k, 7 * k, 35 + sd, false);
        mast(v, xf, h, 15 * k, 17 * k, 7 * k, 4.5 * k, 0, 36 + sd, false);
        mast(v, xf, h, 22 * k, 8 * k, 0, 0, 0, 37 + sd, false);
        mast(v, xf, h, 5 * k, 11 * k, 9 * k, 3.5 * k, 5 * k, 38 + sd, false);
        v.island(0, 0, 0, 21 * k, 15 * k, 15 * k, 14 + sd, true);
        // sand drifted onto the deck edges
        BlockState sand = b("void_sand");
        for (int i = 0; i < r(40 * k); i++) {
            int x = r(-14 * k + hash(i, 1, 2, 5 + sd) * 28 * k), z = r(-5 * k + hash(i, 3, 4, 5 + sd) * 10 * k);
            for (int y = r(12 * k); y > r(-4 * k); y--) {
                BlockState above = v.get(x, y + 1, z);
                if (v.solid(x, y, z) && above != null && above.isAir()) {
                    v.put(x, y + 1, z, sand);
                    break;
                }
            }
        }
        BlockPos h1 = xf.at(17.5 * k, 2.2, 1.5), h2 = xf.at(16.5 * k, 2.2, -1.5);
        v.chest(h1.getX(), h1.getY(), h1.getZ(), Direction.NORTH, HOLD);
        v.chest(h2.getX(), h2.getY(), h2.getZ(), Direction.SOUTH, CARGO);
        BlockPos cab = xf.at(3.5 * k, h.deck(0.1) + 1, 1.5);
        v.chest(cab.getX(), cab.getY(), cab.getZ(), Direction.EAST, CAPTAIN);
    }

    // ---------------------------------------------------------------- anchor stones

    static void anchorPlanted(LandmarkVox v, double s, int sd) {
        v.island(0, 0, 0, 14 * s, 11 * s, 14 * s, 15 + sd, false);
        Xf xf = new Xf(0, 0, 0, 0, -4 * s, 0, 16, 0, 0);
        int cr = r(5 * s);
        for (int a = -cr; a <= cr; a++) {
            for (int c = -cr; c <= cr; c++) {
                double d = Math.hypot(a, c);
                if (d > 4.8 * s) {
                    continue;
                }
                int dig = d < 3 * s ? 2 : 1;
                for (int y = 1; y > -dig; y--) {
                    v.put(a, y, c, AIR);
                }
                v.put(a, -dig, c, d < 4 * s ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : b("pearlgrass_block"));
            }
        }
        double[] ring = anchor(v, xf, s, false);
        double[] rw = xf.fwd(ring[0], ring[1] + 2.6 * s, ring[2]);
        BlockState iron = b("void_iron_block");
        double link = 3.2 * s, half = Math.max(0.8, 1.0 * s);
        double[] lip = {13 * s, 1.5, 6 * s};
        v.chain(LandmarkVox.sag(new double[] {rw[0], rw[1] + 0.5, rw[2]}, lip, 6 * s, 10), link, half, iron);
        v.chain(new double[][] {lip, {15 * s, -6 * s, 7 * s}, {15.5 * s, -20 * s, 7 * s}}, link, half, iron);
        v.chest(r(2 * s), -1, r(2 * s), Direction.SOUTH, CACHE);
        v.put(r(-3 * s), -1, r(3 * s), Blocks.COBBLED_DEEPSLATE.defaultBlockState());
    }

    static void anchorMooring(LandmarkVox v, double s, int sd) {
        v.island(0, 0, 0, 12 * s, 10 * s, 13 * s, 16 + sd, false);
        int ix = r(24 * s), iy = r(5 * s), iz = r(9 * s);
        v.island(ix, iy, iz, 5 * s, 4 * s, 6 * s, 17 + sd, false);
        BlockState brick = b("voidslate_bricks"), rune = b("rune_voidslate"), cap = b("chiseled_voidslate");
        BlockState pol = b("polished_voidslate"), iron = b("void_iron_block");
        int topY = r(18 * s), w = r(4 * s) + 1;
        for (int y = -3; y <= topY; y++) {
            double hw = s * (y < 1 ? 3.2 : 2.6 - y / s * 0.06);
            for (int a = -w; a <= w; a++) {
                for (int c = -w; c <= w; c++) {
                    double ax = Math.abs(a + 0.0), az = Math.abs(c + 0.0);
                    if (ax > hw || az > hw || ax + az > hw * 1.55) {
                        continue;
                    }
                    BlockState st = y == topY ? cap : (y % 5 == 2 && (ax > hw - 1 || az > hw - 1)) ? rune : y < 1 ? pol : brick;
                    v.put(a, y, c, st);
                }
            }
        }
        v.put(0, topY + 1, 0, b("polished_voidslate_slab"));
        // cache niche in the base
        for (int y = 1; y <= 2; y++) {
            for (int c = -1; c <= 0; c++) {
                for (int a = -r(3 * s); a <= -1; a++) {
                    v.put(a, y, c, AIR);
                }
            }
        }
        v.put(-1, 3, -1, rune);
        v.chest(-1, 1, -1, Direction.WEST, CACHE);
        // the mooring ring on the face toward the islet, and the chain out to it
        double dirX = ix / Math.hypot(ix, iz), dirZ = iz / Math.hypot(ix, iz);
        Xf xr = new Xf(0, 0, 0, 2.6 * s * dirX, topY * 14.5 / 18, 2.6 * s * dirZ, 0, 0, -Math.toDegrees(Math.atan2(dirZ, dirX)));
        double ro = 1.7 * s, rOut = 2.9 * s;
        v.raster(xr, new double[] {-rOut - 1, -rOut - 1, -1}, new double[] {rOut + 1, rOut + 1, 1}, (x, y, z) -> {
            double d = Math.hypot(x, y);
            return d >= ro && d <= rOut && Math.abs(z) <= 0.55 ? iron : null;
        }, false, true);
        double[] ringBottom = xr.fwd(2.3 * s, -1.6 * s, 0);
        v.chain(LandmarkVox.sag(ringBottom, new double[] {ix - 3, iy + 1.5, iz - 1}, 7 * s, 12), 2.6 * s, Math.max(0.7, 0.8 * s), iron);
        v.chest(ix + 1, iy + 1, iz, Direction.WEST, CARGO);
        v.barrel(ix + 2, iy + 1, iz + 1, "up", null);
    }

    /**
     * A boulder floating well clear of its island, pulled down by four taut void-iron chains to four bollards. On the side
     * with no chain a framed doorway with a soul lantern opens onto a ledge; drift roots hang from the ledge to the ground to
     * climb, and the doorway leads to a lined cache room in the boulder's heart.
     */
    static void anchorChained(LandmarkVox v, double s, int sd) {
        v.island(0, 0, 0, 17 * s, 14 * s, 14 * s, 18 + sd, false);
        BlockState stone = Blocks.END_STONE.defaultBlockState(), slate = b("voidslate"), vein = b("glowvein_end_stone");
        BlockState turf = b("pearlgrass_block"), grass = b("pearlgrass");
        BlockState brick = b("voidslate_bricks"), pol = b("polished_voidslate"), chis = b("chiseled_voidslate");
        BlockState rune = b("rune_voidslate"), iron = b("void_iron_block");
        int cy = r(22 * s);
        double rr = 8.5 * s, ryT = 6.5 * s, ryB = 9.5 * s;
        int n = (int) Math.ceil(rr * 1.3) + 2;
        // the boulder: an egg, flat-ish on top, tapering to a point below like a torn-off island
        boolean[][][] in = new boolean[2 * n + 1][2 * n + 1][2 * n + 1];
        for (int a = -n; a <= n; a++) {
            for (int y = -n; y <= n; y++) {
                for (int c = -n; c <= n; c++) {
                    double ry = y >= 0 ? ryT : ryB;
                    double taper = y < 0 ? 1 + 0.55 * (-y / ryB) : 1;
                    double ex = a * taper / rr, ey = y / ry, ez = c * taper / rr;
                    double d = Math.sqrt(ex * ex + ey * ey + ez * ez) + (noise(a / 3.0, y / 3.0, c / 3.0, 50 + sd) - 0.5) * 0.28;
                    in[a + n][y + n][c + n] = d <= 1;
                }
            }
        }
        for (int a = -n; a <= n; a++) {
            for (int y = -n; y <= n; y++) {
                for (int c = -n; c <= n; c++) {
                    if (!in[a + n][y + n][c + n]) {
                        continue;
                    }
                    boolean open = y + 1 > n || !in[a + n][y + 1 + n][c + n];
                    BlockState st;
                    if (open && y > 0) {
                        st = turf;
                    } else if (noise(a / 4.0, y / 2.0, c / 4.0, 51 + sd) > 0.6) {
                        st = slate;
                    } else {
                        st = hash(a, y, c, 52 + sd) < 0.05 ? vein : stone;
                    }
                    v.put(a, cy + y, c, st);
                    if (open && y > 0 && hash(a, y, c, 56 + sd) < 0.3) {
                        v.put(a, cy + y + 1, c, grass);
                    }
                }
            }
        }
        // roots hanging under it
        for (int a = -n; a <= n; a++) {
            for (int c = -n; c <= n; c++) {
                for (int y = -n; y < 0; y++) {
                    if (in[a + n][y + n][c + n]) {
                        if (hash(a, y, c, 54 + sd) < 0.4) {
                            v.roots(a, cy + y - 1, c, 2 + (int) (hash(c, a, 5, 55 + sd) * 6 * s));
                        }
                        break;
                    }
                }
            }
        }
        // four taut chains from eye plates on the boulder to bollards on the island (none on the doorway side, -x)
        for (int i = 0; i < 4; i++) {
            double ang = Math.toRadians(45 + i * 90);
            double ca = Math.cos(ang), sa = Math.sin(ang);
            int bx = r(ca * 13 * s), bz = r(sa * 10.5 * s);
            // bollard: brick pad, void iron post, polished cap
            for (int a = -2; a <= 2; a++) {
                for (int c = -2; c <= 2; c++) {
                    if (Math.abs(a) + Math.abs(c) <= 3) {
                        v.put(bx + a, 0, bz + c, brick);
                        v.put(bx + a, 1, bz + c, AIR);
                    }
                }
            }
            int postTop = 2 + r(s);
            for (int y = 1; y <= postTop; y++) {
                for (int a = 0; a <= 1; a++) {
                    for (int c = 0; c <= 1; c++) {
                        v.put(bx + a - (ca < 0 ? 1 : 0), y, bz + c - (sa < 0 ? 1 : 0), iron);
                    }
                }
            }
            for (int a = -1; a <= 2; a++) {
                for (int c = -1; c <= 2; c++) {
                    if ((a == -1 || a == 2) && (c == -1 || c == 2)) {
                        continue;
                    }
                    v.put(bx + a - (ca < 0 ? 1 : 0), postTop + 1, bz + c - (sa < 0 ? 1 : 0), pol);
                }
            }
            // eye plate where the chain meets the boulder
            double ex = ca * rr * 0.82, ey = cy - 3.5 * s, ez = sa * rr * 0.82;
            for (int a = -1; a <= 1; a++) {
                for (int y = -1; y <= 1; y++) {
                    for (int c = -1; c <= 1; c++) {
                        if (Math.abs(a) + Math.abs(y) + Math.abs(c) <= 2) {
                            v.put(r(ex) + a, r(ey) + y, r(ez) + c, iron);
                        }
                    }
                }
            }
            double[] top = {ex + 0.5 + ca * 1.5, ey + 0.5 - 1.0, ez + 0.5 + sa * 1.5};
            double[] bot = {bx + 0.5 - (ca < 0 ? 0.5 : -0.5), postTop + 1.5, bz + 0.5 - (sa < 0 ? 0.5 : -0.5)};
            v.chain(new double[][] {top, bot}, 2.6 * s, Math.max(0.8, 0.85 * s), iron);
        }
        // the hidden cache: a lined room in the heart, a tunnel out to a framed doorway on the -x face
        for (int a = -3; a <= 3; a++) {
            for (int y = -2; y <= 2; y++) {
                for (int c = -3; c <= 3; c++) {
                    boolean shell = Math.abs(a) == 3 || Math.abs(y) == 2 || Math.abs(c) == 3;
                    v.put(a, cy + y, c, !shell ? AIR : y == -2 ? pol : brick);
                }
            }
        }
        int mouth = 0;
        for (int a = -3; a >= -n; a--) {
            if (in[a + n][n][n]) {
                mouth = a;
            }
        }
        for (int a = -3; a >= mouth; a--) {
            for (int y = -2; y <= 2; y++) {
                for (int c = -2; c <= 2; c++) {
                    boolean shell = Math.abs(y) == 2 || Math.abs(c) == 2;
                    if (shell && !in[a + n][y + n][c + n]) {
                        continue;
                    }
                    v.put(a, cy + y, c, !shell ? AIR : y == -2 ? pol : brick);
                }
            }
        }
        // door frame on the face: chiseled keystone, rune jambs, a lantern under the lintel
        v.put(mouth, cy + 2, 0, chis);
        v.put(mouth, cy, -2, rune);
        v.put(mouth, cy, 2, rune);
        v.put(mouth + 1, cy + 1, 0, with(b("minecraft:soul_lantern"), "hanging", "true"));
        // ledge outside the doorway and a curtain of roots down to the ground
        for (int a = mouth - 2; a <= mouth - 1; a++) {
            for (int c = -1; c <= 1; c++) {
                v.put(a, cy - 2, c, pol);
            }
        }
        for (int a = mouth - 2; a <= mouth - 1; a++) {
            for (int c = -1; c <= 1; c++) {
                v.roots(a, cy - 3, c, cy - 4);
            }
        }
        // inside: chest on a dais against the far wall, lanterns, a rune block behind it
        v.put(2, cy - 1, 0, pol);
        v.chest(2, cy, 0, Direction.WEST, CACHE);
        v.put(3, cy, 0, rune);
        v.put(2, cy - 1, -2, with(b("minecraft:soul_lantern"), "hanging", "false"));
        v.put(2, cy - 1, 2, with(b("minecraft:soul_lantern"), "hanging", "false"));
        v.barrel(-1, cy - 1, 2, "up", null);
        v.barrel(-1, cy - 1, -2, "up", null);
    }
}
