package dev.finisterrae.entity;


import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTBossMusic;
import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.dungeon.DungeonData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jetbrains.annotations.Nullable;

/**
 * The shared body of the three void bosses (Void Leviathan, Void Hunter, Void Shell): a long segmented swimmer of the
 * void whose segments trail the path its head took. Each segment and the head carry a hitbox placed each tick exactly
 * where the model draws them (same chain, same bends), so hits land on the body and never on the air around it.
 * Numbers live in data/finisterrae/finisterrae/boss_tuning/&lt;id&gt;.json and are re-read every 10 s.
 */
public abstract class VoidBoss extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ORGANS = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);
    /** counts snaps (teleports and sudden turns) the server saw, so the client straightens its trail at the same time */
    private static final EntityDataAccessor<Integer> SNAPS = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);
    /**
     * the server's heading this tick (yaw, pitch, speed in blocks per tick), unsmoothed, so the client bends its body
     * from the same values the server places the parts with instead of from its own eased rotation
     */
    private static final EntityDataAccessor<org.joml.Vector3f> HEADING = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.VECTOR3);
    public static final int CRUISE = 0, ATTACK = 1, HOLD = 2, WARN = 3, SWEEP = 4, DIVE = 5;
    private static final float MAX_BEND = 25.0F;
    /** "dimension|type" to the game time natural spawns of that type may come back (set on death, not saved). */
    private static final Map<String, Long> RESPAWN = new ConcurrentHashMap<>();

    public final VoidBodyData.Body body;
    private final Part[] parts;
    /** for each part, its segment (-1 for the head) */
    private final int[] partSeg;
    public final Trail trail;
    protected @Nullable Vec3 home;
    protected int t, cooldown = 60;
    protected double angle;
    private boolean tuned, partHit;
    private float[] organHp = new float[0];
    private int[] openUntil = new int[0];
    private int[] organHurtAt = new int[0];
    protected @Nullable LivingEntity held;
    protected float heldDamage;

    protected VoidBoss(EntityType<? extends VoidBoss> type, Level level, VoidBodyData.Body body, BossEvent.BossBarColor color) {
        super(type, level);
        this.body = body;
        this.xpReward = 50;
        this.noPhysics = true;
        this.angle = this.random.nextDouble() * Math.PI * 2.0;
        this.trail = new Trail(body);
        List<Part> ps = new ArrayList<>();
        List<Integer> segs = new ArrayList<>();
        float k = body.scale() / 16.0F * 0.9F;
        for (int i = 0; i < body.segments(); i++) {
            float[] b = body.segBox()[i];
            if (b[3] <= 0.0F || b[4] <= 0.0F) {
                continue;
            }
            ps.add(new Part(this, "seg" + i, ps.size(), (b[3] + b[5]) / 2.0F * k, b[4] * k));
            segs.add(i);
        }
        float[] h = body.headBox();
        ps.add(new Part(this, "head", ps.size(), (h[3] + h[5]) / 2.0F * k, h[4] * k));
        segs.add(-1);
        this.parts = ps.toArray(new Part[0]);
        this.partSeg = segs.stream().mapToInt(Integer::intValue).toArray();
        // part ids follow the parent id, as the Ender Dragon's do
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 200.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.FOLLOW_RANGE, 64.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    // ---- tuning ----

    public double n(String field, double fallback) {
        return DungeonData.boss(this.body.id(), field, fallback);
    }

    protected int seconds(String field, double fallback) {
        return Math.max(1, (int) Math.round(this.n(field, fallback) * 20.0));
    }

    protected boolean flag(String field, boolean fallback) {
        String s = DungeonData.bossString(dev.finisterrae.FinisTerrae.id(this.body.id()), field);
        return s == null ? fallback : "true".equals(s);
    }

    /** The main attack's damage field in the tuning table. */
    protected abstract String damageField();

    protected abstract double damageFallback();

    private void applyTuning() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        this.set(Attributes.MAX_HEALTH, this.n("max_health", 200.0));
        this.set(Attributes.ARMOR, this.n("armor", 10.0));
        this.set(Attributes.ATTACK_DAMAGE, this.n(this.damageField(), this.damageFallback()));
        this.setHealth(this.tuned ? ratio * this.getMaxHealth() : this.getMaxHealth());
        int organs = this.body.organSeg().length == 0 ? 0 : Mth.clamp((int) this.n("organs", this.body.organSeg().length), 0, this.body.organSeg().length);
        if (this.organHp.length != organs) {
            float[] hp = new float[organs];
            for (int i = 0; i < organs; i++) {
                hp[i] = i < this.organHp.length ? this.organHp[i] : (float) this.n("organ_health", 150.0);
            }
            this.organHp = hp;
            this.openUntil = new int[organs];
            this.organHurtAt = new int[organs];
            java.util.Arrays.fill(this.organHurtAt, -100);
        }
        this.tuned = true;
    }

    private void set(Attribute attribute, double value) {
        AttributeInstance a = this.getAttribute(attribute);
        if (a != null && a.getBaseValue() != value) {
            a.setBaseValue(value);
        }
    }

    // ---- synced state ----

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACTION, CRUISE);
        this.entityData.define(PHASE, 0);
        this.entityData.define(ORGANS, 0);
        this.entityData.define(SNAPS, 0);
        this.entityData.define(HEADING, new Vector3f());
    }

    public int action() {
        return this.entityData.get(ACTION);
    }

    protected void action(int a) {
        this.entityData.set(ACTION, a);
        this.t = 0;
    }

    public int phase() {
        return this.entityData.get(PHASE);
    }

    /** Bit i is set when organ i is broken. */
    public int brokenOrgans() {
        return this.entityData.get(ORGANS);
    }

    public int organCount() {
        return this.organHp.length;
    }

    public float organHealth(int i) {
        return this.organHp[i];
    }

    // ---- body parts ----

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
        return true;
    }

    @Override
    public PartEntity<?> @Nullable [] getParts() {
        return this.parts;
    }

    public Part[] parts() {
        return this.parts;
    }

    public Part head() {
        return this.parts[this.parts.length - 1];
    }

    /** With body sections, only the sections take hits, never the box of air around the body. */
    @Override
    public boolean isPickable() {
        return this.parts == null && super.isPickable();
    }

    /** Melee reach test as newer versions do it: the attack box must touch the target's box. */
    @Override
    public boolean isWithinMeleeAttackRange(net.minecraft.world.entity.LivingEntity target) {
        return this.getAttackBoundingBox().intersects(target.getBoundingBox());
    }

    protected AABB getAttackBoundingBox() {
        double horizontalExpansion = Math.sqrt(2.04F) - 0.6F;
        double h = horizontalExpansion + 0.6;
        return dev.finisterrae.port.Ent.attackBox(this).minmax(this.head().getBoundingBox().inflate(h, 0.5, h));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d = (this.body.segments() * 32.0 * this.body.scale() / 16.0 + 64.0) * getViewScale();
        return distance < d * d;
    }

    /** Moves every part to the centre of its segment, walking the model's chain with the renderer's bends. */
    public void placeParts() {
        Vector3f[] c = this.centres(this.tickCount, this.yBodyRot, this.rootPitch(), this.getX(), this.getY(), this.getZ());
        for (int p = 0; p < this.parts.length; p++) {
            if (c[p] != null) {
                set(this.parts[p], c[p]);
            }
        }
    }

    /**
     * Where each part's centre was {@code ticksAgo} ticks back, measured from the body's origin: the same walk as
     * {@link #placeParts()}, with the root heading and bends read from the trail at that time. Lets a check line the
     * hitboxes up with a client that draws the body a tick or two behind.
     */
    public Vector3f[] localCentresAt(int ticksAgo) {
        float time = this.tickCount - ticksAgo;
        return this.centres(time, this.trail.sample(this.trail.yaw, time), this.trail.sample(this.trail.pitch, time), 0.0, 0.0, 0.0);
    }

    /** Part centres, head last, for the trail at {@code time} with the given root heading and origin. */
    private Vector3f[] centres(float time, float rootYaw, float rootPitch, double x, double y, double z) {
        int n = this.body.segments();
        float[] yaw = new float[n], pitch = new float[n];
        this.trail.bends(time, yaw, pitch);
        float s = this.body.scale(), c = this.getBbHeight() / 2.0F;
        Matrix4f m = new Matrix4f()
            .translate((float) x, (float) y, (float) z)
            .rotateY((180.0F - rootYaw) * Mth.DEG_TO_RAD)
            .scale(-1.0F, -1.0F, 1.0F)
            .scale(s)
            .translate(0.0F, -c / s, 0.0F)
            .scale(1.0F / 16.0F)
            .rotateX(rootPitch * Mth.DEG_TO_RAD);
        float[] o0 = this.body.segOffset()[0];
        m.translate(o0[0], o0[1], o0[2]);
        Matrix4f seg0 = new Matrix4f(m);
        Vector3f[] out = new Vector3f[this.parts.length];
        int p = 0;
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                float[] o = this.body.segOffset()[i];
                m.translate(o[0], o[1], o[2]).rotateY(yaw[i] * Mth.DEG_TO_RAD).rotateX(pitch[i] * Mth.DEG_TO_RAD);
            }
            if (p < this.partSeg.length && this.partSeg[p] == i) {
                float[] b = this.body.segBox()[i];
                out[p++] = m.transformPosition(b[0], b[1], b[2], new Vector3f());
            }
        }
        float[] ho = this.body.headOffset(), hb = this.body.headBox();
        out[this.parts.length - 1] = seg0.translate(ho[0], ho[1], ho[2]).transformPosition(hb[0], hb[1], hb[2], new Vector3f());
        return out;
    }

    private static void set(Part part, Vector3f centre) {
        double y = centre.y - part.size.height / 2.0F;
        part.xo = part.getX();
        part.yo = part.getY();
        part.zo = part.getZ();
        part.xOld = part.xo;
        part.yOld = part.yo;
        part.zOld = part.zo;
        part.setPos(centre.x, y, centre.z);
    }

    public Vec3 headCentre() {
        return this.head().getBoundingBox().getCenter();
    }

    // ---- damage ----

    /** Damage to a body part: organs soak hits on their segment, open wounds take full damage, the rest is hull. */
    boolean hurtPart(ServerLevel level, Part part, DamageSource source, float damage) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        int seg = this.partSeg[part.index];
        if (seg < 0 && this.held != null) {
            this.heldDamage += damage;
        }
        float f = this.hullFactor(source);
        for (int o = 0; o < this.organHp.length; o++) {
            if (this.body.organSeg()[o] != seg) {
                continue;
            }
            if ((this.brokenOrgans() & (1 << o)) == 0) {
                if (this.tickCount - this.organHurtAt[o] < 10) {
                    return false;
                }
                this.organHurtAt[o] = this.tickCount;
                float absorbed = source.is(DamageTypeTags.BYPASSES_ARMOR) ? damage
                    : net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(damage,
                        (float) this.getArmorValue(), (float) this.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
                this.organHp[o] -= Math.max(0.5F, absorbed);
                if (this.organHp[o] <= 0.0F) {
                    this.breakOrgan(level, o);
                } else {
                    this.playHurtSound(source);
                }
                if (source.getEntity() instanceof LivingEntity attacker && this.getTarget() == null) {
                    this.setTarget(attacker);
                }
                return true;
            }
            if (this.tickCount < this.openUntil[o]) {
                f = 1.0F;
            }
        }
        this.partHit = true;
        try {
            return this.hurt(source, damage * f);
        } finally {
            this.partHit = false;
        }
    }

    /** Hull hits while any organ is whole and it is not enraged are cut to hull_damage_taken. */
    protected float hullFactor(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || this.organHp.length == 0 || this.phase() >= 2) {
            return 1.0F;
        }
        int all = (1 << this.organHp.length) - 1;
        return (this.brokenOrgans() & all) == all ? 1.0F : (float) this.n("hull_damage_taken", 0.25);
    }

    /** Breaks an organ: it goes dark, costs organ_break_damage of max health, and opens its segment for a while. */
    public void breakOrgan(ServerLevel level, int o) {
        this.entityData.set(ORGANS, this.brokenOrgans() | (1 << o));
        this.organHp[o] = 0.0F;
        this.openUntil[o] = this.tickCount + this.seconds("organ_open_seconds", 20.0);
        this.setHealth(Math.max(1.0F, this.getHealth() - (float) (this.n("organ_break_damage", 0.1) * this.getMaxHealth())));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), FTSounds.ev("entity.void_boss.shatter"), this.getSoundSource(), 4.0F, 1.0F);
        com.fundamentum.fx.Shake.around(level, this.position(), 40.0, 1.1F, 18);
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!this.partHit) {
            damage *= this.hullFactor(source);
        }
        if (source.getEntity() instanceof Player p && !p.isCreative() && !p.isSpectator() && this.getTarget() == null) {
            this.setTarget(p);
        }
        return super.hurt(source, damage);
    }

    // ---- life ----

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
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.trail.record(this, this.level().isClientSide());
        this.pitchO = this.pitchNow;
        this.pitchNow = this.rootPitch();
        this.placeParts();
    }

    private float pitchO, pitchNow;

    /** {@link #rootPitch()} eased between ticks, for drawing. */
    public float rootPitch(float partialTick) {
        return Mth.lerp(partialTick, this.pitchO, this.pitchNow);
    }

    /**
     * The body always faces the way the creature faces, on both sides. Vanilla turns the body lazily toward the head and
     * never after a snap with movement held, so the server's parts and the drawn body would point different ways.
     */
    @Override
    protected float tickHeadTurn(float yBodyRotT, float animStep) {
        float yaw = this.level().isClientSide() ? this.entityData.get(HEADING).x() : this.getYRot();
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        return animStep;
    }

    /** The root segment's pitch: the server's own, or on the client the server's heading rather than the eased one. */
    public float rootPitch() {
        return this.level().isClientSide() ? this.entityData.get(HEADING).y() : this.getXRot();
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (!this.tuned || this.tickCount % 200 == 0) {
            this.applyTuning();
        }
        if (this.home == null) {
            this.home = this.position();
        }
        LivingEntity target = this.getTarget();
        double range = this.n("range", 48.0);
        if (target != null && (!target.isAlive() || target.distanceToSqr(this) > Mth.square(range * 1.5)
            || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
            target = null;
        }
        if (target == null && this.tickCount % 20 == 0 && this.mayHunt(level)) {
            Player p = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), range,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator());
            if (p != null) {
                this.setTarget(p);
                target = p;
            }
        }
        int phase = this.phaseFor(this.getHealth() / Math.max(1.0F, this.getMaxHealth()));
        if (phase != this.phase()) {
            this.entityData.set(PHASE, phase);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), FTSounds.ev("entity.void_boss.curse"), this.getSoundSource(), 4.0F, 1.0F);
        }
        this.t++;
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        this.fight(level, target);
        if (this.held != null) {
            this.tickHold(level);
        }
        if (this.getY() < level.getMinBuildHeight() + 8) {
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

    /** False while something keeps it from picking a target (the Leviathan adrift without its lamp). */
    protected boolean mayHunt(ServerLevel level) {
        return true;
    }

    /** The fight phase for a health ratio: 0 opening, 1 after phase_at, 2 enraged (Leviathan only). */
    protected int phaseFor(float ratio) {
        return ratio <= this.n("phase_at", 0.5) ? 1 : 0;
    }

    protected abstract void fight(ServerLevel level, @Nullable LivingEntity target);

    protected void steer(Vec3 to, double speed, double ease) {
        Vec3 d = to.subtract(this.position());
        Vec3 want = d.lengthSqr() < 1.0E-4 ? Vec3.ZERO : d.normalize().scale(Math.min(speed, d.length() * 0.3));
        this.setDeltaMovement(this.getDeltaMovement().lerp(want, ease));
    }

    /** Circles home slowly when nothing is hunted. */
    protected void cruise(double radius, double speed) {
        this.angle += speed / Math.max(4.0, radius);
        Vec3 h = this.home == null ? this.position() : this.home;
        this.steer(h.add(Math.cos(this.angle) * radius, Math.sin(this.angle * 0.5) * 4.0, Math.sin(this.angle) * radius), speed, 0.05);
    }

    /** Whether the head's box (grown by {@code grow}) touches the target. */
    protected boolean headTouches(LivingEntity target, double grow) {
        return this.head().getBoundingBox().inflate(grow).intersects(target.getBoundingBox());
    }

    protected boolean strike(ServerLevel level, LivingEntity target, float damage, double knockback) {
        boolean hit = target.hurt(this.damageSources().mobAttack(this), damage);
        if (hit && knockback > 0.0) {
            Vec3 away = target.position().subtract(this.headCentre()).multiply(1.0, 0.0, 1.0);
            if (away.lengthSqr() > 1.0E-4) {
                dev.finisterrae.port.Ent.push(target, away.normalize().scale(knockback).add(0.0, 0.3, 0.0));
                target.hurtMarked = true;
            }
        }
        return hit;
    }

    /** Takes hold of a target with the jaws for {@code ticks}; damage to the head adds up and frees it at breakAt. */
    protected void grab(LivingEntity target, int ticks) {
        this.held = target;
        this.heldDamage = 0.0F;
        this.holdTicks = ticks;
        this.action(HOLD);
    }

    private int holdTicks;

    protected float holdDamagePerSecond() {
        return (float) this.n("grab_damage_per_second", 6.0);
    }

    protected float holdBreakDamage() {
        return (float) this.n("grab_break_damage", 30.0);
    }

    private void tickHold(ServerLevel level) {
        LivingEntity h = this.held;
        if (h == null) {
            return;
        }
        if (!h.isAlive() || this.holdTicks-- <= 0 || this.heldDamage >= this.holdBreakDamage() || this.action() != HOLD
            || h instanceof Player p && (p.isCreative() || p.isSpectator())) {
            this.held = null;
            if (this.action() == HOLD) {
                this.action(CRUISE);
            }
            this.cooldown = Math.max(this.cooldown, 40);
            return;
        }
        Vec3 c = this.headCentre();
        h.teleportTo(c.x, c.y - h.getBbHeight() / 2.0, c.z);
        h.setDeltaMovement(Vec3.ZERO);
        h.resetFallDistance();
        if (this.t % 20 == 0) {
            h.hurt(this.damageSources().mobAttack(this), this.holdDamagePerSecond());
        }
    }

    public @Nullable LivingEntity held() {
        return this.held;
    }

    public void home(Vec3 at) {
        this.home = at;
    }

    public @Nullable Vec3 home() {
        return this.home;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            long back = level.getGameTime() + (long) (this.n("respawn_minutes", 60.0) * 1200.0);
            RESPAWN.put(key(level, this.getType()), back);
        }
    }

    private static String key(ServerLevel level, EntityType<?> type) {
        return level.dimension().location() + "|" + BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    /** True while the respawn timer of this type in this dimension still runs. */
    public static boolean resting(ServerLevel level, EntityType<?> type) {
        Long back = RESPAWN.get(key(level, type));
        return back != null && level.getGameTime() < back;
    }

    /** True when another of this type is within {@code radius}. */
    public static boolean crowded(ServerLevel level, EntityType<?> type, Vec3 at, double radius) {
        return !level.getEntities(type, new AABB(at, at).inflate(radius), e -> e.isAlive()).isEmpty();
    }

    /** Natural spawns: in the End only, one time in spawn_odds, none while another is near or the respawn timer runs. */
    public static boolean canSpawnBase(EntityType<? extends VoidBoss> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        ServerLevel sl = s.getLevel();
        if (reason == MobSpawnType.NATURAL) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
            if (random.nextInt(Math.max(1, (int) DungeonData.boss(id, "spawn_odds", 20.0))) != 0) {
                return false;
            }
        }
        return !resting(sl, type) && !crowded(sl, type, Vec3.atCenterOf(pos), 128.0) && level.isEmptyBlock(pos);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        super.addAdditionalSaveData(ioTag);
        if (this.home != null) {
            out.putDouble("home_x", this.home.x);
            out.putDouble("home_y", this.home.y);
            out.putDouble("home_z", this.home.z);
        }
        out.putInt("organs_broken", this.brokenOrgans());
        for (int i = 0; i < this.organHp.length; i++) {
            out.putFloat("organ_" + i, this.organHp[i]);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        super.readAdditionalSaveData(ioTag);
        double y = in.getDoubleOr("home_y", Double.NaN);
        if (!Double.isNaN(y)) {
            this.home = new Vec3(in.getDoubleOr("home_x", this.getX()), y, in.getDoubleOr("home_z", this.getZ()));
        }
        this.entityData.set(ORGANS, in.getIntOr("organs_broken", 0));
        int n = this.body.organSeg().length;
        this.organHp = new float[n];
        this.openUntil = new int[n];
        this.organHurtAt = new int[n];
        java.util.Arrays.fill(this.organHurtAt, -100);
        for (int i = 0; i < n; i++) {
            this.organHp[i] = in.getFloatOr("organ_" + i, (float) this.n("organ_health", 150.0));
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
    protected float getSoundVolume() {
        return 3.0F;
    }

    /**
     * A per-tick history of the head's heading, yaw kept unwrapped so it never jumps at +-180. Each segment takes the
     * heading the head had when it was where that segment is now, so turns and climbs travel down the body.
     */
    public static final class Trail {
        private static final int HISTORY = 400;
        /** blocks in one tick; the fastest lunge covers under 3 */
        private static final double SNAP_DIST = 4.0;
        /** degrees in one tick; the steering turns at most 10 */
        private static final float SNAP_TURN = 20.0F;
        final float[] yaw = new float[HISTORY];
        final float[] pitch = new float[HISTORY];
        private final float[] segLen;
        int last = Integer.MIN_VALUE;
        private Vec3 pos;
        private int snaps;
        /** blocks per tick, smoothed */
        public float speed;

        Trail(VoidBodyData.Body body) {
            this.segLen = new float[body.segments()];
            for (int i = 0; i < this.segLen.length; i++) {
                float[] o = body.segOffset()[i];
                this.segLen[i] = (float) Math.sqrt(o[0] * o[0] + o[1] * o[1] + o[2] * o[2]) * body.scale() / 16.0F;
            }
        }

        /**
         * Adds this tick's heading. On the server a snap (a jump of more than {@link #SNAP_DIST} blocks or a turn of more
         * than {@link #SNAP_TURN} degrees in one tick) straightens the body and is counted in a synced value; the heading
         * itself is synced every tick. The client records the synced heading, not its own eased rotation, and straightens
         * when the count changes, so both sides keep the same history and bend the body the same way.
         */
        void record(VoidBoss e, boolean client) {
            int now = e.tickCount;
            Vec3 pos = e.position();
            float yawNow, pitchNow;
            boolean reset = this.last == Integer.MIN_VALUE || now < this.last || now - this.last > HISTORY;
            if (client) {
                org.joml.Vector3fc h = e.entityData.get(HEADING);
                yawNow = h.x();
                pitchNow = h.y();
                this.speed = h.z();
                int snaps = e.entityData.get(SNAPS);
                if (snaps != this.snaps) {
                    this.snaps = snaps;
                    reset = true;
                }
            } else {
                yawNow = e.getYRot();
                pitchNow = e.getXRot();
                if (!reset) {
                    float turn = Math.abs(Mth.wrapDegrees(yawNow - this.yaw[Math.floorMod(this.last, HISTORY)]));
                    if (pos.distanceTo(this.pos) > SNAP_DIST || turn > SNAP_TURN) {
                        reset = true;
                        e.entityData.set(SNAPS, e.entityData.get(SNAPS) + 1);
                    }
                }
                float moved = this.pos == null || reset ? 0.0F : (float) pos.distanceTo(this.pos);
                this.speed = reset ? 0.0F : this.speed + (moved - this.speed) * 0.2F;
                e.entityData.set(HEADING, new Vector3f(yawNow, pitchNow, this.speed));
            }
            this.pos = pos;
            if (reset) {
                for (int i = 0; i < HISTORY; i++) {
                    this.yaw[i] = yawNow;
                    this.pitch[i] = pitchNow;
                }
                this.last = now;
                return;
            }
            float prev = this.yaw[Math.floorMod(this.last, HISTORY)];
            float cur = prev + Mth.wrapDegrees(yawNow - prev);
            for (int k = this.last + 1; k <= now; k++) {
                this.yaw[Math.floorMod(k, HISTORY)] = cur;
                this.pitch[Math.floorMod(k, HISTORY)] = pitchNow;
            }
            this.last = now;
        }

        /** Each segment's yaw and pitch relative to the segment in front of it, in degrees, at time {@code now}. */
        public void bends(float now, float[] yawOut, float[] pitchOut) {
            if (this.last == Integer.MIN_VALUE) {
                return;
            }
            float at = now;
            float prevY = this.sample(this.yaw, now), prevP = this.sample(this.pitch, now);
            for (int i = 1; i < yawOut.length; i++) {
                at -= Mth.clamp(this.segLen[i] / Math.max(this.speed, 1.0E-3F), 1.0F, 30.0F);
                float y = this.sample(this.yaw, at), p = this.sample(this.pitch, at);
                yawOut[i] = Mth.clamp(y - prevY, -MAX_BEND, MAX_BEND);
                pitchOut[i] = Mth.clamp(p - prevP, -MAX_BEND, MAX_BEND);
                prevY = y;
                prevP = p;
            }
        }

        private float sample(float[] a, float t) {
            t = Mth.clamp(t, this.last - HISTORY + 2, this.last);
            int k = Mth.floor(t);
            float f = t - k;
            float lo = a[Math.floorMod(k, HISTORY)];
            float hi = a[Math.floorMod(Math.min(k + 1, this.last), HISTORY)];
            return lo + (hi - lo) * f;
        }
    }

    /** One section of the body. Damage goes to the boss through {@link #hurtPart}. */
    public static final class Part extends PartEntity<VoidBoss> {
        public final String name;
        public final int index;
        final EntityDimensions size;

        Part(VoidBoss parent, String name, int index, float w, float h) {
            super(parent);
            this.name = name;
            this.index = index;
            this.size = EntityDimensions.scalable(w, h);
            this.refreshDimensions();
        }

        @Override
        protected void defineSynchedData() {}

        @Override
        public void readAdditionalSaveData(CompoundTag ioTag) {}

        @Override
        public void addAdditionalSaveData(CompoundTag ioTag) {}

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public @Nullable ItemStack getPickResult() {
            return this.getParent().getPickResult();
        }

        @Override
        public boolean hurt(DamageSource source, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
            return !this.isInvulnerableTo(source) && this.getParent().hurtPart(level, this, source, damage);
        }

        @Override
        public boolean is(Entity other) {
            return this == other || this.getParent() == other;
        }

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return this.size;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }

    @Override
    public void playAttackSound() {
        dev.finisterrae.port.AttackSounds.make(this, FTSounds.mob(this, "attack"), this.getSoundVolume(), this.getVoicePitch());
    }
}
