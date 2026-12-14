package dev.finisterrae.phased;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.sound.FTSounds;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Scorching turns one block into another. Two sources use it: void oil poured on a block and then set alight, and the
 * Shulker Golem's beam where it lands. Each entry in data/&lt;ns&gt;/finisterrae/scorch/ names "from", "to" and which sources
 * work on it ("void_oil", "golem_beam", both true by default). Oil numbers are in finisterrae/void_oil/scorching.json:
 * "radius" (blocks around the oiled one that also burn) and "oil_ticks" (how long poured oil stays before it dries).
 */
public final class Scorch {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("scorch"), "finisterrae/scorch")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());
    public static final String OIL = "void_oil", BEAM = "golem_beam";

    private static final Map<ServerLevel, Map<BlockPos, Long>> OILED = new WeakHashMap<>();

    private Scorch() {}

    /** Loads the class at mod setup so the data table registers before the first datapack load. */
    static void init() {
    }

    /** The block this one scorches into for that source, or null. */
    public static BlockState result(BlockState in, String source) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(in.getBlock());
        for (JsonObject e : TABLE.rawEntries().values()) {
            if (!e.has("from") || !e.has("to") || !key.toString().equals(e.get("from").getAsString())) {
                continue;
            }
            if (e.has(source) && !e.get(source).getAsBoolean()) {
                continue;
            }
            ResourceLocation to = ResourceLocation.tryParse(e.get("to").getAsString());
            if (to == null) {
                continue;
            }
            Block b = BuiltInRegistries.BLOCK.getOptional(to).orElse(Blocks.AIR);
            return b == Blocks.AIR ? null : b.defaultBlockState();
        }
        return null;
    }

    /** Scorches one block for a source; true when it changed. */
    public static boolean scorch(ServerLevel level, BlockPos pos, String source) {
        BlockState to = result(level.getBlockState(pos), source);
        if (to == null) {
            return false;
        }
        level.setBlock(pos, to, Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.01);
        return true;
    }

    private static int radius() {
        return Math.max(0, (int) Math.round(VoidOil.TABLE.number(FinisTerrae.id("scorching"), "radius", 1)));
    }

    private static long oilTicks() {
        return Math.max(20L, Math.round(VoidOil.TABLE.number(FinisTerrae.id("scorching"), "oil_ticks", 2400)));
    }

    /** True when this block holds poured oil that has not dried or burned yet. */
    public static boolean oiled(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Long> m = OILED.get(level);
        return m != null && m.containsKey(pos);
    }

    /** Pours a bottle of void oil on a block; true when it took. */
    public static boolean pour(ServerLevel level, BlockPos pos, Player player, ItemStack held) {
        if (result(level.getBlockState(pos), OIL) == null || oiled(level, pos)) {
            return false;
        }
        OILED.computeIfAbsent(level, l -> new HashMap<>()).put(pos.immutable(), level.getGameTime() + oilTicks());
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(bottle)) {
                player.drop(bottle, false);
            }
        }
        level.playSound(null, pos, FTSounds.ev("block.scorch.pour"), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 10, 0.3, 0.02, 0.3, 0.0);
        return true;
    }

    /** Burns the oiled block and the scorchable blocks around it; returns how many changed. */
    public static int burn(ServerLevel level, BlockPos center) {
        int r = radius(), n = 0;
        for (BlockPos q : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (scorch(level, q, OIL)) {
                n++;
            }
        }
        BlockPos above = center.above();
        if (level.getBlockState(above).is(BlockTags.FIRE)) {
            level.removeBlock(above, false);
        }
        level.playSound(null, center, FTSounds.ev("block.scorch.ignite"), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.FLAME, center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 20, r + 0.5, 0.2, r + 0.5, 0.02);
        return n;
    }

    static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(FTPhaseD.VOID_OIL.get())) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel sl) {
            if (!pour(sl, event.getPos(), event.getEntity(), event.getItemStack())) {
                return;
            }
        } else if (!event.getLevel().getBlockState(event.getPos()).is(Blocks.END_STONE)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (event.level instanceof ServerLevel level && level.getGameTime() % 5 == 0) {
            update(level);
        }
    }

    /** Drops dried oil and burns every oiled block that has fire on top. */
    public static void update(ServerLevel level) {
        Map<BlockPos, Long> m = OILED.get(level);
        if (m == null || m.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        for (Iterator<Map.Entry<BlockPos, Long>> it = m.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Long> e = it.next();
            BlockPos pos = e.getKey();
            if (!level.isLoaded(pos) || now > e.getValue() || result(level.getBlockState(pos), OIL) == null) {
                it.remove();
            } else if (level.getBlockState(pos.above()).is(BlockTags.FIRE)) {
                it.remove();
                burn(level, pos);
            }
        }
    }
}
