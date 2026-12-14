package dev.finisterrae.phasef;

import com.fundamentum.armorset.ArmorSets;
import com.fundamentum.port.FId;
import com.fundamentum.survival.Meter;
import com.fundamentum.survival.Survival;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phased.LighthouseLensBlock;
import dev.finisterrae.phasef.landmark.VoidBrine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.TickEvent;

/**
 * Void Diving: below Y 24 in the End a player's void pressure (Fundamentum survival meter finisterrae:void_pressure)
 * drains. Two pieces of the Void Diving Suit halve the drain and four quarter it. Above Y 24, in void brine or near a lit
 * lighthouse it refills. At zero the pressure hurts. The full suit (flag void_diver) lifts jumps below Y 30, cancels
 * fall damage there and holds the player up above Y -36 while any pressure is left.
 */
public final class VoidDiving {
    public static final FId METER = FId.of(FinisTerrae.MODID, "void_pressure");
    private static final String SET = "finisterrae:void_diving";
    private static final int DEPTH_Y = 24;
    private static final int BUOYANT_Y = 30;
    private static final int FLOOR_Y = -36;

    private VoidDiving() {}

    private static boolean inEnd(Player player) {
        return player.level().dimension() == Level.END;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.isSpectator() || player.isCreative() || !inEnd(player)) {
            return;
        }
        Meter meter = Survival.meter(METER);
        if (meter == null) {
            return;
        }
        // The abyssal floor: the full suit floats the player up above the floor while pressure is left.
        if (ArmorSets.hasFlag(player, "void_diver") && player.getY() < FLOOR_Y && Survival.get(player, meter) > 0) {
            player.setDeltaMovement(player.getDeltaMovement().x, Math.max(player.getDeltaMovement().y, 0.5), player.getDeltaMovement().z);
            player.hurtMarked = true;
            player.fallDistance = 0;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        double now = Survival.get(player, meter);
        if (player.getY() >= DEPTH_Y || player.isInFluidType(VoidBrine.TYPE.get()) || nearLitLighthouse(level, player.blockPosition())) {
            if (now < meter.max()) {
                Survival.add(player, meter, 4.0);
            }
            return;
        }
        int pieces = ArmorSets.pieces(player, SET);
        double drain = pieces >= 4 ? 0.5 : pieces >= 2 ? 1.0 : 2.0;
        if (now > 0) {
            Survival.add(player, meter, -drain);
        } else {
            player.hurt(level.damageSources().drown(), 2.0F);
        }
    }

    private static boolean nearLitLighthouse(ServerLevel level, BlockPos center) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8))) {
            var s = level.getBlockState(p);
            if (s.getBlock() instanceof LighthouseLensBlock && s.getValue(LighthouseLensBlock.LIT)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player && inEnd(player) && player.getY() < BUOYANT_Y
            && ArmorSets.hasFlag(player, "void_diver")) {
            player.setDeltaMovement(player.getDeltaMovement().add(0.0, 0.35, 0.0));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && inEnd(player) && player.getY() < BUOYANT_Y
            && ArmorSets.hasFlag(player, "void_diver")) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onVoidDamage(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player && event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD) && inEnd(player)
            && ArmorSets.hasFlag(player, "void_diver")) {
            Meter meter = Survival.meter(METER);
            if (meter != null && Survival.get(player, meter) > 0) {
                event.setCanceled(true);
                player.setDeltaMovement(0.0, 0.8, 0.0);
                player.hurtMarked = true;
            }
        }
    }
}
