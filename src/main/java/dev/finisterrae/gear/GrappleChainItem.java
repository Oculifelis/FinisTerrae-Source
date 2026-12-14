package dev.finisterrae.gear;


import net.minecraft.world.InteractionResultHolder;import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Chain Warden gear: hooks the aimed block and pulls the player to it. Numbers: finisterrae/gear/grapple_chain.json. */
public class GrappleChainItem extends GearItem {
    static final String KEY = "grapple_chain";

    public GrappleChainItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return dev.finisterrae.port.Interact.holder(this.use26(level, player, hand), player.getItemInHand(hand));
    }

    private InteractionResult use26(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        HitResult hit = player.pick(GearMoves.num(KEY, "range", 16), 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.FAIL;
        }
        Vec3 point = block.getDirection() == net.minecraft.core.Direction.UP ? block.getLocation()
            : block.getLocation().add(net.minecraft.world.phys.Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(0.5)).subtract(0.0, player.getBbHeight() * 0.5, 0.0);
        if (grapple(sl, player, point) <= 0.0) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack.getItem(), GearMoves.ticks(KEY, "cooldown", 30));
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        return InteractionResult.SUCCESS;
    }

    /** Pulls the player to the point, the full range at most. Returns how far the player moved. */
    public static double grapple(ServerLevel level, Player player, Vec3 point) {
        return GearMoves.pullToward(level, player, point, GearMoves.num(KEY, "range", 16) + 1.0, 0.0);
    }
}
