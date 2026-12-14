package dev.finisterrae.edge;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

/**
 * The void fishing catch table, read from datapacks: data/&lt;ns&gt;/finisterrae/void_catches/*.json, one catch per file.
 * <pre>
 * {
 *   "weight": 10,                                   chance against the other catches that pass their conditions
 *   "loot_table": "finisterrae:gameplay/void_fishing/driftfin",
 *   "serpent": false,                               true: the bite is a serpent and starts a tug of war
 *   "biomes": ["minecraft:end_highlands", "#minecraft:is_end"],   any of these (empty or missing: anywhere)
 *   "min_y": -64, "max_y": 320,                     height of the bobber
 *   "min_rod_tier": 1,                              the rod's "tier" from finisterrae/gear
 *   "offhand": "#finisterrae:void_lures"            an item or item tag the angler must hold in the other hand
 *   "night": true,                                  only while it is night in the overworld (false: only by day)
 *   "moon_phases": [0],                             only on these overworld moon phases (0 full moon ... 4 new moon)
 *   "requires_mod": "mariculture"                   only while this mod is loaded (for catches of other mods' fish)
 *   "under_antipodes": true                         only under an Antipodes slab, below its underside
 *   "near_structure": {"structure": "finisterrae:lightfall", "radius": 32}   only this close to that structure
 *   "display": ["minecraft:ender_pearl"]          items recipe viewers show for this catch (default: the item named
 *                                                 like the entry, when there is one)
 * }
 * </pre>
 */
public final class VoidCatches {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("void_catches"), "finisterrae/void_catches")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());

    private VoidCatches() {}

    public static void init() {
    }

    /** One catch that passed its conditions. */
    public record Catch(ResourceLocation id, ResourceKey<LootTable> lootTable, boolean serpent) {}

    public static @Nullable Catch roll(RandomSource random, Holder<Biome> biome, int x, double y, int z, int rodTier, @Nullable Player angler,
                                       long overworldTime) {
        List<Map.Entry<ResourceLocation, JsonObject>> pass = new ArrayList<>();
        int total = 0;
        for (Map.Entry<ResourceLocation, JsonObject> e : TABLE.rawEntries().entrySet()) {
            JsonObject j = e.getValue();
            if (!j.has("loot_table") || !passes(j, biome, x, y, z, rodTier, angler, overworldTime)) {
                continue;
            }
            int w = num(j, "weight", 1);
            if (w > 0) {
                pass.add(e);
                total += w;
            }
        }
        if (total <= 0) {
            return null;
        }
        int r = random.nextInt(total);
        for (Map.Entry<ResourceLocation, JsonObject> e : pass) {
            r -= num(e.getValue(), "weight", 1);
            if (r < 0) {
                JsonObject j = e.getValue();
                ResourceLocation table = ResourceLocation.parse(j.get("loot_table").getAsString());
                return new Catch(e.getKey(), ResourceKey.create(Registries.LOOT_TABLE, table),
                    j.has("serpent") && j.get("serpent").getAsBoolean());
            }
        }
        return null;
    }

    /**
     * A fish species to spawn swimming free here: a common catch (weight 15 or more, no bait or rod needed) that passes
     * its rules for this spot, picked by weight. Falls back to any common fish when none fits the biome.
     */
    public static @Nullable String swimmer(RandomSource random, Holder<Biome> biome, int x, double y, int z, long overworldTime,
                                           java.util.function.Predicate<String> known) {
        for (boolean strict : new boolean[] {true, false}) {
            List<Map.Entry<ResourceLocation, JsonObject>> pass = new ArrayList<>();
            int total = 0;
            for (Map.Entry<ResourceLocation, JsonObject> e : TABLE.rawEntries().entrySet()) {
                JsonObject j = e.getValue();
                int w = num(j, "weight", 1);
                if (w < 15 || j.has("offhand") || j.has("requires_mod") || num(j, "min_rod_tier", 0) > 1
                    || !known.test(e.getKey().getPath())) {
                    continue;
                }
                if (strict && !passes(j, biome, x, y, z, 1, null, overworldTime)) {
                    continue;
                }
                pass.add(e);
                total += w;
            }
            if (total > 0) {
                int r = random.nextInt(total);
                for (Map.Entry<ResourceLocation, JsonObject> e : pass) {
                    r -= num(e.getValue(), "weight", 1);
                    if (r < 0) {
                        return e.getKey().getPath();
                    }
                }
            }
        }
        return null;
    }

    /** True when a start of this structure has its bounding box within radius blocks of the spot (loaded chunks only). */
    static boolean nearStructure(net.minecraft.server.level.ServerLevel level, ResourceLocation id, int x, int y, int z, int radius) {
        var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
        if (structure == null) {
            return false;
        }
        int cr = (radius >> 4) + 1;
        int cx = x >> 4, cz = z >> 4;
        for (int dx = -cr; dx <= cr; dx++) {
            for (int dz = -cr; dz <= cr; dz++) {
                if (!level.hasChunk(cx + dx, cz + dz)) {
                    continue;
                }
                for (var start : level.structureManager().startsForStructure(new net.minecraft.world.level.ChunkPos(cx + dx, cz + dz),
                    st -> st == structure)) {
                    if (start.isValid() && start.getBoundingBox().inflatedBy(radius).isInside(new net.minecraft.core.BlockPos(x, y, z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean passes(JsonObject j, Holder<Biome> biome, int x, double y, int z, int rodTier, @Nullable Player angler,
                                  long time) {
        if (j.has("under_antipodes") && j.get("under_antipodes").getAsBoolean() != underAntipodes(x, y, z)) {
            return false;
        }
        if (j.has("requires_mod") && !dev.finisterrae.config.FTModules.modPresent(j.get("requires_mod").getAsString())) {
            return false;
        }
        if (j.has("night")) {
            long t = Math.floorMod(time, 24000L);
            if ((t >= 13000L && t < 23000L) != j.get("night").getAsBoolean()) {
                return false;
            }
        }
        if (j.has("moon_phases") && j.get("moon_phases").isJsonArray()) {
            int phase = (int) Math.floorMod(time / 24000L, 8L);
            boolean any = false;
            for (JsonElement el : j.getAsJsonArray("moon_phases")) {
                any |= el.getAsInt() == phase;
            }
            if (!any) {
                return false;
            }
        }
        if (y < num(j, "min_y", Integer.MIN_VALUE) || y > num(j, "max_y", Integer.MAX_VALUE)) {
            return false;
        }
        if (rodTier < num(j, "min_rod_tier", 0)) {
            return false;
        }
        if (j.has("biomes") && j.get("biomes").isJsonArray()) {
            JsonArray list = j.getAsJsonArray("biomes");
            if (!list.isEmpty()) {
                boolean any = false;
                for (JsonElement el : list) {
                    String s = el.getAsString();
                    if (s.startsWith("#") ? biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(s.substring(1))))
                        : biome.is(ResourceLocation.parse(s))) {
                        any = true;
                        break;
                    }
                }
                if (!any) {
                    return false;
                }
            }
        }
        if (j.has("near_structure") && j.get("near_structure").isJsonObject()) {
            JsonObject ns = j.getAsJsonObject("near_structure");
            if (angler == null || !(angler.level() instanceof net.minecraft.server.level.ServerLevel sl)
                || !nearStructure(sl, ResourceLocation.parse(ns.get("structure").getAsString()), x, (int) y, z,
                    ns.has("radius") ? ns.get("radius").getAsInt() : 32)) {
                return false;
            }
        }
        if (j.has("offhand")) {
            if (angler == null) {
                return false;
            }
            String s = j.get("offhand").getAsString();
            ItemStack off = angler.getOffhandItem();
            boolean ok = s.startsWith("#") ? off.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(s.substring(1))))
                : BuiltInRegistries.ITEM.getKey(off.getItem()).equals(ResourceLocation.parse(s));
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /** True under an Antipodes slab: the column is on the slab and the spot is below its underside. */
    public static boolean underAntipodes(int x, double y, int z) {
        java.util.Optional<dev.finisterrae.phasef.Antipodes.Slab> slab = dev.finisterrae.phasef.Antipodes.slabFor(x, z);
        if (slab.isEmpty()) {
            return false;
        }
        dev.finisterrae.phasef.Antipodes.Column c = dev.finisterrae.phasef.Antipodes.column(slab.get(), x, z);
        return c != null && y < c.bottom();
    }

    private static int num(JsonObject j, String field, int fallback) {
        return j.has(field) ? (int) Math.round(j.get(field).getAsDouble()) : fallback;
    }
}
