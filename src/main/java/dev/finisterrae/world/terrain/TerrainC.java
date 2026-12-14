package dev.finisterrae.world.terrain;

import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import com.fundamentum.biome.PossibleBiomesReset;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.Antipodes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Terrain C: the outer End as continents in a void sea, read from data/NS/finisterrae/end_terrain/*.json (the last file
 * by id wins). Built once per world load at server start, after the Antipodes, so a change needs a restart. The End's
 * noise settings call it through the finisterrae:end_terrain density function, and the End biome source asks it for the
 * region biome of each continent column. With "enabled": false, or when the End uses another biome source, the End
 * stays vanilla.
 */
public final class TerrainC {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("end_terrain"), "finisterrae/end_terrain");

    /** The live field and the biome each region type resolves to. */
    public record State(TerrainField field, BiomeSource source, List<Holder<Biome>> biomes, List<Holder<Biome>> lowBiomes,
                        boolean slicesInSea) {}

    private static volatile State state;

    private TerrainC() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, TerrainC::aboutToStart);
    }

    public static State state() {
        return state;
    }

    public static TerrainField field() {
        State s = state;
        return s == null ? null : s.field;
    }

    public static boolean activeFor(BiomeSource source) {
        State s = state;
        return s != null && s.source == source;
    }

    /** Every biome the regions may place, for the End biome source's possible biomes. */
    public static List<Holder<Biome>> regionBiomes() {
        State s = state;
        if (s == null) {
            return List.of();
        }
        List<Holder<Biome>> all = new ArrayList<>(s.biomes);
        for (Holder<Biome> h : s.lowBiomes) {
            if (h != null) {
                all.add(h);
            }
        }
        return all;
    }

    /** The region biome of a continent column, or null in the void sea (vanilla picks there). */
    public static Holder<Biome> biomeAt(int blockX, int blockZ) {
        State s = state;
        if (s == null) {
            return null;
        }
        TerrainField.Column c = ColumnCache.get(s.field, blockX, blockZ);
        if (c.land < 0.5 || c.region < 0) {
            return null;
        }
        if (c.low) {
            Holder<Biome> low = s.lowBiomes.get(c.region);
            if (low != null) {
                return low;
            }
        }
        return s.biomes.get(c.region);
    }

    private static void aboutToStart(ServerAboutToStartEvent event) {
        state = null;
        ColumnCache.invalidate();
        MinecraftServer server = event.getServer();
        LevelStem stem = server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM).getValue(LevelStem.END);
        if (stem == null) {
            return;
        }
        ChunkGenerator generator = stem.generator();
        BiomeSource source = generator.getBiomeSource();
        if (!(source instanceof TheEndBiomeSource)) {
            LOG.info("Terrain C: the End uses {}, continents skipped", source.getClass().getName());
            return;
        }
        if (!usesEndTerrain(generator)) {
            LOG.info("Terrain C: the End noise settings do not call finisterrae:end_terrain (another mod or pack replaced them), continents, height bands and Antipodes slabs skipped; Finis Terrae biomes are kept and placed by position");
            return;
        }
        List<Map.Entry<Identifier, JsonObject>> entries = new ArrayList<>(TABLE.rawEntries().entrySet());
        if (entries.isEmpty()) {
            return;
        }
        entries.sort(Comparator.comparing(e -> e.getKey().toString()));
        Map.Entry<Identifier, JsonObject> pick = entries.get(entries.size() - 1);
        long seed = server.getWorldGenSettings().options().seed();
        try {
            TerrainField field = new TerrainField(pick.getValue(), seed, (x, z) -> {
                if (!Antipodes.activeFor(source)) {
                    return null;
                }
                Optional<Antipodes.Slab> slab = Antipodes.slabFor(x, z);
                return slab.map(sl -> new int[] {sl.centerX(), sl.centerZ(), sl.radius()}).orElse(null);
            }).warm();
            if (!field.enabled()) {
                LOG.info("Terrain C: {} is disabled, the End stays vanilla", pick.getKey());
                return;
            }
            HolderLookup.RegistryLookup<Biome> reg = server.registryAccess().lookupOrThrow(Registries.BIOME);
            List<Holder<Biome>> biomes = new ArrayList<>();
            List<Holder<Biome>> lows = new ArrayList<>();
            for (TerrainField.RegionType t : field.types()) {
                biomes.add(biome(reg, t.biome()));
                lows.add(t.lowBiome() == null ? null : biome(reg, t.lowBiome()));
            }
            boolean slices = pick.getValue().has("slices_in_sea") && pick.getValue().get("slices_in_sea").getAsBoolean();
            state = new State(field, source, List.copyOf(biomes), java.util.Collections.unmodifiableList(lows), slices);
            ((PossibleBiomesReset) source).fundamentum$resetPossibleBiomes();
            generator.refreshFeaturesPerStep();
            LOG.info("Terrain C: continents on from {}, {} region types", pick.getKey(), biomes.size());
        } catch (RuntimeException ex) {
            LOG.warn("Terrain C: {} is malformed, the End stays vanilla: {}", pick.getKey(), ex.toString());
            state = null;
        }
    }

    private static void findEndTerrain(DensityFunction f, boolean[] found) {
        DensityFunction g = DfRewriteRule.INLINE_REFERENCE.rewrite(f);
        if (g instanceof EndTerrainDensity) {
            found[0] = true;
            return;
        }
        g.rewriteChildren(c -> {
            if (!found[0]) {
                findEndTerrain(c, found);
            }
            return c;
        });
    }

    /**
     * True when the End's noise settings still route their final density through finisterrae:end_terrain. Another End
     * terrain mod or pack that replaces minecraft:end noise settings turns the continents off, so region biomes never
     * land on terrain they were not made for.
     */
    public static boolean usesEndTerrain(ChunkGenerator generator) {
        if (!(generator instanceof NoiseBasedChunkGenerator noise)) {
            return false;
        }
        boolean[] found = {false};
        try {
            findEndTerrain(noise.generatorSettings().value().noiseRouter().finalDensity(), found);
        } catch (RuntimeException ex) {
            LOG.warn("Terrain C: could not read the End noise settings: {}", ex.toString());
            return false;
        }
        return found[0];
    }

    private static Holder<Biome> biome(HolderLookup.RegistryLookup<Biome> reg, String id) {
        ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, Identifier.parse(id));
        return reg.get(key).orElseThrow(() -> new IllegalArgumentException("unknown biome " + id));
    }
}
