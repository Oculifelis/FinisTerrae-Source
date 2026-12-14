package dev.finisterrae.phased;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import net.minecraft.sounds.SoundEvent;
import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.fundamentum.mount.Mounts;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.registry.FTComponents;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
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
 * Drift Ray: a manta that glides over the void near the Lantern Cliffs. Three bottles of void oil tame it; a saddle then
 * lets a player ride and fly it where they look, up with jump. It never flies far below the islands. Tamed, it never
 * despawns; sneak-using it with an empty hand folds it into a Drift Ray saddle for the Fundamentum mount slot.
 * Numbers in data/&lt;ns&gt;/finisterrae/mounts/drift_ray.json: tame_cost, ride_speed, accel, glide_speed, floor_y, health.
 */
public class DriftRay extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source, Saddleable {
    public static final DataTable<JsonObject> MOUNTS = DataTables.registerJson(FinisTerrae.id("mounts"), "finisterrae/mounts");
    private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(DriftRay.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> RIDE_SPEED = SynchedEntityData.defineId(DriftRay.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ACCEL = SynchedEntityData.defineId(DriftRay.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> FLOOR_Y = SynchedEntityData.defineId(DriftRay.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(DriftRay.class, EntityDataSerializers.BOOLEAN);
    /** The saddle on its back; always dropped on death. */
    private ItemStack saddle = ItemStack.EMPTY;

    private static final String MOUNT_OWNER = "fundamentum:mount_owner";
    private int fed;
    private @Nullable UUID owner;
    private boolean restored;
    private float flap, flapO;

    public DriftRay(EntityType<? extends DriftRay> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    static void init() {
    }

    public static double n(String field, double fallback) {
        return MOUNTS.number(FinisTerrae.id("drift_ray"), field, fallback);
    }

    public static int tameCost() {
        return Math.max(1, (int) Math.round(n("tame_cost", 3)));
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.3)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    /** End only, with open air around the spot; the spawn is then lifted over the cliff edge in finalizeSpawn. */
    public static boolean canSpawn(EntityType<DriftRay> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        for (int dy = 1; dy <= 4; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return false;
            }
        }
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                                  @Nullable SpawnGroupData data, @Nullable net.minecraft.nbt.CompoundTag spawnTag) {
        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
            this.setPos(this.getX(), this.getY() + 6 + this.random.nextInt(8), this.getZ());
        }
        double hp = n("health", 40);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
            this.setHealth((float) hp);
        }
        return super.finalizeSpawn(level, difficulty, reason, data, spawnTag);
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
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, net.minecraft.world.item.crafting.Ingredient.of(FTPhaseD.VOID_OIL.get()), false));
        this.goalSelector.addGoal(6, new GlideGoal());
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TAMED, false);
        this.entityData.define(RIDE_SPEED, 1.3F);
        this.entityData.define(ACCEL, 0.08F);
        this.entityData.define(FLOOR_Y, 40);
        this.entityData.define(SADDLED, false);
    }

    public boolean tamed() {
        return this.entityData.get(TAMED);
    }

    public int fed() {
        return this.fed;
    }

    public int floorY() {
        return this.entityData.get(FLOOR_Y);
    }

    public float rideSpeed() {
        return this.entityData.get(RIDE_SPEED);
    }

    /** The player who tamed it, or null for a ray tamed without one (spawned tame, older saves); anyone may pack those. */
    public @Nullable UUID owner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }

    public boolean canPack(Player player) {
        return this.owner == null || this.owner.equals(player.getUUID());
    }

    /** Puts a packed saddle's name, health and feed count back on a ray just taken out of it. */
    public void restoreFrom(ItemStack token) {
        this.restored = true;
        Component name = dev.finisterrae.port.Stacks.customName(token);
        if (name != null) {
            this.setCustomName(name);
        }
        Integer f = FTComponents.RAY_FED.get(token);
        if (f != null) {
            this.fed = Math.max(0, f);
        }
        Float hp = FTComponents.RAY_HEALTH.get(token);
        if (hp != null) {
            this.setHealth(Math.max(1.0F, Math.min(hp, this.getMaxHealth())));
        }
    }

    /** The saddle in a Fundamentum summoner's mount slot, applied once to the ray it summoned. */
    private void restoreSummoned() {
        this.restored = true;
        if (this.level() instanceof ServerLevel sl
            && sl.getPlayerByUUID(UUID.fromString(dev.finisterrae.port.Nbt.stringOr(this.getPersistentData(), MOUNT_OWNER, new UUID(0, 0).toString()))) instanceof ServerPlayer owner) {
            ItemStack token = com.fundamentum.slots.Slots.equipped(owner, com.fundamentum.slots.Slots.MOUNT);
            if (token.is(FTPhaseD.DRIFT_RAY_SADDLE.get())) {
                this.restoreFrom(token);
            }
        }
    }

    public void tame(@Nullable Player by) {
        if (by != null && this.owner == null) {
            this.owner = by.getUUID();
        }
        this.tame();
    }

    public void tame() {
        this.entityData.set(TAMED, true);
        this.setPersistenceRequired();
        this.getNavigation().stop();
    }

    /** Wing beat phase for the model, eased between ticks. */
    public float flap(float pt) {
        return Mth.lerp(pt, this.flapO, this.flap);
    }

    @Override
    public void tick() {
        super.tick();
        this.flapO = this.flap;
        double speed = this.getDeltaMovement().length();
        this.flap += 0.12F + (float) Math.min(0.25, speed * 0.4);
        if (this.level() instanceof ServerLevel && this.tickCount % 20 == 1) {
            this.entityData.set(RIDE_SPEED, (float) n("ride_speed", 1.3));
            this.entityData.set(ACCEL, (float) n("accel", 0.08));
            this.entityData.set(FLOOR_Y, (int) Math.round(n("floor_y", 40)));
            if (!this.tamed() && Mounts.isSummoned(this)) {
                this.tame();
            }
            if (!this.restored && Mounts.isSummoned(this)) {
                this.restoreSummoned();
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.isVehicle() && this.getY() < this.floorY()) {
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.max(v.y, 0.12), v.z);
        }
    }

    @Override
    public boolean isSaddleable() {
        return this.isAlive() && (this.tamed() || Mounts.isSummoned(this));
    }

    @Override
    public void equipSaddle(@Nullable SoundSource source) {
        // The saddle item's own stack is not passed here as in newer versions; a plain saddle is stored.
        this.setSaddle(new ItemStack(net.minecraft.world.item.Items.SADDLE));
        if (source != null) {
            this.level().playSound(null, this, this.getSaddleSoundEvent(), source, 0.5F, 1.0F);
        }
    }

    @Override
    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    private void setSaddle(ItemStack stack) {
        this.saddle = stack;
        this.entityData.set(SADDLED, !stack.isEmpty());
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!this.saddle.isEmpty()) {
            this.spawnAtLocation(this.saddle.copy());
            this.setSaddle(ItemStack.EMPTY);
        }
    }

    /** One bottle of oil per feed, the bottle given back; at tame_cost feeds it is tamed. */
    public boolean feed(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (this.tamed() || !held.is(FTPhaseD.VOID_OIL.get())) {
            return false;
        }
        if (this.level() instanceof ServerLevel sl) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)));
            this.fed++;
            boolean took = this.fed >= tameCost();
            if (took) {
                this.tame(player);
            }
            sl.sendParticles(took ? ParticleTypes.HEART : ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.8, this.getZ(),
                took ? 9 : 4, 0.8, 0.3, 0.8, 0.02);
            this.playSound(took ? FTSounds.ev("entity.drift_ray.take") : FTSounds.ev("entity.drift_ray.drink"), 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!this.tamed() && held.is(FTPhaseD.VOID_OIL.get())) {
            this.feed(player, hand);
            return InteractionResult.SUCCESS;
        }
        if (held.is(Items.SADDLE)) {
            return InteractionResult.PASS;
        }
        boolean mine = this.tamed() && !Mounts.isSummoned(this);
        if (mine && held.isEmpty() && player.isSecondaryUseActive() && !this.isVehicle()) {
            if (this.level() instanceof ServerLevel) {
                this.packUp(player);
            }
            return this.canPack(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (this.tamed() && this.isSaddled() && held.isEmpty() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /** Folds a tamed ray into a Drift Ray saddle for the mount slot; its own saddle drops. */
    public boolean packUp(Player player) {
        if (!this.canPack(player)) {
            player.displayClientMessage(Component.translatable("message.finisterrae.drift_ray.not_yours"), true);
            return false;
        }
        if (this.isLeashed()) {
            this.dropLeash(true, true);
        }
        if (this.isSaddled()) {
            this.spawnAtLocation(this.saddle.copy());
            this.setSaddle(ItemStack.EMPTY);
        }
        ItemStack token = new ItemStack(FTPhaseD.DRIFT_RAY_SADDLE.get());
        if (this.hasCustomName()) {
            dev.finisterrae.port.Stacks.setCustomName(token, this.getCustomName());
        }
        FTComponents.RAY_HEALTH.set(token, this.getHealth());
        FTComponents.RAY_FED.set(token, this.fed);
        if (!player.getInventory().add(token)) {
            player.drop(token, false);
        }
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.4, this.getZ(), 20, 1.5, 0.3, 1.5, 0.02);
        this.discard();
        return true;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        if (this.tamed() && this.isSaddled() && !Mounts.isSummoned(this) && this.getFirstPassenger() instanceof Player p) {
            return p;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return (this.tamed() || Mounts.isSummoned(this)) && this.getPassengers().isEmpty();
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 self) {
        float forward = rider.zza > 0.0F ? 1.0F : rider.zza < 0.0F ? -0.4F : 0.0F;
        return new Vec3(rider.xxa * 0.5F, ((dev.finisterrae.mixin.LivingEntityAccessor) rider).finisterrae$isJumping() ? 1.0F : 0.0F, forward);
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        float yRot = this.getYRot() + Mth.wrapDegrees(rider.getYRot() - this.getYRot()) * 0.15F;
        this.setRot(yRot, rider.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
    }

    /** Velocity the ridden ray eases toward: along the rider's look, up with jump, pushed up below floor_y. */
    public Vec3 rideTarget(Player rider, Vec3 input) {
        double speed = this.rideSpeed();
        Vec3 look = rider.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        Vec3 t = look.scale(input.z * speed).add(side.scale(-input.x * speed)).add(0, input.y * speed * 0.6, 0);
        if (t.length() > speed) {
            t = t.normalize().scale(speed);
        }
        if (this.getY() < this.floorY()) {
            t = new Vec3(t.x, Math.max(t.y, 0.35), t.z);
        }
        return t;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isVehicle() && this.getControllingPassenger() instanceof Player rider && !Mounts.isSummoned(this)) {
            Vec3 v = this.getDeltaMovement();
            Vec3 target = this.rideTarget(rider, input);
            v = v.add(target.subtract(v).scale(this.entityData.get(ACCEL)));
            this.setDeltaMovement(v);
            this.move(MoverType.SELF, v);
            this.calculateEntityAnimation(true);
        } else {
            this.travelFlying(input, 0.02F, 0.02F, 0.03F);
        }
    }

    /** Copy of the newer LivingEntity.travelFlying: water, lava and air drag. */
    private void travelFlying(Vec3 input, float waterSpeed, float lavaSpeed, float airSpeed) {
        if (this.isInWater()) {
            this.moveRelative(waterSpeed, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
        } else if (this.isInLava()) {
            this.moveRelative(lavaSpeed, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        } else {
            this.moveRelative(airSpeed, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
        }
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return !this.tamed() && !Mounts.isSummoned(this) && super.removeWhenFarAway(dist);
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
        out.putInt("Fed", this.fed);
        if (!this.saddle.isEmpty()) {
            ioTag.put("SaddleItem", this.saddle.save(new CompoundTag()));
        }
        if (this.owner != null) {
            out.putString("TamedBy", this.owner.toString());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.entityData.set(TAMED, in.getBooleanOr("Tamed", false));
        this.fed = in.getIntOr("Fed", 0);
        this.setSaddle(ioTag.contains("SaddleItem") ? ItemStack.of(ioTag.getCompound("SaddleItem")) : ItemStack.EMPTY);
        String by = in.getStringOr("TamedBy", "");
        try {
            this.owner = by.isEmpty() ? null : UUID.fromString(by);
        } catch (IllegalArgumentException e) {
            this.owner = null;
        }
    }

    /** Wide slow loops over open air, kept above floor_y + 10 and away from solid ground. */
    private final class GlideGoal extends Goal {
        private GlideGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            DriftRay self = DriftRay.this;
            return !self.isVehicle() && self.getNavigation().isDone() && self.random.nextInt(20) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !DriftRay.this.isVehicle() && !DriftRay.this.getNavigation().isDone();
        }

        @Override
        public void start() {
            DriftRay self = DriftRay.this;
            Vec3 facing = self.getViewVector(0.0F);
            for (int i = 0; i < 8; i++) {
                double a = Math.atan2(facing.z, facing.x) + (self.random.nextDouble() - 0.5) * Math.PI;
                double d = 10 + self.random.nextInt(14);
                double y = Math.max(self.floorY() + 10, self.getY() + self.random.nextInt(9) - 4);
                BlockPos to = BlockPos.containing(self.getX() + Math.cos(a) * d, y, self.getZ() + Math.sin(a) * d);
                if (self.getNavigation().isStableDestination(to) && self.level().getBlockState(to.below(2)).isAir()) {
                    self.getNavigation().moveTo(to.getX() + 0.5, to.getY() + 0.5, to.getZ() + 0.5, n("glide_speed", 0.8));
                    return;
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
