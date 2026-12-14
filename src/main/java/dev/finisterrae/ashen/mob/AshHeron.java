package dev.finisterrae.ashen.mob;

import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.critter.Crawler;
import dev.finisterrae.phasef.critter.CritterTuning;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ash heron: a tall, shy wading bird. It stalks the crater floors and spears small crawlers (the critter crabs and
 * endermites). When a player comes close it takes off, flapping up and away, and glides back down out of reach. Numbers in
 * mob_tuning/ash_heron.json (flee_range, takeoff_speed, flight_ticks, takeoff_cooldown_ticks and the stats).
 */
public class AshHeron extends PathfinderMob implements AshenPose {
    public static final String KEY = "ash_heron";
    private static final EntityDataAccessor<Integer> FLIGHT = SynchedEntityData.defineId(AshHeron.class, EntityDataSerializers.INT);
    private boolean tuned;
    private int cooldown;

    public AshHeron(EntityType<? extends AshHeron> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 12.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.FOLLOW_RANGE, 14.0);
    }

    public static boolean canSpawn(EntityType<AshHeron> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    public boolean flying() {
        return this.entityData.get(FLIGHT) > 0;
    }

    @Override
    public float pose(float partialTick) {
        return this.flying() ? 1.0F : 0.0F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(FLIGHT, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.0, 1.4));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Crawler.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Endermite.class, true));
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
        int f = this.entityData.get(FLIGHT);
        if (f > 0) {
            // flap while rising, then glide: a gentle fall instead of a drop
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.max(v.y, -0.12), v.z);
            this.fallDistance = 0;
            this.entityData.set(FLIGHT, this.onGround() && f < Tuning.ticks(KEY, "flight_ticks", 60) - 5 ? 0 : f - 1);
            return;
        }
        if (this.cooldown > 0 || !this.onGround()) {
            return;
        }
        double r = Tuning.get(KEY, "flee_range", 5.0);
        Player p = level.getNearestPlayer(this, r);
        if (p != null && !p.isSpectator() && !p.isCreative()) {
            this.takeOff(p.position());
        }
    }

    /** Leaps up and away from a point and starts the glide. */
    public void takeOff(Vec3 from) {
        Vec3 away = this.position().subtract(from).multiply(1, 0, 1);
        if (away.lengthSqr() < 1.0E-4) {
            away = new Vec3(this.random.nextDouble() - 0.5, 0, this.random.nextDouble() - 0.5);
        }
        double s = Tuning.get(KEY, "takeoff_speed", 0.7);
        this.setDeltaMovement(away.normalize().scale(s).add(0, s * 1.1, 0));
        this.setYRot((float) (Math.atan2(-away.x, away.z) * 180.0 / Math.PI));
        this.yBodyRot = this.getYRot();
        this.getNavigation().stop();
        this.entityData.set(FLIGHT, Tuning.ticks(KEY, "flight_ticks", 60));
        this.cooldown = Tuning.ticks(KEY, "takeoff_cooldown_ticks", 100);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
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
