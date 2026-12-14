package dev.finisterrae.phasee;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.dungeon.Spawning;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A tear in the air over the Drift Isles. Sends {@link Rifts#waves()} one after another, then drops rift shards and
 * shuts. Killing everything it sent closes it early; so does a player holding a rift closer at it for close_ticks.
 * Not solid, no gravity, can't be hurt, not saved (a rift left by a reload is simply gone).
 */
public class Rift extends Entity {
    public static final String MOB_TAG = "finisterrae.rift_mob";
    public static final String WEAK_TAG = "finisterrae.rift_weak";

    /** 0..1, how far a closer has got. */
    private static final EntityDataAccessor<Float> CHANNEL = SynchedEntityData.defineId(Rift.class, EntityDataSerializers.FLOAT);
    /** 0xRRGGBB colour of the tear, from the rule. */
    private static final EntityDataAccessor<Integer> TINT = SynchedEntityData.defineId(Rift.class, EntityDataSerializers.INT);

    public enum End { TIMED, CLEARED, LANTERN }

    private final Set<UUID> spawned = new HashSet<>();
    private int age;
    private int wave;
    private int waveAt;
    private int channel;
    private @Nullable End ended;
    private ResourceLocation rule = Rifts.RULES;

    public Rift(EntityType<? extends Rift> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(CHANNEL, 0.0F);
        b.define(TINT, Rifts.DEFAULT_TINT);
    }

    /** The rift_rules entry this rift follows. */
    public ResourceLocation rule() {
        return this.rule;
    }

    public void setRule(ResourceLocation rule) {
        this.rule = rule;
        this.entityData.set(TINT, Rifts.tint(rule));
    }

    public int tint() {
        return this.entityData.get(TINT);
    }

    public float channel() {
        return this.entityData.get(CHANNEL);
    }

    public int age() {
        return this.age;
    }

    public int wave() {
        return this.wave;
    }

    public @Nullable End ended() {
        return this.ended;
    }

    /** Mobs this rift sent that are still alive. */
    public List<LivingEntity> mobs(ServerLevel level) {
        List<LivingEntity> out = new ArrayList<>();
        for (UUID id : this.spawned) {
            if (level.getEntity(id) instanceof LivingEntity le && le.isAlive()) {
                out.add(le);
            }
        }
        return out;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            this.step(level);
        } else if (this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.PORTAL, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6),
                (this.random.nextDouble() - 0.5) * 0.4, -0.1, (this.random.nextDouble() - 0.5) * 0.4);
        }
    }

    /** One server tick of rift logic. Public so tests can drive a rift directly. */
    public void step(ServerLevel level) {
        if (this.ended != null || this.isRemoved()) {
            return;
        }
        this.age++;
        List<LivingEntity> alive = this.mobs(level);
        List<List<Rifts.Spawn>> waves = Rifts.waves(this.rule);
        int open = Rifts.i(this.rule, "open_ticks", 60);
        int gap = Rifts.i(this.rule, "wave_gap_ticks", 300);
        if (this.wave < waves.size() && this.age >= open
            && (this.wave == 0 || this.age - this.waveAt >= gap || alive.isEmpty())) {
            this.spawnWave(level, waves.get(this.wave));
            this.wave++;
            this.waveAt = this.age;
            alive = this.mobs(level);
        }

        boolean held = !this.closers(level).isEmpty();
        for (LivingEntity m : alive) {
            if (held) {
                m.addTag(WEAK_TAG);
            } else {
                m.removeTag(WEAK_TAG);
            }
            m.setGlowingTag(held);
        }
        int need = Math.max(1, Rifts.i(this.rule, "close_ticks", 100));
        this.channel = held ? this.channel + 1 : Math.max(0, this.channel - 2);
        this.entityData.set(CHANNEL, Mth.clamp(this.channel / (float) need, 0.0F, 1.0F));
        if (held && this.age % 10 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY(0.5), this.getZ(), 6, 0.3, 0.6, 0.3, 0.05);
        }

        if (this.channel >= need) {
            int cost = Rifts.i(this.rule, "close_cost", 0);
            if (cost > 0) {
                for (Player p : this.closers(level)) {
                    ItemStack s = closerIn(p);
                    if (!s.isEmpty() && !p.getAbilities().instabuild) {
                        s.shrink(cost);
                    }
                }
            }
            this.close(level, End.LANTERN);
        } else if (this.wave >= waves.size() && this.wave > 0 && alive.isEmpty()) {
            this.close(level, End.CLEARED);
        } else if (this.age >= Rifts.i(this.rule, "lifetime_ticks", 1500)) {
            this.close(level, End.TIMED);
        }
    }

    private void spawnWave(ServerLevel level, List<Rifts.Spawn> wave) {
        BlockPos ground = Rifts.groundBelow(level, this.rule, this.blockPosition());
        BlockPos at = ground == null ? this.blockPosition() : ground.above();
        int spread = Rifts.i(this.rule, "spawn_spread", 4);
        for (Rifts.Spawn s : wave) {
            EntityType.byString(s.mob()).ifPresent(type -> Spawning.summon(level, type, s.count(), at, spread, e -> {
                e.addTag(MOB_TAG);
                this.spawned.add(e.getUUID());
            }));
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), FTSounds.ev("entity.rift.wave"), SoundSource.HOSTILE, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.PORTAL, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 40, spread * 0.5, 0.5, spread * 0.5, 0.2);
    }

    /** Players within close_range holding a closer and facing the rift. */
    public List<Player> closers(ServerLevel level) {
        double range = Rifts.n(this.rule, "close_range", 6);
        double facing = Rifts.n(this.rule, "close_facing", 0.6);
        Vec3 mid = new Vec3(this.getX(), this.getY(0.5), this.getZ());
        List<Player> out = new ArrayList<>();
        for (Player p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || closerIn(p).isEmpty()) {
                continue;
            }
            Vec3 eye = p.getEyePosition();
            Vec3 to = mid.subtract(eye);
            double d = to.length();
            if (d > range) {
                continue;
            }
            if (d < 0.5 || p.getLookAngle().dot(to.scale(1.0 / d)) >= facing) {
                out.add(p);
            }
        }
        return out;
    }

    private static ItemStack closerIn(Player p) {
        if (p.getMainHandItem().is(Rifts.CLOSERS)) {
            return p.getMainHandItem();
        }
        return p.getOffhandItem().is(Rifts.CLOSERS) ? p.getOffhandItem() : ItemStack.EMPTY;
    }

    /** Shuts the rift: drops shards, clears marks on its mobs, may call the void merchant, and removes it. */
    public void close(ServerLevel level, End why) {
        if (this.ended != null) {
            return;
        }
        this.ended = why;
        Compasses.witness(level, this);
        for (LivingEntity m : this.mobs(level)) {
            m.removeTag(WEAK_TAG);
            m.setGlowingTag(false);
        }
        int min = Rifts.i(this.rule, "shards_min", 2), max = Math.max(min, Rifts.i(this.rule, "shards_max", 4));
        this.spill(level, new ItemStack(FTPhaseE.RIFT_SHARD.get()), min + this.random.nextInt(max - min + 1));
        List<Rifts.Drop> drops = new ArrayList<>(Rifts.drops(this.rule, "extra_drops"));
        if (why == End.LANTERN) {
            drops.addAll(Rifts.drops(this.rule, "lantern_drops"));
        }
        for (Rifts.Drop d : drops) {
            BuiltInRegistries.ITEM.getOptional(d.item()).ifPresent(item ->
                this.spill(level, new ItemStack(item), d.min() + this.random.nextInt(d.max() - d.min() + 1)));
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), FTSounds.ev("entity.rift.close"), SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY(0.5), this.getZ(), 60, 0.4, 0.8, 0.4, 0.3);
        Merchants.riftClosed(level, this.blockPosition(), why);
        this.discard();
    }

    private void spill(ServerLevel level, ItemStack one, int n) {
        for (int k = 0; k < n; k++) {
            ItemEntity it = new ItemEntity(level, this.getX(), this.getY(0.5), this.getZ(), one.copy());
            it.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.25, 0.25, (this.random.nextDouble() - 0.5) * 0.25);
            level.addFreshEntity(it);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean ignoreExplosion(net.minecraft.world.level.Explosion explosion) {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160 * 160;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag ioTag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag ioTag) {}
}
