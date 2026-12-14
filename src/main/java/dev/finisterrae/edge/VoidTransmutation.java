package dev.finisterrae.edge;

import net.minecraft.sounds.SoundSource;
import dev.finisterrae.sound.FTSounds;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * Items dropped into the void sea below the End isles turn into something else and float back up to the island edge they
 * fell from. The pairs are datapack data: data/&lt;ns&gt;/finisterrae/void_transmutation/&lt;name&gt;.json with "input" and
 * "output" item ids, and an optional "depth" (blocks below the world floor where the turn happens, default 8). /reload
 * applies a change. Only the End counts. The dropped stack itself is changed, so nothing is ever duplicated, and the turn
 * happens well above the void kill plane.
 */
public final class VoidTransmutation {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("void_transmutation"),
        "finisterrae/void_transmutation").onLoad(t -> rebuild())
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());

    private record Pair(Item output, double depth) {}

    private static Map<Item, Pair> byInput = Map.of();
    /** Items that some pair makes, for the tooltip. */
    private static Map<Item, Item> madeFrom = Map.of();

    private static final String FALL = "finisterrae:void_fall";
    private static final String RISE = "finisterrae:void_rise";
    private static final double RISE_SPEED = 0.2;
    private static final double DRIFT_SPEED = 0.15;
    private static final int RISE_LIMIT = 1200;
    private static final int SEARCH_RADIUS = 32;

    private VoidTransmutation() {}

    /** Loads the class so the table is registered before the first world loads. */
    public static void init() {
    }

    private static void rebuild() {
        Map<Item, Pair> in = new HashMap<>();
        Map<Item, Item> out = new HashMap<>();
        for (JsonObject j : TABLE.rawEntries().values()) {
            if (!j.has("input") || !j.has("output")) {
                continue;
            }
            Item input = item(j.get("input").getAsString());
            Item output = item(j.get("output").getAsString());
            if (input == null || output == null || input == output) {
                continue;
            }
            double depth = j.has("depth") ? Math.max(1.0, Math.min(48.0, j.get("depth").getAsDouble())) : 8.0;
            in.put(input, new Pair(output, depth));
            out.put(output, input);
        }
        byInput = Map.copyOf(in);
        madeFrom = Map.copyOf(out);
    }

    private static Item item(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? null : BuiltInRegistries.ITEM.getOptional(key).orElse(null);
    }

    /** Newer versions tick this per entity (EntityTickEvent.Pre); here each End level walks its item entities first. */
    @SubscribeEvent
    public static void onLevelTick(net.minecraftforge.event.TickEvent.LevelTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START || !(event.level instanceof ServerLevel level)
            || level.dimension() != Level.END) {
            return;
        }
        java.util.List<ItemEntity> items = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity e : level.getAllEntities()) {
            if (e instanceof ItemEntity i) {
                items.add(i);
            }
        }
        items.forEach(VoidTransmutation::onItemTick);
    }

    private static void onItemTick(ItemEntity item) {
        if (!(item.level() instanceof ServerLevel level)
            || level.dimension() != Level.END || item.isRemoved()) {
            return;
        }
        CompoundTag data = item.getPersistentData();
        if (data.contains(RISE)) {
            rise(level, item, data);
            return;
        }
        ItemStack stack = item.getItem();
        Pair pair = byInput.get(stack.getItem());
        if (pair == null) {
            if (data.contains(FALL)) {
                data.remove(FALL);
            }
            return;
        }
        int floor = level.getMinBuildHeight();
        if (item.getY() >= floor) {
            if (data.contains(FALL)) {
                data.remove(FALL);
            }
            return;
        }
        if (!data.contains(FALL)) {
            // just dropped through the world floor: remember where, the island it fell from is close by
            CompoundTag fall = new CompoundTag();
            fall.putDouble("x", item.getX());
            fall.putDouble("z", item.getZ());
            data.put(FALL, fall);
        }
        if (item.getY() > floor - pair.depth()) {
            return;
        }
        CompoundTag fall = dev.finisterrae.port.Nbt.compoundOrEmpty(data, FALL);
        double fx = dev.finisterrae.port.Nbt.doubleOr(fall, "x", item.getX());
        double fz = dev.finisterrae.port.Nbt.doubleOr(fall, "z", item.getZ());
        data.remove(FALL);

        item.setItem(dev.finisterrae.port.Stacks.transmuteCopy(stack, pair.output(), stack.getCount()));
        CompoundTag rise = new CompoundTag();
        BlockPos land = findLand(level, fx, fz);
        if (land != null) {
            rise.putDouble("tx", land.getX() + 0.5);
            rise.putDouble("ty", land.getY() + 1.2);
            rise.putDouble("tz", land.getZ() + 0.5);
            rise.putBoolean("land", true);
        } else {
            // no island in reach: hang just under the world floor where it fell, clear of the kill plane
            rise.putDouble("tx", fx);
            rise.putDouble("ty", floor - 2.0);
            rise.putDouble("tz", fz);
            rise.putBoolean("land", false);
        }
        rise.putInt("ticks", 0);
        data.put(RISE, rise);
        item.setNoGravity(true);
        item.setDeltaMovement(0.0, RISE_SPEED, 0.0);
        item.hurtMarked = true;
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, item.getX(), item.getY() + 0.25, item.getZ(), 24, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, item.getX(), item.getY(), item.getZ(), FTSounds.ev("block.void_transmutation.turn"), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    /** Straight up through the open void, then across to the island edge, then let go so it settles on the ground. */
    private static void rise(ServerLevel level, ItemEntity item, CompoundTag data) {
        CompoundTag rise = dev.finisterrae.port.Nbt.compoundOrEmpty(data, RISE);
        int ticks = dev.finisterrae.port.Nbt.intOr(rise, "ticks", 0) + 1;
        rise.putInt("ticks", ticks);
        double tx = dev.finisterrae.port.Nbt.doubleOr(rise, "tx", item.getX());
        double ty = dev.finisterrae.port.Nbt.doubleOr(rise, "ty", item.getY());
        double tz = dev.finisterrae.port.Nbt.doubleOr(rise, "tz", item.getZ());
        boolean land = dev.finisterrae.port.Nbt.booleanOr(rise, "land", false);
        item.setNoGravity(true);
        Vec3 v;
        if (item.getY() < ty) {
            v = new Vec3(0.0, Math.min(RISE_SPEED, ty - item.getY() + 0.02), 0.0);
        } else {
            double dx = tx - item.getX();
            double dz = tz - item.getZ();
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d < 0.3 || !land) {
                if (land) {
                    finish(item, data);
                    return;
                }
                v = Vec3.ZERO;
            } else {
                double s = Math.min(DRIFT_SPEED, d) / d;
                v = new Vec3(dx * s, 0.0, dz * s);
            }
        }
        if (land && ticks > RISE_LIMIT) {
            finish(item, data);
            return;
        }
        item.setDeltaMovement(v);
        item.hurtMarked = true;
        if (ticks % 8 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, item.getX(), item.getY() + 0.2, item.getZ(), 2, 0.1, 0.1, 0.1, 0.01);
        }
    }

    private static void finish(ItemEntity item, CompoundTag data) {
        data.remove(RISE);
        item.setNoGravity(false);
        item.setDeltaMovement(Vec3.ZERO);
        item.hurtMarked = true;
        item.level().playSound(null, item.getX(), item.getY(), item.getZ(), FTSounds.ev("block.void_transmutation.settle"), SoundSource.NEUTRAL, 0.8F, 1.0F);
    }

    /** The nearest loaded column with ground within reach of where it fell, as the top block's position. */
    private static BlockPos findLand(ServerLevel level, double x, double z) {
        int cx = (int) Math.floor(x);
        int cz = (int) Math.floor(z);
        int floor = level.getMinBuildHeight();
        for (int r = 0; r <= SEARCH_RADIUS; r++) {
            BlockPos best = null;
            double bestD = Double.MAX_VALUE;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    BlockPos col = new BlockPos(cx + dx, floor, cz + dz);
                    if (!level.isLoaded(col)) {
                        continue;
                    }
                    int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col.getX(), col.getZ());
                    if (top <= floor) {
                        continue;
                    }
                    double d = dx * dx + dz * dz;
                    if (d < bestD) {
                        bestD = d;
                        best = new BlockPos(col.getX(), top - 1, col.getZ());
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        Item from = madeFrom.get(item);
        Pair into = byInput.get(item);
        if (into != null) {
            event.getToolTip().add(Component.translatable("tooltip.finisterrae.void_transmutation_input",
                into.output().getName(into.output().getDefaultInstance())).withStyle(ChatFormatting.GRAY));
        }
        if (from != null) {
            event.getToolTip().add(Component.translatable("tooltip.finisterrae.void_transmutation",
                from.getName(from.getDefaultInstance())).withStyle(ChatFormatting.GRAY));
        } else if (item == FTBlocks.VOID_IRON_BLOCK.get().asItem()) {
            // a client on a dedicated server has no copy of the table: the shipped pair's line
            event.getToolTip().add(Component.translatable("tooltip.finisterrae.void_iron_block").withStyle(ChatFormatting.GRAY));
        }
    }
}
