package dev.finisterrae.ashen.mob;

import com.fundamentum.api.SoulFire;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.critter.CritterTuning;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Crater toad: sits in the crater floors. When a target is in range and in sight it puffs its throat sac, then spits a
 * gout of embers that hurts and sets the target on soul fire. A target that breaks line of sight during the puff is
 * missed. Numbers in mob_tuning/crater_toad.json (spit_range, puff_ticks, spit_cooldown_ticks, spit_damage, fire_seconds).
 */
public class CraterToad extends Monster implements AshenPose {
    public static final String KEY = "crater_toad";
    private static final EntityDataAccessor<Integer> PUFF = SynchedEntityData.defineId(CraterToad.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PUFF_LEN = SynchedEntityData.defineId(CraterToad.class, EntityDataSerializers.INT);
    private boolean tuned;
    private int cooldown;

    public CraterToad(EntityType<? extends CraterToad> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 16.0)
            .add(Attributes.MOVEMENT_SPEED, 0.18)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public static boolean canSpawn(EntityType<CraterToad> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public float pose(float partialTick) {
        int p = this.entityData.get(PUFF);
        return p <= 0 ? 0.0F : Math.min(1.0F, (p + partialTick) / Math.max(1, this.entityData.get(PUFF_LEN)));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PUFF, 0);
        this.entityData.define(PUFF_LEN, 20);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SpitGoal());
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8, 0.002F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
        int p = this.entityData.get(PUFF);
        if (p <= 0) {
            return;
        }
        if (p < this.entityData.get(PUFF_LEN)) {
            this.entityData.set(PUFF, p + 1);
            return;
        }
        this.entityData.set(PUFF, 0);
        this.cooldown = Tuning.ticks(KEY, "spit_cooldown_ticks", 60);
        LivingEntity t = this.getTarget();
        if (t != null && t.isAlive() && this.hasLineOfSight(t)) {
            this.spit(level, t);
        }
    }

    private void spit(ServerLevel level, LivingEntity t) {
        Vec3 from = this.getEyePosition();
        Vec3 to = t.getEyePosition().subtract(0, t.getBbHeight() * 0.3, 0);
        Vec3 step = to.subtract(from);
        int n = Math.max(4, (int) (step.length() * 3));
        for (int i = 0; i <= n; i++) {
            Vec3 at = from.add(step.scale(i / (double) n));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
        level.sendParticles(ParticleTypes.LAVA, to.x, to.y, to.z, 3, 0.2, 0.2, 0.2, 0.0);
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "spit"), this.getSoundVolume(), this.getVoicePitch());
        if (t.hurt(this.damageSources().mobAttack(this), (float) Tuning.get(KEY, "spit_damage", 3.0))) {
            SoulFire.ignite(t, Tuning.ticks(KEY, "fire_seconds", 4) * 20);
        }
    }

    /** Faces the target and starts a puff when it is in range and in sight. */
    private class SpitGoal extends Goal {
        SpitGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            CraterToad toad = CraterToad.this;
            LivingEntity t = toad.getTarget();
            if (t == null || !t.isAlive()) {
                return false;
            }
            double r = Tuning.get(KEY, "spit_range", 10.0);
            return toad.distanceToSqr(t) < r * r;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            CraterToad.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            CraterToad toad = CraterToad.this;
            LivingEntity t = toad.getTarget();
            if (t == null) {
                return;
            }
            toad.getLookControl().setLookAt(t, 30.0F, 30.0F);
            if (toad.cooldown <= 0 && toad.entityData.get(PUFF) <= 0 && toad.hasLineOfSight(t)) {
                toad.entityData.set(PUFF_LEN, Math.max(5, Tuning.ticks(KEY, "puff_ticks", 20)));
                toad.entityData.set(PUFF, 1);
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
}
