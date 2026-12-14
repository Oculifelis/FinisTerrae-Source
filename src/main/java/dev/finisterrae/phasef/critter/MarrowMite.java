package dev.finisterrae.phasef.critter;

import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import dev.finisterrae.entity.Tuning;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Marrow mite: a six-legged lander. It runs at a player, jumps onto them and holds on for one drill: the legs plant, the
 * baseplate presses down, the sheath contracts and the tube punches in (that is the bite), then it lets go and drops off.
 * Every number is in mob_tuning/marrow_mite.json (drill_ticks, drill_hit_tick, cooldown_ticks, latch_reach and the stats).
 */
public class MarrowMite extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "marrow_mite";
    private static final EntityDataAccessor<Integer> DRILL = SynchedEntityData.defineId(MarrowMite.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRILL_LEN = SynchedEntityData.defineId(MarrowMite.class, EntityDataSerializers.INT);
    private boolean tuned;
    private int cooldown;

    public MarrowMite(EntityType<? extends MarrowMite> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 6.0)
            .add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends Monster> castMonster(EntityType<?> type) {
        return (EntityType<? extends Monster>) type;
    }

    public static <T extends Mob> boolean canSpawn(EntityType<T> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Monster.checkMonsterSpawnRules(castMonster(type), level, reason, pos, random);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LatchGoal());
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DRILL, 0);
        this.entityData.define(DRILL_LEN, 45);
    }

    public boolean drilling() {
        return this.entityData.get(DRILL) > 0;
    }

    /** 0..1 through the drill, or -1 when not drilling. */
    public float drillProgress(float partialTick) {
        int d = this.entityData.get(DRILL);
        if (d <= 0) {
            return -1.0F;
        }
        return Math.min(1.0F, (d - 1 + partialTick) / Math.max(1, this.entityData.get(DRILL_LEN)));
    }

    /** Starts a drill now (the latch goal, and the client test, which shows it without a target). */
    public void startDrill() {
        this.entityData.set(DRILL_LEN, Math.max(10, Tuning.ticks(KEY, "drill_ticks", 45)));
        this.entityData.set(DRILL, 1);
        this.getNavigation().stop();
    }

    /** Puts the drill at a given tick; with NoAi set it stays there (the client test shows the tube in). */
    public void holdDrillAt(int tick) {
        this.startDrill();
        this.entityData.set(DRILL, Math.max(1, tick));
    }

    private void endDrill() {
        this.entityData.set(DRILL, 0);
        this.cooldown = Tuning.ticks(KEY, "cooldown_ticks", 60);
        this.setNoGravity(false);
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            CritterTuning.apply(this, KEY, this.tuned);
            this.tuned = true;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        int d = this.entityData.get(DRILL);
        if (d <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            // ride on top of the target for the whole drill
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            this.moveTo(target.getX(), target.getBoundingBox().maxY, target.getZ(), this.getYRot(), this.getXRot());
            if (d == Tuning.ticks(KEY, "drill_hit_tick", 19)) {
                this.doHurtTarget(target);
            }
        }
        if (d >= this.entityData.get(DRILL_LEN)) {
            this.endDrill();
            if (target != null) {
                Vec3 off = this.position().subtract(target.position()).multiply(1, 0, 1);
                Vec3 push = off.lengthSqr() < 1.0E-4 ? new Vec3(this.random.nextDouble() - 0.5, 0, this.random.nextDouble() - 0.5) : off;
                this.setDeltaMovement(push.normalize().scale(0.3).add(0, 0.25, 0));
            }
        } else {
            this.entityData.set(DRILL, d + 1);
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.drilling();
    }

    /** Runs at the target and latches on once in reach. */
    private class LatchGoal extends Goal {
        private int repath;

        LatchGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = MarrowMite.this.getTarget();
            return t != null && t.isAlive() && MarrowMite.this.cooldown <= 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() || MarrowMite.this.drilling();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            MarrowMite.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            MarrowMite mite = MarrowMite.this;
            LivingEntity t = mite.getTarget();
            if (t == null || mite.drilling()) {
                return;
            }
            mite.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (--this.repath <= 0) {
                this.repath = 8;
                mite.getNavigation().moveTo(t, 1.2);
            }
            double reach = t.getBbWidth() / 2.0 + n("latch_reach", 1.0);
            if (mite.distanceToSqr(t.getX(), t.getY(), t.getZ()) < reach * reach) {
                mite.startDrill();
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
