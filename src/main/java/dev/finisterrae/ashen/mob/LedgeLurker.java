package dev.finisterrae.ashen.mob;

import net.minecraft.nbt.CompoundTag;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.critter.CritterTuning;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Ledge lurker: a flat stone ambusher. It lies still on a ledge until someone comes within lunge range, then throws itself
 * at them, hooks them and drags them back toward where it lay. Its shell shrugs off most hits; tools in the item tag
 * finisterrae:cracks_ledge_lurker (the Cinder Pick) crack it for extra damage. Numbers in mob_tuning/ledge_lurker.json.
 * <p>Lurkers keep the ashen caches: those placed with a landmark take its chest as their cache, and any lurker standing in a
 * structure in the structure tag finisterrae:ledge_lurker_guards adopts the nearest cache block (block tag
 * finisterrae:ledge_lurker_guards) within guard_search_radius. A guard only lies down within guard_leash of its cache,
 * crawls back to it, and gives up a chase once the target is more than guard_chase_range from the cache.
 */
public class LedgeLurker extends Monster implements dev.finisterrae.port.AttackSounds.Source, AshenPose {
    public static final String KEY = "ledge_lurker";
    public static final TagKey<Item> CRACKS_SHELL = TagKey.create(Registries.ITEM, FinisTerrae.id("cracks_ledge_lurker"));
    private static final EntityDataAccessor<Integer> LUNGE = SynchedEntityData.defineId(LedgeLurker.class, EntityDataSerializers.INT);
    private static final int LUNGE_TICKS = 16;
    private boolean tuned;
    private int cooldown;
    private boolean hooked;
    private @Nullable Vec3 lair;
    private @Nullable BlockPos guard;
    /** Cache blocks a lurker keeps (chests, barrels). */
    public static final TagKey<Block> GUARDS = TagKey.create(Registries.BLOCK, FinisTerrae.id("ledge_lurker_guards"));
    /** Structures whose caches lurkers keep. */
    public static final TagKey<Structure> GUARD_STRUCTURES = TagKey.create(Registries.STRUCTURE, FinisTerrae.id("ledge_lurker_guards"));

    public LedgeLurker(EntityType<? extends LedgeLurker> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 24.0)
            .add(Attributes.MOVEMENT_SPEED, 0.2)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
            .add(Attributes.FOLLOW_RANGE, 12.0);
    }

    public static boolean canSpawn(EntityType<LedgeLurker> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public float pose(float partialTick) {
        int l = this.entityData.get(LUNGE);
        return l <= 0 ? 0.0F : Math.min(1.0F, (LUNGE_TICKS - l + partialTick) / 4.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LUNGE, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LungeGoal());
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
        if (this.tickCount % 100 == 7) {
            this.checkGuard(level);
        }
        if (this.lair == null && this.onGround()
            && (this.guard == null || this.guard.getCenter().distanceToSqr(this.position()) <= sq(Tuning.get(KEY, "guard_leash", 6.0)))) {
            this.lair = this.position();
        }
        if (this.guard != null && this.getTarget() != null
            && this.getTarget().distanceToSqr(this.guard.getCenter()) > sq(Tuning.get(KEY, "guard_chase_range", 16.0))) {
            this.setTarget(null);
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        int l = this.entityData.get(LUNGE);
        if (l <= 0) {
            // crawl back to its ledge when nothing is in reach
            Vec3 home = this.lair != null ? this.lair : this.guard != null ? Vec3.atBottomCenterOf(this.guard.above()) : null;
            if (home != null && this.tickCount % 40 == 0 && this.getNavigation().isDone()
                && this.getTarget() == null && this.distanceToSqr(home) > 4.0) {
                this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            }
            return;
        }
        this.entityData.set(LUNGE, l - 1);
        LivingEntity t = this.getTarget();
        if (!this.hooked && t != null && t.isAlive() && this.distanceToSqr(t) < Math.pow(t.getBbWidth() / 2.0 + 1.6, 2)) {
            this.hooked = true;
            if (this.doHurtTarget(t) && this.lair != null) {
                Vec3 pull = this.lair.subtract(t.position()).multiply(1, 0, 1);
                if (pull.lengthSqr() > 1.0E-4) {
                    double s = Tuning.get(KEY, "drag_strength", 0.9);
                    t.setDeltaMovement(t.getDeltaMovement().add(pull.normalize().scale(s).add(0, 0.2, 0)));
                    t.hurtMarked = true;
                }
            }
        }
    }

    private static double sq(double d) {
        return d * d;
    }

    /** Takes this chest as the cache it keeps; it will settle within guard_leash of it. */
    public void guardCache(BlockPos cache) {
        this.guard = cache.immutable();
        this.lair = null;
    }

    public @Nullable BlockPos guardedCache() {
        return this.guard;
    }

    /** Drops a cache that is gone, or adopts the nearest cache when standing in a guarded structure. */
    private void checkGuard(ServerLevel level) {
        if (this.guard != null) {
            if (level.isLoaded(this.guard) && !level.getBlockState(this.guard).is(GUARDS)) {
                this.guard = null;
            }
            return;
        }
        BlockPos at = this.blockPosition();
        StructureStart start = level.structureManager().getStructureWithPieceAt(at, GUARD_STRUCTURES);
        if (!start.isValid()) {
            return;
        }
        int r = (int) Tuning.get(KEY, "guard_search_radius", 8.0);
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -r / 2, -r), at.offset(r, r / 2, r))) {
            if (start.getBoundingBox().isInside(p) && level.getBlockState(p).is(GUARDS)) {
                double d = p.distSqr(at);
                if (d < bestD) {
                    bestD = d;
                    best = p.immutable();
                }
            }
        }
        if (best != null) {
            this.guardCache(best);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putInt("Cooldown", this.cooldown);
        out.storeNullable("Lair", Vec3.CODEC, this.lair);
        out.storeNullable("Guard", BlockPos.CODEC, this.guard);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.cooldown = in.getIntOr("Cooldown", 0);
        this.lair = in.read("Lair", Vec3.CODEC).orElse(null);
        this.guard = in.read("Guard", BlockPos.CODEC).orElse(null);
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return super.hurt(source, damage);
        }
        if (source.getEntity() instanceof LivingEntity attacker && attacker.getMainHandItem().is(CRACKS_SHELL)) {
            damage *= (float) Tuning.get(KEY, "cracking_multiplier", 2.5);
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.4, 0.2, 0.4, 0.1);
        }
        return super.hurt(source, damage);
    }

    /** Waits flat until the target is in range, then leaps at it. */
    private class LungeGoal extends Goal {
        LungeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LedgeLurker m = LedgeLurker.this;
            LivingEntity t = m.getTarget();
            if (t == null || !t.isAlive() || m.cooldown > 0 || !m.onGround()) {
                return false;
            }
            double r = Tuning.get(KEY, "lunge_range", 4.5);
            return m.distanceToSqr(t) < r * r && m.hasLineOfSight(t);
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            LedgeLurker m = LedgeLurker.this;
            LivingEntity t = m.getTarget();
            if (t == null) {
                return;
            }
            m.getLookControl().setLookAt(t, 180.0F, 30.0F);
            Vec3 to = t.position().subtract(m.position());
            Vec3 flat = new Vec3(to.x, 0, to.z);
            double len = flat.length();
            if (len > 1.0E-3) {
                m.setYRot((float) (Math.atan2(-to.x, to.z) * 180.0 / Math.PI));
                m.yBodyRot = m.getYRot();
                m.setDeltaMovement(flat.scale(Math.min(1.0, len * 0.22) / len).add(0, 0.32, 0));
            }
            m.hooked = false;
            m.entityData.set(LUNGE, LUNGE_TICKS);
            m.cooldown = Tuning.ticks(KEY, "lunge_cooldown_ticks", 50);
            m.playAttackSound();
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
