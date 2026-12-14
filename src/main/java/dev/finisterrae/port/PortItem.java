package dev.finisterrae.port;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/** An item that applies the {@link Extras} set on its properties: enchantability, repair, hit damage, sword, shield. */
public class PortItem extends Item {
    private final Extras.Data extras;

    public PortItem(Item.Properties properties) {
        super(properties);
        this.extras = Extras.take(properties);
    }

    @Override
    public int getEnchantmentValue() {
        return this.extras.enchant;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return this.extras.repair != null ? this.extras.repair.get().test(repairCandidate) : super.isValidRepairItem(stack, repairCandidate);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this.extras.weaponDamage > 0) {
            stack.hurtAndBreak(this.extras.weaponDamage, attacker, EquipmentSlot.MAINHAND);
        }
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !(this.extras.sword && player.isCreative());
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        if (this.extras.sword && ItemAbilities.DEFAULT_SWORD_ACTIONS.contains(ability)) {
            return true;
        }
        if (this.extras.shield && ItemAbilities.DEFAULT_SHIELD_ACTIONS.contains(ability)) {
            return true;
        }
        return super.canPerformAction(stack, ability);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return this.extras.shield ? UseAnim.BLOCK : super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return this.extras.shield ? 72000 : super.getUseDuration(stack, entity);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (this.extras.shield) {
            ItemStack stack = player.getItemInHand(hand);
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return super.use(level, player, hand);
    }
}
