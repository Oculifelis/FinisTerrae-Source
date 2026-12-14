package dev.finisterrae.phaseh;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTBossMusic;
import dev.finisterrae.sound.FTSounds;
import net.minecraft.sounds.SoundEvent;
import dev.finisterrae.entity.RuneBolt;
import dev.finisterrae.entity.Tuning;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Pale Wraith Captain, the ghost ship's boss. He comes once every soul lantern is out and has six moves, each with a
 * short wind-up: the hook (pulls a player to him), the side cannons (soul shots from the ship's rails), the flame tail sweep,
 * sinking through the deck to rise somewhere else, chains bursting up under players to hold them, and, below a third of his
 * health, the ship itself starts to go down by the bow (run by the ship). Numbers in mob_tuning/pale_wraith_captain.json,
 * set near the Citadel minibosses. His drops, the Spectral Bell among them, are in his loot table.
 */
public class PaleWraithCaptain extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final int NONE = 0, HOOK = 1, CANNONS = 2, TAIL = 3, SINK = 4, CHAINS = 5;
    private static final String T = "pale_wraith_captain";
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(PaleWraithCaptain.class, EntityDataSerializers.INT);

    private @Nullable UUID shipId;
    private boolean tuned;
    private int attackTicks;
    private int cooldown = 60;
    private int last = NONE;
    private final List<BlockPos> chainMarks = new ArrayList<>();
    /** client: tickCount when the current move started */
    public int clientAttackStart;

    public PaleWraithCaptain(EntityType<? extends PaleWraithCaptain> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 180.0)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.26)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
            .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK, NONE);
    }

    public int attack() {
        return this.entityData.get(ATTACK);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ATTACK.equals(key)) {
            this.clientAttackStart = this.tickCount;
        }
    }

    void setShip(GhostShip ship) {
        this.shipId = ship.getUUID();
    }

    public @Nullable UUID shipId() {
        return this.shipId;
    }

    private @Nullable GhostShip ship(ServerLevel level) {
        return this.shipId != null && level.getEntity(this.shipId) instanceof GhostShip s ? s : null;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private static double n(String field, double fallback) {
        return Tuning.get(T, field, fallback);
    }

    private static int ticks(String field, int fallback) {
        return Tuning.ticks(T, field, fallback);
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            this.applyTuning();
        }
        LivingEntity target = this.getTarget();
        if (this.attack() != NONE) {
            this.attackTicks++;
            this.runAttack(level, target);
            return;
        }
        if (target == null || !target.isAlive() || --this.cooldown > 0) {
            return;
        }
        this.start(level, this.pick(target));
    }

    private int pick(LivingEntity target) {
        double d = this.distanceTo(target);
        int[] options = d > 7.0 ? new int[] {HOOK, CANNONS, CHAINS, SINK} : new int[] {TAIL, CHAINS, SINK, TAIL};
        int a;
        do {
            a = options[this.random.nextInt(options.length)];
        } while (a == this.last && options.length > 1);
        return a;
    }

    private void start(ServerLevel level, int attack) {
        this.entityData.set(ATTACK, attack);
        this.attackTicks = 0;
        this.last = attack;
        this.chainMarks.clear();
        level.playSound(null, this.blockPosition(), switch (attack) {
            case HOOK -> FTSounds.ev("entity.pale_wraith_captain.hook");
            case CANNONS -> FTSounds.ev("entity.pale_wraith_captain.cannon_call");
            case TAIL -> FTSounds.ev("entity.pale_wraith_captain.tail");
            case SINK -> FTSounds.ev("entity.pale_wraith_captain.sink");
            default -> FTSounds.ev("entity.pale_wraith_captain.chains");
        }, SoundSource.HOSTILE, 1.5F, 1.0F);
    }

    private void end(int cooldownTicks) {
        this.entityData.set(ATTACK, NONE);
        this.attackTicks = 0;
        this.cooldown = cooldownTicks;
        this.setInvisible(false);
        this.setInvulnerable(false);
        this.noPhysics = false;
        this.setNoGravity(false);
    }

    private void runAttack(ServerLevel level, @Nullable LivingEntity target) {
        int t = this.attackTicks;
        switch (this.attack()) {
            case HOOK -> {
                int wind = ticks("hook_windup_ticks", 15);
                if (t == wind && target != null && this.distanceTo(target) <= n("hook_range", 18.0) && this.hasLineOfSight(target)) {
                    Vec3 to = this.position().subtract(target.position());
                    Vec3 pull = to.normalize().scale(n("hook_pull", 1.6)).add(0.0, 0.45, 0.0);
                    target.setDeltaMovement(pull);
                    target.hurtMarked = true;
                    target.hurt(this.damageSources().mobAttack(this), (float) n("hook_damage", 5.0));
                    for (int i = 0; i < 16; i++) {
                        Vec3 p = target.position().add(to.scale(i / 16.0)).add(0.0, 1.0, 0.0);
                        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
                if (t >= wind + 10) {
                    this.end(ticks("hook_cooldown_ticks", 60));
                }
            }
            case CANNONS -> {
                int volley = ticks("cannon_volley", 6);
                int gap = ticks("cannon_gap_ticks", 6);
                if (t % gap == 0 && t / gap < volley) {
                    this.fireCannon(level, target);
                }
                if (t >= volley * gap + 10) {
                    this.end(ticks("cannon_cooldown_ticks", 80));
                }
            }
            case TAIL -> {
                int wind = ticks("tail_windup_ticks", 12);
                if (t < wind) {
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 4, 1.0, 0.1, 1.0, 0.01);
                } else if (t == wind) {
                    double r = n("tail_radius", 5.0);
                    for (LivingEntity e : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(r), e -> e.isAlive() && !e.isSpectator())) {
                        if (e.distanceTo(this) <= r) {
                            e.hurt(this.damageSources().mobAttack(this), (float) n("tail_damage", 12.0));
                            Vec3 away = e.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
                            e.setDeltaMovement(away.scale(n("tail_knockback", 1.2)).add(0.0, 0.4, 0.0));
                            e.hurtMarked = true;
                        }
                    }
                    for (int i = 0; i < 32; i++) {
                        double a = i * Math.PI / 16.0;
                        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + Math.cos(a) * r, this.getY() + 0.5,
                            this.getZ() + Math.sin(a) * r, 2, 0.1, 0.1, 0.1, 0.01);
                    }
                } else if (t >= wind + 10) {
                    this.end(ticks("tail_cooldown_ticks", 50));
                }
            }
            case SINK -> {
                int down = ticks("sink_down_ticks", 20);
                int hide = ticks("sink_hidden_ticks", 30);
                if (t == 1) {
                    this.noPhysics = true;
                    this.setNoGravity(true);
                    this.setInvulnerable(true);
                }
                if (t <= down) {
                    this.setDeltaMovement(0.0, -3.2 / down, 0.0);
                } else if (t == down + 1) {
                    this.setInvisible(true);
                    this.setDeltaMovement(Vec3.ZERO);
                    GhostShip ship = this.ship(level);
                    Vec3 near = target != null ? target.position() : this.position();
                    BlockPos cell = ship != null ? ship.deckCell(level, near.add(this.random.nextGaussian() * 4.0, 0.0, this.random.nextGaussian() * 4.0)) : null;
                    Vec3 to = cell != null ? Vec3.atBottomCenterOf(cell) : near.add(3.0, 0.0, 0.0);
                    this.teleportTo(to.x, to.y - 3.2, to.z);
                } else if (t <= down + hide) {
                    this.setDeltaMovement(Vec3.ZERO);
                    if (t > down + hide - 10) {
                        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 3.4, this.getZ(), 3, 0.4, 0.1, 0.4, 0.01);
                    }
                } else if (t <= down * 2 + hide) {
                    this.setInvisible(false);
                    this.setDeltaMovement(0.0, 3.2 / down, 0.0);
                } else {
                    this.setDeltaMovement(Vec3.ZERO);
                    this.end(ticks("sink_cooldown_ticks", 40));
                }
            }
            case CHAINS -> {
                int warn = ticks("chain_warn_ticks", 24);
                if (t == 1) {
                    for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(n("chain_range", 20.0)),
                        p -> p.isAlive() && !p.isSpectator())) {
                        this.chainMarks.add(p.blockPosition());
                    }
                }
                if (t < warn) {
                    for (BlockPos m : this.chainMarks) {
                        level.sendParticles(ParticleTypes.SOUL, m.getX() + 0.5, m.getY() + 0.1, m.getZ() + 0.5, 2, 0.4, 0.0, 0.4, 0.0);
                    }
                } else if (t == warn) {
                    int hold = ticks("chain_root_ticks", 50);
                    for (BlockPos m : this.chainMarks) {
                        for (int y = 0; y < 4; y++) {
                            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX() + 0.5, m.getY() + y * 0.6, m.getZ() + 0.5, 3, 0.15, 0.2, 0.15, 0.0);
                        }
                        for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(m).inflate(0.8, 1.0, 0.8),
                            p -> p.isAlive() && !p.isSpectator())) {
                            p.hurt(this.damageSources().indirectMagic(this, this), (float) n("chain_damage", 6.0));
                            com.fundamentum.api.SoulFire.ignite(p, 80);
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, hold, 9, false, true), this);
                            p.setDeltaMovement(Vec3.ZERO);
                            p.hurtMarked = true;
                        }
                    }
                    level.playSound(null, this.blockPosition(), FTSounds.ev("entity.pale_wraith_captain.chains"), SoundSource.HOSTILE, 1.5F, 1.0F);
                    com.fundamentum.fx.Shake.around(level, this.position(), 24.0, 0.85F, 12);
                } else if (t >= warn + 10) {
                    this.end(ticks("chain_cooldown_ticks", 70));
                }
            }
            default -> this.end(20);
        }
    }

    private void fireCannon(ServerLevel level, @Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        GhostShip ship = this.ship(level);
        Vec3 from = this.position().add(0.0, 2.0, 0.0);
        if (ship != null) {
            List<BlockPos> ports = ship.cannonPorts();
            if (!ports.isEmpty()) {
                from = Vec3.atCenterOf(ports.get(this.random.nextInt(ports.size()))).add(0.0, 0.6, 0.0);
            }
        }
        RuneBolt shot = new RuneBolt(level, this, target, Direction.Axis.Y, (float) n("cannon_damage", 6.0), 0);
        shot.setPos(from.x, from.y, from.z);
        level.addFreshEntity(shot);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y, from.z, 6, 0.2, 0.2, 0.2, 0.03);
        level.playSound(null, BlockPos.containing(from), FTSounds.ev("entity.pale_wraith_captain.cannon_fire"), SoundSource.HOSTILE, 0.6F, 1.0F);
        com.fundamentum.fx.Shake.around(level, from, 22.0, 0.5F, 8);
    }

    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        set(Attributes.MAX_HEALTH, n("max_health", 180.0));
        set(Attributes.ARMOR, n("armor", 10.0));
        set(Attributes.ATTACK_DAMAGE, n("attack_damage", 10.0));
        set(Attributes.MOVEMENT_SPEED, n("movement_speed", 0.26));
        set(Attributes.KNOCKBACK_RESISTANCE, n("knockback_resistance", 0.9));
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
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (this.attack() == SINK && this.isInvisible()) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            GhostShip ship = this.ship(level);
            if (ship != null) {
                ship.captainDied();
            }
        }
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
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        this.tuned = true;
        in.getString("ship").ifPresent(s -> {
            try {
                this.shipId = UUID.fromString(s);
            } catch (IllegalArgumentException ignored) {
                this.shipId = null;
            }
        });
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.shipId != null) {
            out.putString("ship", this.shipId.toString());
        }
    }

    @Override
    public boolean canBeLeashed(net.minecraft.world.entity.player.Player player) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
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
