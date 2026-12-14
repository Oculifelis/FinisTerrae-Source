package dev.finisterrae.gear;


import net.minecraft.world.InteractionResultHolder;import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Orrery gear: fires one of the Orrery's crystal shards at the aimed mob. Numbers: finisterrae/gear/starshard_wand.json. */
public class StarshardWandItem extends GearItem {
    static final String KEY = "starshard_wand";

    public StarshardWandItem(Item.Properties properties) {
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
        LivingEntity target = GearMoves.aimed(player, GearMoves.num(KEY, "range", 24), 0.94);
        if (target == null) {
            return InteractionResult.FAIL;
        }
        GearMoves.shard(sl, player, target, (float) GearMoves.num(KEY, "damage", 5), 0);
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack.getItem(), GearMoves.ticks(KEY, "cooldown", 20));
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        return InteractionResult.SUCCESS;
    }
}
