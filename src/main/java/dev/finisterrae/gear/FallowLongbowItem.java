package dev.finisterrae.gear;

import net.neoforged.neoforge.event.EventHooks;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * The Fallow Longbow: a vanilla bow in every way (draw, pull stages, enchantments). Arrows it fires remember it as
 * their weapon, and {@link RareGearEvents} roots the mob they hit.
 */
public class FallowLongbowItem extends BowItem {
    public FallowLongbowItem(Item.Properties properties) {
        super(properties);
    }

    /** Vanilla's release, with the longbow's own shot sound in place of the plain bow twang. */
    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        ItemStack projectile = player.getProjectile(stack);
        if (projectile.isEmpty()) {
            return false;
        }
        int timeHeld = this.getUseDuration(stack, entity) - remainingTime;
        timeHeld = EventHooks.onArrowLoose(stack, level, player, timeHeld, true);
        if (timeHeld < 0) {
            return false;
        }
        float pow = getPowerForTime(timeHeld);
        if (pow < 0.1) {
            return false;
        }
        List<ItemStack> fired = draw(stack, projectile, player);
        if (level instanceof ServerLevel serverLevel && !fired.isEmpty()) {
            this.shoot(serverLevel, player, player.getUsedItemHand(), stack, fired, pow * 3.0F, 1.0F, pow == 1.0F, null);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.fallow_longbow.shoot"), SoundSource.PLAYERS,
            1.0F, 0.9F + level.getRandom().nextFloat() * 0.15F + pow * 0.1F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
        Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
