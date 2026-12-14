package dev.finisterrae.ashen.mob;

import net.minecraft.nbt.CompoundTag;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.critter.CritterTuning;
import dev.finisterrae.sound.FTSounds;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

/**
 * Ash grazer: a slow herd beast of the Ashen Strata with wisp grass growing on its back. It comes in two builds (A, the
 * heavy broad-horned one, and B, the tall long-necked one), picked at spawn and shared by a spawned herd. It wanders
 * near the others, stops to crop the ground, and only fights back when hit (the herd joins in). Shears take the back
 * grass as ash fibre (loot_table/shearing/ash_grazer); it grows back. Numbers in mob_tuning/ash_grazer.json
 * (regrow_ticks, graze_chance, graze_ticks, herd_range and the stats).
 */
public class AshGrazer extends PathfinderMob implements AshenPose, Shearable {
    public static final String KEY = "ash_grazer";
    public static final net.minecraft.resources.ResourceLocation SHEARING = FinisTerrae.id("shearing/ash_grazer");
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(AshGrazer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHEARED = SynchedEntityData.defineId(AshGrazer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GRAZE = SynchedEntityData.defineId(AshGrazer.class, EntityDataSerializers.INT);
    private boolean tuned;
    private int regrow;
    private float grazeO, grazeNow;

    public AshGrazer(EntityType<? extends AshGrazer> type, Level level) {
        super(type, level);
        this.xpReward = 2;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.18)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
            .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public static boolean canSpawn(EntityType<AshGrazer> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /** The herd's build, passed along a natural spawn group so a herd is all one kind. */
    private record Herd(int variant) implements SpawnGroupData {}

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                                  @Nullable SpawnGroupData data, @Nullable net.minecraft.nbt.CompoundTag spawnTag) {
        if (data instanceof Herd herd) {
            this.setVariant(herd.variant());
        } else {
            this.setVariant(this.random.nextInt(2));
            data = new Herd(this.variant());
        }
        return super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
    }

    @Override
    public int variant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int v) {
        this.entityData.set(VARIANT, v == 1 ? 1 : 0);
    }

    public boolean isSheared() {
        return this.entityData.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(SHEARED, sheared);
    }

    @Override
    public boolean part() {
        return !this.isSheared();
    }

    @Override
    public float pose(float partialTick) {
        return grazeO + (grazeNow - grazeO) * partialTick;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(SHEARED, false);
        this.entityData.define(GRAZE, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(3, new GrazeGoal());
        this.goalSelector.addGoal(4, new StayWithHerdGoal());
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public void tick() {
        super.tick();
        this.grazeO = this.grazeNow;
        float want = this.entityData.get(GRAZE) > 0 ? 1.0F : 0.0F;
        this.grazeNow += Math.signum(want - this.grazeNow) * Math.min(0.15F, Math.abs(want - this.grazeNow));
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            CritterTuning.apply(this, KEY, this.tuned);
            this.tuned = true;
        }
        int g = this.entityData.get(GRAZE);
        if (g > 0) {
            this.entityData.set(GRAZE, g - 1);
        }
        if (this.isSheared()) {
            // cropping the ground feeds the back grass, so a grazing beast regrows faster
            this.regrow -= g > 0 ? 3 : 1;
            if (this.regrow <= 0) {
                this.setSheared(false);
            }
        }
    }

    @Override
    public void shear(SoundSource source) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0F, 0.8F);
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .create(LootContextParamSets.COMMAND);
        for (ItemStack drop : level.getServer().getLootData().getLootTable(SHEARING).getRandomItems(params)) {
            for (int i = 0; i < drop.getCount(); i++) {
                ItemEntity e = this.spawnAtLocation(drop.copyWithCount(1), this.getBbHeight());
                if (e != null) {
                    e.setDeltaMovement(e.getDeltaMovement().add((this.random.nextFloat() - this.random.nextFloat()) * 0.1F,
                        this.random.nextFloat() * 0.05F, (this.random.nextFloat() - this.random.nextFloat()) * 0.1F));
                }
            }
        }
        this.setSheared(true);
        this.regrow = Tuning.ticks(KEY, "regrow_ticks", 2400);
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isSheared();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        ServerLevel level = (ServerLevel) this.level();
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
        }
        return hit;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putString("Variant", this.variant() == 1 ? "b" : "a");
        out.putBoolean("Sheared", this.isSheared());
        out.putInt("Regrow", this.regrow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.setVariant("b".equals(in.getStringOr("Variant", "a")) ? 1 : 0);
        this.setSheared(in.getBooleanOr("Sheared", false));
        this.regrow = in.getIntOr("Regrow", 0);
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
    protected float getSoundVolume() {
        return 0.8F;
    }

    /** Stops now and then to crop the ground with the head down. */
    private class GrazeGoal extends Goal {
        GrazeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            AshGrazer g = AshGrazer.this;
            return g.getTarget() == null && g.onGround() && g.random.nextFloat() < Tuning.get(KEY, "graze_chance", 0.004);
        }

        @Override
        public boolean canContinueToUse() {
            return AshGrazer.this.entityData.get(GRAZE) > 0 && AshGrazer.this.getTarget() == null;
        }

        @Override
        public void start() {
            AshGrazer.this.getNavigation().stop();
            AshGrazer.this.entityData.set(GRAZE, Tuning.ticks(KEY, "graze_ticks", 60));
        }

        @Override
        public void stop() {
            AshGrazer.this.entityData.set(GRAZE, 0);
        }
    }

    /** Walks back toward the nearest other grazer when it has strayed past herd_range. */
    private class StayWithHerdGoal extends Goal {
        private @Nullable AshGrazer mate;
        private int recheck;

        StayWithHerdGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            AshGrazer g = AshGrazer.this;
            if (g.getTarget() != null || --this.recheck > 0) {
                return false;
            }
            this.recheck = 40 + g.random.nextInt(40);
            double r = Tuning.get(KEY, "herd_range", 10.0);
            List<AshGrazer> near = g.level().getEntitiesOfClass(AshGrazer.class, g.getBoundingBox().inflate(r * 2.5), o -> o != g);
            this.mate = null;
            double best = Double.MAX_VALUE;
            for (AshGrazer o : near) {
                double d = g.distanceToSqr(o);
                if (d < best) {
                    best = d;
                    this.mate = o;
                }
            }
            return this.mate != null && best > r * r;
        }

        @Override
        public boolean canContinueToUse() {
            double r = Tuning.get(KEY, "herd_range", 10.0) * 0.5;
            return this.mate != null && this.mate.isAlive() && AshGrazer.this.distanceToSqr(this.mate) > r * r
                && !AshGrazer.this.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.mate != null) {
                AshGrazer.this.getNavigation().moveTo(this.mate, 0.8);
            }
        }

        @Override
        public void stop() {
            this.mate = null;
        }
    }
}
