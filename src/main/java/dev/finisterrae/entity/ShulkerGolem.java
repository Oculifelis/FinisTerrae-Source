package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTBossMusic;
import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Shulker Golem, guardian of the Sunken Spire: a shulker shell carried high on eight long legs, each ending in an
 * armored spike. It walks at its target and impales with a raised leg. Below half health two arm spikes slide out of
 * the front of the shell and it thrusts with them too. Its big attack drops the lower shell: the bare core glows,
 * draws in particles, then fires a beam that sweeps across the room. After the sweep the core stays bare for a while
 * and takes full damage; the rest of the time the shell turns most of every hit. Every number is data: {@link Tuning},
 * file shulker_golem.json.
 */
public class ShulkerGolem extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "shulker_golem";
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ARMS = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> BEAM_YAW = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BEAM_PITCH = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BEAM_LEN = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> STATE_LEN = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAB_LEG = SynchedEntityData.defineId(ShulkerGolem.class, EntityDataSerializers.INT);

    public static final int IDLE = 0, STAB = 1, THRUST = 2, DROP = 3, CHARGE = 4, SWEEP = 5, EXPOSED = 6, RECOVER = 7;

    public static final double CORE_Y = 7.0;

    private Vec3 strikeAt = Vec3.ZERO;
    private float sweepFrom, sweepDir = 1.0F;
    private int t, stabCooldown = 40, beamCooldown;
    private boolean tuned;

    public ShulkerGolem(EntityType<? extends ShulkerGolem> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setPersistenceRequired();
        this.setMaxUpStep(1.5F); // a step height attribute in newer versions
        this.beamCooldown = ticks("beam_first_ticks", 200);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 300.0)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    private static int ticks(String field, int fallback) {
        return Tuning.ticks(KEY, field, fallback);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, IDLE);
        this.entityData.define(ARMS, false);
        this.entityData.define(BEAM_YAW, 0.0F);
        this.entityData.define(BEAM_PITCH, 0.0F);
        this.entityData.define(BEAM_LEN, 0.0F);
        this.entityData.define(STAB_LEG, 0);
        this.entityData.define(STATE_LEN, 0);
    }

    public int state() {
        return this.entityData.get(STATE);
    }

    private void state(int s) {
        int len = switch (s) {
            case STAB -> ticks("stab_windup_ticks", 18);
            case THRUST -> ticks("thrust_windup_ticks", 14);
            case DROP -> ticks("drop_ticks", 20);
            case CHARGE -> ticks("charge_ticks", 50);
            case SWEEP -> ticks("sweep_ticks", 60);
            case RECOVER -> ticks("recover_ticks", 20);
            default -> 0;
        };
        this.entityData.set(STATE_LEN, len);
        this.entityData.set(STATE, s);
        this.t = 0;
    }

    /** How long the current state's main beat lasts in ticks (the wind-up for strikes), so the client animates in time. */
    public int stateLength() {
        return this.entityData.get(STATE_LEN);
    }

    /** True once the arm spikes are out (phase 2). */
    public boolean arms() {
        return this.entityData.get(ARMS);
    }

    /** The beam's pitch in degrees (down is positive) and length in blocks from the core, valid while the state is SWEEP. */
    public float beamPitch() {
        return this.entityData.get(BEAM_PITCH);
    }

    public float beamLength() {
        return this.entityData.get(BEAM_LEN);
    }

    /** The beam's world yaw in degrees, valid while the state is SWEEP. */
    public float beamYaw() {
        return this.entityData.get(BEAM_YAW);
    }

    /** Which of the eight legs strikes: 0-3 right side front to back, 4-7 left side. */
    public int stabLeg() {
        return this.entityData.get(STAB_LEG);
    }

    /** Ticks spent in the current state (the client keeps its own count from the state change). */
    public int stateTicks() {
        return this.t;
    }

    /** The lower shell is off and the core is bare: from the drop until the shell is back on. */
    public boolean coreBare() {
        int s = this.state();
        return s == DROP || s == CHARGE || s == SWEEP || s == EXPOSED || s == RECOVER;
    }

    public Vec3 corePos() {
        return this.position().add(0.0, CORE_Y, 0.0);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!this.coreBare() && !source.isCreativePlayer()) {
            amount *= (float) n("shell_damage_factor", 0.35);
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity by && !(by instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            if (this.getTarget() == null) {
                this.setTarget(by);
            }
        }
        return hurt;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            return;
        }
        Vec3 c = this.corePos();
        int s = this.state();
        if (s == CHARGE) {
            // particles drawn in toward the core while it charges
            for (int i = 0; i < 3; i++) {
                double a = this.random.nextDouble() * Math.PI * 2.0, r = 2.5 + this.random.nextDouble() * 2.0;
                double dx = Math.cos(a) * r, dy = (this.random.nextDouble() - 0.5) * 3.0, dz = Math.sin(a) * r;
                this.level().addParticle(ParticleTypes.END_ROD, c.x + dx, c.y + dy, c.z + dz, -dx * 0.08, -dy * 0.08, -dz * 0.08);
            }
        } else if (this.coreBare() && this.random.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.END_ROD, c.x, c.y - 0.5, c.z, 0.0, -0.02, 0.0);
        }
    }

    /** Reads health, damage and armour from the table: on the first tick, then every 10 s so /reload reaches it. */
    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 300.0));
        set(Attributes.ATTACK_DAMAGE, n("stab_damage", 12.0));
        set(Attributes.ARMOR, n("armor", 10.0));
        set(Attributes.MOVEMENT_SPEED, n("move_speed", 0.22));
        set(Attributes.FOLLOW_RANGE, n("follow_range", 40.0));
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
        if (!this.arms() && this.getHealth() <= this.getMaxHealth() * n("phase2_health", 0.5)) {
            this.entityData.set(ARMS, true);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.open"), SoundSource.HOSTILE, 2.0F, 1.0F);
        }
        LivingEntity target = this.findTarget(level);
        this.t++;
        if (this.stabCooldown > 0) {
            this.stabCooldown--;
        }
        if (this.beamCooldown > 0 && !this.coreBare()) {
            this.beamCooldown--;
        }
        switch (this.state()) {
            case STAB -> this.stab(level, target);
            case THRUST -> this.thrust(level, target);
            case DROP -> this.drop(level, target);
            case CHARGE -> this.charge(level, target);
            case SWEEP -> this.sweep(level);
            case EXPOSED -> this.hold(this.t >= ticks("exposed_ticks", 80), RECOVER);
            case RECOVER -> this.hold(this.t >= ticks("recover_ticks", 20), IDLE);
            default -> this.idle(level, target);
        }
    }

    private LivingEntity findTarget(ServerLevel level) {
        LivingEntity target = this.getTarget();
        double range = n("follow_range", 40.0);
        if (target != null && (!target.isAlive() || target.distanceToSqr(this) > range * range
            || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
            target = null;
        }
        if (target == null && this.tickCount % 20 == 0) {
            Player p = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), range,
                e -> e instanceof Player q && !q.isCreative() && !q.isSpectator() && e.isAlive());
            if (p != null) {
                this.setTarget(p);
                target = p;
            }
        }
        return target;
    }

    private void hold(boolean done, int next) {
        this.getNavigation().stop();
        if (done) {
            this.state(next);
        }
    }

    private void face(Vec3 at, float maxTurn) {
        float yaw = (float) (Mth.atan2(at.z - this.getZ(), at.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, maxTurn));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private double flatDist(LivingEntity e) {
        return Math.sqrt(Mth.square(e.getX() - this.getX()) + Mth.square(e.getZ() - this.getZ()));
    }

    private void idle(ServerLevel level, LivingEntity target) {
        if (target == null) {
            this.getNavigation().stop();
            return;
        }
        double d = this.flatDist(target);
        this.face(target.position(), 6.0F);
        if (this.beamCooldown <= 0 && d <= n("beam_range", 24.0)) {
            this.getNavigation().stop();
            this.state(DROP);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.close"), SoundSource.HOSTILE, 2.5F, 1.0F);
            return;
        }
        if (this.stabCooldown <= 0) {
            if (this.arms() && d <= n("thrust_range", 5.0) && this.random.nextFloat() < n("thrust_chance", 0.5)) {
                this.getNavigation().stop();
                this.strikeAt = target.position();
                this.state(THRUST);
                return;
            }
            if (d <= n("stab_range", 7.0)) {
                this.getNavigation().stop();
                this.strikeAt = target.position();
                this.entityData.set(STAB_LEG, this.pickLeg(target));
                this.state(STAB);
                level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.shoot"), SoundSource.HOSTILE, 1.5F, 1.0F);
                return;
            }
        }
        if (d > n("keep_distance", 3.5)) {
            this.getNavigation().moveTo(target, 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    /** The leg nearest the target's bearing: legs sit at about 38, 72, 108 and 142 degrees from the front on each side. */
    private int pickLeg(LivingEntity target) {
        float bearing = Mth.wrapDegrees((float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F - this.getYRot());
        float abs = Math.abs(bearing);
        int i = abs < 55 ? 0 : abs < 90 ? 1 : abs < 125 ? 2 : 3;
        return bearing < 0 ? i : i + 4;
    }

    /** A raised leg aims at where the target stood when the wind-up ended, then drives down there. */
    private void stab(ServerLevel level, LivingEntity target) {
        int windup = ticks("stab_windup_ticks", 18), lock = ticks("stab_lock_ticks", 6);
        if (target != null && this.t <= windup - lock) {
            this.strikeAt = target.position();
        }
        this.face(this.strikeAt, 4.0F);
        if (this.t == windup) {
            this.impact(level, this.strikeAt, n("stab_radius", 1.5), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
        if (this.t >= windup + ticks("stab_recover_ticks", 12)) {
            this.stabCooldown = ticks("stab_cooldown_ticks", 30);
            this.state(IDLE);
        }
    }

    /** Phase 2: both arm spikes drive into the ground in front of the shell. */
    private void thrust(ServerLevel level, LivingEntity target) {
        int windup = ticks("thrust_windup_ticks", 14);
        if (target != null && this.t <= windup - ticks("stab_lock_ticks", 6)) {
            this.strikeAt = target.position();
        }
        this.face(this.strikeAt, 8.0F);
        if (this.t == windup) {
            Vec3 fwd = Vec3.directionFromRotation(0.0F, this.getYRot());
            Vec3 at = this.position().add(fwd.scale(n("thrust_reach", 3.0)));
            this.impact(level, at, n("thrust_radius", 2.0), (float) n("thrust_damage", 10.0));
        }
        if (this.t >= windup + ticks("stab_recover_ticks", 12)) {
            this.stabCooldown = ticks("stab_cooldown_ticks", 30);
            this.state(IDLE);
        }
    }

    private void impact(ServerLevel level, Vec3 at, double radius, float damage) {
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.2, at.z, 20, radius * 0.5, 0.1, radius * 0.5, 0.2);
        level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.1, at.z, 6, radius * 0.4, 0.05, radius * 0.4, 0.02);
        level.playSound(null, at.x, at.y, at.z, FTSounds.ev("entity.shulker_golem.slam"), SoundSource.HOSTILE, 1.5F, 1.0F);
        com.fundamentum.fx.Shake.around(level, at, 22.0, 0.7F, 10);
        AABB box = new AABB(at.x - radius, at.y - 0.5, at.z - radius, at.x + radius, at.y + 4.5, at.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
            if (Mth.square(e.getX() - at.x) + Mth.square(e.getZ() - at.z) <= radius * radius + 0.3) {
                e.hurt(this.damageSources().mobAttack(this), damage);
                this.hits++;
            }
        }
    }

    private void drop(ServerLevel level, LivingEntity target) {
        this.getNavigation().stop();
        if (target != null) {
            this.face(target.position(), 4.0F);
        }
        if (this.t == ticks("drop_ticks", 20)) {
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.land"), SoundSource.HOSTILE, 1.2F, 1.0F);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.3, this.getZ(), 30, 1.2, 0.1, 1.2, 0.03);
            com.fundamentum.fx.Shake.around(level, this.position(), 28.0, 1.1F, 16);
            this.state(CHARGE);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.power_up"), SoundSource.HOSTILE, 2.5F, 1.0F);
        }
    }

    private void charge(ServerLevel level, LivingEntity target) {
        this.getNavigation().stop();
        if (target != null) {
            this.face(target.position(), 3.0F);
        }
        if (this.t >= ticks("charge_ticks", 50)) {
            // the sweep crosses the target's bearing, starting on a random side
            float half = (float) n("sweep_degrees", 120.0) * 0.5F;
            float centre = target == null ? this.getYRot()
                : (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.sweepDir = this.random.nextBoolean() ? 1.0F : -1.0F;
            this.sweepFrom = centre - this.sweepDir * half;
            this.entityData.set(BEAM_YAW, this.sweepFrom);
            this.state(SWEEP);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.power_select"), SoundSource.HOSTILE, 3.0F, 1.0F);
        }
    }

    private void sweep(ServerLevel level) {
        this.getNavigation().stop();
        int dur = Math.max(1, ticks("sweep_ticks", 60));
        float total = (float) n("sweep_degrees", 120.0);
        float yaw = this.sweepFrom + this.sweepDir * total * Math.min(1.0F, this.t / (float) dur);
        this.entityData.set(BEAM_YAW, yaw);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        Vec3 from = this.corePos();
        Vec3 end = this.beamEnd(level, from, yaw);
        Vec3 seg = end.subtract(from);
        double len = seg.length();
        this.entityData.set(BEAM_LEN, (float) len);
        this.entityData.set(BEAM_PITCH, (float) Math.toDegrees(Math.asin(Mth.clamp(-seg.y / Math.max(len, 1.0E-4), -1.0, 1.0))));
        for (double s = 0.5; s < len; s += 1.5) {
            Vec3 p = from.add(seg.scale(s / len));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
        level.sendParticles(ParticleTypes.FLAME, end.x, end.y + 0.1, end.z, 3, 0.2, 0.05, 0.2, 0.01);
        if (len > 1.0E-4 && this.t % Math.max(1, ticks("beam_scorch_interval", 1)) == 0) {
            net.minecraft.core.BlockPos struck = net.minecraft.core.BlockPos.containing(end.add(seg.scale(0.05 / len)));
            if (dev.finisterrae.phased.Scorch.scorch(level, struck, dev.finisterrae.phased.Scorch.BEAM)) {
                this.scorched++;
            } else if (struck.getY() > this.getBlockY() && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
                var st = level.getBlockState(struck);
                float h = st.getDestroySpeed(level, struck);
                if (!st.isAir() && h >= 0.0F && h <= 2.5F
                    && !net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getNamespace().equals(dev.finisterrae.FinisTerrae.MODID)) {
                    level.destroyBlock(struck, true, this);
                }
            }
        }
        if (this.t % 10 == 0) {
            com.fundamentum.fx.Shake.around(level, this.position(), 26.0, 0.45F, 12);
        }
        int every = Math.max(1, ticks("beam_hit_interval", 10));
        if (this.t % every == 0) {
            double w = n("beam_width", 1.0);
            AABB box = new AABB(from, end).inflate(w + 1.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                if (distToSegment(e.getBoundingBox().getCenter(), from, end) <= w + e.getBbWidth() * 0.5) {
                    e.hurt(this.damageSources().indirectMagic(this, this), (float) n("beam_damage", 6.0));
                    dev.finisterrae.port.Ent.ignite(e, n("beam_fire_seconds", 3.0));
                    this.hits++;
                }
            }
        }
        if (this.t >= dur) {
            this.beamCooldown = ticks("beam_cooldown_ticks", 300);
            this.state(EXPOSED);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.shulker_golem.power_down"), SoundSource.HOSTILE, 2.5F, 1.0F);
        }
    }

    /** The beam angles down from the core toward the floor beam_range blocks out, and stops at the first block. */
    private Vec3 beamEnd(ServerLevel level, Vec3 from, float yaw) {
        double reach = n("beam_range", 24.0);
        Vec3 flat = Vec3.directionFromRotation(0.0F, yaw);
        Vec3 to = this.position().add(flat.scale(reach)).add(0.0, -1.0, 0.0);
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double l2 = ab.lengthSqr();
        double f = l2 < 1.0E-6 ? 0.0 : Mth.clamp(p.subtract(a).dot(ab) / l2, 0.0, 1.0);
        return p.distanceTo(a.add(ab.scale(f)));
    }

    /** Hits that landed since it spawned (not saved; read by the test harness). */
    public int hits;

    /** Blocks its beam scorched since it spawned (not saved; read by the test harness). */
    public int scorched;

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putBoolean("arms", this.arms());
        out.putInt("beam_cooldown", this.beamCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.entityData.set(ARMS, in.getBooleanOr("arms", false));
        this.beamCooldown = in.getIntOr("beam_cooldown", this.beamCooldown);
        this.tuned = true;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return FTSounds.mob(this, "ambient");
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return FTSounds.mob(this, this.coreBare() ? "hurt" : "hurt_closed");
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return FTSounds.mob(this, "death");
    }

    @Override
    public float getVoicePitch() {
        return 1.0F + (this.random.nextFloat() - 0.5F) * 0.1F; // the sound files are already pitched for this mob
    }

    @Override
    public void playAttackSound() {
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
    }
}
