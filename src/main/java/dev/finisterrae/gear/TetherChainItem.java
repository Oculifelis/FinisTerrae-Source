package dev.finisterrae.gear;


import net.minecraft.world.InteractionResultHolder;import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Reliquary Warden gear: drags the aimed mob closer. Numbers: finisterrae/gear/tether_chain.json. */
public class TetherChainItem extends GearItem {
    static final String KEY = "tether_chain";

    public TetherChainItem(Item.Properties properties) {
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
        LivingEntity target = GearMoves.aimed(player, GearMoves.num(KEY, "range", 16), 0.97);
        if (target == null) {
            return InteractionResult.FAIL;
        }
        if (pull(sl, player, target) <= 0.0) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack.getItem(), GearMoves.ticks(KEY, "cooldown", 40));
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        return InteractionResult.SUCCESS;
    }

    /** Pulls the target toward the player by the tuned distance. Returns how far it moved. */
    public static double pull(ServerLevel level, Player player, LivingEntity target) {
        return GearMoves.pullToward(level, target, player.position(), GearMoves.num(KEY, "pull", 6), 1.5);
    }
}
