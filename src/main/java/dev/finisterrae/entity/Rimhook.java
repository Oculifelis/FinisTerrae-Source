package dev.finisterrae.entity;

import net.minecraft.world.entity.ai.attributes.Attribute;
import dev.finisterrae.sound.FTSounds;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvent;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Rimhook: a barnacle cone that clings upside down under island rims. It stays shut until a player comes near, opens,
 * and when one stands on solid ground within reach its tongue hooks them and holds them where they stand, biting now and
 * then. It only ever pins: it never pulls or throws anyone toward the void. Hitting it makes it let go and shut its
 * shell, which takes less damage. Feet items in the tag finisterrae:rimhook_proof cannot be grabbed. Numbers come from
 * data/finisterrae/finisterrae/mob_tuning/rimhook.json.
 */
public class Rimhook extends Monster implements dev.finisterrae.port.AttackSounds.Source {
    public static final String KEY = "rimhook";
    public static final TagKey<Item> PROOF = TagKey.create(Registries.ITEM, FinisTerrae.id("rimhook_proof"));
    public static final int CLOSED = 0, OPEN = 1, GRAB = 2;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Rimhook.class, EntityDataSerializers.INT);

    /** eased on both sides, 0..1, read by the renderer */
    private float open, openO, grab, grabO;
    /** server side */
    private Player held;
    private Vec3 anchor;
    private int holdLeft, cooldown, shutLeft;

    public Rimhook(EntityType<? extends Rimhook> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 18.0)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.FOLLOW_RANGE, 12.0);
    }

    private static double n(String field, double fallback) {
        return Tuning.get(KEY, field, fallback);
    }

    /** Natural spawns: in the End, in open air right under a solid ceiling, with a drop below (a rim, not a cave roof). */
    public static boolean canSpawn(EntityType<Rimhook> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!(level instanceof ServerLevelAccessor s) || s.getLevel().dimension() != Level.END) {
            return false;
        }
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.below()).isAir() || !level.getBlockState(pos.below(2)).isAir()) {
            return false;
        }
        BlockPos up = pos.above();
        return level.getBlockState(up).isFaceSturdy(level, up, Direction.DOWN) && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, CLOSED);
    }

    public int state() {
        return this.entityData.get(STATE);
    }

    public float open(float pt) {
        return Mth.lerp(pt, this.openO, this.open);
    }

    public float grab(float pt) {
        return Mth.lerp(pt, this.grabO, this.grab);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public void tick() {
        super.tick();
        this.openO = this.open;
        this.grabO = this.grab;
        int st = this.state();
        this.open = ease(this.open, st == CLOSED ? 0.0F : 1.0F, 0.15F);
        this.grab = ease(this.grab, st == GRAB ? 1.0F : 0.0F, 0.25F);
        if (!this.level().isClientSide()) {
            this.cling();
        }
    }

    private static float ease(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    /** Keeps its top against the block above; falls if that block is gone. */
    private void cling() {
        BlockPos ceil = BlockPos.containing(this.getX(), this.getY() + this.getBbHeight() + 0.25, this.getZ());
        boolean stuck = this.level().getBlockState(ceil).isFaceSturdy(this.level(), ceil, Direction.DOWN);
        this.setNoGravity(stuck);
        if (stuck) {
            double top = ceil.getY() - this.getBbHeight();
            this.setDeltaMovement(Vec3.ZERO);
            if (Math.abs(this.getY() - top) > 1.0E-3) {
                this.setPos(this.getX(), top, this.getZ());
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        ServerLevel level = (ServerLevel) this.level();
        super.customServerAiStep();
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        if (this.shutLeft > 0) {
            this.shutLeft--;
            this.setState(CLOSED);
            return;
        }
        if (this.held != null) {
            this.hold(level);
            return;
        }
        double reach = n("reach", 5.0);
        Player near = null;
        double best = Double.MAX_VALUE;
        for (Player p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative()) {
                continue;
            }
            double d = p.distanceToSqr(this);
            if (d < best) {
                best = d;
                near = p;
            }
        }
        double sense = reach + n("sense_extra", 4.0);
        if (near == null || best > sense * sense) {
            this.setState(CLOSED);
            return;
        }
        this.setState(OPEN);
        this.getLookControl().setLookAt(near);
        if (this.cooldown == 0 && best <= reach * reach && near.onGround() && this.hasLineOfSight(near)
            && !near.getItemBySlot(EquipmentSlot.FEET).is(PROOF)) {
            this.held = near;
            this.anchor = near.position();
            this.holdLeft = Tuning.ticks(KEY, "hold_ticks", 100);
            this.setState(GRAB);
        }
    }

    /** Pins the held player where the tongue caught them; bites every bite_ticks. */
    private void hold(ServerLevel level) {
        Player p = this.held;
        double reach = n("reach", 5.0) + 2.0;
        if (!p.isAlive() || p.level() != level || p.isSpectator() || p.isCreative() || this.holdLeft-- <= 0
            || p.distanceToSqr(this) > reach * reach || p.getItemBySlot(EquipmentSlot.FEET).is(PROOF)) {
            this.release();
            return;
        }
        this.setState(GRAB);
        Vec3 d = this.anchor.subtract(p.position());
        double pull = n("pull", 0.5);
        p.setDeltaMovement(d.x * pull, Math.min(p.getDeltaMovement().y, 0.0), d.z * pull);
        p.hurtMarked = true;
        int bite = Math.max(1, Tuning.ticks(KEY, "bite_ticks", 20));
        if (this.holdLeft % bite == 0) {
            p.hurt(this.damageSources().mobAttack(this), (float) n("bite_damage", 2.0));
        }
    }

    private void release() {
        this.held = null;
        this.anchor = null;
        this.cooldown = Tuning.ticks(KEY, "cooldown_ticks", 60);
        this.setState(OPEN);
    }

    private void setState(int s) {
        if (this.state() != s) {
            this.entityData.set(STATE, s);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
        if (this.state() == CLOSED) {
            amount *= (float) n("closed_damage_taken", 0.5);
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.isAlive()) {
            if (this.held != null) {
                this.release();
            }
            this.shutLeft = Tuning.ticks(KEY, "shut_ticks", 40);
            this.setState(CLOSED);
        }
        return hurt;
    }

    @Override
    public void remove(RemovalReason reason) {
        this.held = null;
        super.remove(reason);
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
