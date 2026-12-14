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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Shore Skitter: the stilt-legged critter of Rimward Shallows and Pearlgrass Downs. It picks its way about on six long
 * legs and now and then stops to press its sucker to the ground and feed. It does no harm and runs when hit. Numbers
 * come from data/finisterrae/finisterrae/mob_tuning/shore_skitter.json.
 */
public class ShoreSkitter extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "shore_skitter";
    private static final EntityDataAccessor<Integer> FEEDING = SynchedEntityData.defineId(ShoreSkitter.class, EntityDataSerializers.INT);
    /** how far the sucker is down, 0 carried .. 1 pressed to the ground; eased toward the synced state, read by the renderer */
    private float feed, feedO;

    public ShoreSkitter(EntityType<? extends ShoreSkitter> type, Level level) {
        super(type, level);
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 8.0)
            .add(Attributes.MOVEMENT_SPEED, 0.24);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    /** Natural spawns: only in the End, on solid ground. Which biomes and how many is in the biome files. */
    public static boolean canSpawn(EntityType<ShoreSkitter> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FEEDING, 0);
    }

    public boolean isFeeding() {
        return this.entityData.get(FEEDING) > 0;
    }

    /** Starts a feed now (the client test uses this); the skitter stands still until it ends. */
    public void startFeeding() {
        this.entityData.set(FEEDING, (int) Math.round(n("feed_ticks", 60)));
        this.getNavigation().stop();
    }

    public float feed(float partialTick) {
        return Mth.lerp(partialTick, this.feedO, this.feed);
    }

    @Override
    public void tick() {
        super.tick();
        this.feedO = this.feed;
        float target = this.isFeeding() ? 1.0F : 0.0F;
        float step = 1.0F / Math.max(1.0F, (float) n("sucker_ticks", 8));
        this.feed = this.feed < target ? Math.min(target, this.feed + step) : Math.max(target, this.feed - step);
        if (!this.level().isClientSide()) {
            int left = this.entityData.get(FEEDING);
            if (left > 0) {
                this.entityData.set(FEEDING, left - 1);
            } else if (this.onGround() && this.getNavigation().isDone() && this.getLastHurtByMob() == null
                    && this.random.nextFloat() < n("feed_chance", 0.01)) {
                this.startFeeding();
            }
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isFeeding();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            this.entityData.set(FEEDING, 0);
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
