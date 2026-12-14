package dev.finisterrae.phasee;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Rift rules, read from data/&lt;ns&gt;/finisterrae/rift_rules/*.json. Every file is its own rule and opens rifts on its
 * own count. Where and when rifts open: "dimension", "biomes" (ids or #tags), "night_start"/"night_end" (overworld clock
 * ticks), "per_night", "check_ticks", "chance" (per player per check), "distance_min"/"distance_max" from the player,
 * "min_y"/"max_y", "hover" (blocks above the ground), "max_ground_gap", "max_near" rifts within "near_radius" blocks.
 * What a rift does: "open_ticks" before the first wave, "waves" (lists of {"mob", "count"}), "wave_gap_ticks",
 * "spawn_spread", "lifetime_ticks", "shards_min"/"shards_max". Closing: a player holding an item in the tag
 * finisterrae:rift_closers within "close_range", facing it ("close_facing", the dot of look and direction), for
 * "close_ticks" closes it and uses "close_cost" of the item; while one is held near, the rift's mobs take
 * "lantern_damage" times damage. Killing every mob of every wave closes it too.
 * Optional: "requires_mod" (the rule only runs while that mod is loaded), "tint" (hex colour of the tear),
 * "extra_drops" (list of {"item", "min", "max"} dropped on any close), "lantern_drops" (the same, only when closed with
 * a closer) and "fishing" ({"radius", "chance", "loot_table"}: a catch within radius of an open rift of this rule is
 * swapped, at that chance, for a roll of the loot table).
 */
public final class Rifts {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("rift_rules"), "finisterrae/rift_rules");
    public static final ResourceLocation RULES = FinisTerrae.id("rift");
    /** Items that close a rift when held at it. Void oil stands in until a void-oil lantern exists. */
    public static final TagKey<Item> CLOSERS = TagKey.create(Registries.ITEM, FinisTerrae.id("rift_closers"));
    public static final String OK = "ok";
    public static final int DEFAULT_TINT = 0xC896FF;

    /** per dimension and rule: {night index, rifts opened that night} */
    private static final Map<String, long[]> NIGHTS = new ConcurrentHashMap<>();

    private Rifts() {}

    /** Loads the class at mod setup so the data table registers before the first datapack load. */
    static void init() {
    }

    public record Spawn(String mob, int count) {}

    public record Drop(ResourceLocation item, int min, int max) {}

    /** The rule's json, or an empty object when it is missing. */
    public static JsonObject raw(ResourceLocation rule) {
        JsonObject o = TABLE.raw(rule);
        return o == null ? new JsonObject() : o;
    }

    static JsonObject raw() {
        return raw(RULES);
    }

    /** Every loaded rule whose required mod (if any) is present. */
    public static List<ResourceLocation> rules() {
        List<ResourceLocation> out = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonObject> e : TABLE.rawEntries().entrySet()) {
            if (active(e.getValue())) {
                out.add(e.getKey());
            }
        }
        return out;
    }

    public static boolean active(ResourceLocation rule) {
        JsonObject o = TABLE.raw(rule);
        return o != null && active(o);
    }

    private static boolean active(JsonObject o) {
        return !o.has("requires_mod") || dev.finisterrae.config.FTModules.modPresent(o.get("requires_mod").getAsString());
    }

    public static double n(ResourceLocation rule, String field, double fallback) {
        return TABLE.number(rule, field, fallback);
    }

    public static int i(ResourceLocation rule, String field, int fallback) {
        return (int) Math.round(n(rule, field, fallback));
    }

    public static double n(String field, double fallback) {
        return n(RULES, field, fallback);
    }

    public static int i(String field, int fallback) {
        return i(RULES, field, fallback);
    }

    /** The tear colour as 0xRRGGBB; the void violet when the rule gives none. */
    public static int tint(ResourceLocation rule) {
        JsonObject o = raw(rule);
        if (o.has("tint")) {
            try {
                return Integer.parseInt(o.get("tint").getAsString().replace("#", ""), 16) & 0xFFFFFF;
            } catch (RuntimeException ignored) {
                // falls back to the default
            }
        }
        return DEFAULT_TINT;
    }

    /** The waves in order; each is a list of mob ids with counts. */
    public static List<List<Spawn>> waves() {
        return waves(RULES);
    }

    public static List<List<Spawn>> waves(ResourceLocation rule) {
        List<List<Spawn>> out = new ArrayList<>();
        JsonObject o = raw(rule);
        if (!o.has("waves") || !o.get("waves").isJsonArray()) {
            return out;
        }
        for (JsonElement w : o.getAsJsonArray("waves")) {
            List<Spawn> wave = new ArrayList<>();
            if (w.isJsonArray()) {
                for (JsonElement s : w.getAsJsonArray()) {
                    if (s.isJsonObject() && s.getAsJsonObject().has("mob")) {
                        JsonObject so = s.getAsJsonObject();
                        wave.add(new Spawn(so.get("mob").getAsString(), so.has("count") ? so.get("count").getAsInt() : 1));
                    }
                }
            }
            out.add(wave);
        }
        return out;
    }

    /** "extra_drops" or "lantern_drops" of a rule. */
    public static List<Drop> drops(ResourceLocation rule, String field) {
        List<Drop> out = new ArrayList<>();
        JsonObject o = raw(rule);
        if (o.has(field) && o.get(field).isJsonArray()) {
            for (JsonElement e : o.getAsJsonArray(field)) {
                if (e.isJsonObject() && e.getAsJsonObject().has("item")) {
                    JsonObject d = e.getAsJsonObject();
                    ResourceLocation id = ResourceLocation.tryParse(d.get("item").getAsString());
                    int min = d.has("min") ? d.get("min").getAsInt() : 1;
                    int max = d.has("max") ? Math.max(min, d.get("max").getAsInt()) : min;
                    if (id != null) {
                        out.add(new Drop(id, min, max));
                    }
                }
            }
        }
        return out;
    }

    public static boolean night(long clock) {
        return night(RULES, clock);
    }

    public static boolean night(ResourceLocation rule, long clock) {
        long t = Math.floorMod(clock, 24000L);
        return t >= i(rule, "night_start", 13000) && t < i(rule, "night_end", 23000);
    }

    private static String key(ServerLevel level, ResourceLocation rule) {
        return level.dimension().location() + "|" + rule;
    }

    /** Rifts of the default rule opened in this dimension during the night that clock falls in. */
    public static int openedTonight(ServerLevel level, long clock) {
        return openedTonight(level, RULES, clock);
    }

    public static int openedTonight(ServerLevel level, ResourceLocation rule, long clock) {
        long[] s = NIGHTS.get(key(level, rule));
        return s == null || s[0] != Math.floorDiv(clock, 24000L) ? 0 : (int) s[1];
    }

    private static void count(ServerLevel level, ResourceLocation rule, long clock) {
        long night = Math.floorDiv(clock, 24000L);
        long[] s = NIGHTS.computeIfAbsent(key(level, rule), k -> new long[] {night, 0});
        if (s[0] != night) {
            s[0] = night;
            s[1] = 0;
        }
        s[1]++;
    }

    /** Forgets this night's count for every rule in this dimension (tests). */
    public static void resetNight(ServerLevel level) {
        String prefix = level.dimension().location() + "|";
        NIGHTS.keySet().removeIf(k -> k.startsWith(prefix));
    }

    public static boolean dimensionOk(ServerLevel level) {
        return dimensionOk(level, RULES);
    }

    public static boolean dimensionOk(ServerLevel level, ResourceLocation rule) {
        JsonObject o = raw(rule);
        String dim = o.has("dimension") ? o.get("dimension").getAsString() : "minecraft:the_end";
        return level.dimension().location().toString().equals(dim);
    }

    public static boolean biomeOk(Holder<Biome> biome) {
        return biomeOk(RULES, biome);
    }

    public static boolean biomeOk(ResourceLocation rule, Holder<Biome> biome) {
        JsonObject o = raw(rule);
        if (!o.has("biomes") || !o.get("biomes").isJsonArray()) {
            return true;
        }
        JsonArray arr = o.getAsJsonArray("biomes");
        for (JsonElement e : arr) {
            String s = e.getAsString();
            if (s.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(s.substring(1));
                if (id != null && biome.is(TagKey.create(Registries.BIOME, id))) {
                    return true;
                }
            } else {
                ResourceLocation id = ResourceLocation.tryParse(s);
                if (id != null && biome.is(ResourceKey.create(Registries.BIOME, id))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The highest solid block at most max_ground_gap below pos, or null. */
    public static @Nullable BlockPos groundBelow(ServerLevel level, BlockPos pos) {
        return groundBelow(level, RULES, pos);
    }

    public static @Nullable BlockPos groundBelow(ServerLevel level, ResourceLocation rule, BlockPos pos) {
        int gap = i(rule, "max_ground_gap", 12);
        for (int d = 1; d <= gap; d++) {
            BlockPos q = pos.below(d);
            if (level.getBlockState(q).isSolid()) {
                return q;
            }
        }
        return null;
    }

    public static List<Rift> riftsNear(ServerLevel level, BlockPos pos, double radius) {
        return level.getEntities(FTPhaseE.RIFT.get(), new AABB(pos).inflate(radius), r -> r.isAlive() && r.ended() == null);
    }

    /** Why a rift of the default rule may not open with its base at pos, or {@link #OK}. */
    public static String check(ServerLevel level, BlockPos pos, long clock) {
        return check(level, RULES, pos, clock);
    }

    public static String check(ServerLevel level, ResourceLocation rule, BlockPos pos, long clock) {
        if (!active(rule)) {
            return "inactive";
        }
        if (!dimensionOk(level, rule)) {
            return "dimension";
        }
        if (!night(rule, clock)) {
            return "day";
        }
        if (openedTonight(level, rule, clock) >= i(rule, "per_night", 3)) {
            return "night cap";
        }
        if (pos.getY() < i(rule, "min_y", 30) || pos.getY() > i(rule, "max_y", 140)) {
            return "height";
        }
        if (!level.hasChunkAt(pos)) {
            return "unloaded";
        }
        if (!biomeOk(rule, level.getBiome(pos))) {
            return "biome";
        }
        if (groundBelow(level, rule, pos) == null) {
            return "no ground";
        }
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
            return "blocked";
        }
        if (riftsNear(level, pos, n(rule, "near_radius", 96)).size() >= i(rule, "max_near", 1)) {
            return "crowded";
        }
        return OK;
    }

    /** Opens a rift with its base at pos when the rules allow; returns it, or null. */
    public static @Nullable Rift tryOpen(ServerLevel level, BlockPos pos, long clock) {
        return tryOpen(level, RULES, pos, clock);
    }

    public static @Nullable Rift tryOpen(ServerLevel level, ResourceLocation rule, BlockPos pos, long clock) {
        return OK.equals(check(level, rule, pos, clock)) ? openAt(level, rule, pos, clock) : null;
    }

    /** Opens a rift at pos without checking and counts it toward the night. */
    public static Rift openAt(ServerLevel level, BlockPos pos, long clock) {
        return openAt(level, RULES, pos, clock);
    }

    public static Rift openAt(ServerLevel level, ResourceLocation rule, BlockPos pos, long clock) {
        Rift rift = FTPhaseE.RIFT.get().create(level);
        rift.setRule(rule);
        rift.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(rift);
        count(level, rule, clock);
        return rift;
    }

    /** Picks a spot a little way from the player and tries to open a rift there. */
    public static @Nullable Rift tryNear(ServerLevel level, ServerPlayer player, long clock, RandomSource r) {
        return tryNear(level, RULES, player, clock, r);
    }

    public static @Nullable Rift tryNear(ServerLevel level, ResourceLocation rule, ServerPlayer player, long clock, RandomSource r) {
        double min = n(rule, "distance_min", 16), max = Math.max(min, n(rule, "distance_max", 40));
        float a = r.nextFloat() * Mth.TWO_PI;
        double d = min + r.nextDouble() * (max - min);
        int x = Mth.floor(player.getX() + Mth.cos(a) * d), z = Mth.floor(player.getZ() + Mth.sin(a) * d);
        if (!level.hasChunkAt(new BlockPos(x, 0, z))) {
            return null;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (top <= level.getMinBuildHeight() + 1) {
            return null;
        }
        return tryOpen(level, rule, new BlockPos(x, top + i(rule, "hover", 2) - 1, z), clock);
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.players().isEmpty()) {
            return;
        }
        for (ResourceLocation rule : rules()) {
            if (dimensionOk(level, rule)) {
                tickRule(level, rule);
            }
        }
    }

    private static void tickRule(ServerLevel level, ResourceLocation rule) {
        int every = Math.max(20, i(rule, "check_ticks", 600));
        if (level.getGameTime() % every != 0) {
            return;
        }
        long clock = dev.finisterrae.port.Port.overworldTime(level);
        if (!night(rule, clock)) {
            return;
        }
        double chance = n(rule, "chance", 0.3);
        for (ServerPlayer p : new ArrayList<>(level.players())) {
            if (openedTonight(level, rule, clock) >= i(rule, "per_night", 3)) {
                return;
            }
            if (!p.isSpectator() && level.getRandom().nextDouble() < chance) {
                tryNear(level, rule, p, clock, level.getRandom());
            }
        }
    }

    /** The rule whose "fishing" applies at pos (an open rift of it within its radius), or null. */
    public static @Nullable ResourceLocation fishingRuleAt(ServerLevel level, BlockPos pos) {
        for (ResourceLocation rule : rules()) {
            JsonObject o = raw(rule);
            if (!o.has("fishing") || !o.get("fishing").isJsonObject()) {
                continue;
            }
            JsonObject f = o.getAsJsonObject("fishing");
            double radius = f.has("radius") ? f.get("radius").getAsDouble() : 24;
            for (Rift r : riftsNear(level, pos, radius)) {
                if (rule.equals(r.rule())) {
                    return rule;
                }
            }
        }
        return null;
    }

    /** A catch near an open rift whose rule has "fishing" may be swapped for that rule's loot. */
    static void fished(ItemFishedEvent event) {
        FishingHook hook = event.getHookEntity();
        if (!(hook.level() instanceof ServerLevel level) || !(hook.getPlayerOwner() instanceof ServerPlayer player)) {
            return;
        }
        ResourceLocation rule = fishingRuleAt(level, hook.blockPosition());
        if (rule == null) {
            return;
        }
        JsonObject f = raw(rule).getAsJsonObject("fishing");
        double chance = f.has("chance") ? f.get("chance").getAsDouble() : 1.0;
        ResourceLocation table = f.has("loot_table") ? ResourceLocation.tryParse(f.get("loot_table").getAsString()) : null;
        if (table == null || level.getRandom().nextDouble() >= chance) {
            return;
        }
        List<ItemStack> got = rollFishing(level, hook, player, table);
        if (got.isEmpty()) {
            return;
        }
        event.setCanceled(true);
        for (ItemStack stack : got) {
            throwToward(level, hook, player, stack);
        }
        hook.discard();
    }

    public static List<ItemStack> rollFishing(ServerLevel level, Entity hook, ServerPlayer player, ResourceLocation table) {
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, hook.position())
            .withParameter(LootContextParams.TOOL, player.getMainHandItem())
            .withParameter(LootContextParams.THIS_ENTITY, hook)
            .withParameter(LootContextParams.ATTACKING_ENTITY, player)
            .withLuck(player.getLuck())
            .create(LootContextParamSets.FISHING);
        return level.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, table)).getRandomItems(params);
    }

    /** Throws a caught stack from the hook toward the player, as a normal catch flies. */
    public static void throwToward(ServerLevel level, Entity from, ServerPlayer player, ItemStack stack) {
        ItemEntity it = new ItemEntity(level, from.getX(), from.getY(), from.getZ(), stack);
        double dx = player.getX() - from.getX(), dy = player.getY() - from.getY(), dz = player.getZ() - from.getZ();
        it.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);
        level.addFreshEntity(it);
    }

    static void damage(LivingIncomingDamageEvent event) {
        if (event.getEntity().getTags().contains(Rift.WEAK_TAG)) {
            event.setAmount(event.getAmount() * (float) n(RULES, "lantern_damage", 2.0));
        }
    }
}
