package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import dev.finisterrae.edge.VoidCatches;
import dev.finisterrae.registry.FTEntities;
import dev.finisterrae.registry.FTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A void fish swimming free through the open air under the islands. One entity serves every species: the species is a
 * synced name, picked on spawn from the void catch rules that fit the spot, and drawn as that fish's own item. An empty
 * bucket scoops it up as a bucket of that fish, which lets it go again.
 */
public class VoidFish extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    private static final EntityDataAccessor<String> SPECIES = SynchedEntityData.defineId(VoidFish.class, EntityDataSerializers.STRING);
    private boolean fromBucket;

    public VoidFish(EntityType<? extends VoidFish> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 3.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.3);
    }

    /** Natural spawns: in the End, in open air with a block of room above and below. */
    public static boolean canSpawn(EntityType<VoidFish> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        for (int dy = -1; dy <= 1; dy++) {
            if (!level.getBlockState(pos.above(dy)).isAir()) {
                return false;
            }
        }
        return true;
    }

    public String species() {
        return this.entityData.get(SPECIES);
    }

    public void setSpecies(String species) {
        this.entityData.set(SPECIES, species);
    }

    /** The species' raw fish, which is also how it is drawn. */
    public ItemStack look() {
        var item = FTItems.FISH.get(species());
        return new ItemStack(item != null ? item.get() : FTItems.DRIFTFIN.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPECIES, "pearl_minnow");
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                                  @Nullable SpawnGroupData data, @Nullable net.minecraft.nbt.CompoundTag spawnTag) {
        if (!fromBucket) {
            ServerLevel server = level.getLevel();
            String s = VoidCatches.swimmer(this.random, level.getBiome(blockPosition()), getBlockX(), getY(), getBlockZ(), dev.finisterrae.port.Port.overworldTime(server),
                FTItems.FISH_BUCKETS::containsKey);
            if (s != null) {
                setSpecies(s);
            }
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
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.2, 1.6));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0, 20) {
            @Override
            protected @Nullable Vec3 getPosition() {
                Vec3 facing = VoidFish.this.getViewVector(0.0F);
                Vec3 to = AirAndWaterRandomPos.getPos(VoidFish.this, 8, 3, 0, facing.x, facing.z, Math.PI);
                return to != null && VoidFish.this.getNavigation().isStableDestination(BlockPos.containing(to)) ? to : null;
            }
        });
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        var bucket = FTItems.FISH_BUCKETS.get(species());
        if (!held.is(Items.BUCKET) || bucket == null || !this.isAlive()) {
            return super.mobInteract(player, hand);
        }
        this.playSound(FTSounds.ev("item.void_fish_bucket.fill"), 1.0F, 1.0F);
        if (!this.level().isClientSide()) {
            ItemStack filled = new ItemStack(bucket.get());
            if (this.hasCustomName()) {
                dev.finisterrae.port.Stacks.setCustomName(filled, this.getCustomName());
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, filled, false));
            this.discard();
        }
        return InteractionResult.SUCCESS;
    }

    /** Lets a bucketed fish out at a spot, kept for good (it never despawns). */
    public static void release(ServerLevel level, Item bucket, Vec3 at, @Nullable Component name) {
        String species = null;
        for (var e : FTItems.FISH_BUCKETS.entrySet()) {
            if (e.getValue().get() == bucket) {
                species = e.getKey();
            }
        }
        VoidFish fish = FTEntities.VOID_FISH.get().create(level);
        if (fish == null || species == null) {
            return;
        }
        fish.fromBucket = true;
        fish.setSpecies(species);
        fish.setCustomName(name);
        fish.moveTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(fish);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return !fromBucket && !hasCustomName();
    }

    @Override
    public boolean requiresCustomPersistence() {
        return fromBucket || super.requiresCustomPersistence();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        out.putString("Species", species());
        out.putBoolean("FromBucket", fromBucket);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        setSpecies(in.getStringOr("Species", "pearl_minnow"));
        fromBucket = in.getBooleanOr("FromBucket", false);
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
