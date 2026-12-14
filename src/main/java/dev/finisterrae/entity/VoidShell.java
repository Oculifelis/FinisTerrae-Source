package dev.finisterrae.entity;

import dev.finisterrae.sound.FTSounds;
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
 * The Void Shell: a slow armoured hulk of The Ebb. It drags far targets in with its hooks, then rams; a ram that lands
 * hits hard and throws the target back. Below half health it rams more often.
 */
public class VoidShell extends VoidBoss {
    private int nextRam = 120, nextHook = 60;

    public VoidShell(EntityType<? extends VoidShell> type, Level level) {
        super(type, level, VoidBodyData.SHELL, BossEvent.BossBarColor.WHITE);
    }

    public static boolean canSpawn(EntityType<VoidShell> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return canSpawnBase(type, level, reason, pos, random);
    }

    @Override
    protected String damageField() {
        return "ram_damage";
    }

    @Override
    protected double damageFallback() {
        return 14.0;
    }

    @Override
    protected void fight(ServerLevel level, @Nullable LivingEntity target) {
        if (target == null) {
            if (this.action() != CRUISE) {
                this.action(CRUISE);
            }
            this.cruise(16.0, 0.15);
            return;
        }
        if (this.action() == ATTACK) {
            this.steer(target.getEyePosition(), 1.2, 0.25);
            if (this.headTouches(target, 0.5)) {
                this.strike(level, target, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE), this.n("ram_knockback", 2.5));
                this.action(CRUISE);
            } else if (this.t > 40) {
                this.action(CRUISE);
            }
            return;
        }
        if (this.action() == SWEEP && this.t > 10) {
            this.action(CRUISE);
        }
        this.steer(target.getEyePosition(), 0.2, 0.05);
        double dist = this.headCentre().distanceTo(target.position());
        if (dist > 8.0 && this.tickCount >= this.nextHook) {
            this.nextHook = this.tickCount + 80;
            Vec3 pull = this.headCentre().subtract(target.position()).normalize().scale(this.n("hook_pull", 5.0) * 0.2);
            target.push(pull.x, pull.y + 0.2, pull.z);
            target.syncVelocity = true;
            this.action(SWEEP);
            this.playSound(FTSounds.ev("entity.void_shell.retrieve"), 2.0F, 1.0F);
        } else if (this.tickCount >= this.nextRam) {
            double every = this.n("ram_interval_seconds", 9.0) * (this.phase() >= 1 ? 0.6 : 1.0);
            this.nextRam = this.tickCount + Math.max(20, (int) Math.round(every * 20.0));
            this.action(ATTACK);
            this.playSound(FTSounds.ev("entity.void_shell.call"), 2.0F, 1.0F);
        }
    }
}
