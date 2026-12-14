package dev.finisterrae.entity;

import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.edge.VoidCatches;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Void Hunter: a lean void predator that lives under the Antipodes slabs. It circles its prey, then lunges; a lunge
 * that connects bites and holds the target in its mandibles for a moment. Below half health it lunges more often.
 */
public class VoidHunter extends VoidBoss {
    private int nextLunge = 80;

    public VoidHunter(EntityType<? extends VoidHunter> type, Level level) {
        super(type, level, VoidBodyData.HUNTER, BossEvent.BossBarColor.PURPLE);
    }

    public static boolean canSpawn(EntityType<VoidHunter> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return (reason != EntitySpawnReason.NATURAL || VoidCatches.underAntipodes(pos.getX(), pos.getY(), pos.getZ()))
            && canSpawnBase(type, level, reason, pos, random);
    }

    @Override
    protected String damageField() {
        return "lunge_damage";
    }

    @Override
    protected double damageFallback() {
        return 12.0;
    }

    @Override
    protected float holdDamagePerSecond() {
        return (float) this.n("mandible_damage_per_second", 3.0);
    }

    @Override
    protected float holdBreakDamage() {
        return (float) this.n("mandible_break_damage", 15.0);
    }

    @Override
    protected void fight(ServerLevel level, @Nullable LivingEntity target) {
        if (this.action() == HOLD) {
            this.steer(this.position(), 0.0, 0.2);
            return;
        }
        if (target == null) {
            if (this.action() != CRUISE) {
                this.action(CRUISE);
            }
            this.cruise(20.0, 0.3);
            return;
        }
        if (this.action() == ATTACK) {
            this.steer(target.getEyePosition(), 1.4, 0.35);
            if (this.headTouches(target, 0.5)) {
                this.strike(level, target, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE), 0.0);
                this.grab(target, this.seconds("mandible_hold_seconds", 2.0));
            } else if (this.t > 30) {
                this.action(CRUISE);
            }
            return;
        }
        // circles the target about 8 blocks out, a little above it
        this.angle += 0.05;
        Vec3 c = target.position();
        this.steer(c.add(Math.cos(this.angle) * 8.0, 2.0 + Math.sin(this.angle * 0.7) * 2.0, Math.sin(this.angle) * 8.0), 0.5, 0.1);
        if (this.tickCount >= this.nextLunge) {
            double every = this.n("lunge_interval_seconds", 6.0) * (this.phase() >= 1 ? 0.6 : 1.0);
            this.nextLunge = this.tickCount + Math.max(20, (int) Math.round(every * 20.0));
            this.action(ATTACK);
            this.playSound(FTSounds.ev("entity.void_hunter.call"), 2.0F, 1.0F);
        }
    }
}
