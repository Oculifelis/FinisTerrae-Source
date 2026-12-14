package dev.finisterrae.phaseh;

import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phased.Lighthouses;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Rung within reach of a lit Void Lighthouse, it calls the ghost ship to the nearest open water of the void. */
public class SpectralBellItem extends Item {
    public SpectralBellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (!dev.finisterrae.config.FTModules.on(dev.finisterrae.config.FTModules.GHOST_SHIP)) {
            player.sendOverlayMessage(Component.translatable("item.finisterrae.spectral_bell.disabled"));
            return InteractionResult.FAIL;
        }
        BlockPos at = player.blockPosition();
        if (!Lighthouses.litWithin(server, player.getX(), player.getY(), player.getZ(), Lighthouses.range())) {
            player.sendOverlayMessage(Component.translatable("item.finisterrae.spectral_bell.no_light"));
            return InteractionResult.FAIL;
        }
        if (GhostShipArrivals.active(server, at)) {
            player.sendOverlayMessage(Component.translatable("item.finisterrae.spectral_bell.busy"));
            return InteractionResult.FAIL;
        }
        GhostShipArrivals.Dock dock = GhostShipArrivals.findDock(server, at);
        if (dock == null) {
            player.sendOverlayMessage(Component.translatable("item.finisterrae.spectral_bell.no_room"));
            return InteractionResult.FAIL;
        }
        GhostShip.sailTo(server, dock);
        server.playSound(null, at, FTSounds.ev("item.spectral_bell.ring"), SoundSource.PLAYERS, 1.0F, 1.0F);
        player.getCooldowns().addCooldown(player.getItemInHand(hand), Tuning.ticks("ghost_ship", "bell_cooldown_ticks", 1200));
        return InteractionResult.SUCCESS;
    }
}
