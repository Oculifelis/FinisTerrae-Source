package dev.finisterrae.gear;

import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.sounds.SoundSource;
import dev.finisterrae.sound.FTSounds;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The Fallow Longbow: a vanilla bow in every way (draw, pull stages, enchantments). Arrows it fires remember it as
 * their weapon, and {@link RareGearEvents} roots the mob they hit.
 */
public class FallowLongbowItem extends BowItem {
    public FallowLongbowItem(Item.Properties properties) {
        super(properties);
    }

    /** Persistent-data flag on arrows this bow fires; newer versions read the arrow's weapon stack instead. */
    public static final String FIRED_TAG = "finisterrae:fallow_longbow";

    /** Vanilla's release, with the longbow's own shot sound in place of the plain bow twang. */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player)) {
            return;
        }
        boolean infinite = player.getAbilities().instabuild
            || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0;
        ItemStack projectile = player.getProjectile(stack);
        int timeHeld = this.getUseDuration(stack) - remainingTime;
        timeHeld = ForgeEventFactory.onArrowLoose(stack, level, player, timeHeld, !projectile.isEmpty() || infinite);
        if (timeHeld < 0 || (projectile.isEmpty() && !infinite)) {
            return;
        }
        if (projectile.isEmpty()) {
            projectile = new ItemStack(Items.ARROW);
        }
        float pow = getPowerForTime(timeHeld);
        if (pow < 0.1) {
            return;
        }
        boolean free = player.getAbilities().instabuild
            || (projectile.getItem() instanceof ArrowItem a && a.isInfinite(projectile, stack, player));
        if (!level.isClientSide) {
            ArrowItem arrowItem = (ArrowItem) (projectile.getItem() instanceof ArrowItem ? projectile.getItem() : Items.ARROW);
            AbstractArrow arrow = this.customArrow(arrowItem.createArrow(level, projectile, player));
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, pow * 3.0F, 1.0F);
            if (pow == 1.0F) {
                arrow.setCritArrow(true);
            }
            int power = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            if (power > 0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + power * 0.5 + 0.5);
            }
            int punch = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            if (punch > 0) {
                arrow.setKnockback(punch);
            }
            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                arrow.setSecondsOnFire(100);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            if (free || player.getAbilities().instabuild && (projectile.is(Items.SPECTRAL_ARROW) || projectile.is(Items.TIPPED_ARROW))) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            arrow.getPersistentData().putBoolean(FIRED_TAG, true);
            level.addFreshEntity(arrow);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.fallow_longbow.shoot"), SoundSource.PLAYERS,
            1.0F, 0.9F + level.getRandom().nextFloat() * 0.15F + pow * 0.1F);
        if (!free && !player.getAbilities().instabuild) {
            projectile.shrink(1);
            if (projectile.isEmpty()) {
                player.getInventory().removeItem(projectile);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> builderList, TooltipFlag flag) {
        Consumer<Component> builder = builderList::add;
        builder.accept(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
