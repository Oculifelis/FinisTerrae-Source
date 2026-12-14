package dev.finisterrae.edge;


import net.minecraft.world.InteractionResultHolder;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.entity.VoidFish;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A bucket holding one live void fish. Used anywhere, it lets the fish swim off two blocks ahead. */
public class VoidFishBucketItem extends Item {
    public VoidFishBucketItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.playSound(FTSounds.ev("item.void_fish_bucket.empty"), 1.0F, 1.0F);
        if (level instanceof ServerLevel server) {
            Vec3 at = player.getEyePosition().add(player.getViewVector(1.0F).scale(2.0));
            VoidFish.release(server, this, at, stack.get(DataComponents.CUSTOM_NAME));
        }
        ItemStack empty = player.hasInfiniteMaterials() ? stack : new ItemStack(Items.BUCKET);
        return InteractionResultHolder.sidedSuccess(empty, level.isClientSide());
    }
}
