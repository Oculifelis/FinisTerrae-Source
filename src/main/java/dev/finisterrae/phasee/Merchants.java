package dev.finisterrae.phasee;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * The void merchant, who wanders in after a player closes a rift. Rules come from
 * data/&lt;ns&gt;/finisterrae/merchant_rules/void_merchant.json: "chance" (per closed rift), "close_reasons" (which rift
 * endings count: "lantern", "cleared", "timed"), "stay_ticks" (how long he stays before he leaves), "spawn_radius_min"/
 * "spawn_radius_max" (blocks from the rift), "spawn_attempts", "max_height_gap" (blocks his spot may sit above or below
 * the rift), "max_near" merchants within "near_radius" blocks, and "random_offers" (how many of the non-"always" trades he
 * brings). Every trade is its own file in data/&lt;ns&gt;/finisterrae/merchant_trades/, so packs add, replace or remove
 * trades one by one:
 * <pre>
 * {
 *   "buy": {"id": "finisterrae:rift_shard", "count": 3},
 *   "buy_b": {"id": "minecraft:glass_bottle", "count": 1},   optional second cost
 *   "sell": {"id": "finisterrae:void_oil", "count": 2},
 *   "max_uses": 6, "xp": 1, "price_multiplier": 0.05,
 *   "always": true,                                           in every stock (false: one of the random picks)
 *   "requires_mod": "somemod"                                 only while this mod is loaded
 * }
 * </pre>
 * A trade naming an item that does not exist is skipped.
 */
public final class Merchants {
    public static final DataTable<JsonObject> RULES_TABLE = DataTables.registerJson(FinisTerrae.id("merchant_rules"), "finisterrae/merchant_rules");
    public static final DataTable<JsonObject> TRADES = DataTables.registerJson(FinisTerrae.id("merchant_trades"), "finisterrae/merchant_trades");
    public static final ResourceLocation RULES = FinisTerrae.id("void_merchant");

    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static @Nullable Double forcedRoll;

    private Merchants() {}

    /** Loads the class at mod setup so the data tables register before the first datapack load. */
    static void init() {
    }

    public static double n(String field, double fallback) {
        return RULES_TABLE.number(RULES, field, fallback);
    }

    public static int i(String field, int fallback) {
        return (int) Math.round(n(field, fallback));
    }

    /** One trade from data, with its items resolved. */
    public record Trade(ResourceLocation id, ItemStack buy, ItemStack buyB, ItemStack sell, int maxUses, int xp, float priceMultiplier,
                        boolean always) {
        public MerchantOffer offer() {
            Optional<ItemCost> b = this.buyB.isEmpty() ? Optional.empty() : Optional.of(new ItemCost(this.buyB.getItem(), this.buyB.getCount()));
            return new MerchantOffer(new ItemCost(this.buy.getItem(), this.buy.getCount()), b, this.sell.copy(), this.maxUses, this.xp,
                this.priceMultiplier);
        }
    }

    /** Every usable trade in data, in id order. */
    public static List<Trade> trades() {
        List<Trade> out = new ArrayList<>();
        List<Map.Entry<ResourceLocation, JsonObject>> entries = new ArrayList<>(TRADES.rawEntries().entrySet());
        entries.sort(Comparator.comparing(e -> e.getKey().toString()));
        for (Map.Entry<ResourceLocation, JsonObject> e : entries) {
            JsonObject j = e.getValue();
            if (j.has("requires_mod") && !dev.finisterrae.config.FTModules.modPresent(j.get("requires_mod").getAsString())) {
                continue;
            }
            ItemStack buy = stack(j.get("buy"));
            ItemStack sell = stack(j.get("sell"));
            if (buy.isEmpty() || sell.isEmpty()) {
                LOG.warn("Void merchant trade {} names a missing item, skipped", e.getKey());
                continue;
            }
            ItemStack buyB = j.has("buy_b") ? stack(j.get("buy_b")) : ItemStack.EMPTY;
            out.add(new Trade(e.getKey(), buy, buyB, sell, Math.max(1, num(j, "max_uses", 4)), Math.max(0, num(j, "xp", 1)),
                j.has("price_multiplier") ? j.get("price_multiplier").getAsFloat() : 0.05F,
                j.has("always") && j.get("always").getAsBoolean()));
        }
        return out;
    }

    private static int num(JsonObject j, String field, int fallback) {
        return j.has(field) ? j.get(field).getAsInt() : fallback;
    }

    private static ItemStack stack(@Nullable JsonElement e) {
        if (e == null || !e.isJsonObject() || !e.getAsJsonObject().has("id")) {
            return ItemStack.EMPTY;
        }
        JsonObject o = e.getAsJsonObject();
        ResourceLocation id = ResourceLocation.tryParse(o.get("id").getAsString());
        Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
        int count = o.has("count") ? o.get("count").getAsInt() : 1;
        return item == Items.AIR || count <= 0 ? ItemStack.EMPTY : new ItemStack(item, count);
    }

    /** A fresh stock: every "always" trade, then random_offers of the rest picked at random. */
    public static MerchantOffers offers(RandomSource r) {
        MerchantOffers out = new MerchantOffers();
        List<Trade> rest = new ArrayList<>();
        for (Trade t : trades()) {
            if (t.always()) {
                out.add(t.offer());
            } else {
                rest.add(t);
            }
        }
        int pick = Math.min(rest.size(), Math.max(0, i("random_offers", 3)));
        for (int k = 0; k < pick; k++) {
            out.add(rest.remove(r.nextInt(rest.size())).offer());
        }
        return out;
    }

    /** Whether a rift that ended this way can bring the merchant. */
    public static boolean reasonOk(Rift.End why) {
        JsonObject o = RULES_TABLE.raw(RULES);
        if (o == null || !o.has("close_reasons") || !o.get("close_reasons").isJsonArray()) {
            return why != Rift.End.TIMED;
        }
        String name = why.name().toLowerCase(Locale.ROOT);
        for (JsonElement e : o.getAsJsonArray("close_reasons")) {
            if (name.equals(e.getAsString())) {
                return true;
            }
        }
        return false;
    }

    /** Makes the next chance roll come out as this value (tests). */
    public static void forceNextRoll(double roll) {
        forcedRoll = roll;
    }

    /** Called when a rift shuts: rolls the chance and sends the merchant in near the rift. */
    public static @Nullable VoidMerchant riftClosed(ServerLevel level, BlockPos at, Rift.End why) {
        double roll = forcedRoll != null ? forcedRoll : level.getRandom().nextDouble();
        forcedRoll = null;
        return riftClosed(level, at, why, roll);
    }

    public static @Nullable VoidMerchant riftClosed(ServerLevel level, BlockPos at, Rift.End why, double roll) {
        if (!reasonOk(why) || roll >= n("chance", 0.35)) {
            return null;
        }
        return spawnNear(level, at, level.getRandom());
    }

    public static List<VoidMerchant> merchantsNear(ServerLevel level, BlockPos pos, double radius) {
        return level.getEntities(FTPhaseE.VOID_MERCHANT.get(), new AABB(pos).inflate(radius), m -> m.isAlive());
    }

    /** Puts a merchant on open ground near the rift, set to leave after stay_ticks; null when crowded or there is no room. */
    public static @Nullable VoidMerchant spawnNear(ServerLevel level, BlockPos at, RandomSource r) {
        if (merchantsNear(level, at, n("near_radius", 64)).size() >= i("max_near", 1)) {
            return null;
        }
        BlockPos home = Rifts.groundBelow(level, at);
        home = home == null ? null : home.above();
        BlockPos spot = spot(level, at, r);
        if (spot == null) {
            spot = home != null && clear(level, home) ? home : null;
        }
        if (spot == null) {
            return null;
        }
        VoidMerchant m = FTPhaseE.VOID_MERCHANT.get().create(level);
        if (m == null) {
            return null;
        }
        m.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, r.nextFloat() * 360.0F, 0.0F);
        m.setDespawnDelay(Math.max(1, i("stay_ticks", 12000)));
        m.setWanderTarget(home != null ? home : spot);
        level.addFreshEntity(m);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, m.getX(), m.getY(1.0), m.getZ(), 40, 0.4, 0.9, 0.4, 0.05);
        return m;
    }

    private static boolean clear(ServerLevel level, BlockPos feet) {
        return level.getBlockState(feet.below()).isSolid()
            && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
            && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty();
    }

    /** A random standable spot in the ring around the rift, or null. */
    public static @Nullable BlockPos spot(ServerLevel level, BlockPos at, RandomSource r) {
        double min = Math.max(0, n("spawn_radius_min", 6)), max = Math.max(min, n("spawn_radius_max", 14));
        int gap = i("max_height_gap", 12);
        for (int k = 0, tries = Math.max(1, i("spawn_attempts", 16)); k < tries; k++) {
            float a = r.nextFloat() * Mth.TWO_PI;
            double d = min + r.nextDouble() * (max - min);
            int x = Mth.floor(at.getX() + 0.5 + Mth.cos(a) * d), z = Mth.floor(at.getZ() + 0.5 + Mth.sin(a) * d);
            if (!level.hasChunkAt(new BlockPos(x, at.getY(), z))) {
                continue;
            }
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (top <= level.getMinBuildHeight() + 1 || Math.abs(top - at.getY()) > gap) {
                continue;
            }
            BlockPos feet = new BlockPos(x, top, z);
            if (clear(level, feet)) {
                return feet;
            }
        }
        return null;
    }
}
