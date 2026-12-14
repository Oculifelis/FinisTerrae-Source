package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import net.minecraft.sounds.SoundEvent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Rift Narwhal: a neutral flier that swims through the open void under island rims. Left alone it drifts; hurt, it turns
 * on whoever hit it, holds still a moment with its tusk levelled, then charges in a straight line. Fed chorus fruit it may
 * take to the feeder; tamed, it never fights, never despawns, and carries its rider where they look, up with jump.
 * Numbers come from data/finisterrae/finisterrae/mob_tuning/rift_narwhal.json.
 */
public class RiftNarwhal extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "rift_narwhal";
    private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(RiftNarwhal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(RiftNarwhal.class, EntityDataSerializers.BOOLEAN);

    /** 0 swimming .. 1 head down, tusk levelled; eased both sides, read by the renderer */
    private float charge, chargeO;

    public RiftNarwhal(EntityType<? extends RiftNarwhal> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 80.0)
            .add(Attributes.ATTACK_DAMAGE, 7.0)
            .add(Attributes.ARMOR, 6.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.FLYING_SPEED, 0.35)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    private static int t(String field, int fallback) {
        return Tuning.ticks(KEY, field, fallback);
    }

    /** Natural spawns: in the End, in open air with room around it, under an island with a drop below it. */
    public static boolean canSpawn(EntityType<RiftNarwhal> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        for (int dy = -3; dy <= 1; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return false;
            }
        }
        boolean roof = false;
        for (int dy = 2; dy <= 16 && !roof; dy++) {
            roof = !level.getBlockState(pos.above(dy)).isAir();
        }
        return roof && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level) {
            @Override
            public boolean isStableDestination(BlockPos pos) {
                return this.level.isInWorldBounds(pos) && this.level.getBlockState(pos).isAir();
            }
        };
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new ChargeGoal());
        this.goalSelector.addGoal(7, new RoamGoal());
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !RiftNarwhal.this.tamed() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TAMED, false);
        this.entityData.define(CHARGING, false);
    }

    public boolean tamed() {
        return this.entityData.get(TAMED);
    }

    public float charge(float pt) {
        return Mth.lerp(pt, this.chargeO, this.charge);
    }

    private void tame() {
        this.entityData.set(TAMED, true);
        this.setPersistenceRequired();
        this.setTarget(null);
        this.getNavigation().stop();
    }

    @Override
    public void tick() {
        super.tick();
        this.chargeO = this.charge;
        float want = this.entityData.get(CHARGING) ? 1.0F : 0.0F;
        this.charge = this.charge < want ? Math.min(want, this.charge + 0.15F) : Math.max(want, this.charge - 0.1F);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!this.tamed() && held.is(Items.CHORUS_FRUIT)) {
            if (this.level() instanceof ServerLevel sl) {
                dev.finisterrae.port.Stacks.consume(held, 1, player);
                boolean took = this.random.nextInt(Math.max(1, t("tame_one_in", 4))) == 0;
                if (took) {
                    this.tame();
                }
                sl.sendParticles(took ? ParticleTypes.HEART : ParticleTypes.SMOKE, this.getX(), this.getY() + this.getBbHeight(), this.getZ(),
                    7, 0.5, 0.3, 0.5, 0.02);
                this.playSound(took ? FTSounds.ev("entity.rift_narwhal.take") : FTSounds.ev("entity.rift_narwhal.blink"), 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (this.tamed() && held.isEmpty() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.tamed() && this.getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.tamed() && this.getPassengers().isEmpty();
    }

    /** Where the rider looks, forward or (slower) back; up with jump. */
    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 self) {
        float forward = 0.0F, up = 0.0F;
        if (rider.zza != 0.0F) {
            float f = Mth.cos(rider.getXRot() * Mth.DEG_TO_RAD), u = -Mth.sin(rider.getXRot() * Mth.DEG_TO_RAD);
            if (rider.zza < 0.0F) {
                f *= -0.5F;
                u *= -0.5F;
            }
            forward = f;
            up = u;
        }
        if (((dev.finisterrae.mixin.LivingEntityAccessor) rider).finisterrae$isJumping()) {
            up += 0.5F;
        }
        return new Vec3(rider.xxa, up, forward).scale(3.9 * n("ride_speed", 0.12));
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        float yRot = this.getYRot() + Mth.wrapDegrees(rider.getYRot() - this.getYRot()) * 0.1F;
        this.setRot(yRot, rider.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isVehicle() && this.getControllingPassenger() != null) {
            float speed = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 5.0F / 3.0F;
            this.travelFlying(input, speed, speed, speed);
        } else {
            this.travelFlying(input, 0.02F, 0.02F, 0.04F);
        }
    }

    /** Copy of the newer LivingEntity.travelFlying: water, lava and air drag. */
    private void travelFlying(Vec3 input, float waterSpeed, float lavaSpeed, float airSpeed) {
        if (this.isInWater()) {
            this.moveRelative(waterSpeed, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
        } else if (this.isInLava()) {
            this.moveRelative(lavaSpeed, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        } else {
            this.moveRelative(airSpeed, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
        }
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return !this.tamed() && super.removeWhenFarAway(dist);
    }

    /** A tamed one stays, in peaceful too. */
    @Override
    public void checkDespawn() {
        if (!this.tamed()) {
            super.checkDespawn();
        }
    }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putBoolean("Tamed", this.tamed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.entityData.set(TAMED, in.getBooleanOr("Tamed", false));
    }

    private static void face(RiftNarwhal self, Vec3 at) {
        Vec3 d = at.subtract(self.position());
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * Mth.RAD_TO_DEG);
        self.setYRot(yaw);
        self.setXRot(pitch);
        self.yBodyRot = yaw;
        self.yHeadRot = yaw;
    }

    /** Drifts to open air near its height and ahead of it, never hunting for a floor. */
    private final class RoamGoal extends RandomStrollGoal {
        private RoamGoal() {
            super(RiftNarwhal.this, 0.8, 40);
        }

        @Override
        public boolean canUse() {
            return !RiftNarwhal.this.isVehicle() && RiftNarwhal.this.getTarget() == null && RiftNarwhal.this.getNavigation().isDone() && super.canUse();
        }

        @Override
        protected @Nullable Vec3 getPosition() {
            Vec3 facing = RiftNarwhal.this.getViewVector(0.0F);
            Vec3 to = AirAndWaterRandomPos.getPos(RiftNarwhal.this, 10, 4, 0, facing.x, facing.z, Math.PI);
            return to != null && RiftNarwhal.this.getNavigation().isStableDestination(BlockPos.containing(to)) ? to : null;
        }
    }

    /** Close in, hold still with the tusk levelled (tell), dash along a fixed line (strike), then coast off (recover). */
    private final class ChargeGoal extends Goal {
        private int phase, left, cooldown;
        private Vec3 dash = Vec3.ZERO;
        private boolean hit;

        private ChargeGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = RiftNarwhal.this.getTarget();
            return !RiftNarwhal.this.tamed() && target != null && target.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.phase = 0;
            this.cooldown = 0;
        }

        @Override
        public void stop() {
            RiftNarwhal.this.entityData.set(CHARGING, false);
            RiftNarwhal.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            RiftNarwhal self = RiftNarwhal.this;
            LivingEntity target = self.getTarget();
            if (target == null) {
                return;
            }
            Vec3 aim = target.position().add(0, target.getBbHeight() * 0.5, 0);
            switch (this.phase) {
                case 0 -> {                                              // approach
                    self.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    if (this.cooldown > 0) {
                        this.cooldown--;
                    }
                    if (self.distanceToSqr(target) > Mth.square(n("reach", 5.0))) {
                        self.getNavigation().moveTo(aim.x, Math.max(target.getY(), aim.y), aim.z, 1.0);
                    } else if (this.cooldown <= 0 && self.hasLineOfSight(target)) {
                        self.getNavigation().stop();
                        self.entityData.set(CHARGING, true);
                        this.phase = 1;
                        this.left = t("tell_ticks", 16);
                    }
                }
                case 1 -> {                                              // tell: hang still, tusk on the target
                    self.setDeltaMovement(self.getDeltaMovement().scale(0.6));
                    face(self, aim);
                    if (--this.left <= 0) {
                        this.dash = aim.subtract(self.position().add(0, self.getBbHeight() * 0.5, 0)).normalize();
                        this.hit = false;
                        this.phase = 2;
                        this.left = t("strike_ticks", 8);
                        self.playSound(FTSounds.ev("entity.rift_narwhal.charge"), 1.0F, 1.0F);
                    }
                }
                case 2 -> {                                              // strike: a straight dash, one hit at most
                    self.setDeltaMovement(this.dash.scale(n("dash_speed", 1.1)));
                    face(self, self.position().add(this.dash));
                    if (!this.hit && self.getBoundingBox().inflate(n("hit_reach", 3.5) - 1.0).intersects(target.getBoundingBox())
                            && self.level() instanceof ServerLevel sl) {
                        this.hit = self.doHurtTarget(target);
                    }
                    if (--this.left <= 0) {
                        self.entityData.set(CHARGING, false);
                        this.phase = 3;
                        this.left = t("recover_ticks", 18);
                    }
                }
                default -> {                                             // recover: coast, then wait out the cooldown
                    self.setDeltaMovement(self.getDeltaMovement().scale(0.85));
                    if (--this.left <= 0) {
                        this.phase = 0;
                        this.cooldown = t("cooldown_ticks", 40);
                    }
                }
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
