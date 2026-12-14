package dev.finisterrae.phaseh;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import dev.finisterrae.entity.RuneBolt;
import dev.finisterrae.entity.Tuning;
import java.util.EnumSet;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The ghost ship's crew. Bone Deckhands (six looks) and Deckhand Shades shamble and lurch at players and strike; Lantern
 * Wisps hover and throw soul bolts. Crew raised by the ship climb up out of the deck first. Numbers are datapack data in
 * mob_tuning/{bone_deckhand,deckhand_shade,lantern_wisp}.json.
 */
public class ShipCrew extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public enum Kind {
        BONE("bone_deckhand", 30.0, 4.0, 6.0, 0.23),
        SHADE("deckhand_shade", 26.0, 2.0, 7.0, 0.27),
        WISP("lantern_wisp", 16.0, 0.0, 3.0, 0.3);

        final String id;
        final double health, armor, damage, speed;

        Kind(String id, double health, double armor, double damage, double speed) {
            this.id = id;
            this.health = health;
            this.armor = armor;
            this.damage = damage;
            this.speed = speed;
        }
    }

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(ShipCrew.class, EntityDataSerializers.INT);
    public static final int RISE_TICKS = 24;

    public final Kind kind;
    private boolean tuned;
    private int rising;
    private int lurch;

    public ShipCrew(EntityType<? extends ShipCrew> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = kind == Kind.WISP ? 4 : 6;
        if (kind == Kind.WISP) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.setNoGravity(true);
        }
        if (!level.isClientSide()) {
            this.entityData.set(VARIANT, this.random.nextInt(6));
        }
        this.addGoals();
    }

    public static AttributeSupplier.Builder attributes(Kind k) {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, k.health)
            .add(Attributes.ARMOR, k.armor)
            .add(Attributes.ATTACK_DAMAGE, k.damage)
            .add(Attributes.MOVEMENT_SPEED, k.speed)
            .add(Attributes.FLYING_SPEED, k.speed + 0.1)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
    }

    /** Which of the six Bone Deckhand looks (A to F) this one wears. */
    public int variant() {
        return this.entityData.get(VARIANT);
    }

    /** Picks one of the six Bone Deckhand looks (0 to 5). */
    public void setVariant(int v) {
        this.entityData.set(VARIANT, Math.floorMod(v, 6));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        if (this.getType() == FTPhaseH.LANTERN_WISP.get()) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
            nav.setCanOpenDoors(false);
            nav.setCanFloat(true);
            return nav;
        }
        return super.createNavigation(level);
    }

    @Override
    protected void registerGoals() {
    }

    private void addGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (this.kind == Kind.WISP) {
            this.goalSelector.addGoal(2, new BoltGoal());
        } else {
            this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
            this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
        }
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Starts the climb out of the deck: no physics or goals until it stands on the deck. */
    public void rise() {
        this.rising = RISE_TICKS;
        this.noPhysics = true;
    }

    public boolean isRising() {
        return this.rising > 0;
    }

    @Override
    public void tick() {
        if (this.rising > 0) {
            this.rising--;
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(this.getX(), this.getY() + 1.8 / RISE_TICKS, this.getZ());
            if (this.rising == 0) {
                this.noPhysics = false;
            }
        }
        super.tick();
    }

    @Override
    public boolean isEffectiveAi() {
        return this.rising <= 0 && super.isEffectiveAi();
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            this.applyTuning();
        }
        // the shamble: every so often a walker throws itself a step forward toward its target, then drags again
        LivingEntity target = this.getTarget();
        if (this.kind != Kind.WISP && target != null && this.onGround() && --this.lurch <= 0) {
            this.lurch = 30 + this.random.nextInt(40);
            Vec3 to = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            if (to.lengthSqr() > 4.0) {
                Vec3 push = to.normalize().scale(Tuning.get(this.kind.id, "lurch_strength", 0.35));
                this.setDeltaMovement(this.getDeltaMovement().add(push.x, 0.1, push.z));
            }
        }
    }

    private void applyTuning() {
        String id = this.kind.id;
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, Tuning.get(id, "max_health", this.kind.health));
        set(Attributes.ARMOR, Tuning.get(id, "armor", this.kind.armor));
        set(Attributes.ATTACK_DAMAGE, Tuning.get(id, "attack_damage", this.kind.damage));
        set(Attributes.MOVEMENT_SPEED, Tuning.get(id, "movement_speed", this.kind.speed));
        set(Attributes.FLYING_SPEED, Tuning.get(id, "flying_speed", this.kind.speed + 0.1));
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
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.entityData.set(VARIANT, in.getIntOr("variant", 0));
        this.tuned = true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putInt("variant", this.variant());
    }

    /** The Wisp keeps its distance and throws a soul bolt every few seconds. */
    private final class BoltGoal extends Goal {
        private int cooldown;

        BoltGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = ShipCrew.this.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ShipCrew m = ShipCrew.this;
            LivingEntity t = m.getTarget();
            if (t == null) {
                return;
            }
            m.getLookControl().setLookAt(t, 30.0F, 30.0F);
            double d = m.distanceToSqr(t);
            Vec3 want = t.position().add(0.0, 3.0, 0.0);
            if (d > 64.0) {
                m.getMoveControl().setWantedPosition(want.x, want.y, want.z, 1.0);
            } else if (d < 16.0) {
                Vec3 away = m.position().subtract(t.position()).normalize().scale(4.0).add(m.position());
                m.getMoveControl().setWantedPosition(away.x, want.y, away.z, 1.0);
            }
            if (--this.cooldown <= 0 && m.hasLineOfSight(t) && m.level() instanceof ServerLevel level) {
                this.cooldown = Tuning.ticks(m.kind.id, "bolt_cooldown_ticks", 60);
                RuneBolt bolt = new RuneBolt(level, m, t, Direction.Axis.Y, (float) Tuning.get(m.kind.id, "bolt_damage", 3.0), 0);
                bolt.setPos(m.getX(), m.getY() + 0.4, m.getZ());
                level.addFreshEntity(bolt);
                m.playSound(FTSounds.ev("entity.lantern_wisp.shoot"), 1.2F, 0.9F + m.getRandom().nextFloat() * 0.2F);
            }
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
