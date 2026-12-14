package dev.finisterrae.phasef.critter;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.FTPhaseF;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Small living-world touches: nacre crabs rush whoever breaks a giant pearl near them, a hurt glow ink squid bursts
 * ink that blinds what hurt it, and the pearlescent ring of the Halo throws a jumping player up.
 */
@EventBusSubscriber(modid = FinisTerrae.MODID)
public final class Ecology {
    private Ecology() {}

    @SubscribeEvent
    public static void pearlBroken(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getState().is(FTPhaseF.GIANT_PEARL.get())) {
            return;
        }
        Player player = event.getPlayer();
        BlockPos pos = event.getPos();
        List<Crawler> crabs = level.getEntitiesOfClass(Crawler.class, new AABB(pos).inflate(16.0),
            c -> c.getType() == FTCritters.NACRE_CRAB.get());
        for (Crawler crab : crabs) {
            crab.setTarget(player);
        }
    }

    @SubscribeEvent
    public static void squidHurt(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof GlowInkSquid squid) || !(squid.level() instanceof ServerLevel level)) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && level.getRandom().nextInt(3) == 0) {
            attacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            level.sendParticles(ParticleTypes.GLOW_SQUID_INK, squid.getX(), squid.getY() + 0.5, squid.getZ(), 12, 0.4, 0.4, 0.4, 0.05);
            if (attacker instanceof Mob mob && mob.getTarget() == squid) {
                mob.setTarget(null);
            }
        }
    }

    @SubscribeEvent
    public static void haloJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e instanceof Player p) || p.level().isClientSide()) {
            return;
        }
        BlockPos under = p.blockPosition().below();
        if (p.level().getBlockState(under).is(Blocks.PEARLESCENT_FROGLIGHT)
            && p.level().getBiome(under).is(FinisTerrae.id("halo"))) {
            p.setDeltaMovement(p.getDeltaMovement().add(0.0, 0.7, 0.0));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
            p.syncVelocity = true;
        }
    }
}
