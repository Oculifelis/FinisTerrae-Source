package dev.finisterrae.edge;

import net.minecraft.sounds.SoundSource;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

/** Casts a VoidBobber. Use again to reel in, or to pull on the line while a serpent fights it. */
public class VoidRodItem extends Item {
    public VoidRodItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack rod = player.getItemInHand(hand);
        VoidBobber bobber = VoidBobber.of(player);
        if (bobber != null) {
            if (!level.isClientSide()) {
                int dmg = bobber.use(rod, player);
                if (dmg > 0) {
                    rod.hurtAndBreak(dmg, player, hand.asEquipmentSlot());
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.void_rod.reel"), SoundSource.NEUTRAL, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            rod.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
        } else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.void_rod.cast"), SoundSource.NEUTRAL, 0.6F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            if (level instanceof ServerLevel sl) {
                Projectile.spawnProjectile(new VoidBobber(player, level), sl, rod);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            rod.causeUseVibration(player, GameEvent.ITEM_INTERACT_START);
        }
        return InteractionResult.SUCCESS;
    }
}
