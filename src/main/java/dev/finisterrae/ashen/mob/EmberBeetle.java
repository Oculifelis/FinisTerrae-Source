package dev.finisterrae.ashen.mob;

import net.minecraft.nbt.CompoundTag;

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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ember beetle: a scarab of the Ember Craters that rolls a ball of glowing ember ash ahead of it. It minds its own
 * business until hit. The first hit cracks the ball, which bursts in soul fire over whoever struck it; the beetle then
 * fights back and packs a new ball over time. Numbers in mob_tuning/ember_beetle.json (fire_seconds,
 * ball_regrow_ticks and the stats).
 */
public class EmberBeetle extends PathfinderMob implements AshenPose {
    public static final String KEY = "ember_beetle";
    private static final EntityDataAccessor<Boolean> BALL = SynchedEntityData.defineId(EmberBeetle.class, EntityDataSerializers.BOOLEAN);
    private boolean tuned;
    private int regrow;

    public EmberBeetle(EntityType<? extends EmberBeetle> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 14.0)
            .add(Attributes.MOVEMENT_SPEED, 0.2)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.FOLLOW_RANGE, 12.0);
    }

    public static boolean canSpawn(EntityType<EmberBeetle> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    public boolean hasBall() {
        return this.entityData.get(BALL);
    }

    @Override
    public boolean part() {
        return this.hasBall();
    }

    @Override
    public float pose(float partialTick) {
        return this.hasBall() ? 1.0F : 0.0F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BALL, true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            CritterTuning.apply(this, KEY, this.tuned);
            this.tuned = true;
        }
        if (!this.hasBall() && this.getTarget() == null && --this.regrow <= 0) {
            this.entityData.set(BALL, true);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return super.hurt(source, damage);
        }
        boolean hurt = super.hurt(source, damage);
        if (hurt && this.hasBall() && source.getEntity() instanceof LivingEntity attacker && attacker != this) {
            this.crack(level, attacker);
        }
        return hurt;
    }

    /** The ball bursts: soul fire on the attacker, embers and ash on the ground in front. */
    private void crack(ServerLevel level, LivingEntity attacker) {
        this.entityData.set(BALL, false);
        this.regrow = Tuning.ticks(KEY, "ball_regrow_ticks", 1200);
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 at = this.position().add(-Mth.sin(yaw) * 0.9, 0.3, Mth.cos(yaw) * 0.9);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 14, 0.3, 0.25, 0.3, 0.04);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 4, 0.2, 0.1, 0.2, 0.0);
        level.sendParticles(ParticleTypes.ASH, at.x, at.y, at.z, 20, 0.4, 0.3, 0.4, 0.02);
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "crack"), this.getSoundVolume(), this.getVoicePitch());
        SoulFire.ignite(attacker, Tuning.ticks(KEY, "fire_seconds", 5) * 20);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putBoolean("Ball", this.hasBall());
        out.putInt("BallRegrow", this.regrow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.entityData.set(BALL, in.getBooleanOr("Ball", true));
        this.regrow = in.getIntOr("BallRegrow", 0);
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
