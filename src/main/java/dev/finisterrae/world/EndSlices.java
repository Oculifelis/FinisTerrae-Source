package dev.finisterrae.world;

import com.fundamentum.biome.PossibleBiomesReset;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * End biome slices, read from datapacks: data/NS/finisterrae/end_slices/*.json, one slice per file. Each slice takes part
 * of the area of the outer End biomes it shares with. Placed once per world load at server start, so a change needs a
 * restart. The End's height value (vanilla's erosion) is about 0.25 and up on highlands, -0.0625 to 0.25 on midlands,
 * -0.21875 to -0.0625 on barrens and lower on small islands.
 * <pre>
 * {
 *   "biome": "finisterrae:pearlgrass_downs",
 *   "share": ["minecraft:end_highlands", "#some:tag"],  biomes or tags whose area is split; missing means any outer End biome
 *   "height": [-0.1, 0.4],                              only where the End height value is in this range
 *   "weight": 0.4,                                      the fraction of the matching area the slice takes
 *   "side": "high",                                     which end of the slice noise it takes: high, low or middle
 *   "scale": 160,                                       patch size in blocks
 *   "enabled": true
 * }
 * </pre>
 * Slices apply in id order, so a later slice can share with an earlier one's biome.
 */
public final class EndSlices {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("end_slices"), "finisterrae/end_slices");
    private static final ResourceKey<Biome> THE_END = ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("the_end"));

    private EndSlices() {}

    public enum Side { HIGH, LOW, MIDDLE }

    /** A slice ready to use: its biome, which hosts it splits, its height band and its share of the noise. */
    public record Slice(ResourceLocation id, Holder<Biome> biome, Predicate<Holder<Biome>> host, double minHeight, double maxHeight,
                        double weight, Side side, SimplexNoise noise, double scale) {
        public boolean takes(Holder<Biome> current, double height, int blockX, int blockZ) {
            if (height < minHeight || height > maxHeight || !host.test(current)) {
                return false;
            }
            double n = (noise.getValue(blockX / scale, blockZ / scale) + 1.0) * 0.5;
            return switch (side) {
                case HIGH -> n >= 1.0 - weight;
                case LOW -> n < weight;
                case MIDDLE -> Math.abs(n - 0.5) < weight * 0.5;
            };
        }
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, EndSlices::aboutToStart);
    }

    /** The biome a slice puts at this spot, or the vanilla one. */
    public static Holder<Biome> apply(List<Slice> slices, Holder<Biome> vanilla, double height, int blockX, int blockZ) {
        Holder<Biome> current = vanilla;
        for (Slice s : slices) {
            if (s.takes(current, height, blockX, blockZ)) {
                current = s.biome();
            }
        }
        return current;
    }

    private static void aboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        LevelStem stem = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.END);
        if (stem == null) {
            return;
        }
        ChunkGenerator generator = stem.generator();
        BiomeSource source = generator.getBiomeSource();
        if (!(source instanceof TheEndBiomeSource)) {
            LOG.info("End slices: the End uses {}, slices skipped", source.getClass().getName());
            return;
        }
        // Another mod or pack owns the End terrain: keep the biomes by position, drop the height bands, which only fit
        // our terrain. TerrainC logs the one line for this.
        boolean biomeOnly = !dev.finisterrae.world.terrain.TerrainC.usesEndTerrain(generator);
        HolderLookup.RegistryLookup<Biome> biomes = server.registryAccess().lookupOrThrow(Registries.BIOME);
        long seed = server.getWorldData().worldGenOptions().seed();
        List<Map.Entry<ResourceLocation, JsonObject>> entries = new ArrayList<>(TABLE.rawEntries().entrySet());
        entries.sort(Comparator.comparing(e -> e.getKey().toString()));
        List<Slice> slices = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonObject> e : entries) {
            try {
                Slice s = compile(e.getKey(), e.getValue(), biomes, seed, biomeOnly);
                if (s != null) {
                    slices.add(s);
                }
            } catch (RuntimeException ex) {
                LOG.warn("End slices: {} is malformed: {}", e.getKey(), ex.toString());
            }
        }
        ((EndSliced) source).finisterrae$setSlices(List.copyOf(slices));
        ((PossibleBiomesReset) source).fundamentum$resetPossibleBiomes();
        generator.refreshFeaturesPerStep();
        if (!biomeOnly) {
            LOG.info("End slices: {} placed in the End", slices.size());
        }
    }

    private static Slice compile(ResourceLocation id, JsonObject j, HolderLookup.RegistryLookup<Biome> biomes, long seed, boolean biomeOnly) {
        if (j.has("enabled") && !j.get("enabled").getAsBoolean()) {
            return null;
        }
        if (!j.has("biome")) {
            LOG.warn("End slices: {} has no biome", id);
            return null;
        }
        String biomeId = j.get("biome").getAsString();
        Optional<Holder.Reference<Biome>> biome = biomes.get(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(biomeId)));
        if (biome.isEmpty()) {
            LOG.warn("End slices: {} names biome {}, which is not registered", id, biomeId);
            return null;
        }
        Predicate<Holder<Biome>> host = h -> !h.is(THE_END);
        if (j.has("share")) {
            JsonElement share = j.get("share");
            JsonArray list = new JsonArray();
            if (share.isJsonArray()) {
                list = share.getAsJsonArray();
            } else {
                list.add(share);
            }
            List<Predicate<Holder<Biome>>> any = new ArrayList<>();
            for (JsonElement el : list) {
                String s = el.getAsString();
                if (s.startsWith("#")) {
                    TagKey<Biome> tag = TagKey.create(Registries.BIOME, ResourceLocation.parse(s.substring(1)));
                    any.add(h -> h.is(tag));
                } else {
                    ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, ResourceLocation.parse(s));
                    any.add(h -> h.is(key));
                }
            }
            Predicate<Holder<Biome>> base = host;
            host = h -> base.test(h) && any.stream().anyMatch(p -> p.test(h));
        }
        double min = -Double.MAX_VALUE;
        double max = Double.MAX_VALUE;
        if (j.has("height") && !biomeOnly) {
            JsonArray h = j.getAsJsonArray("height");
            min = h.get(0).getAsDouble();
            max = h.get(1).getAsDouble();
        }
        double weight = j.has("weight") ? Math.clamp(j.get("weight").getAsDouble(), 0.0, 1.0) : 0.5;
        Side side = j.has("side") ? Side.valueOf(j.get("side").getAsString().toUpperCase(Locale.ROOT)) : Side.HIGH;
        double scale = j.has("scale") ? Math.max(8.0, j.get("scale").getAsDouble()) : 160.0;
        SimplexNoise noise = new SimplexNoise(RandomSource.create(seed ^ (id.toString().hashCode() * 0x9E3779B97F4A7C15L)));
        return new Slice(id, biome.get(), host, min, max, weight, side, noise, scale);
    }
}
