package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The Void Serpent: a long eel of the void that swims below the outer End islands. It ignores anyone on solid ground,
 * but a player who stands within a few blocks of an edge that drops into the void gets its attention. It rises under
 * the edge (portal sparks climb the drop as a warning), lunges up to bite, and dives back down. The bite has no
 * knockback by default, so it never throws anyone off. Every number is data: {@link Tuning}, file void_serpent.json.
 */
public class VoidSerpent extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "void_serpent";
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(VoidSerpent.class, EntityDataSerializers.INT);
    public static final int PATROL = 0, WARN = 1, LUNGE = 2, DIVE = 3;

    private Vec3 anchor;
    private Vec3 aim = Vec3.ZERO;
    private Vec3 edge = Vec3.ZERO;
    private int t, cooldown = 40;
    private double angle;
    private boolean tuned;

    public VoidSerpent(EntityType<? extends VoidSerpent> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        this.angle = this.random.nextDouble() * Math.PI * 2.0;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.ATTACK_DAMAGE, 6.0)
            .add(Attributes.ARMOR, 2.0)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    private static int ticks(String field, int fallback) {
        return Tuning.ticks(KEY, field, fallback);
    }

    /** Natural spawns: only in the End, in open air below spawn_max_y, and one time in spawn_odds on top of the weight. */
    public static boolean canSpawn(EntityType<VoidSerpent> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        if (reason == MobSpawnType.NATURAL && random.nextInt(Math.max(1, ticks("spawn_odds", 2))) != 0) {
            return false;
        }
        return pos.getY() < n("spawn_max_y", 40) && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PHASE, PATROL);
    }

    public int phase() {
        return this.entityData.get(PHASE);
    }

    private void phase(int p) {
        this.entityData.set(PHASE, p);
        this.t = 0;
    }

    @Override
    public boolean isNoGravity() {
        return true;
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
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.phase() == WARN && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.4, this.getZ(), 0.0, 0.02, 0.0);
        }
    }

    /** Reads health, damage and armour from the table: on the first tick, then every 10 s so /reload reaches live serpents. */
    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 30.0));
        set(Attributes.ATTACK_DAMAGE, n("attack_damage", 6.0));
        set(Attributes.ARMOR, n("armor", 2.0));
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
        if (this.anchor == null) {
            double y = Mth.clamp(n("patrol_y", 32.0), level.getMinBuildHeight() + 8, level.getMaxBuildHeight() - 1 - 8);
            this.anchor = new Vec3(this.getX(), y, this.getZ());
        }
        // the strike passes through the ledge it comes up past, so a 1-wide body never stops under a block's lip
        this.noPhysics = this.phase() == LUNGE;
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target.distanceToSqr(this) > Mth.square(n("leash", 64.0))
            || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
            target = null;
        }
        this.t++;
        switch (this.phase()) {
            case WARN -> this.warn(level, target);
            case LUNGE -> this.lunge(level, target);
            case DIVE -> this.dive();
            default -> this.patrol(level);
        }
        if (this.getY() < level.getMinBuildHeight() + 4) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.08, 0.0));
        }
        Vec3 v = this.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 10.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        this.setXRot((float) Mth.clamp(-v.y * 70.0, -60.0, 60.0));
    }

    private void steer(Vec3 to, double speed, double ease) {
        Vec3 d = to.subtract(this.position());
        Vec3 want = d.lengthSqr() < 1.0E-4 ? Vec3.ZERO : d.normalize().scale(Math.min(speed, d.length() * 0.3));
        this.setDeltaMovement(this.getDeltaMovement().lerp(want, ease));
    }

    private void patrol(ServerLevel level) {
        this.angle += 0.02;
        double r = n("patrol_radius", 10.0);
        Vec3 to = this.anchor.add(Math.cos(this.angle) * r, Math.sin(this.angle * 0.6) * 3.0, Math.sin(this.angle) * r);
        this.steer(to, n("patrol_speed", 0.2), 0.06);
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        if (this.t % 10 != 0) {
            return;
        }
        double reach = n("trigger_radius", 24.0), height = n("trigger_height", 48.0);
        for (ServerPlayer p : level.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) {
                continue;
            }
            double dx = p.getX() - this.getX(), dz = p.getZ() - this.getZ();
            if (dx * dx + dz * dz > reach * reach || Math.abs(p.getY() - this.getY()) > height) {
                continue;
            }
            Vec3 e = edgeNear(level, p, n("edge_distance", 3.0));
            if (e != null) {
                this.setTarget(p);
                this.edge = e;
                this.phase(WARN);
                level.playSound(null, p.blockPosition(), FTSounds.ev("entity.void_serpent.roar"), SoundSource.HOSTILE, 0.8F, 1.0F);
                return;
            }
        }
    }

    /**
     * The middle of the nearest column within {@code dist} blocks of a grounded player that has no blocks at all down to
     * the bottom of the world (a drop into the void), or null.
     */
    public static Vec3 edgeNear(ServerLevel level, Player p, double dist) {
        if (!p.onGround()) {
            return null;
        }
        int r = Mth.ceil(dist);
        int px = p.getBlockX(), pz = p.getBlockZ();
        Vec3 best = null;
        double bestD = dist * dist + 1.0E-3;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double cx = px + dx + 0.5, cz = pz + dz + 0.5;
                double d = Mth.square(cx - p.getX()) + Mth.square(cz - p.getZ());
                if (d > bestD || !level.hasChunkAt(new BlockPos(px + dx, p.getBlockY(), pz + dz))) {
                    continue;
                }
                if (level.getHeight(Heightmap.Types.WORLD_SURFACE, px + dx, pz + dz) <= level.getMinBuildHeight()) {
                    best = new Vec3(cx, p.getY(), cz);
                    bestD = d;
                }
            }
        }
        return best;
    }

    private void warn(ServerLevel level, LivingEntity target) {
        int warnTicks = ticks("warn_ticks", 40), lock = ticks("aim_lock_ticks", 8);
        if (target == null) {
            this.phase(DIVE);
            return;
        }
        Vec3 rise = new Vec3(this.edge.x, target.getY() - n("rise_below", 7.0), this.edge.z);
        this.steer(rise, n("rise_speed", 0.7), 0.15);
        if (this.t <= warnTicks - lock) {
            this.aim = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        }
        if (this.t % 2 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.edge.x, this.edge.y - 1.5, this.edge.z, 4, 0.35, 0.6, 0.35, 0.04);
        }
        if (this.t >= warnTicks) {
            if (target instanceof Player p && edgeNear(level, p, n("edge_distance", 3.0) + 1.5) == null) {
                this.phase(DIVE);
                return;
            }
            this.phase(LUNGE);
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.void_serpent.swoop"), SoundSource.HOSTILE, 1.4F, 1.0F);
        }
    }

    private void lunge(ServerLevel level, LivingEntity target) {
        Vec3 d = this.aim.subtract(this.position());
        this.setDeltaMovement(d.lengthSqr() < 1.0E-4 ? this.getDeltaMovement() : d.normalize().scale(n("lunge_speed", 1.2)));
        if (target != null && this.getBoundingBox().inflate(0.5).intersects(target.getBoundingBox())) {
            if (target.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                double kb = n("knockback", 0.0);
                if (kb > 0.0) {
                    Vec3 away = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
                    if (away.lengthSqr() > 1.0E-4) {
                        dev.finisterrae.port.Ent.push(target, away.normalize().scale(kb));
                    }
                }
                this.bites++;
            }
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.void_serpent.bite"), SoundSource.HOSTILE, 1.0F, 1.0F);
            this.phase(DIVE);
        } else if (d.lengthSqr() < 1.0 || this.t > ticks("lunge_max_ticks", 25)) {
            this.phase(DIVE);
        }
    }

    private void dive() {
        Vec3 v = this.getDeltaMovement();
        Vec3 flat = v.horizontalDistanceSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : new Vec3(v.x, 0, v.z).normalize();
        this.steer(new Vec3(this.getX(), this.anchor.y, this.getZ()).add(flat.scale(6.0)), n("dive_speed", 0.8), 0.1);
        if (this.t >= ticks("dive_ticks", 40)) {
            this.cooldown = ticks("cooldown_ticks", 100) + this.random.nextInt(40);
            this.setTarget(null);
            this.phase(PATROL);
        }
    }

    /** Bites that landed since it spawned (not saved; read by the test harness). */
    public int bites;

    /** Where it patrols (read by the test harness). */
    public Vec3 anchor() {
        return this.anchor;
    }

    /** Moves its patrol centre (the test harness parks it under a test island). */
    public void anchor(Vec3 at) {
        this.anchor = at;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.anchor != null) {
            out.putDouble("anchor_x", this.anchor.x);
            out.putDouble("anchor_y", this.anchor.y);
            out.putDouble("anchor_z", this.anchor.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        double y = in.getDoubleOr("anchor_y", Double.NaN);
        if (!Double.isNaN(y)) {
            this.anchor = new Vec3(in.getDoubleOr("anchor_x", this.getX()), y, in.getDoubleOr("anchor_z", this.getZ()));
        }
        this.tuned = true;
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
        return 1.0F + (this.random.nextFloat() - 0.5F) * 0.1F; // the sound files are already pitched for this mob
    }

    @Override
    public void playAttackSound() {
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
    }
}
