package dev.finisterrae.entity;

import dev.finisterrae.sound.FTSounds;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rune Wisp: a Citadel lantern spirit. It drifts through the halls, keeps its distance from a player and fires homing
 * rune bolts that lift what they hit. Numbers come from data/finisterrae/finisterrae/mob_tuning/rune_wisp.json.
 */
public class RuneWisp extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "rune_wisp";
    private boolean tuned;

    public RuneWisp(EntityType<? extends RuneWisp> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 24.0)
            .add(Attributes.ARMOR, 2.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.4)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    private static int t(String field, int fallback) {
        return Tuning.ticks(KEY, field, fallback);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level) {
            @Override
            public boolean isStableDestination(BlockPos pos) {
                return this.level.isInWorldBounds(pos) && this.level.getBlockState(pos).isAir();
            }
        };
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new BoltGoal());
        this.goalSelector.addGoal(7, new DriftGoal());
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Reads the table on the first tick, then every 10 s so /reload reaches live wisps. */
    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 24.0));
        set(Attributes.ARMOR, n("armor", 2.0));
        set(Attributes.FLYING_SPEED, n("flying_speed", 0.4));
        set(Attributes.FOLLOW_RANGE, n("follow_range", 24.0));
        this.setHealth(this.tuned ? ratio * this.getMaxHealth() : this.getMaxHealth());
        this.tuned = true;
    }

    private void set(Attribute attribute, double value) {
        AttributeInstance a = this.getAttribute(attribute);
        if (a != null && a.getBaseValue() != value) {
            a.setBaseValue(value);
        }
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            this.applyTuning();
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.resetFallDistance();
    }

    /** Drift about when nothing is targeted, staying off the floor. */
    private final class DriftGoal extends RandomStrollGoal {
        private DriftGoal() {
            super(RuneWisp.this, 0.7, 60);
        }

        @Override
        public boolean canUse() {
            return RuneWisp.this.getTarget() == null && RuneWisp.this.getNavigation().isDone() && super.canUse();
        }

        @Override
        protected @Nullable Vec3 getPosition() {
            Vec3 facing = RuneWisp.this.getViewVector(0.0F);
            Vec3 to = AirAndWaterRandomPos.getPos(RuneWisp.this, 8, 3, 1, facing.x, facing.z, Math.PI);
            return to != null && RuneWisp.this.getNavigation().isStableDestination(BlockPos.containing(to)) ? to : null;
        }
    }

    /** Hold a set distance from the target in sight and fire a rune bolt whenever the cooldown is up. */
    private final class BoltGoal extends Goal {
        private int cooldown, repath;

        private BoltGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = RuneWisp.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            this.cooldown = t("bolt_windup_ticks", 20);
            this.repath = 0;
        }

        @Override
        public void stop() {
            RuneWisp.this.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            RuneWisp w = RuneWisp.this;
            LivingEntity target = w.getTarget();
            if (target == null) {
                return;
            }
            w.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double keep = n("keep_distance", 7.0);
            double dist = w.distanceTo(target);
            if (--this.repath <= 0) {
                this.repath = 10;
                Vec3 away = w.position().subtract(target.position());
                Vec3 flat = new Vec3(away.x, 0.0, away.z);
                flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : flat.normalize();
                Vec3 to = target.position().add(flat.scale(keep)).add(0.0, n("hover_height", 2.5), 0.0);
                if (Math.abs(dist - keep) > 1.5 || w.getNavigation().isDone()) {
                    w.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
                }
            }
            if (--this.cooldown <= 0 && dist <= n("bolt_range", 16.0) && w.getSensing().hasLineOfSight(target)) {
                this.cooldown = t("bolt_cooldown_ticks", 50);
                if (w.level() instanceof ServerLevel level) {
                    level.addFreshEntity(new RuneBolt(level, w, target, Direction.Axis.Y,
                        (float) n("bolt_damage", 3.0), t("levitation_ticks", 60)));
                    w.playSound(FTSounds.ev("entity.rune_wisp.shoot"), 1.5F, 1.0F + (w.getRandom().nextFloat() - 0.5F) * 0.2F);
                }
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return FTSounds.mob(this, "ambient");
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return FTSounds.mob(this, "hurt");
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return FTSounds.mob(this, "death");
    }

    @Override
    public void playAttackSound() {
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
    }
}
