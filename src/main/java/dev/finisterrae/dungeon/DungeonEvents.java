package dev.finisterrae.dungeon;

import com.fundamentum.bossbag.BossBags;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasee.FTPhaseE;
import dev.finisterrae.registry.FTDungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Citadel dungeon hooks: arena bookkeeping on boss deaths (bags & seals are handled by Fundamentum BossBags when
 * configured, with fallback seal drops otherwise), Seal Ward block protection around unopened Seal Sockets, and
 * Rift Shard re-summoning at defeated Boss Markers.
 */
public final class DungeonEvents {
    private static final int SEAL_WARD_RADIUS = 18;

    private DungeonEvents() {}

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level() instanceof ServerLevel level) {
            bossDied(level, dead);
        }
    }

    /** Arena bookkeeping (and fallback seal drop if BossBags has no entry) for a dead boss. */
    public static void bossDied(ServerLevel level, LivingEntity dead) {
        ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType());
        if (!BossBags.bagged(dead)) {
            for (ResourceLocation seal : DungeonData.sealsDroppedBy(type)) {
                drop(level, dead, seal);
            }
        }
        if (dead.getPersistentData().contains(BossMarkerBlockEntity.HOME)) {
            BlockPos home = BlockPos.of(dev.finisterrae.port.Nbt.longOr(dead.getPersistentData(), BossMarkerBlockEntity.HOME, 0L));
            if (level.isLoaded(home) && level.getBlockEntity(home) instanceof BossMarkerBlockEntity marker) {
                marker.onBossDeath(level, dead);
            }
        }
    }

    /** Prevents mining Citadel structural blocks right around an unopened Seal Socket (stopping the 2-block skip). */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState state = event.getState();
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!FinisTerrae.MODID.equals(blockId.getNamespace())) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -SEAL_WARD_RADIUS; dx <= SEAL_WARD_RADIUS; dx += 2) {
            for (int dy = -10; dy <= 10; dy += 2) {
                for (int dz = -SEAL_WARD_RADIUS; dz <= SEAL_WARD_RADIUS; dz += 2) {
                    m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!level.isLoaded(m)) {
                        continue;
                    }
                    BlockState s = level.getBlockState(m);
                    if (s.is(FTDungeon.SEAL_WALL.get())) {
                        event.setCanceled(true);
                        player.displayClientMessage(Component.translatable("message.finisterrae.citadel_warded"), true);
                        return;
                    }
                }
            }
        }
    }

    /** Using a Rift Shard near a defeated Boss Marker wakes its boss immediately instead of waiting for the respawn timer. */
    @SubscribeEvent
    public static void onResummon(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(FTPhaseE.RIFT_SHARD.get()) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos clicked = event.getPos();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    m.set(clicked.getX() + dx, clicked.getY() + dy, clicked.getZ() + dz);
                    if (level.getBlockEntity(m) instanceof BossMarkerBlockEntity marker
                        && marker.killedAt != BossMarkerBlockEntity.ALIVE) {
                        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(marker.boss).orElse(null);
                        if (type != null) {
                            marker.spawn(level, type);
                            if (!event.getEntity().getAbilities().instabuild) {
                                event.getItemStack().shrink(1);
                            }
                            event.getEntity().displayClientMessage(Component.translatable("message.finisterrae.boss_resummoned"), true);
                            event.setCanceled(true);
                            event.setCancellationResult(InteractionResult.SUCCESS);
                            return;
                        }
                    }
                }
            }
        }
    }

    private static void drop(ServerLevel level, LivingEntity at, ResourceLocation itemId) {
        if (itemId == null) {
            return;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
        if (item == null) {
            return;
        }
        ItemEntity e = new ItemEntity(level, at.getX(), at.getY() + 0.5, at.getZ(), new ItemStack(item));
        e.setUnlimitedLifetime();
        level.addFreshEntity(e);
    }
}
