package dev.finisterrae.phasef.critter;

import dev.finisterrae.sound.FTSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A harmless critter that drifts through open End air the way the void fish swim: bell jelly, bone moth and the glow ink
 * squid. No gravity, short random drifts, shies from players and flees when hit. Stats come from mob_tuning/&lt;key&gt;.json.
 */
public class Drifter extends PathfinderMob implements dev.finisterrae.port.AttackSounds.Source {
    private final String key;
    private boolean tuned;

    public Drifter(EntityType<? extends Drifter> type, Level level, String key) {
        super(type, level);
        this.key = key;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder attributes(double health, double speed) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed)
            .add(Attributes.FLYING_SPEED, speed);
    }

    public static <T extends Mob> boolean canSpawn(EntityType<T> type, ServerLevelAccessor level, MobSpawnType reason,
                                                   BlockPos pos, RandomSource random) {
        return CritterTuning.inEnd(level) && CritterTuning.openAir(level, pos);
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
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 5.0F, 1.1, 1.5));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0, 30) {
            @Override
            protected @Nullable Vec3 getPosition() {
                Vec3 facing = Drifter.this.getViewVector(0.0F);
                Vec3 to = AirAndWaterRandomPos.getPos(Drifter.this, 8, 3, 0, facing.x, facing.z, Math.PI);
                return to != null && Drifter.this.getNavigation().isStableDestination(BlockPos.containing(to)) ? to : null;
            }
        });
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            CritterTuning.apply(this, this.key, this.tuned);
            this.tuned = true;
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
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
