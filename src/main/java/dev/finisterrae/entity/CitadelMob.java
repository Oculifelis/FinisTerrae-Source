package dev.finisterrae.entity;



import dev.finisterrae.port.ValueOutput;import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTBossMusic;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Citadel's garrison, one class driven by a {@link Kind}: walkers that close in and strike, a beam sentinel that
 * holds its ground and fires, and floating wardens that circle and launch rune bolts. Minibosses carry a boss bar.
 * Every number comes from data/finisterrae/finisterrae/mob_tuning/&lt;id&gt;.json; the values here are only fallbacks.
 */
public class CitadelMob extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    /** How a mob fights. */
    public enum Style { MELEE, BEAM, BOLT }

    /**
     * @param key     the mob's id, also its tuning file
     * @param style   melee, a hitscan beam, or homing rune bolts
     * @param flying  floats and drifts instead of walking
     * @param boss    shows a boss bar
     */
    public record Kind(String key, Style style, boolean flying, boolean boss, BossEvent.BossBarColor color,
                       double health, double armor, double damage, double speed, double knockbackResist, int xp) {}

    public static final Kind CHAINED_THRALL = new Kind("chained_thrall", Style.MELEE, false, false, null, 20, 2, 4, 0.23, 0.0, 5);
    public static final Kind HUSK_KNIGHT = new Kind("husk_knight", Style.MELEE, false, false, null, 34, 6, 7, 0.25, 0.3, 10);
    public static final Kind GLOOMSHELL = new Kind("gloomshell", Style.MELEE, false, false, null, 26, 10, 5, 0.3, 0.4, 8);
    public static final Kind VOIDSLATE_SENTINEL = new Kind("voidslate_sentinel", Style.MELEE, false, false, null, 50, 10, 9, 0.22, 0.6, 15);
    public static final Kind VOIDSLATE_BEAM_SENTINEL = new Kind("voidslate_beam_sentinel", Style.BEAM, false, false, null, 44, 8, 6, 0.2, 0.6, 15);
    public static final Kind CHAIN_WARDEN = new Kind("chain_warden", Style.MELEE, true, true, BossEvent.BossBarColor.BLUE, 160, 10, 12, 0.24, 0.9, 60);
    public static final Kind RELIQUARY_WARDEN = new Kind("reliquary_warden", Style.BOLT, true, true, BossEvent.BossBarColor.PINK, 180, 12, 7, 0.3, 0.9, 60);
    public static final Kind ORRERY = new Kind("orrery", Style.BOLT, true, true, BossEvent.BossBarColor.PURPLE, 200, 8, 6, 0.3, 1.0, 80);

    private static final EntityDataAccessor<Boolean> FIRING = SynchedEntityData.defineId(CitadelMob.class, EntityDataSerializers.BOOLEAN);

    public final Kind kind;
    private boolean tuned;
    /** The Chain Warden's body sections; null for every other kind. */
    private final ChainWardenParts.Part @Nullable [] parts;
    /** Boss move timers in ticks; see {@link BossMoves}. */
    int moveTimerA, moveTimerB;
    /** The Orrery's unbroken shard rings (-1 until read from boss_tuning) and the current ring's health. */
    private int rings = -1;
    private float ringHp;
    /** The Chain Warden has called its Thralls. */
    boolean called;

    public CitadelMob(EntityType<? extends CitadelMob> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = kind.xp();
        if (kind.flying()) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.setNoGravity(true);
        }
        // kind is set after super() builds the goals, so goals are added here
        this.addGoals();
        if (kind == CHAIN_WARDEN) {
            this.parts = ChainWardenParts.create(this);
            // part ids follow the parent id, as the Ender Dragon's do
            this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
        } else {
            this.parts = null;
        }
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; i++) {
                this.parts[i].setId(id + i + 1);
            }
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return this.parts != null;
    }

    @Override
    public net.minecraftforge.entity.PartEntity<?> @Nullable [] getParts() {
        return this.parts;
    }

    /** The Chain Warden bites with its head, which flies four blocks ahead of its middle. */
    /** Melee reach test as newer versions do it: the attack box must touch the target's box. */
    @Override
    public boolean isWithinMeleeAttackRange(net.minecraft.world.entity.LivingEntity target) {
        return this.getAttackBoundingBox().intersects(target.getBoundingBox());
    }

    protected net.minecraft.world.phys.AABB getAttackBoundingBox() {
        double horizontalExpansion = Math.sqrt(2.04F) - 0.6F;
        net.minecraft.world.phys.AABB own = dev.finisterrae.port.Ent.attackBox(this);
        if (this.parts == null) {
            return own;
        }
        double h = horizontalExpansion + 0.6;
        return own.minmax(this.parts[this.parts.length - 1].getBoundingBox().inflate(h, 0.5, h));
    }

    /** With body sections, only the sections take hits, never the box of air around the body. */
    @Override
    public boolean isPickable() {
        return this.parts == null && super.isPickable();
    }

    public static AttributeSupplier.Builder attributes(Kind k) {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, k.health())
            .add(Attributes.ARMOR, k.armor())
            .add(Attributes.ATTACK_DAMAGE, k.damage())
            .add(Attributes.MOVEMENT_SPEED, k.speed())
            .add(Attributes.FLYING_SPEED, k.speed() + 0.1)
            .add(Attributes.KNOCKBACK_RESISTANCE, k.knockbackResist())
            .add(Attributes.FOLLOW_RANGE, k.boss() ? 32.0 : 24.0);
    }

    private double n(String field, double fallback) {
        return Tuning.get(this.kind.key(), field, fallback);
    }

    private int t(String field, int fallback) {
        return Tuning.ticks(this.kind.key(), field, fallback);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FIRING, false);
    }

    /** True while a beam sentinel is firing; the renderer shows its beams only then. */
    public boolean firing() {
        return this.entityData.get(FIRING);
    }

    public void setFiring(boolean on) {
        this.entityData.set(FIRING, on);
    }

    @Override
    protected void registerGoals() {
        // goals need the kind, which is not set yet when super() calls this
    }

    private void addGoals() {
        if (this.kind.flying()) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, this.level()) {
                @Override
                public boolean isStableDestination(BlockPos pos) {
                    return this.level.isInWorldBounds(pos) && this.level.getBlockState(pos).isAir();
                }
            };
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            this.navigation = nav;
        } else {
            this.goalSelector.addGoal(0, new FloatGoal(this));
        }
        switch (this.kind.style()) {
            case MELEE -> this.goalSelector.addGoal(2, this.kind.flying() ? new WeaveAttackGoal() : new MeleeAttackGoal(this, 1.0, false));
            case BEAM, BOLT -> this.goalSelector.addGoal(2, new RangedGoal());
        }
        if (this.kind.flying()) {
            this.goalSelector.addGoal(7, new DriftGoal());
        } else {
            this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        }
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Reads the table on the first tick, then every 10 s so /reload reaches live mobs. */
    private void applyTuning() {
        Kind k = this.kind;
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", k.health()));
        set(Attributes.ARMOR, n("armor", k.armor()));
        set(Attributes.ATTACK_DAMAGE, n("attack_damage", k.damage()));
        set(Attributes.MOVEMENT_SPEED, n("movement_speed", k.speed()));
        set(Attributes.FLYING_SPEED, n("flying_speed", k.speed() + 0.1));
        set(Attributes.KNOCKBACK_RESISTANCE, n("knockback_resistance", k.knockbackResist()));
        set(Attributes.FOLLOW_RANGE, n("follow_range", k.boss() ? 32.0 : 24.0));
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
        if (this.kind == RELIQUARY_WARDEN || this.kind == ORRERY || this.kind == CHAIN_WARDEN) {
            BossMoves.tick(this, level);
        } else {
            this.tickGarrisonAbility(level);
        }
    }

    /** Distinct combat behaviors for the 4 melee Citadel mobs so they don't fight like plain zombies. */
    private void tickGarrisonAbility(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        double d2 = this.distanceToSqr(target);
        if (this.kind == CHAINED_THRALL && this.onGround() && this.tickCount % 55 == 0 && d2 > 9.0 && d2 < 64.0) {
            Vec3 dir = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(dir.x * 0.72, 0.42, dir.z * 0.72);
            this.hurtMarked = true;
        } else if (this.kind == VOIDSLATE_SENTINEL && this.onGround() && this.tickCount % 90 == 0 && d2 < 25.0) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 14, 1.4, 0.1, 1.4, 0.04);
            com.fundamentum.fx.Shake.around(level, this.position(), 16.0, 0.5F, 8);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.5, 1.0, 3.5),
                e -> e != this && !(e instanceof CitadelMob) && e.isAlive())) {
                e.hurt(this.damageSources().mobAttack(this), 5.0F);
                e.push(0.0, 0.32, 0.0);
                e.hurtMarked = true;
            }
        }
    }

    void initRings() {
        if (this.rings < 0) {
            this.rings = (int) BossMoves.num(this, "rings", 3);
            this.ringHp = (float) BossMoves.num(this, "ring_health", 40);
        }
    }

    /** Unbroken shard rings around the Orrery; zero for other kinds. */
    private int ringHurtAt = -100;

    public int rings() {
        return Math.max(0, this.rings);
    }

    public float ringHealth() {
        return this.ringHp;
    }

    public boolean hasCalled() {
        return this.called;
    }

    /** The Orrery's core takes no damage while any shard ring stands; hits break the rings one by one instead. */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (this.kind == ORRERY && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.initRings();
            if (this.rings > 0) {
                if (this.tickCount - this.ringHurtAt < 10) {
                    return false;
                }
                this.ringHurtAt = this.tickCount;
                float absorbed = source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR) ? amount
                    : net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(amount,
                        (float) this.getArmorValue(), (float) this.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
                this.ringHp -= Math.max(0.5F, absorbed);
                if (this.ringHp <= 0.0F) {
                    Vec3 p = BossMoves.ringPoint(this, this.rings - 1, this.tickCount);
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 30, 0.4, 0.4, 0.4, 0.1);
                    this.playSound(FTSounds.ev("entity.orrery.ring_break"), 2.0F, 1.0F);
                    com.fundamentum.fx.Shake.around(level, p, 24.0, 0.8F, 12);
                    this.rings--;
                    this.ringHp = (float) BossMoves.num(this, "ring_health", 40);
                } else {
                    this.playSound(FTSounds.ev("entity.orrery.ring_hit"), 1.5F, 1.0F);
                }
                return false;
            }
        }
        if (this.kind == GLOOMSHELL && (this.tickCount % 100) < 35
            && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
            amount *= 0.35F;
            this.playSound(net.minecraft.sounds.SoundEvents.SHULKER_HURT_CLOSED, 1.0F, 1.0F);
        } else if (this.kind == HUSK_KNIGHT && source.getSourcePosition() != null && (this.tickCount % 80) < 25
            && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)) {
            Vec3 toSrc = source.getSourcePosition().subtract(this.position()).normalize();
            if (toSrc.dot(this.getLookAngle()) > 0.35) {
                amount *= 0.4F;
                this.playSound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, 0.9F, 0.9F);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.kind.flying()) {
            this.resetFallDistance();
        }
        if (this.parts != null) {
            ChainWardenParts.place(this, this.parts);
        }
        if (this.kind == VOIDSLATE_SENTINEL && this.level().isClientSide()) {
            this.tickCape();
        }
    }

    /** Client only: the Sentinel's back cape is a damped spring that trails its movement, lifts as it falls and swings on turns. */
    public float capeX, capeXO, capeZ, capeZO;
    private float capeXV, capeZV, capeYaw = Float.NaN;

    private void tickCape() {
        this.capeXO = this.capeX;
        this.capeZO = this.capeZ;
        double dx = this.getX() - this.xo, dy = this.getY() - this.yo, dz = this.getZ() - this.zo;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double forward = -dx * Mth.sin(yaw) + dz * Mth.cos(yaw);
        float turn = Float.isNaN(this.capeYaw) ? 0.0F : Mth.wrapDegrees(this.yBodyRot - this.capeYaw);
        this.capeYaw = this.yBodyRot;
        float targetX = (float) (Mth.clamp(forward * 5.0, -0.2, 1.1) + Mth.clamp(-dy * 3.0, 0.0, 0.6));
        float targetZ = Mth.clamp(-turn * 0.03F, -0.35F, 0.35F);
        this.capeXV = (this.capeXV + (targetX - this.capeX) * 0.22F) * 0.72F;
        this.capeZV = (this.capeZV + (targetZ - this.capeZ) * 0.22F) * 0.7F;
        this.capeX += this.capeXV;
        this.capeZ += this.capeZV;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.tuned = true;
        this.rings = in.getIntOr("boss_rings", -1);
        this.ringHp = in.getFloatOr("boss_ring_health", 0.0F);
        this.called = in.getBooleanOr("boss_called", false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.kind.boss()) {
            out.putInt("boss_rings", this.rings);
            out.putFloat("boss_ring_health", this.ringHp);
            out.putBoolean("boss_called", this.called);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.kind.boss() && super.removeWhenFarAway(distance);
    }

    /** Floaters drift about when nothing is targeted, staying off the floor. */
    private final class DriftGoal extends RandomStrollGoal {
        private DriftGoal() {
            super(CitadelMob.this, 0.7, 80);
        }

        @Override
        public boolean canUse() {
            return CitadelMob.this.getTarget() == null && CitadelMob.this.getNavigation().isDone() && super.canUse();
        }

        @Override
        protected @Nullable Vec3 getPosition() {
            Vec3 facing = CitadelMob.this.getViewVector(0.0F);
            Vec3 to = AirAndWaterRandomPos.getPos(CitadelMob.this, 10, 3, 1, facing.x, facing.z, Math.PI);
            return to != null && CitadelMob.this.getNavigation().isStableDestination(BlockPos.containing(to)) ? to : null;
        }
    }

    /**
     * A flying biter: swims through the air at its target, weaving side to side on a slow sine like a serpent in water,
     * the weave narrowing as it closes in, and bites when the target is in reach.
     */
    /**
     * A weaving flyer swims at its flying speed. Vanilla gives every unridden mob in the air the same small push, which
     * left it drifting too slowly for its weave to show; other flyers keep the vanilla push.
     */
    @Override
    protected float getFlyingSpeed() {
        return this.kind.flying() && this.kind.style() == Style.MELEE ? this.getSpeed() * 0.1F : super.getFlyingSpeed();
    }

    /** last weave state, read by the in-game test */
    public boolean debugSees;
    public double debugWeave;

    private final class WeaveAttackGoal extends Goal {
        private int cooldown, repath;

        private WeaveAttackGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = CitadelMob.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            this.cooldown = 0;
            this.repath = 0;
        }

        @Override
        public void stop() {
            CitadelMob.this.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            CitadelMob m = CitadelMob.this;
            LivingEntity target = m.getTarget();
            if (target == null || !(m.level() instanceof ServerLevel level)) {
                return;
            }
            m.getLookControl().setLookAt(target, 30.0F, 30.0F);
            boolean sees = m.getSensing().hasLineOfSight(target);
            m.debugSees = sees;
            double hover = n("hover_height", 1.0);
            if (sees) {
                m.getNavigation().stop();
                Vec3 to = target.position().subtract(m.position());
                Vec3 flat = new Vec3(to.x, 0.0, to.z);
                double dist = flat.length();
                Vec3 dir = dist < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : flat.scale(1.0 / dist);
                Vec3 side = new Vec3(-dir.z, 0.0, dir.x);
                double weave = n("weave_width", 3.0) * Mth.clamp((dist - 2.0) / 8.0, 0.0, 1.0)
                    * Mth.sin(m.tickCount * (float) n("weave_speed", 0.12));
                m.debugWeave = weave;
                // aim a short way ahead so the side offset turns it hard enough to show through its momentum
                Vec3 aim = m.position().add(dir.scale(Math.min(dist, 3.0))).add(side.scale(weave));
                m.getMoveControl().setWantedPosition(aim.x, target.getY() + hover, aim.z, 1.0);
            } else if (--this.repath <= 0) {
                this.repath = 10;
                m.getNavigation().moveTo(target.getX(), target.getY() + hover, target.getZ(), 1.0);
            }
            if (this.cooldown > 0) {
                this.cooldown--;
            } else if (sees && m.isWithinMeleeAttackRange(target)) {
                this.cooldown = t("attack_cooldown_ticks", 20);
                m.swing(InteractionHand.MAIN_HAND);
                m.doHurtTarget(target);
            }
        }
    }

    /**
     * Hold a set distance from the target in sight. A beam sentinel winds up and fires a straight beam that hits at once
     * if the line is still clear; bolt casters launch homing rune bolts.
     */
    private final class RangedGoal extends Goal {
        private int cooldown, repath, charge;

        private RangedGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = CitadelMob.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            this.cooldown = t("windup_ticks", 20);
            this.repath = 0;
            this.charge = 0;
        }

        @Override
        public void stop() {
            CitadelMob.this.getNavigation().stop();
            CitadelMob.this.setFiring(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            CitadelMob m = CitadelMob.this;
            LivingEntity target = m.getTarget();
            if (target == null || !(m.level() instanceof ServerLevel level)) {
                return;
            }
            m.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double keep = n("keep_distance", m.kind.flying() ? 9.0 : 8.0);
            double dist = m.distanceTo(target);
            if (--this.repath <= 0) {
                this.repath = 10;
                Vec3 away = m.position().subtract(target.position());
                Vec3 flat = new Vec3(away.x, 0.0, away.z);
                flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : flat.normalize();
                Vec3 to = target.position().add(flat.scale(keep)).add(0.0, m.kind.flying() ? n("hover_height", 3.0) : 0.0, 0.0);
                if (Math.abs(dist - keep) > 1.5 || m.getNavigation().isDone()) {
                    m.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
                }
            }
            boolean inReach = dist <= n("range", 20.0) && m.getSensing().hasLineOfSight(target);
            if (m.kind.style() == Style.BEAM) {
                if (this.charge > 0) {
                    if (--this.charge == 0) {
                        m.setFiring(false);
                        if (inReach) {
                            this.beam(level, m, target);
                        }
                    }
                    return;
                }
                if (--this.cooldown <= 0 && inReach) {
                    this.cooldown = t("cooldown_ticks", 50);
                    this.charge = t("charge_ticks", 16);
                    m.setFiring(true);
                    m.playSound(FTSounds.ev("entity.voidslate_beam_sentinel.charge"), 1.0F, 1.0F);
                }
                return;
            }
            if (--this.cooldown <= 0 && inReach) {
                this.cooldown = t("cooldown_ticks", 30);
                level.addFreshEntity(new RuneBolt(level, m, target, Direction.Axis.Y,
                    (float) n("bolt_damage", m.kind.damage()), t("levitation_ticks", 0)));
                m.playSound(FTSounds.ev("entity.citadel.bolt"), 2.0F, 1.0F + (m.getRandom().nextFloat() - 0.5F) * 0.2F);
            }
        }

        private void beam(ServerLevel level, CitadelMob m, LivingEntity target) {
            Vec3 from = m.getEyePosition();
            Vec3 to = target.getEyePosition().subtract(0.0, 0.4, 0.0);
            Vec3 step = to.subtract(from);
            int n = Math.max(2, (int) (step.length() * 3.0));
            for (int i = 0; i <= n; i++) {
                Vec3 p = from.add(step.scale(i / (double) n));
                level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            target.hurt(m.damageSources().indirectMagic(m, m), (float) n("beam_damage", m.kind.damage()));
            m.playSound(FTSounds.ev("entity.voidslate_beam_sentinel.beam"), 1.5F, 1.0F);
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
