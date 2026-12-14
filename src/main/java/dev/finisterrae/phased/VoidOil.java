package dev.finisterrae.phased;

import dev.finisterrae.sound.FTSounds;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Void oil from void kelp boiled in a water cauldron over heat: using kelp on a heated water cauldron, with a glass bottle
 * in the inventory, takes "kelp_cost" kelp, one bottle and one water level, and gives a bottle of void oil. Heat is the
 * block tag finisterrae:cauldron_heat under the cauldron (a campfire only when lit). Numbers in
 * data/&lt;ns&gt;/finisterrae/void_oil/boiling.json. Void lice drop it too (their loot table).
 */
public final class VoidOil {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("void_oil"), "finisterrae/void_oil")
        .synced().onLoad(t -> com.fundamentum.recipeview.RecipeViews.refresh());
    public static final TagKey<Block> HEAT = TagKey.create(Registries.BLOCK, FinisTerrae.id("cauldron_heat"));

    private VoidOil() {}

    static void init() {
    }

    public static int kelpCost() {
        return Math.max(1, (int) Math.round(TABLE.number(FinisTerrae.id("boiling"), "kelp_cost", 4)));
    }

    public static boolean heated(ServerLevel level, BlockPos cauldron) {
        BlockState below = level.getBlockState(cauldron.below());
        if (!below.is(HEAT)) {
            return false;
        }
        return !below.hasProperty(CampfireBlock.LIT) || below.getValue(CampfireBlock.LIT);
    }

    private static int count(Player player, net.minecraft.world.item.Item item) {
        int n = 0;
        for (ItemStack s : dev.finisterrae.port.Port.stacks(player.getInventory())) {
            if (s.is(item)) {
                n += s.getCount();
            }
        }
        return n;
    }

    /** Boils kelp at the cauldron; true when a bottle was made. */
    public static boolean boilAt(ServerLevel level, BlockPos pos, Player player, ItemStack held) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) || !heated(level, pos)) {
            return false;
        }
        int cost = kelpCost();
        boolean free = player.getAbilities().instabuild;
        if (!free && (held.getCount() < cost || count(player, Items.GLASS_BOTTLE) < 1)) {
            return false;
        }
        if (!free) {
            held.shrink(cost);
            for (ItemStack s : dev.finisterrae.port.Port.stacks(player.getInventory())) {
                if (s.is(Items.GLASS_BOTTLE)) {
                    s.shrink(1);
                    break;
                }
            }
        }
        LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        ItemStack oil = new ItemStack(FTPhaseD.VOID_OIL.get());
        if (!player.getInventory().add(oil)) {
            player.drop(oil, false);
        }
        level.playSound(null, pos, FTSounds.ev("block.void_oil.brew"), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.25, 0.1, 0.25, 0.02);
        return true;
    }

    static void boil(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!held.is(FTItems.VOID_KELP.get()) || !event.getLevel().getBlockState(event.getPos()).is(Blocks.WATER_CAULDRON)) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel sl) {
            if (!boilAt(sl, event.getPos(), event.getEntity(), held)) {
                return;
            }
        } else if (event.getLevel().getBlockState(event.getPos().below()).isAir()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
