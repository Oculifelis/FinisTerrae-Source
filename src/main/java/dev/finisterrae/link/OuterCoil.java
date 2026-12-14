package dev.finisterrae.link;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import dev.finisterrae.entity.Tuning;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The Outer Coil: a long chain of bone rings, each holding one lidless eye, bound together by a violet miasma, that swims
 * the open void. It is not hostile. It drifts in wide loops and lets players pass. A player who keeps hitting it (pest_hits
 * hits inside pest_window_ticks) or lingers in front of its face (pest_near_ticks within pest_near_radius) becomes a pest:
 * its eyes burn hot orange and it hunts that one player until they are calm_distance away or angry_ticks pass. Every
 * number is data: {@link Tuning}, file outer_coil.json. Registered only with Glimmerdeep (see {@link FTLink}).
 */
public class OuterCoil extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "outer_coil";
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(OuterCoil.class, EntityDataSerializers.INT);
    public static final int CALM = 0, ANGRY = 1;

    /** The swim line the renderer hangs the body on (client side). */
    public final CoilPath path = new CoilPath();
    /** Last tick the renderer spawned miasma for (client side). */
    public int fxTick = -1;
    /** Ring spin angle and rate, and the slink wave's phase, last tick and this tick (client side, for the renderer). */
    public float spinO, spin, spinRate, slinkO, slink;

    private final Map<UUID, Pest> pests = new HashMap<>();
    private Vec3 anchor;
    private Vec3 lure;
    private int lureTicks, angryTicks, biteCooldown, recoil;
    private UUID pest;
    private double angle;
    private boolean tuned;

    /** Bites that landed since it spawned (not saved; read by the test harness). */
    public int bites;

    private static final class Pest {
        final ArrayDeque<Long> hits = new ArrayDeque<>();
        int near;
    }

    public OuterCoil(EntityType<? extends OuterCoil> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        this.angle = this.random.nextDouble() * Math.PI * 2.0;
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 160.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.ARMOR, 8.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3);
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
        this.entityData.define(PHASE, CALM);
    }

    public int phase() {
        return this.entityData.get(PHASE);
    }

    public boolean angry() {
        return this.phase() == ANGRY;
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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    /** Drawn toward a lit wick or a Whalesong Shard (called by {@link FTLink} every 2 s); it only listens while calm. */
    public void lure(Vec3 to) {
        this.lure = to;
        this.lureTicks = 60;
    }

    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 160.0));
        set(Attributes.ATTACK_DAMAGE, n("attack_damage", 10.0));
        set(Attributes.ARMOR, n("armor", 8.0));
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
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && source.getEntity() instanceof ServerPlayer p && counts(p)) {
            Pest rec = this.pests.computeIfAbsent(p.getUUID(), k -> new Pest());
            long now = level.getGameTime();
            rec.hits.addLast(now);
            long window = ticks("pest_window_ticks", 1200);
            while (!rec.hits.isEmpty() && now - rec.hits.peekFirst() > window) {
                rec.hits.removeFirst();
            }
            if (rec.hits.size() >= ticks("pest_hits", 3)) {
                this.anger(p);
            }
        }
        return hurt;
    }

    private static boolean counts(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    /** Turns on this player (also used by the test harness). */
    public void anger(Player p) {
        if (this.angry() || this.level().getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        this.pest = p.getUUID();
        this.setTarget(p);
        this.angryTicks = 0;
        this.entityData.set(PHASE, ANGRY);
        this.level().playSound(null, this.blockPosition(), FTSounds.ev("entity.outer_coil.roar"), SoundSource.HOSTILE, 1.6F, 1.0F);
    }

    /** Lets go of its pest and forgets what they did. */
    public void calm() {
        if (this.pest != null) {
            this.pests.remove(this.pest);
        }
        this.pest = null;
        this.setTarget(null);
        this.entityData.set(PHASE, CALM);
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            this.applyTuning();
        }
        if (this.anchor == null) {
            this.anchor = this.position();
        }
        if (this.angry()) {
            this.hunt(level);
        } else {
            this.drift(level);
        }
        Vec3 v = this.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 6.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        this.setXRot((float) Mth.clamp(-v.y * 60.0, -50.0, 50.0));
    }

    private void steer(Vec3 to, double speed, double ease) {
        Vec3 d = to.subtract(this.position());
        Vec3 want = d.lengthSqr() < 1.0E-4 ? Vec3.ZERO : d.normalize().scale(Math.min(speed, d.length() * 0.2));
        this.setDeltaMovement(this.getDeltaMovement().lerp(want, ease));
    }

    private void drift(ServerLevel level) {
        if (this.lureTicks > 0 && this.lure != null) {
            this.lureTicks--;
            this.steer(this.lure, n("lure_speed", 0.35), 0.04);
        } else {
            this.angle += n("loop_turn", 0.008);
            double r = n("loop_radius", 28.0);
            Vec3 to = this.anchor.add(Math.cos(this.angle) * r, Math.sin(this.angle * 0.5) * n("loop_rise", 6.0), Math.sin(this.angle) * r);
            this.steer(to, n("drift_speed", 0.22), 0.03);
        }
        if (this.tickCount % 10 != 0) {
            return;
        }
        // players who hang about in front of the face wear its patience down; walking away lets it recover
        double reach = n("pest_near_radius", 8.0);
        Vec3 face = this.getBoundingBox().getCenter();
        int limit = ticks("pest_near_ticks", 400);
        for (ServerPlayer p : level.players()) {
            if (!counts(p)) {
                continue;
            }
            Pest rec = this.pests.get(p.getUUID());
            boolean close = p.getEyePosition().distanceToSqr(face) < reach * reach;
            if (close) {
                if (rec == null) {
                    rec = new Pest();
                    this.pests.put(p.getUUID(), rec);
                }
                rec.near += 10;
                if (rec.near >= limit) {
                    this.anger(p);
                    return;
                }
            } else if (rec != null) {
                rec.near = Math.max(0, rec.near - 10);
            }
        }
        Iterator<Map.Entry<UUID, Pest>> it = this.pests.entrySet().iterator();
        long now = level.getGameTime(), window = ticks("pest_window_ticks", 1200);
        while (it.hasNext()) {
            Pest rec = it.next().getValue();
            while (!rec.hits.isEmpty() && now - rec.hits.peekFirst() > window) {
                rec.hits.removeFirst();
            }
            if (rec.hits.isEmpty() && rec.near == 0) {
                it.remove();
            }
        }
    }

    private void hunt(ServerLevel level) {
        this.angryTicks++;
        LivingEntity target = this.pest == null ? null : level.getPlayerByUUID(this.pest);
        if (target == null || !target.isAlive() || target instanceof Player p && !counts(p)
            || target.distanceToSqr(this) > Mth.square(n("calm_distance", 48.0)) || this.angryTicks > ticks("angry_ticks", 3600)) {
            this.anchor = this.position();
            this.calm();
            return;
        }
        this.setTarget(target);
        if (this.biteCooldown > 0) {
            this.biteCooldown--;
        }
        Vec3 aim = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        if (this.recoil > 0) {
            this.recoil--;
            Vec3 away = this.position().subtract(aim);
            this.steer(this.position().add(away.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : away.normalize().scale(8.0)), n("hunt_speed", 0.6), 0.15);
            return;
        }
        this.steer(aim.subtract(0.0, this.getBbHeight() * 0.5, 0.0), n("hunt_speed", 0.6), 0.12);
        if (this.biteCooldown == 0 && this.getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
            if (target.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                this.bites++;
            }
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.outer_coil.bite"), SoundSource.HOSTILE, 1.2F, 1.0F);
            this.biteCooldown = ticks("bite_cooldown_ticks", 30);
            this.recoil = ticks("recoil_ticks", 12);
        }
    }

    /** How long a player has lingered near the face, in ticks (read by the test harness). */
    public int nearTicks(Player p) {
        Pest rec = this.pests.get(p.getUUID());
        return rec == null ? 0 : rec.near;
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
