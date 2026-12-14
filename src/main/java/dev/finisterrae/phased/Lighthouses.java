package dev.finisterrae.phased;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Void Lighthouse rules, read from data/&lt;ns&gt;/finisterrae/lighthouses/void_lighthouse.json: "range" (no natural
 * hostile spawns this close to a lit wick), "burn_ticks" per fuel item, "max_burn_ticks", "lens_radius". Fuel is the item
 * tag finisterrae:lighthouse_fuel. Lit wicks are kept in a per-dimension map with each wick's own range, so the spawn
 * check stays cheap.
 * Three more tables, each entry may name "requires_mod" and is skipped while that mod is missing:
 * finisterrae/lighthouse_fuels {"item", "burn_ticks"} gives one fuel its own burn time (and makes it a fuel even outside
 * the tag); finisterrae/lighthouse_lenses {"block", "range_bonus", "beam_colors": ["#rrggbb", ...]} lets a lens block
 * within lens_radius of a lit wick widen its range and split its beam into those colours; finisterrae/wick_charges
 * {"input", "output", "count"} turns one input item used on a lit wick into the output.
 */
public final class Lighthouses {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("lighthouses"), "finisterrae/lighthouses")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());
    public static final TagKey<Item> FUEL = TagKey.create(Registries.ITEM, FinisTerrae.id("lighthouse_fuel"));
    public static final int BEAM_COLOR = 0xFF26E7DB;
    public static final DataTable<JsonObject> FUELS = DataTables.registerJson(FinisTerrae.id("lighthouse_fuels"), "finisterrae/lighthouse_fuels")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());
    public static final DataTable<JsonObject> LENSES = DataTables.registerJson(FinisTerrae.id("lighthouse_lenses"), "finisterrae/lighthouse_lenses");
    public static final DataTable<JsonObject> CHARGES = DataTables.registerJson(FinisTerrae.id("wick_charges"), "finisterrae/wick_charges")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());
    /** per dimension: lit wick -> its guard range */
    private static final Map<ResourceKey<Level>, Map<BlockPos, Integer>> LIT = new ConcurrentHashMap<>();

    private Lighthouses() {}

    static void init() {
    }

    private static double n(String field, double fallback) {
        return TABLE.number(FinisTerrae.id("void_lighthouse"), field, fallback);
    }

    public static int range() {
        return (int) Math.round(n("range", 48));
    }

    public static int burnTicks() {
        return (int) Math.round(n("burn_ticks", 24000));
    }

    public static int maxBurnTicks() {
        return (int) Math.round(n("max_burn_ticks", 96000));
    }

    public static int lensRadius() {
        return (int) Math.round(n("lens_radius", 6));
    }

    static void track(ServerLevel level, BlockPos pos, boolean lit) {
        track(level, pos, lit, range());
    }

    static void track(ServerLevel level, BlockPos pos, boolean lit, int range) {
        if (lit) {
            LIT.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>()).put(pos.immutable(), range);
        } else {
            Map<BlockPos, Integer> map = LIT.get(level.dimension());
            if (map != null) {
                map.remove(pos);
            }
        }
    }

    /** True when the given spot is inside the range of a lit wick (each wick's own range, lens bonus included). */
    public static boolean guarded(ServerLevel level, double x, double y, double z) {
        return litWithin(level, x, y, z, -1);
    }

    /** True when a lit wick is within radius blocks of the given spot; a negative radius uses each wick's range. */
    public static boolean litWithin(ServerLevel level, double x, double y, double z, double radius) {
        Map<BlockPos, Integer> map = LIT.get(level.dimension());
        if (map == null || map.isEmpty()) {
            return false;
        }
        for (Map.Entry<BlockPos, Integer> e : new ArrayList<>(map.entrySet())) {
            BlockPos p = e.getKey();
            double r = radius < 0 ? e.getValue() : radius;
            if (p.distToCenterSqr(x, y, z) <= r * r) {
                BlockState s = level.isLoaded(p) ? level.getBlockState(p) : null;
                if (s != null && s.getBlock() instanceof LighthouseWickBlock && s.getValue(LighthouseWickBlock.LIT)) {
                    return true;
                }
                map.remove(p);
            }
        }
        return false;
    }

    /** Lit wicks in this dimension within radius of the spot. */
    public static List<BlockPos> litWicksNear(ServerLevel level, double x, double y, double z, double radius) {
        List<BlockPos> out = new ArrayList<>();
        Map<BlockPos, Integer> map = LIT.get(level.dimension());
        if (map != null) {
            for (BlockPos p : map.keySet()) {
                if (p.distToCenterSqr(x, y, z) <= radius * radius) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    /** The guard range of the lit wick at pos, or 0 when it is not lit. */
    public static int wickRange(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Integer> map = LIT.get(level.dimension());
        Integer r = map == null ? null : map.get(pos);
        return r == null ? 0 : r;
    }

    static boolean active(JsonObject o) {
        return !o.has("requires_mod") || dev.finisterrae.config.FTModules.modPresent(o.get("requires_mod").getAsString());
    }

    private static @Nullable JsonObject entryFor(DataTable<JsonObject> table, String field, ResourceLocation id) {
        for (JsonObject o : table.rawEntries().values()) {
            if (o.has(field) && id.toString().equals(o.get(field).getAsString()) && active(o)) {
                return o;
            }
        }
        return null;
    }

    /** True when the stack can fuel a wick: the fuel tag, or a lighthouse_fuels entry. */
    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FUEL) || entryFor(FUELS, "item", BuiltInRegistries.ITEM.getKey(stack.getItem())) != null);
    }

    /** Burn time one item of this stack gives. */
    public static int burnTicks(ItemStack stack) {
        JsonObject o = stack.isEmpty() ? null : entryFor(FUELS, "item", BuiltInRegistries.ITEM.getKey(stack.getItem()));
        return o != null && o.has("burn_ticks") ? o.get("burn_ticks").getAsInt() : burnTicks();
    }

    /** What a lit wick turns this stack into, or empty. */
    public static ItemStack charge(ItemStack stack) {
        JsonObject o = stack.isEmpty() ? null : entryFor(CHARGES, "input", BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (o == null || !o.has("output")) {
            return ItemStack.EMPTY;
        }
        ResourceLocation out = ResourceLocation.tryParse(o.get("output").getAsString());
        int count = o.has("count") ? o.get("count").getAsInt() : 1;
        return out == null ? ItemStack.EMPTY : BuiltInRegistries.ITEM.getOptional(out).map(i -> new ItemStack(i, count)).orElse(ItemStack.EMPTY);
    }

    public record Lens(int rangeBonus, int[] colors) {
        public static final Lens NONE = new Lens(0, new int[0]);
    }

    /** The lighthouse_lenses entry for a block, or {@link Lens#NONE}. */
    public static Lens lens(BlockState state) {
        JsonObject o = entryFor(LENSES, "block", BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (o == null) {
            return Lens.NONE;
        }
        int bonus = o.has("range_bonus") ? o.get("range_bonus").getAsInt() : 0;
        List<Integer> cs = new ArrayList<>();
        if (o.has("beam_colors") && o.get("beam_colors").isJsonArray()) {
            for (JsonElement e : o.getAsJsonArray("beam_colors")) {
                try {
                    cs.add(0xFF000000 | Integer.parseInt(e.getAsString().replace("#", ""), 16));
                } catch (RuntimeException ignored) {
                    // a bad colour is skipped
                }
            }
        }
        return new Lens(bonus, cs.stream().mapToInt(Integer::intValue).toArray());
    }

    static void spawnCheck(MobSpawnEvent.PositionCheck event) {
        MobSpawnType why = event.getSpawnType();
        if (why != MobSpawnType.NATURAL && why != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        if (event.getEntity().getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        if (guarded(event.getLevel().getLevel(), event.getX(), event.getY(), event.getZ())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }
}
