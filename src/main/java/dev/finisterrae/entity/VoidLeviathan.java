package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.phased.Lighthouses;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Void Leviathan, a glass drifter of the deep void. Five glowing organs inside the glass body take the hits that
 * matter; the hull shrugs off most damage until they break. It bites, takes hold of a player in its jaws, sweeps the
 * area around its head after a warning, and when nearly dead (or with every organ broken) speeds up and dives.
 * A Leviathan called up at a lit lighthouse wick stays tied to that lamp: when the wick goes out it drifts off and heals.
 */
public class VoidLeviathan extends VoidBoss {
    private @Nullable BlockPos lamp;
    private boolean adrift;
    private int nextGrab = 200, nextSweep = 200, nextDive = 120, biteCd;

    public VoidLeviathan(EntityType<? extends VoidLeviathan> type, Level level) {
        super(type, level, VoidBodyData.LEVIATHAN, BossEvent.BossBarColor.BLUE);
    }

    @Override
    protected String damageField() {
        return "bite_damage";
    }

    @Override
    protected double damageFallback() {
        return 24.0;
    }

    public void lamp(@Nullable BlockPos wick) {
        this.lamp = wick;
    }

    public @Nullable BlockPos lamp() {
        return this.lamp;
    }

    public boolean adrift() {
        return this.adrift;
    }

    @Override
    protected boolean mayHunt(ServerLevel level) {
        return !this.adrift;
    }

    @Override
    protected int phaseFor(float ratio) {
        int all = this.organCount() == 0 ? 0 : (1 << this.organCount()) - 1;
        if (ratio <= this.n("enrage_at", 0.25) || all > 0 && (this.brokenOrgans() & all) == all) {
            return 2;
        }
        return ratio <= this.n("sweep_at", 0.6) ? 1 : 0;
    }

    @Override
    protected void fight(ServerLevel level, @Nullable LivingEntity target) {
        if (this.lamp != null && this.tickCount % 100 == 0 && this.flag("lamp_leash", true)) {
            this.adrift = !Lighthouses.litWithin(level, this.lamp.getX() + 0.5, this.lamp.getY() + 0.5, this.lamp.getZ() + 0.5, 16.0);
            if (this.adrift && target != null) {
                this.setTarget(null);
                target = null;
            }
        }
        if (this.adrift && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal((float) (this.getMaxHealth() * this.n("regen_percent_per_minute", 5.0) / 100.0 / 60.0));
        }
        if (this.biteCd > 0) {
            this.biteCd--;
        }
        boolean enraged = this.phase() >= 2;
        double speed = 0.45 * (enraged ? this.n("enrage_speed", 1.4) : 1.0);
        if (this.action() == HOLD) {
            this.cruise(12.0, 0.15);
            return;
        }
        if (target == null) {
            if (this.action() != CRUISE) {
                this.action(CRUISE);
            }
            this.cruise(40.0, 0.25);
            return;
        }
        Vec3 head = this.headCentre();
        switch (this.action()) {
            case WARN -> {
                this.steer(this.position(), 0.0, 0.1);
                if (this.t >= this.seconds("sweep_warning_seconds", 1.5)) {
                    this.sweep(level);
                }
            }
            case DIVE -> {
                this.steer(target.position(), speed * 1.8, 0.2);
                if (this.headTouches(target, 1.0)) {
                    this.strike(level, target, (float) this.n("dive_damage", 20.0), 2.0);
                    this.action(CRUISE);
                } else if (this.t > 60) {
                    this.action(CRUISE);
                }
            }
            case SWEEP -> {
                if (this.t > 10) {
                    this.action(CRUISE);
                }
            }
            default -> {
                if (this.action() == ATTACK && this.t > 10) {
                    this.action(CRUISE);
                }
                this.steer(target.getEyePosition(), speed, 0.08);
                if (this.biteCd <= 0 && this.headTouches(target, 1.0)) {
                    this.strike(level, target, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE), 1.0);
                    this.biteCd = 30;
                    this.action(ATTACK);
                } else if (this.tickCount >= this.nextGrab && head.distanceTo(target.position()) < this.n("grab_reach", 10.0)) {
                    this.nextGrab = this.tickCount + this.seconds("grab_interval_seconds", 14.0);
                    this.grab(target, this.seconds("grab_hold_seconds", 3.0));
                } else if (this.phase() >= 1 && this.tickCount >= this.nextSweep && head.distanceTo(target.position()) < this.n("sweep_length", 24.0)) {
                    this.nextSweep = this.tickCount + this.seconds("sweep_interval_seconds", 18.0);
                    this.action(WARN);
                    this.playSound(FTSounds.ev("entity.void_leviathan.curse"), 4.0F, 1.0F);
                } else if (enraged && this.tickCount >= this.nextDive) {
                    this.nextDive = this.tickCount + this.seconds("dive_interval_seconds", 12.0);
                    this.action(DIVE);
                }
            }
        }
    }

    /** Hits every player within sweep_length of the head and throws them back. */
    private void sweep(ServerLevel level) {
        Vec3 head = this.headCentre();
        double r = this.n("sweep_length", 24.0);
        for (Player p : level.getEntitiesOfClass(Player.class, this.head().getBoundingBox().inflate(r), q -> !q.isCreative() && !q.isSpectator())) {
            if (p.position().distanceTo(head) <= r) {
                this.strike(level, p, (float) this.n("sweep_damage", 14.0), this.n("sweep_knockback", 3.0));
            }
        }
        this.action(SWEEP);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.lamp != null) {
            out.putLong("lamp", this.lamp.asLong());
        }
        out.putBoolean("adrift", this.adrift);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        long l = in.getLongOr("lamp", Long.MIN_VALUE);
        this.lamp = l == Long.MIN_VALUE ? null : BlockPos.of(l);
        this.adrift = in.getBooleanOr("adrift", false);
    }
}
