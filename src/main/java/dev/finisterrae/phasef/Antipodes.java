package dev.finisterrae.phasef;

import com.fundamentum.biome.PossibleBiomesReset;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The Antipodes: a few giant floating end stone slabs far out in the End, one per square region of the world, each with
 * islands hanging underneath on chains. The slab's top takes the biome SlabTops picks for it, and that top's centrepiece
 * grows once at the slab's middle. Everything is read from data/NS/finisterrae/antipodes/slab.json (see the defaults in
 * {@link Rules}) and fixed per region by the world seed. Read once at server start, so a change needs a restart.
 * <p>
 * The slab is laid into each chunk right after vanilla builds its surface (NoiseBasedChunkGeneratorMixin), so every
 * neighbour chunk already has its part of the slab by the time features (the centrepiece) run.
 */
public final class Antipodes {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("antipodes"), "finisterrae/antipodes");
    public static final ResourceLocation RULES_ID = FinisTerrae.id("slab");

    private static volatile State state;

    private Antipodes() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, Antipodes::aboutToStart);
    }

    /** Every size and spacing value of the slabs. */
    public record Rules(int spacing, int jitter, int minOriginDistance, int radiusMin, int radiusMax, int islandLevel,
                        int heightMin, int heightMax, int thicknessMin, int thicknessMax, int edgeFalloff, int rimDrop,
                        double edgeNoise, double edgeNoiseScale, double undersideNoise, int islandsMin, int islandsMax,
                        int islandRadiusMin, int islandRadiusMax, int islandDropMin, int islandDropMax, double islandDepth,
                        int chainsPerIsland, BlockState top, BlockState body, BlockState island, BlockState chain) {

        static Rules read(JsonObject j) {
            int spacing = Math.max(800, i(j, "spacing", 3000));
            int radiusMax = Math.max(32, i(j, "radius", 1, 220));
            int radiusMin = Math.clamp(i(j, "radius", 0, 160), 16, radiusMax);
            double edgeNoise = d(j, "edge_noise", 24.0);
            // a slab may never leave its region: centre jitter is capped so the whole slab stays inside
            int room = spacing / 2 - radiusMax - (int) Math.ceil(edgeNoise) - 16;
            int jitter = Math.clamp(i(j, "jitter", 600), 0, Math.max(0, room));
            return new Rules(spacing, jitter, i(j, "min_origin_distance", 1600), radiusMin, radiusMax,
                i(j, "island_level", 64), i(j, "height_above_islands", 0, 56), i(j, "height_above_islands", 1, 72),
                i(j, "thickness", 0, 14), i(j, "thickness", 1, 22), Math.max(1, i(j, "edge_falloff", 40)), i(j, "rim_drop", 6),
                edgeNoise, Math.max(8.0, d(j, "edge_noise_scale", 48.0)), d(j, "underside_noise", 10.0),
                i(j, "islands", 0, 5), i(j, "islands", 1, 9), i(j, "island_radius", 0, 8), i(j, "island_radius", 1, 18),
                i(j, "island_drop", 0, 20), i(j, "island_drop", 1, 50), d(j, "island_depth", 1.3), i(j, "chains_per_island", 3),
                block(j, "top_block", "finisterrae:pearlgrass_block"), block(j, "body_block", "minecraft:end_stone"),
                block(j, "island_block", "minecraft:end_stone"), block(j, "chain_block", "minecraft:iron_chain"));
        }

        private static int i(JsonObject j, String k, int def) {
            return j.has(k) ? j.get(k).getAsInt() : def;
        }

        /** One end of a [min, max] pair. */
        private static int i(JsonObject j, String k, int idx, int def) {
            if (!j.has(k)) {
                return def;
            }
            if (j.get(k).isJsonArray()) {
                JsonArray a = j.getAsJsonArray(k);
                return a.get(Math.min(idx, a.size() - 1)).getAsInt();
            }
            return j.get(k).getAsInt();
        }

        private static double d(JsonObject j, String k, double def) {
            return j.has(k) ? j.get(k).getAsDouble() : def;
        }

        private static BlockState block(JsonObject j, String k, String def) {
            String id = j.has(k) ? j.get(k).getAsString() : def;
            Optional<Block> b = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id));
            if (b.isEmpty() || b.get() == Blocks.AIR) {
                LOG.warn("Antipodes: {} names block {}, which is not registered; using end stone", k, id);
                return Blocks.END_STONE.defaultBlockState();
            }
            return b.get().defaultBlockState();
        }
    }

    public record Island(int x, int z, int radius, int topY, int depth, List<long[]> chains) {}

    public record Slab(int regionX, int regionZ, int centerX, int centerZ, int radius, int topY, int thickness,
                       List<Island> islands, Optional<SlabTops.Top> top) {}

    /** One column of a slab: its solid run from bottom to top, both inclusive. */
    public record Column(int bottom, int top) {}

    private record State(Rules rules, long seed, BiomeSource source, SimplexNoise edge, SimplexNoise under,
                         Map<ResourceLocation, Holder<Biome>> topBiomes, Map<Long, Optional<Slab>> cache) {}

    // ---- queries

    public static boolean active() {
        return state != null;
    }

    public static boolean activeFor(BiomeSource source) {
        State s = state;
        return s != null && s.source == source;
    }

    public static Rules rules() {
        State s = state;
        return s == null ? null : s.rules;
    }

    public static long seed() {
        State s = state;
        return s == null ? 0L : s.seed;
    }

    /** The biomes the slab tops may use, for the End biome source's list of possible biomes. */
    public static List<Holder<Biome>> topBiomes() {
        State s = state;
        return s == null ? List.of() : List.copyOf(s.topBiomes.values());
    }

    /** The slab of the region holding this block column, whether or not the column is on it. */
    public static Optional<Slab> slabFor(int x, int z) {
        State s = state;
        if (s == null) {
            return Optional.empty();
        }
        return region(s, Math.floorDiv(x, s.rules.spacing), Math.floorDiv(z, s.rules.spacing));
    }

    /** The slab of region (rx, rz), if that region has one. */
    public static Optional<Slab> region(int rx, int rz) {
        State s = state;
        return s == null ? Optional.empty() : region(s, rx, rz);
    }

    /** The solid run of the slab at this column, or null off the slab. */
    public static Column column(Slab slab, int x, int z) {
        State s = state;
        return s == null ? null : column(s, slab, x, z);
    }

    /** The biome the slab top puts here, or null where no slab top is. */
    public static Holder<Biome> biomeAt(int x, int y, int z) {
        State s = state;
        if (s == null) {
            return null;
        }
        Optional<Slab> slab = region(s, Math.floorDiv(x, s.rules.spacing), Math.floorDiv(z, s.rules.spacing));
        if (slab.isEmpty() || slab.get().top.isEmpty()) {
            return null;
        }
        Slab sl = slab.get();
        if (y < sl.topY - sl.thickness - 16 || edgeDistance(s, sl, x, z) > sl.radius) {
            return null;
        }
        return s.topBiomes.get(sl.top.get().biome());
    }

    // ---- terrain

    /** Lays every slab, island and chain block that falls in this chunk. Called once per chunk at the surface step. */
    public static void fill(ChunkAccess chunk) {
        State s = state;
        if (s == null) {
            return;
        }
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        Optional<Slab> slab = region(s, Math.floorDiv(x0, s.rules.spacing), Math.floorDiv(z0, s.rules.spacing));
        if (slab.isEmpty()) {
            return;
        }
        Slab sl = slab.get();
        int reach = sl.radius + (int) Math.ceil(s.rules.edgeNoise) + 2;
        if (Math.abs(x0 + 8 - sl.centerX) > reach + 8 || Math.abs(z0 + 8 - sl.centerZ) > reach + 8) {
            return;
        }
        int minY = chunk.getMinBuildHeight(), maxY = chunk.getMaxBuildHeight() - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = x0 + dx, z = z0 + dz;
                Column c = column(s, sl, x, z);
                if (c == null) {
                    continue;
                }
                for (int y = Math.max(minY, c.bottom); y <= Math.min(maxY, c.top); y++) {
                    chunk.setBlockState(p.set(x, y, z), y == c.top ? s.rules.top : s.rules.body, false);
                }
                for (Island is : sl.islands) {
                    Column ic = islandColumn(s, is, x, z);
                    if (ic != null) {
                        for (int y = Math.max(minY, ic.bottom); y <= Math.min(maxY, ic.top); y++) {
                            chunk.setBlockState(p.set(x, y, z), s.rules.island, false);
                        }
                    }
                    for (long[] ch : is.chains) {
                        if (ch[0] == x && ch[1] == z) {
                            int from = ic != null ? ic.top + 1 : is.topY + 1;
                            for (int y = Math.max(minY, from); y < Math.min(maxY + 1, c.bottom); y++) {
                                chunk.setBlockState(p.set(x, y, z), s.rules.chain, false);
                            }
                        }
                    }
                }
            }
        }
    }

    private static double edgeDistance(State s, Slab sl, int x, int z) {
        double d = Math.sqrt(sq(x - sl.centerX) + sq(z - sl.centerZ));
        return d + s.rules.edgeNoise * s.edge.getValue(x / s.rules.edgeNoiseScale, z / s.rules.edgeNoiseScale);
    }

    private static Column column(State s, Slab sl, int x, int z) {
        Rules r = s.rules;
        double e = edgeDistance(s, sl, x, z);
        if (e > sl.radius) {
            return null;
        }
        double inner = sl.radius - r.edgeFalloff;
        double t = e <= inner ? 1.0 : Math.clamp(1.0 - (e - inner) / r.edgeFalloff, 0.0, 1.0);
        double smooth = t * t * (3 - 2 * t);
        int top = sl.topY - (int) Math.round((1 - smooth) * r.rimDrop)
            + (int) Math.round(s.under.getValue(x / 24.0 + 100, z / 24.0) * smooth);
        double under = r.undersideNoise * (0.5 + 0.5 * s.under.getValue(x / 40.0, z / 40.0)) * smooth;
        int depth = Math.max(2, (int) Math.round(sl.thickness * (0.25 + 0.75 * smooth) + under));
        return new Column(top - depth + 1, top);
    }

    private static Column islandColumn(State s, Island is, int x, int z) {
        double d = Math.sqrt(sq(x - is.x) + sq(z - is.z)) + 2.0 * s.edge.getValue(x / 12.0 + 50, z / 12.0);
        if (d > is.radius) {
            return null;
        }
        double f = 1.0 - d / is.radius;
        int top = is.topY - (int) Math.round((1 - f) * 2);
        int depth = Math.max(1, (int) Math.round(is.depth * Math.pow(f, 1.5)));
        return new Column(top - depth + 1, top);
    }

    private static double sq(double v) {
        return v * v;
    }

    // ---- the slab of each region, fixed by the seed

    private static Optional<Slab> region(State s, int rx, int rz) {
        return s.cache.computeIfAbsent(((long) rx << 32) ^ (rz & 0xFFFFFFFFL), k -> build(s, rx, rz));
    }

    private static Optional<Slab> build(State s, int rx, int rz) {
        Rules r = s.rules;
        RandomSource rand = RandomSource.create(mix(s.seed ^ (rx * 0x632BE59BD9B4E019L) ^ (rz * 0x85157AF5L) ^ 0x51AB5L));
        int cx = rx * r.spacing + r.spacing / 2 + jit(rand, r.jitter);
        int cz = rz * r.spacing + r.spacing / 2 + jit(rand, r.jitter);
        cx = (cx >> 4 << 4) + 8;
        cz = (cz >> 4 << 4) + 8;
        int radius = r.radiusMin + rand.nextInt(r.radiusMax - r.radiusMin + 1);
        if (Math.sqrt(sq(cx) + sq(cz)) - radius - r.edgeNoise < r.minOriginDistance) {
            return Optional.empty();
        }
        int topY = r.islandLevel + range(rand, r.heightMin, r.heightMax);
        int thickness = range(rand, r.thicknessMin, r.thicknessMax);
        List<Island> islands = new ArrayList<>();
        int want = range(rand, r.islandsMin, r.islandsMax);
        for (int k = 0, tries = 0; k < want && tries < want * 12; tries++) {
            int ir = range(rand, r.islandRadiusMin, r.islandRadiusMax);
            double a = rand.nextDouble() * Math.PI * 2;
            double dist = (0.15 + 0.6 * rand.nextDouble()) * radius;
            int ix = (int) Math.round(cx + Math.cos(a) * dist), iz = (int) Math.round(cz + Math.sin(a) * dist);
            boolean clear = true;
            for (Island o : islands) {
                clear &= Math.sqrt(sq(ix - o.x) + sq(iz - o.z)) > ir + o.radius + 6;
            }
            if (!clear) {
                continue;
            }
            int iy = topY - thickness - range(rand, r.islandDropMin, r.islandDropMax);
            List<long[]> chains = new ArrayList<>();
            double a0 = rand.nextDouble() * Math.PI * 2;
            for (int c = 0; c < r.chainsPerIsland; c++) {
                double ca = a0 + Math.PI * 2 * c / r.chainsPerIsland;
                chains.add(new long[] {Math.round(ix + Math.cos(ca) * ir * 0.5), Math.round(iz + Math.sin(ca) * ir * 0.5)});
            }
            islands.add(new Island(ix, iz, ir, iy, Math.max(3, (int) Math.round(ir * r.islandDepth)), List.copyOf(chains)));
            k++;
        }
        Optional<SlabTops.Top> top = SlabTops.pick(s.seed, rx, rz, id -> s.topBiomes.containsKey(id));
        return Optional.of(new Slab(rx, rz, cx, cz, radius, topY, thickness, List.copyOf(islands), top));
    }

    private static int jit(RandomSource rand, int jitter) {
        return jitter <= 0 ? 0 : rand.nextInt(2 * jitter + 1) - jitter;
    }

    private static int range(RandomSource rand, int min, int max) {
        return max <= min ? min : min + rand.nextInt(max - min + 1);
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    // ---- server start

    private static void aboutToStart(ServerAboutToStartEvent event) {
        state = null;
        MinecraftServer server = event.getServer();
        LevelStem stem = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.END);
        if (stem == null) {
            return;
        }
        ChunkGenerator generator = stem.generator();
        BiomeSource source = generator.getBiomeSource();
        if (!(source instanceof TheEndBiomeSource)) {
            LOG.info("Antipodes: the End uses {}, slabs skipped", source.getClass().getName());
            return;
        }
        if (!dev.finisterrae.world.terrain.TerrainC.usesEndTerrain(generator)) {
            // Another mod or pack owns the End terrain; TerrainC logs the one line for this.
            return;
        }
        JsonObject j = TABLE.raw(RULES_ID);
        if (j == null || (j.has("enabled") && !j.get("enabled").getAsBoolean())) {
            LOG.info("Antipodes: no slab rules, slabs off");
            return;
        }
        Rules rules;
        try {
            rules = Rules.read(j);
        } catch (RuntimeException ex) {
            LOG.warn("Antipodes: slab rules are malformed: {}", ex.toString());
            return;
        }
        HolderLookup.RegistryLookup<Biome> biomes = server.registryAccess().lookupOrThrow(Registries.BIOME);
        Map<ResourceLocation, Holder<Biome>> tops = new HashMap<>();
        for (SlabTops.Top t : SlabTops.tops()) {
            biomes.get(ResourceKey.create(Registries.BIOME, t.biome())).ifPresent(h -> tops.put(t.biome(), h));
        }
        long seed = server.getWorldData().worldGenOptions().seed();
        SimplexNoise edge = new SimplexNoise(RandomSource.create(seed ^ 0xA471B0DE5L));
        SimplexNoise under = new SimplexNoise(RandomSource.create(seed ^ 0x5DEB0770L));
        state = new State(rules, seed, source, edge, under, Map.copyOf(tops), new ConcurrentHashMap<>());
        ((PossibleBiomesReset) source).fundamentum$resetPossibleBiomes();
        generator.refreshFeaturesPerStep();
        LOG.info("Antipodes: slabs every {} blocks, tops {}", rules.spacing, tops.keySet());
    }

    /** For the tests: whether a biome id is one the slab tops may use. */
    public static Predicate<ResourceLocation> topBiomeExists() {
        State s = state;
        return s == null ? id -> false : s.topBiomes::containsKey;
    }
}
