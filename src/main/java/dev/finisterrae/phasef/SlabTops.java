package dev.finisterrae.phasef;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What grows on top of each Antipodes slab, read from datapacks: data/NS/finisterrae/slab_tops/*.json, one top per file.
 * Each slab rolls once, by weight, from the seed and the slab's position, so the same slab always gets the same top.
 * <pre>
 * {
 *   "biome": "finisterrae:fallow",                       the biome laid over the slab top
 *   "centerpiece": "finisterrae:giant_fallow_tree",      placed feature put at the slab's middle (optional)
 *   "weight": 1,                                         chance against the other tops
 *   "enabled": true
 * }
 * </pre>
 * A top whose biome is not registered is skipped, so the roll falls to the others.
 */
public final class SlabTops {
    private static final Logger LOG = LoggerFactory.getLogger("finisterrae");
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("slab_tops"), "finisterrae/slab_tops");

    public record Top(ResourceLocation id, ResourceLocation biome, Optional<ResourceLocation> centerpiece, int weight) {}

    private SlabTops() {}

    static void init() {
        // the table registers when this class loads
    }

    /** Every enabled, well-formed top in id order. */
    public static List<Top> tops() {
        List<Map.Entry<ResourceLocation, JsonObject>> entries = new ArrayList<>(TABLE.rawEntries().entrySet());
        entries.sort(Comparator.comparing(e -> e.getKey().toString()));
        List<Top> out = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonObject> e : entries) {
            JsonObject j = e.getValue();
            try {
                if (j.has("enabled") && !j.get("enabled").getAsBoolean()) {
                    continue;
                }
                if (!j.has("biome")) {
                    LOG.warn("Slab tops: {} has no biome", e.getKey());
                    continue;
                }
                int weight = j.has("weight") ? j.get("weight").getAsInt() : 1;
                if (weight <= 0) {
                    continue;
                }
                Optional<ResourceLocation> centre = j.has("centerpiece")
                    ? Optional.of(ResourceLocation.parse(j.get("centerpiece").getAsString())) : Optional.empty();
                out.add(new Top(e.getKey(), ResourceLocation.parse(j.get("biome").getAsString()), centre, weight));
            } catch (RuntimeException ex) {
                LOG.warn("Slab tops: {} is malformed: {}", e.getKey(), ex.toString());
            }
        }
        return out;
    }

    /** The top for the slab at (slabX, slabZ); biomeExists filters out tops whose biome is missing. */
    public static Optional<Top> pick(long seed, int slabX, int slabZ, Predicate<ResourceLocation> biomeExists) {
        List<Top> tops = tops().stream().filter(t -> biomeExists.test(t.biome())).toList();
        int total = tops.stream().mapToInt(Top::weight).sum();
        if (total <= 0) {
            return Optional.empty();
        }
        long h = mix(seed ^ (slabX * 0x9E3779B97F4A7C15L) ^ (slabZ * 0xC2B2AE3D27D4EB4FL));
        int roll = (int) Math.floorMod(h, (long) total);
        for (Top t : tops) {
            roll -= t.weight();
            if (roll < 0) {
                return Optional.of(t);
            }
        }
        return Optional.of(tops.get(tops.size() - 1));
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
