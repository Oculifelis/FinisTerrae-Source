package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Veilwing: a flat, finned flyer of the outer End. It circles high over an island, now and then drifts off to circle
 * another one nearby, and leaves players alone until one hurts it. Then it swoops in to bite, pulls up, and comes round
 * again until it loses interest. Every number comes from data/finisterrae/finisterrae/mob_tuning/veilwing.json; drops
 * from loot_table/entities/veilwing.json; where it spawns from the biome tag finisterrae:spawns_veilwing.
 */
public class Veilwing extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "veilwing";

    private boolean tuned;
    private @Nullable Vec3 anchor;
    private float orbitAngle;
    private int orbitDir = 1;

    public Veilwing(EntityType<? extends Veilwing> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.5)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    static int t(String field, int fallback) {
        return Tuning.ticks(KEY, field, fallback);
    }

    /** In the End, in open air, with an island somewhere below to circle over. */
    public static boolean canSpawn(EntityType<Veilwing> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos,
                                   RandomSource random) {
        if (level.getLevel().dimension() != Level.END) {
            return false;
        }
        for (int dy = -1; dy <= 2; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return false;
            }
        }
        int ground = groundBelow(level, pos.getX(), pos.getZ());
        return ground > level.getMinBuildHeight() && pos.getY() > ground;
    }

    /** The top of the island under x, z, or the world bottom over open void. */
    static int groundBelow(LevelAccessor level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                                  @Nullable SpawnGroupData data, @Nullable net.minecraft.nbt.CompoundTag spawnTag) {
        this.orbitDir = this.random.nextBoolean() ? 1 : -1;
        this.orbitAngle = this.random.nextFloat() * Mth.TWO_PI;
        return super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SwoopGoal());
        this.goalSelector.addGoal(5, new CircleGoal());
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** The island point it circles over (null until the first tick picks one). */
    public @Nullable Vec3 anchor() {
        return this.anchor;
    }

    public void setAnchor(Vec3 at) {
        this.anchor = at;
    }

    /** Reads the table on the first tick, then every 10 s so /reload reaches live ones. */
    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 20.0));
        set(Attributes.FLYING_SPEED, n("flying_speed", 0.5));
        set(Attributes.ATTACK_DAMAGE, n("bite_damage", 4.0));
        set(Attributes.FOLLOW_RANGE, n("follow_range", 32.0));
        set(Attributes.ARMOR, n("armor", 0.0));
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

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.anchor != null) {
            out.putDouble("AnchorX", this.anchor.x);
            out.putDouble("AnchorY", this.anchor.y);
            out.putDouble("AnchorZ", this.anchor.z);
        }
        out.putInt("OrbitDir", this.orbitDir);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        double ax = in.getDoubleOr("AnchorX", Double.NaN);
        if (!Double.isNaN(ax)) {
            this.anchor = new Vec3(ax, in.getDoubleOr("AnchorY", this.getY()), in.getDoubleOr("AnchorZ", this.getZ()));
        }
        this.orbitDir = in.getIntOr("OrbitDir", 1) < 0 ? -1 : 1;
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
    public float getVoicePitch() {
        return super.getVoicePitch(); // the sound files are already pitched for this mob
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    /** Picks an island point near {@code from} to circle over: the ground there plus the cruising height. */
    private @Nullable Vec3 pickAnchor(Vec3 from, double reach) {
        for (int i = 0; i < 12; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double d = i == 0 ? 0.0 : this.random.nextDouble() * reach;
            int x = Mth.floor(from.x + Math.cos(a) * d), z = Mth.floor(from.z + Math.sin(a) * d);
            int ground = groundBelow(this.level(), x, z);
            if (ground <= this.level().getMinBuildHeight()) {
                continue;
            }
            double h = n("cruise_height", 14.0) + this.random.nextDouble() * n("cruise_height_spread", 8.0);
            return new Vec3(x + 0.5, Math.min(ground + h, this.level().getMaxBuildHeight() - 1 - 4), z + 0.5);
        }
        return null;
    }

    /** Circles the anchor at cruising height, banking round; every so often moves on to another island point nearby. */
    private final class CircleGoal extends Goal {
        private int retarget;

        private CircleGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return Veilwing.this.getTarget() == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            if (Veilwing.this.anchor == null) {
                Vec3 a = pickAnchor(Veilwing.this.position(), 0.0);
                Veilwing.this.anchor = a != null ? a : Veilwing.this.position();
            }
            this.retarget = this.nextRetarget();
        }

        private int nextRetarget() {
            int base = t("wander_every_ticks", 900);
            return base / 2 + Veilwing.this.random.nextInt(Math.max(1, base));
        }

        @Override
        public void tick() {
            Veilwing v = Veilwing.this;
            if (--this.retarget <= 0) {
                Vec3 next = pickAnchor(v.anchor, n("wander_range", 32.0));
                if (next != null) {
                    v.anchor = next;
                    if (v.random.nextInt(3) == 0) {
                        v.orbitDir = -v.orbitDir;
                    }
                }
                this.retarget = this.nextRetarget();
            }
            double r = n("circle_radius", 12.0);
            double speed = v.getAttributeValue(Attributes.FLYING_SPEED);
            v.orbitAngle += (float) (v.orbitDir * speed * 0.9 / Math.max(3.0, r));
            double wob = Mth.sin(v.tickCount * 0.02F) * 2.0;
            Vec3 to = v.anchor.add(Math.cos(v.orbitAngle) * r, wob, Math.sin(v.orbitAngle) * r);
            // aim a little ahead on the circle so it turns smoothly instead of chasing a point it just passed
            Vec3 ahead = v.anchor.add(Math.cos(v.orbitAngle + v.orbitDir * 0.5) * r, wob, Math.sin(v.orbitAngle + v.orbitDir * 0.5) * r);
            Vec3 aim = v.position().distanceToSqr(to) > 36.0 ? to : ahead;
            v.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, 1.0);
        }
    }

    /** After being hurt: dive at the attacker, bite once in reach, climb away, come round again. Gives up after a while. */
    private final class SwoopGoal extends Goal {
        private int cooldown, climb, chase;

        private SwoopGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = Veilwing.this.getTarget();
            return target != null && target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() && this.chase < t("give_up_ticks", 400)
                && Veilwing.this.distanceToSqr(Veilwing.this.getTarget()) < Mth.square(Veilwing.this.getAttributeValue(Attributes.FOLLOW_RANGE));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.chase = 0;
            this.climb = 0;
        }

        @Override
        public void stop() {
            Veilwing.this.setTarget(null);
            Veilwing.this.setLastHurtByMob(null);
        }

        @Override
        public void tick() {
            Veilwing v = Veilwing.this;
            LivingEntity target = v.getTarget();
            if (target == null) {
                return;
            }
            this.chase++;
            if (this.cooldown > 0) {
                this.cooldown--;
            }
            v.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.climb > 0) {
                this.climb--;
                Vec3 away = v.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
                away = away.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : away.normalize();
                Vec3 to = target.position().add(away.scale(8.0)).add(0.0, n("climb_height", 7.0), 0.0);
                v.getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.0);
                return;
            }
            Vec3 aim = target.position().add(0.0, target.getBbHeight() * 0.6, 0.0);
            v.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, n("swoop_speed", 1.6));
            double reach = Mth.square(v.getBbWidth() * 0.5 + target.getBbWidth() * 0.5 + 0.9);
            if (this.cooldown <= 0 && v.distanceToSqr(aim) <= reach + 1.0) {
                v.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                if (v.level() instanceof ServerLevel level) {
                    v.doHurtTarget(target);
                }
                this.cooldown = t("bite_cooldown_ticks", 40);
                this.climb = t("climb_ticks", 30);
            }
        }
    }

    @Override
    public void playAttackSound() {
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
    }
}
