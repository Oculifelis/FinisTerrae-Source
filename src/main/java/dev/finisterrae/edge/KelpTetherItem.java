package dev.finisterrae.edge;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tie it to a fence or wall post (tag finisterrae:tether_posts). Carried anywhere in the inventory, it pulls its owner
 * back onto the post when they fall off the island into open void within reach of the line. Numbers come from
 * finisterrae/gear/kelp_tether.json.
 */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID)
public class KelpTetherItem extends Item {
    public static final TagKey<Block> POSTS = TagKey.create(Registries.BLOCK, FinisTerrae.id("tether_posts"));
    static final String KEY = "kelp_tether";

    public KelpTetherItem(Item.Properties properties) {
        super(properties);
    }

    /** A tied tether wears out after its uses (newer versions set a max damage component on the stack). */
    @Override
    public boolean isDamageable(ItemStack stack) {
        return FTComponents.TETHER_USES.has(stack);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return FTComponents.TETHER_USES.getOrDefault(stack, 0);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (!level.getBlockState(pos).is(POSTS)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel sl) {
            ItemStack stack = ctx.getItemInHand();
            FTComponents.TETHER_ANCHOR.set(stack, GlobalPos.of(level.dimension(), pos.immutable()));
            FTComponents.TETHER_USES.set(stack, Math.max(1, Gear.ticks(KEY, "uses", 16)));
            sl.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.2, 0.3, 0.2, 0.2);
            if (ctx.getPlayer() != null) {
                ctx.getPlayer().displayClientMessage(Component.translatable("message.finisterrae.kelp_tether.tied"), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return FTComponents.TETHER_ANCHOR.has(stack);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.tickCount % 2 != 0) {
            return;
        }
        if (player.fallDistance < Gear.get(KEY, "trigger_fall", 6) || player.isSpectator()) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        if (!openVoidBelow(level, player.blockPosition())) {
            return;
        }
        double reach = Gear.get(KEY, "line_length", 24);
        for (InteractionHand hand : InteractionHand.values()) {
            if (tryTether(level, player, player.getItemInHand(hand), reach)) {
                return;
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (tryTether(level, player, player.getInventory().getItem(i), reach)) {
                return;
            }
        }
    }

    private static boolean tryTether(ServerLevel level, ServerPlayer player, ItemStack stack, double reach) {
        if (!(stack.getItem() instanceof KelpTetherItem)) {
            return false;
        }
        GlobalPos anchor = FTComponents.TETHER_ANCHOR.get(stack);
        if (anchor == null || anchor.dimension() != level.dimension()) {
            return false;
        }
        BlockPos post = anchor.pos();
        double dx = post.getX() + 0.5 - player.getX();
        double dz = post.getZ() + 0.5 - player.getZ();
        if (dx * dx + dz * dz > reach * reach || !level.isLoaded(post)) {
            return false;
        }
        BlockState state = level.getBlockState(post);
        if (!state.is(POSTS)) {
            FTComponents.TETHER_ANCHOR.remove(stack);
            player.displayClientMessage(Component.translatable("message.finisterrae.kelp_tether.lost"), true);
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, post);
        double top = post.getY() + (shape.isEmpty() ? 1.0 : shape.max(Direction.Axis.Y));
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(), player.getZ(), 24, 0.3, 0.6, 0.3, 0.1);
        player.teleportTo(post.getX() + 0.5, top, post.getZ() + 0.5);
        player.setDeltaMovement(0, 0, 0);
        player.hurtMarked = true;
        player.resetFallDistance();
        level.sendParticles(ParticleTypes.PORTAL, post.getX() + 0.5, top + 0.5, post.getZ() + 0.5, 24, 0.3, 0.6, 0.3, 0.3);
        stack.hurtAndBreak(1, player, e -> {});
        return true;
    }

    private static boolean openVoidBelow(Level level, BlockPos from) {
        BlockPos.MutableBlockPos p = from.mutable();
        for (int y = from.getY(); y >= level.getMinBuildHeight(); y--) {
            p.setY(y);
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && !s.getCollisionShape(level, p).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
