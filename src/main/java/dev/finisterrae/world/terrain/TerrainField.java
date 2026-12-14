package dev.finisterrae.world.terrain;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * The outer End's continents: where land is, how high its top and bottom sit, and which region biome owns each column.
 * Pure math over the world seed and the numbers in data/NS/finisterrae/end_terrain/*.json, so the same field drives the
 * density function (blocks) and the biome source (biomes). Everything here is per column; nothing depends on y.
 */
public final class TerrainField {
    /** Shape kinds the code knows. The numbers for each live in the JSON. */
    public enum Shape { PLAIN, OSSARIUM, EBB, NACRE, SEPIA, LANTERN, RIMWARD }

    /** One region type: its biome (and the low-ground biome for plain country), its shape and its numbers. */
    public record RegionType(String name, String biome, String lowBiome, double lowBelow, Shape shape, Map<String, Double> p) {
        double get(String key, double fallback) {
            Double v = p.get(key);
            return v == null ? fallback : v;
        }
    }

    /** Finds an Antipodes slab near a column: {centerX, centerZ, radius}, or null. */
    public interface SlabLookup {
        int[] slabNear(int x, int z);
    }

    /** One column: land weight (0 sea, 1 continent), solid run from bot to top, the region type index and its biome pick. */
    public static final class Column {
        public double land;
        public double top;
        public double bot;
        public double lam;
        public double continent;
        /** The island field here (above 0 on an island, below 0 in the void between islands; 1 with islands off). */
        public double island = 1;
        public int region = -1;
        public boolean low;
        public boolean hole;
    }

    // ---- parameters
    final boolean enabled;
    final double ringInner, ringOuter;
    final double continentScale, continentOffset, warpScale, warpAmount, coastWidth;
    final double regionSize, regionWarp, regionBlend;
    final double slabMargin, slabFade, slabWarp;
    final boolean islandsOn;
    final double bigSpacing, bigChance, bigMin, bigExtra, bigHeight;
    final double smallSpacing, smallChance, smallMin, smallExtra, smallHeight, smallClear;
    final double islandWarp, islandWarpScale, islandTaper, islandUnder;
    final List<RegionType> types;
    final int[] sequence;
    final int seqMul1, seqMul2, seqOffset;

    // ---- noise
    private final long seed;
    private final Map<String, SimplexNoise[]> noises = new HashMap<>();
    private final SlabLookup slabs;

    public TerrainField(JsonObject json, long seed, SlabLookup slabs) {
        this.seed = seed;
        this.slabs = slabs;
        this.enabled = !json.has("enabled") || json.get("enabled").getAsBoolean();
        JsonObject ring = obj(json, "main_island_ring");
        this.ringInner = num(ring, "inner", 1150);
        this.ringOuter = num(ring, "outer", 1550);
        JsonObject cont = obj(json, "continents");
        this.continentScale = num(cont, "scale", 1700);
        this.continentOffset = num(cont, "offset", -0.04);
        this.warpScale = num(cont, "warp_scale", 900);
        this.warpAmount = num(cont, "warp", 260);
        this.coastWidth = num(cont, "coast_width", 0.01);
        JsonObject reg = obj(json, "regions");
        this.regionSize = num(reg, "size", 700);
        this.regionWarp = num(reg, "warp", 220);
        this.regionBlend = num(reg, "blend", 40);
        JsonObject slab = obj(json, "antipodes_clearance");
        this.slabMargin = num(slab, "margin", 90);
        this.slabFade = num(slab, "fade", 60);
        this.slabWarp = num(slab, "warp", 0);
        JsonObject isl = obj(json, "islands");
        this.islandsOn = json.has("islands") && (!isl.has("enabled") || isl.get("enabled").getAsBoolean());
        this.bigSpacing = num(isl, "big_spacing", 360);
        this.bigChance = num(isl, "big_chance", 0.9);
        this.bigMin = num(isl, "big_min", 0.2);
        this.bigExtra = num(isl, "big_extra", 0.14);
        this.bigHeight = num(isl, "big_height", 0.5);
        this.smallSpacing = num(isl, "small_spacing", 90);
        this.smallChance = num(isl, "small_chance", 0.55);
        this.smallMin = num(isl, "small_min", 10);
        this.smallExtra = num(isl, "small_extra", 16);
        this.smallHeight = num(isl, "small_height", 0.22);
        this.smallClear = num(isl, "small_clear", 24);
        this.islandWarp = num(isl, "warp", 28);
        this.islandWarpScale = num(isl, "warp_scale", 90);
        this.islandTaper = num(isl, "taper", 0.18);
        this.islandUnder = num(isl, "under_taper", 0.4);

        this.types = new ArrayList<>();
        Map<String, Integer> index = new HashMap<>();
        JsonObject typesJson = obj(json, "types");
        for (Map.Entry<String, JsonElement> e : typesJson.entrySet()) {
            JsonObject t = e.getValue().getAsJsonObject();
            Map<String, Double> p = new HashMap<>();
            if (t.has("shape_params")) {
                for (Map.Entry<String, JsonElement> pe : t.getAsJsonObject("shape_params").entrySet()) {
                    p.put(pe.getKey(), pe.getValue().getAsDouble());
                }
            }
            Shape shape = Shape.valueOf(t.get("shape").getAsString().toUpperCase(java.util.Locale.ROOT));
            String low = t.has("low_biome") ? t.get("low_biome").getAsString() : null;
            index.put(e.getKey(), types.size());
            types.add(new RegionType(e.getKey(), t.get("biome").getAsString(), low, num(t, "low_below", 0.2), shape, p));
        }
        JsonArray seq = reg.has("sequence") ? reg.getAsJsonArray("sequence") : new JsonArray();
        this.sequence = new int[seq.size()];
        for (int i = 0; i < seq.size(); i++) {
            Integer k = index.get(seq.get(i).getAsString());
            if (k == null) {
                throw new IllegalArgumentException("regions.sequence names unknown type " + seq.get(i));
            }
            sequence[i] = k;
        }
        if (sequence.length == 0) {
            throw new IllegalArgumentException("regions.sequence is empty");
        }
        this.seqMul1 = (int) num(reg, "lattice_a", 4);
        this.seqMul2 = (int) num(reg, "lattice_b", 7);
        this.seqOffset = (int) Math.floorMod(seed ^ (seed >>> 29), sequence.length);
    }

    public boolean enabled() {
        return enabled;
    }

    public List<RegionType> types() {
        return types;
    }

    // ---- noise helpers

    private SimplexNoise[] octaves(String name, int count) {
        SimplexNoise[] n = noises.get(name);
        if (n == null || n.length < count) {
            n = new SimplexNoise[count];
            for (int o = 0; o < count; o++) {
                long s = seed * 31L + (name.hashCode() & 0xffffffffL) * 977L + o * 7919L;
                n[o] = new SimplexNoise(new XoroshiroRandomSource(s));
            }
            noises.put(name, n);
        }
        return n;
    }

    /** Pre-builds every noise so lookups from worker threads never write the map. */
    public TerrainField warm() {
        for (String n : new String[] {"cwx", "cwz", "continent", "rwx", "rwz", "edge", "roll", "mesa", "valley", "under",
            "plateau", "ridge", "shelf", "ring", "chan", "ink", "spire", "rift", "slabw", "iwx", "iwz"}) {
            octaves(n, 4);
        }
        return this;
    }

    private double fbm(String name, double x, double z, double scale, int oct) {
        SimplexNoise[] n = noises.get(name);
        double total = 0, amp = 1, norm = 0, f = 1;
        for (int o = 0; o < oct; o++) {
            total += amp * n[o].getValue(x * f / scale, z * f / scale);
            norm += amp;
            amp *= 0.5;
            f *= 2;
        }
        return total / norm;
    }

    private double n1(String name, double x, double z) {
        return noises.get(name)[0].getValue(x, z);
    }

    static double smooth(double a, double b, double x) {
        double t = (x - a) / (b - a);
        t = t < 0 ? 0 : (t > 1 ? 1 : t);
        return t * t * (3 - 2 * t);
    }

    static double hash(long a, long b, long s) {
        long n = (a * 374761393L + b * 668265263L + s * 2246822519L) & 0xffffffffL;
        n = ((n ^ (n >>> 13)) * 1274126177L) & 0xffffffffL;
        return ((n ^ (n >>> 16)) & 0xffffffffL) / 4294967295.0;
    }

    // ---- the field

    /** Fills the column at (x, z). */
    public void sample(int x, int z, Column out) {
        out.land = 0;
        out.region = -1;
        out.hole = false;
        out.low = false;
        out.island = 1;
        double dist = Math.sqrt((double) x * x + (double) z * z);
        double ring = smooth(ringInner, ringOuter, dist);
        if (ring <= 0) {
            return;
        }
        double wx = x + warpAmount * fbm("cwx", x, z, warpScale, 3);
        double wz = z + warpAmount * fbm("cwz", x, z, warpScale, 3);
        double c = fbm("continent", wx, wz, continentScale, 4) + continentOffset;
        // Near the main island the continents thin out to the vanilla ring of void and small islands.
        c -= (1 - ring) * 0.25;
        out.continent = c;
        double land = smooth(-coastWidth, coastWidth, c);
        if (land > 0 && slabs != null) {
            int[] s = slabs.slabNear(x, z);
            if (s != null) {
                // The edge wobbles so the gap round a slab reads as a ragged bay, not a drawn circle.
                double ds = Math.hypot(x - s[0], z - s[1]) + slabWarp * fbm("slabw", x, z, 140, 3);
                land *= smooth(s[2] + slabMargin, s[2] + slabMargin + slabFade, ds);
            }
        }
        out.land = land;
        if (land <= 0) {
            return;
        }
        // Separate floating islands inside the archipelago: c is cut down to the island field, so the sea between
        // islands goes negative (void) and every shape rises from its own island's shore.
        double rcx = x, rcz = z;
        boolean onIsland = false;
        if (islandsOn) {
            double[] is = islandAt(x, z);
            c = Math.min(c, is[0]);
            out.island = is[0];
            if (is[0] > -0.05) {
                rcx = is[1];
                rcz = is[2];
                onIsland = true;
            }
        }
        // Warped Voronoi regions. An island takes the region of its centre, so a whole island is one biome.
        double[] rg = regionAt(rcx, rcz);
        int t1 = (int) rg[0];
        int t2 = (int) rg[1];
        double w1 = onIsland ? 1 : rg[2];
        double[] s1 = shape(types.get(t1), x, z, c);
        double top = s1[0], bot = s1[1], lam = s1[2];
        boolean hole = s1[3] > 0;
        if (w1 < 1 && t2 != t1) {
            double[] s2 = shape(types.get(t2), x, z, c);
            top = top * w1 + s2[0] * (1 - w1);
            bot = bot * w1 + s2[1] * (1 - w1);
            lam = lam * w1 + s2[2] * (1 - w1);
            hole = hole && w1 > 0.85;
        }
        out.top = top;
        out.bot = bot;
        out.lam = lam;
        out.hole = hole;
        out.region = t1;
        RegionType rt = types.get(t1);
        out.low = rt.lowBiome != null && c < rt.lowBelow;
    }

    /** {type, second type, weight of the first} of the warped Voronoi regions at a point. */
    private double[] regionAt(double x, double z) {
        double rx = x + regionWarp * fbm("rwx", x, z, regionSize * 0.8, 3);
        double rz = z + regionWarp * fbm("rwz", x, z, regionSize * 0.8, 3);
        long cx = (long) Math.floor(rx / regionSize);
        long cz = (long) Math.floor(rz / regionSize);
        double d1 = Double.MAX_VALUE, d2 = Double.MAX_VALUE;
        long g1x = 0, g1z = 0, g2x = 0, g2z = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long gx = cx + dx, gz = cz + dz;
                double px = (gx + 0.15 + 0.7 * hash(gx, gz, 11)) * regionSize;
                double pz = (gz + 0.15 + 0.7 * hash(gx, gz, 12)) * regionSize;
                double d = Math.hypot(rx - px, rz - pz);
                if (d < d1) {
                    d2 = d1; g2x = g1x; g2z = g1z;
                    d1 = d; g1x = gx; g1z = gz;
                } else if (d < d2) {
                    d2 = d; g2x = gx; g2z = gz;
                }
            }
        }
        double edge = (d2 - d1) * 0.5;
        return new double[] {typeOf(g1x, g1z), typeOf(g2x, g2z), 0.5 + 0.5 * smooth(0, regionBlend, edge)};
    }

    /** Big islands on a jittered grid: {value, centre x, centre z}; value is 1 at the centre, 0 on the shore. */
    private double[] bigAt(double x, double z) {
        long cx = (long) Math.floor(x / bigSpacing);
        long cz = (long) Math.floor(z / bigSpacing);
        double best = -9, bx = x, bz = z;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long gx = cx + dx, gz = cz + dz;
                if (hash(gx, gz, 71) > bigChance) {
                    continue;
                }
                double px = (gx + 0.3 + 0.4 * hash(gx, gz, 72)) * bigSpacing;
                double pz = (gz + 0.3 + 0.4 * hash(gx, gz, 73)) * bigSpacing;
                double r = (bigMin + bigExtra * hash(gx, gz, 74)) * bigSpacing;
                double v = 1 - Math.hypot(x - px, z - pz) / r;
                if (v > best) {
                    best = v; bx = px; bz = pz;
                }
            }
        }
        return new double[] {best, bx, bz};
    }

    /** The island field in continent units: {value, centre x, centre z}. Positive on an island, negative in the void. */
    private double[] islandAt(int x, int z) {
        double wx = x + islandWarp * fbm("iwx", x, z, islandWarpScale, 2);
        double wz = z + islandWarp * fbm("iwz", x, z, islandWarpScale, 2);
        double[] big = bigAt(wx, wz);
        double val = big[0] * bigHeight;
        double ix = big[1], iz = big[2];
        long cx = (long) Math.floor(wx / smallSpacing);
        long cz = (long) Math.floor(wz / smallSpacing);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long gx = cx + dx, gz = cz + dz;
                if (hash(gx, gz, 81) > smallChance) {
                    continue;
                }
                double px = (gx + 0.2 + 0.6 * hash(gx, gz, 82)) * smallSpacing;
                double pz = (gz + 0.2 + 0.6 * hash(gx, gz, 83)) * smallSpacing;
                double r = smallMin + smallExtra * hash(gx, gz, 84);
                double d = Math.hypot(wx - px, wz - pz);
                if (d > r * 1.6) {
                    continue;
                }
                // Small islands keep clear of the big ones so the void between them stays open.
                double[] near = bigAt(px, pz);
                if (near[0] > -(r + smallClear) / (bigMin * bigSpacing)) {
                    continue;
                }
                double v = (1 - d / r) * smallHeight;
                if (v > val) {
                    val = v; ix = px; iz = pz;
                }
            }
        }
        return new double[] {Math.max(val, -1), ix, iz};
    }

    private int typeOf(long gx, long gz) {
        int k = (int) Math.floorMod(seqMul1 * gx + seqMul2 * gz + seqOffset, (long) sequence.length);
        return sequence[k];
    }

    /** {top, bot, lam, hole} for one region type at this column. */
    private double[] shape(RegionType t, int x, int z, double c) {
        double base = t.get("base", 52);
        double riseC = t.get("rise_c", 0.4);
        double inland = smooth(0, riseC, c);
        double ground = base + t.get("rise", 40) * inland + t.get("roll", 8) * fbm("roll", x, z, t.get("roll_scale", 160), 3);
        double top = ground;
        // Flat-topped mesas with steep sides.
        double mesaAmp = t.get("mesa", 0);
        if (mesaAmp != 0) {
            double m = fbm("mesa", x, z, t.get("mesa_scale", 280), 3);
            top += mesaAmp * smooth(t.get("mesa_lo", 0.12), t.get("mesa_hi", 0.18), m) * inland;
        }
        // Dry valleys winding across the high ground.
        double valley = t.get("valley", 0);
        if (valley != 0) {
            double v = Math.abs(fbm("valley", x, z, t.get("valley_scale", 420), 3));
            top -= valley * (1 - smooth(0, t.get("valley_width", 0.06), v)) * smooth(0.02, 0.15, c);
        }
        double lam = c + 0.01 * fbm("edge", x, z, 16, 2);
        double hole = 0;
        // Void rifts: narrow chasms cut clean through the continent, deep inland only.
        double riftW = t.get("rift_width", 0);
        if (riftW > 0) {
            double lo = t.get("rift_inland", 0.05);
            double w = riftW * smooth(lo, lo + 0.05, c);
            if (w > 0) {
                double v = Math.abs(fbm("rift", x, z, t.get("rift_scale", 520), 1));
                lam = Math.min(lam, (v - w) * 0.6);
            }
        }
        switch (t.shape) {
            case OSSARIUM -> {
                double p = fbm("plateau", x, z, t.get("plateau_scale", 220), 3);
                top += t.get("lift", 18) + t.get("plateau", 26) * smooth(t.get("plateau_lo", -0.05), t.get("plateau_hi", 0.0), p) * inland;
                double r = 1 - Math.abs(n1("ridge", x / t.get("ridge_scale", 90), z / t.get("ridge_scale", 90)));
                top += Math.pow(r, 8) * t.get("ridge", 20);
            }
            case EBB -> {
                lam = c + t.get("reach", 0.03) + 0.01 * fbm("edge", x, z, 16, 2);
                double s = fbm("shelf", x, z, t.get("shelf_scale", 300), 2);
                double steps = t.get("shelf_levels", 3);
                double level = Math.floor((s * 0.5 + 0.5) * steps);
                top = t.get("shelf_base", 46) + t.get("shelf_step", 4) * level + 0.6 * fbm("roll", x, z, 40, 2);
            }
            case NACRE -> {
                double[] rf = ringField(x, z, t.get("basin_spacing", 150), t);
                top = base + (top - base) * t.get("flatten", 0.6);
                top += t.get("rim", 18) * Math.pow(rf[0], 0.7) - t.get("basin", 14) * rf[1];
                hole = rf[2];
            }
            case SEPIA -> {
                double step = t.get("step", 7);
                top = base + step * Math.floor((top - base) / step);
            }
            case LANTERN -> {
                double cliff = (1 - smooth(0, t.get("cliff_reach", 0.1), c));
                if (islandsOn) {
                    // On islands the cliff is a sheer step set back from the shore, lifting the island's heart.
                    double at = islandTaper * 0.6;
                    cliff = smooth(at, at + 0.03, c);
                }
                top += t.get("cliff", 28) * cliff;
            }
            case RIMWARD -> {
                double ch = Math.abs(fbm("chan", x, z, t.get("channel_scale", 150), 3));
                double w = t.get("channel_width", 0.05);
                lam = Math.min(lam, (ch - w) * 0.6);
            }
            default -> {}
        }
        if (islandsOn && t.shape != Shape.LANTERN) {
            // Extra relief (plateaus, ridges, mesas, rims) fades out toward an island's shore, so no thin fins stand at the edge.
            top = ground + (top - ground) * smooth(0, islandTaper, c);
        }
        double depth = t.get("depth", 30) + t.get("depth_rise", 70) * inland;
        if (islandsOn) {
            // Undersides taper to a thin shore, so each island hangs like a cone over the void instead of a slab.
            depth *= 0.12 + 0.88 * Math.sqrt(smooth(0, islandUnder, c));
        }
        double bot = ground - depth - t.get("under", 12) * Math.abs(fbm("under", x, z, t.get("under_scale", 48), 3));
        if (t.shape == Shape.EBB) {
            bot = top - 6 - 40 * smooth(0, 0.3, c);
        }
        return new double[] {top, bot, lam, hole};
    }

    /** Round pearl basins on a jittered grid: {rim line 0..1, basin floor 0..1, 1 in the sinkhole}. */
    private double[] ringField(int x, int z, double spacing, RegionType t) {
        long cx = (long) Math.floor(x / spacing);
        long cz = (long) Math.floor(z / spacing);
        double ringV = 0, inside = 0, hole = 0;
        double holeR = t.get("sinkhole", 9);
        double wob = 6 * fbm("ring", x, z, 24, 2);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                long gx = cx + dx, gz = cz + dz;
                double px = (gx + 0.25 + 0.5 * hash(gx, gz, 61)) * spacing;
                double pz = (gz + 0.25 + 0.5 * hash(gx, gz, 62)) * spacing;
                double r = t.get("basin_min", 34) + t.get("basin_extra", 26) * hash(gx, gz, 63);
                double d0 = Math.hypot(x - px, z - pz);
                double d = d0 + wob;
                ringV = Math.max(ringV, Math.max(0, 1 - Math.abs(d - r) / 12.0));
                inside = Math.max(inside, smooth(r - 4, r - 16, d));
                if (d0 < holeR) {
                    hole = 1;
                }
            }
        }
        return new double[] {ringV, inside, hole};
    }

    // ---- JSON helpers

    static JsonObject obj(JsonObject o, String key) {
        return o.has(key) ? o.getAsJsonObject(key) : new JsonObject();
    }

    static double num(JsonObject o, String key, double fallback) {
        return o.has(key) ? o.get(key).getAsDouble() : fallback;
    }
}
