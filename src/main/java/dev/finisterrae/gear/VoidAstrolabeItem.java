package dev.finisterrae.gear;


import net.minecraft.world.InteractionResultHolder;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.FinisTerrae;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Orrery gear: on use, finds the nearest structure in the tag finisterrae:astrolabe_targets and points at it like a
 * lodestone compass. The tag holds the Void Citadel; the Void Lighthouse joins the tag once it exists. Numbers:
 * finisterrae/gear/void_astrolabe.json.
 */
public class VoidAstrolabeItem extends GearItem {
    public static final TagKey<Structure> TARGETS = TagKey.create(Registries.STRUCTURE, FinisTerrae.id("astrolabe_targets"));
    static final String KEY = "void_astrolabe";

    public VoidAstrolabeItem(Item.Properties properties) {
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
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack.getItem(), GearMoves.ticks(KEY, "cooldown", 40));
        if (!aim(sl, player.blockPosition(), stack)) {
            player.displayClientMessage(Component.translatable("message.finisterrae.void_astrolabe.none"), true);
            return InteractionResult.SUCCESS;
        }
        sl.playSound(null, player.getX(), player.getY(), player.getZ(), FTSounds.ev("item.void_astrolabe.lock"), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("message.finisterrae.void_astrolabe.found"), true);
        return InteractionResult.SUCCESS;
    }

    /** Points the stack at the nearest target structure. Returns false and clears the needle when none is in range. */
    public static boolean aim(ServerLevel level, BlockPos from, ItemStack stack) {
        BlockPos found = level.findNearestMapStructure(TARGETS, from, GearMoves.ticks(KEY, "search_chunks", 100), false);
        if (found == null) {
            stack.remove(DataComponents.LODESTONE_TRACKER);
            return false;
        }
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), found)), false));
        return true;
    }
}
