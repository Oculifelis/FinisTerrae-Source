package dev.finisterrae.entity;

import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Void Louse: the small plated crawler of Pearlgrass Downs. It wanders and does no harm. When something hits it, it rolls
 * into a ball with its plates outside, stays still and takes far less damage until it uncurls. Numbers come from
 * data/finisterrae/finisterrae/mob_tuning/void_louse.json.
 */
public class VoidLouse extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "void_louse";
    private static final EntityDataAccessor<Integer> ROLLED = SynchedEntityData.defineId(VoidLouse.class, EntityDataSerializers.INT);
    /** how far rolled up, 0 walking .. 1 a closed ball; eased toward the synced state on both sides, read by the renderer */
    private float roll, rollO;

    public VoidLouse(EntityType<? extends VoidLouse> type, Level level) {
        super(type, level);
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 6.0)
            .add(Attributes.ARMOR, 2.0)
            .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    /** Natural spawns: only in the End, on solid ground. Which biomes and how many is in the biome files. */
    public static boolean canSpawn(EntityType<VoidLouse> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 4.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROLLED, 0);
    }

    public boolean isRolled() {
        return this.entityData.get(ROLLED) > 0;
    }

    public float roll(float partialTick) {
        return Mth.lerp(partialTick, this.rollO, this.roll);
    }

    @Override
    public void tick() {
        super.tick();
        this.rollO = this.roll;
        float target = this.isRolled() ? 1.0F : 0.0F;
        float step = 1.0F / Math.max(1.0F, (float) n("roll_up_ticks", 6));
        this.roll = this.roll < target ? Math.min(target, this.roll + step) : Math.max(target, this.roll - step);
        if (!this.level().isClientSide()) {
            int left = this.entityData.get(ROLLED);
            if (left > 0) {
                this.entityData.set(ROLLED, left - 1);
            }
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isRolled();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (this.isRolled()) {
            amount *= (float) n("rolled_damage_taken", 0.25);
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.isAlive()) {
            this.entityData.set(ROLLED, (int) Math.round(n("rolled_ticks", 80)));
            this.getNavigation().stop();
        }
        return hurt;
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
