package dev.finisterrae.phasee;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.sound.FTSounds;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.compat.Curios;
import dev.finisterrae.phased.Lighthouses;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Rift Anchor rules, read from data/&lt;ns&gt;/finisterrae/anchor_rules/anchor.json: "charges", "dimensions" (ids where it
 * works), "trigger_y" (a carrier below this catches), "rise_ticks" and "rise_speed" (blocks per tick) for the slow lift,
 * "swoosh_speed" (blocks per tick along the arc), "arc_height" (blocks the arc bulges over its higher end),
 * "max_swoosh_ticks", "grace_ticks" (no fall damage after landing), "recharge_radius" (blocks from a lit lighthouse wick)
 * and "recharge_check_ticks". An anchor counts anywhere in the inventory or in a Curios slot (belt). Everything runs on the server: the last solid block each player stood on is kept here,
 * velocity is pushed to the client with hurtMarked every tick of the flight, and the landing is a teleport.
 */
public final class Anchors {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("anchor_rules"), "finisterrae/anchor_rules");
    public static final ResourceLocation RULES = FinisTerrae.id("anchor");

    private static final Map<UUID, GlobalPos> LAST_SAFE = new ConcurrentHashMap<>();
    private static final Map<UUID, Flight> FLIGHTS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> GRACE = new ConcurrentHashMap<>();

    private Anchors() {}

    /** Loads the class at mod setup so the data table registers before the first datapack load. */
    static void init() {
    }

    public static double n(String field, double fallback) {
        return TABLE.number(RULES, field, fallback);
    }

    public static int i(String field, int fallback) {
        return (int) Math.round(n(field, fallback));
    }

    public static int maxCharges() {
        return Math.max(1, i("charges", 3));
    }

    public static boolean dimensionOk(Level level) {
        JsonObject o = TABLE.raw(RULES);
        if (o == null || !o.has("dimensions") || !o.get("dimensions").isJsonArray()) {
            return level.dimension() == Level.END;
        }
        String here = level.dimension().location().toString();
        for (JsonElement e : o.getAsJsonArray("dimensions")) {
            if (here.equals(e.getAsString())) {
                return true;
            }
        }
        return false;
    }

    public enum Phase { RISE, SWOOSH }

    /** One anchor catch in progress. */
    public static final class Flight {
        final ResourceKey<Level> dimension;
        final BlockPos land;
        Phase phase = Phase.RISE;
        int t;
        int total;
        Vec3 from = Vec3.ZERO;
        Vec3 bend = Vec3.ZERO;
        Vec3 to = Vec3.ZERO;

        Flight(ResourceKey<Level> dimension, BlockPos land) {
            this.dimension = dimension;
            this.land = land;
        }

        public Phase phase() {
            return this.phase;
        }

        public BlockPos land() {
            return this.land;
        }
    }

    public static @Nullable Flight flight(Player p) {
        return FLIGHTS.get(p.getUUID());
    }

    public static @Nullable GlobalPos lastSafe(Player p) {
        return LAST_SAFE.get(p.getUUID());
    }

    /** Sets the spot a catch returns to (tests). */
    public static void setLastSafe(ServerPlayer p, BlockPos pos) {
        LAST_SAFE.put(p.getUUID(), GlobalPos.of(p.level().dimension(), pos.immutable()));
    }

    /** Clears every bit of anchor state for a player (tests, logout). */
    public static void forget(Player p) {
        LAST_SAFE.remove(p.getUUID());
        FLIGHTS.remove(p.getUUID());
        GRACE.remove(p.getUUID());
    }

    static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (event.player instanceof ServerPlayer p) {
            step(p);
        }
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        forget(event.getEntity());
    }

    /** One server tick of anchor logic for a player. */
    public static void step(ServerPlayer p) {
        ServerLevel level = (ServerLevel) p.level();
        Flight f = FLIGHTS.get(p.getUUID());
        if (f != null) {
            fly(level, p, f);
            return;
        }
        if (p.isSpectator() || !p.isAlive()) {
            return;
        }
        if (p.onGround()) {
            remember(level, p);
        }
        if (p.tickCount % Math.max(1, i("recharge_check_ticks", 20)) == 0) {
            recharge(level, p, false);
        }
        if (p.getY() < n("trigger_y", 0) && !p.onGround() && !p.getAbilities().flying && dimensionOk(level)) {
            tryCatch(level, p);
        }
    }

    private static void remember(ServerLevel level, ServerPlayer p) {
        BlockPos on = p.getOnPos();
        if (on.getY() >= n("trigger_y", 0) && level.getBlockState(on).isSolid()) {
            GlobalPos old = LAST_SAFE.get(p.getUUID());
            if (old == null || !old.pos().equals(on) || old.dimension() != level.dimension()) {
                LAST_SAFE.put(p.getUUID(), GlobalPos.of(level.dimension(), on.immutable()));
            }
        }
    }

    private static boolean charged(ItemStack s) {
        return s.getItem() instanceof RiftAnchorItem && RiftAnchorItem.charges(s) > 0;
    }

    /** True when the player carries a charged anchor in the inventory or wears one in a Curios slot. */
    public static boolean hasChargedAnchor(Player p) {
        return !chargedAnchor(p).isEmpty() || !Curios.find(p, Anchors::charged).isEmpty();
    }

    /** Takes one charge from the first charged anchor carried (hands, inventory, then Curios slots); false when none. */
    public static boolean spendCharge(Player p) {
        ItemStack s = chargedAnchor(p);
        if (!s.isEmpty()) {
            RiftAnchorItem.setCharges(s, RiftAnchorItem.charges(s) - 1);
            return true;
        }
        return Curios.editFirst(p, Anchors::charged, c -> RiftAnchorItem.setCharges(c, RiftAnchorItem.charges(c) - 1));
    }

    /** The first charged anchor in the player's inventory (hands first), or empty. Curios slots: {@link #hasChargedAnchor}. */
    public static ItemStack chargedAnchor(Player p) {
        for (ItemStack s : new ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) {
            if (s.getItem() instanceof RiftAnchorItem && RiftAnchorItem.charges(s) > 0) {
                return s;
            }
        }
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) {
            ItemStack s = p.getInventory().getItem(k);
            if (s.getItem() instanceof RiftAnchorItem && RiftAnchorItem.charges(s) > 0) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean standable(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).isSolid()
            && !level.getBlockState(pos.above()).isSolid() && !level.getBlockState(pos.above(2)).isSolid();
    }

    /** Where a catch lands: the remembered block if it still stands, else the top of its column; null when neither. */
    public static @Nullable BlockPos landing(ServerLevel level, BlockPos remembered) {
        if (standable(level, remembered)) {
            return remembered;
        }
        if (!level.isLoaded(remembered)) {
            return null;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, remembered.getX(), remembered.getZ()) - 1;
        BlockPos q = new BlockPos(remembered.getX(), top, remembered.getZ());
        return top > level.getMinBuildHeight() && top >= n("trigger_y", 0) && standable(level, q) ? q : null;
    }

    /** Starts a catch if the player carries a charged anchor and has somewhere to go back to. */
    public static boolean tryCatch(ServerLevel level, ServerPlayer p) {
        GlobalPos safe = LAST_SAFE.get(p.getUUID());
        if (safe == null || safe.dimension() != level.dimension()) {
            return false;
        }
        if (!hasChargedAnchor(p)) {
            return false;
        }
        BlockPos land = landing(level, safe.pos());
        if (land == null || !spendCharge(p)) {
            return false;
        }
        FLIGHTS.put(p.getUUID(), new Flight(level.dimension(), land));
        p.resetFallDistance();
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.5, 0.8, 0.5, 0.05);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), FTSounds.ev("block.anchor_stone.charge"), SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    private static Vec3 bezier(Flight f, double s) {
        double u = 1.0 - s;
        return f.from.scale(u * u).add(f.bend.scale(2.0 * u * s)).add(f.to.scale(s * s));
    }

    private static void push(ServerPlayer p, Vec3 v) {
        p.setDeltaMovement(v);
        p.hurtMarked = true;
        p.resetFallDistance();
        if (p.connection != null) {
            ((dev.finisterrae.mixin.ServerGamePacketListenerAccessor) p.connection).finisterrae$setAboveGroundTickCount(0);
            ((dev.finisterrae.mixin.ServerGamePacketListenerAccessor) p.connection).finisterrae$setAboveGroundVehicleTickCount(0);
        }
    }

    private static void fly(ServerLevel level, ServerPlayer p, Flight f) {
        if (!p.isAlive() || level.dimension() != f.dimension) {
            FLIGHTS.remove(p.getUUID());
            return;
        }
        f.t++;
        if (f.phase == Phase.RISE) {
            push(p, new Vec3(0, n("rise_speed", 0.12), 0));
            if (f.t % 2 == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 0.2, p.getZ(), 6, 0.35, 0.1, 0.35, 0.02);
            }
            if (f.t >= Math.max(1, i("rise_ticks", 40))) {
                startSwoosh(level, p, f);
            }
            return;
        }
        double s = Math.min(1.0, (double) f.t / f.total);
        push(p, bezier(f, s).subtract(p.position()));
        level.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 0.8, p.getZ(), 4, 0.2, 0.2, 0.2, 0.3);
        if (s >= 1.0) {
            land(level, p, f);
        }
    }

    private static void startSwoosh(ServerLevel level, ServerPlayer p, Flight f) {
        f.phase = Phase.SWOOSH;
        f.t = 0;
        f.from = p.position();
        f.to = Vec3.atBottomCenterOf(f.land.above());
        Vec3 mid = f.from.add(f.to).scale(0.5);
        f.bend = new Vec3(mid.x, Math.max(f.from.y, f.to.y) + n("arc_height", 6), mid.z);
        double length = f.from.distanceTo(f.bend) + f.bend.distanceTo(f.to);
        f.total = Mth.clamp(Mth.ceil(length / Math.max(0.1, n("swoosh_speed", 1.6))), 4, Math.max(4, i("max_swoosh_ticks", 200)));
        level.playSound(null, p.getX(), p.getY(), p.getZ(), FTSounds.ev("block.anchor_stone.burst"), SoundSource.PLAYERS, 0.9F, 1.0F);
    }

    private static void land(ServerLevel level, ServerPlayer p, Flight f) {
        FLIGHTS.remove(p.getUUID());
        BlockPos at = landing(level, f.land);
        Vec3 to = at == null ? f.to : Vec3.atBottomCenterOf(at.above());
        p.teleportTo(to.x, to.y, to.z);
        push(p, Vec3.ZERO);
        GRACE.put(p.getUUID(), level.getGameTime() + Math.max(0, i("grace_ticks", 40)));
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 0.5, to.z, 30, 0.4, 0.4, 0.4, 0.08);
    }

    /** Refills every anchor the player carries when a lit lighthouse wick is near; returns how many charges were added. */
    public static int recharge(ServerLevel level, ServerPlayer p, boolean tell) {
        if (!Lighthouses.litWithin(level, p.getX(), p.getY(), p.getZ(), n("recharge_radius", 8))) {
            return 0;
        }
        int added = 0;
        int max = maxCharges();
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) {
            ItemStack s = p.getInventory().getItem(k);
            if (s.getItem() instanceof RiftAnchorItem && RiftAnchorItem.charges(s) < max) {
                added += max - RiftAnchorItem.charges(s);
                RiftAnchorItem.setCharges(s, max);
            }
        }
        int[] worn = {0};
        Curios.editAll(p, s -> s.getItem() instanceof RiftAnchorItem && RiftAnchorItem.charges(s) < max, s -> {
            worn[0] += max - RiftAnchorItem.charges(s);
            RiftAnchorItem.setCharges(s, max);
        });
        added += worn[0];
        if (added > 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
            p.displayClientMessage(Component.translatable("message.finisterrae.rift_anchor.recharged"), true);
        } else if (tell) {
            p.displayClientMessage(Component.translatable("message.finisterrae.rift_anchor.full"), true);
            return -1;
        }
        return added;
    }

    private static boolean shielded(Player p) {
        if (FLIGHTS.containsKey(p.getUUID())) {
            return true;
        }
        Long until = GRACE.get(p.getUUID());
        if (until == null) {
            return false;
        }
        if (p.level().getGameTime() > until) {
            GRACE.remove(p.getUUID());
            return false;
        }
        return true;
    }

    static void damage(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide() && shielded(p)
            && (event.getSource().is(DamageTypeTags.IS_FALL) || event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD))) {
            event.setCanceled(true);
        }
    }

    static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide() && shielded(p)) {
            event.setCanceled(true);
        }
    }
}
