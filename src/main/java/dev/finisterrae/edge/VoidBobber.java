package dev.finisterrae.edge;


import net.minecraft.nbt.CompoundTag;import net.minecraft.sounds.SoundSource;
import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.registry.FTEntities;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Bobber of the Void Rod. Cast over the edge of an island it drops a few blocks under the rim and holds there on its
 * line instead of falling out of the world. Bites come from the void catch table; a serpent bite starts a tug of war.
 * Numbers come from finisterrae/gear/void_rod.json.
 */
public class VoidBobber extends Projectile {
    private static final EntityDataAccessor<Float> HOLD_Y = SynchedEntityData.defineId(VoidBobber.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> BITING = SynchedEntityData.defineId(VoidBobber.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SERPENT = SynchedEntityData.defineId(VoidBobber.class, EntityDataSerializers.BOOLEAN);
    private static final Map<UUID, VoidBobber> SERVER = new ConcurrentHashMap<>();
    private static final Map<UUID, VoidBobber> CLIENT = new ConcurrentHashMap<>();
    static final String ROD = "void_rod";

    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYRot, lerpXRot;
    private boolean holding;
    private boolean voidBelow;
    private int wait = -1;
    private int bite;
    private int tugTicks;
    private float tug;
    private VoidCatches.@Nullable Catch hooked;
    private int life;

    public VoidBobber(EntityType<? extends VoidBobber> type, Level level) {
        super(type, level);
    }

    public VoidBobber(Player player, Level level) {
        this(FTEntities.VOID_BOBBER.get(), level);
        setOwner(player);
        float xr = player.getXRot();
        float yr = player.getYRot();
        float yCos = Mth.cos(-yr * Mth.DEG_TO_RAD - Mth.PI);
        float ySin = Mth.sin(-yr * Mth.DEG_TO_RAD - Mth.PI);
        float xCos = -Mth.cos(-xr * Mth.DEG_TO_RAD);
        float xSin = Mth.sin(-xr * Mth.DEG_TO_RAD);
        moveTo(player.getX() - ySin * 0.3, player.getEyeY(), player.getZ() - yCos * 0.3, yr, xr);
        Vec3 v = new Vec3(-ySin, Mth.clamp(-(xSin / xCos), -5.0F, 5.0F), -yCos);
        double d = v.length();
        v = v.multiply(0.6 / d + random.triangle(0.5, 0.0103365), 0.6 / d + random.triangle(0.5, 0.0103365),
            0.6 / d + random.triangle(0.5, 0.0103365));
        setDeltaMovement(v);
        entityData.set(HOLD_Y, (float) (player.getY() - Gear.get(ROD, "hold_depth", 4)));
    }

    /** The bobber this player has out, on this side, or null. */
    public static @Nullable VoidBobber of(Player player) {
        VoidBobber b = (player.level().isClientSide() ? CLIENT : SERVER).get(player.getUUID());
        return b != null && !b.isRemoved() ? b : null;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpXRot = xRot;
        this.lerpSteps = 3;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(HOLD_Y, 0.0F);
        b.define(BITING, false);
        b.define(SERPENT, false);
    }

    public boolean biting() {
        return entityData.get(BITING);
    }

    public boolean serpent() {
        return entityData.get(SERPENT);
    }

    public @Nullable Player getPlayerOwner() {
        return getOwner() instanceof Player p ? p : null;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    @Override
    public void tick() {
        if (this.lerpSteps > 0) {
            this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
            this.lerpSteps--;
        }
        super.tick();
        Player owner = getPlayerOwner();
        if (owner == null || !level().isClientSide() && lost(owner)) {
            discard();
            return;
        }
        (level().isClientSide() ? CLIENT : SERVER).put(owner.getUUID(), this);
        if (tickCount % 10 == 1) {
            voidBelow = openVoidBelow();
        }
        float holdY = entityData.get(HOLD_Y);
        if (!holding && voidBelow && getY() < holdY) {
            holding = true;
        }
        if (holding) {
            float target = holdY + 0.12F * Mth.sin(tickCount * 0.12F) - (biting() ? 0.5F : 0.0F);
            Vec3 m = getDeltaMovement();
            setDeltaMovement(m.x * 0.7, (target - getY()) * 0.25, m.z * 0.7);
        } else {
            if (onGround()) {
                if (++life >= 1200) {
                    discard();
                    return;
                }
            } else {
                HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
                if (hit.getType() == HitResult.Type.BLOCK) {
                    onHit(hit);
                }
            }
            setDeltaMovement(getDeltaMovement().add(0.0, -0.03, 0.0));
        }
        move(MoverType.SELF, getDeltaMovement());
        updateRotation();
        if (!holding && (onGround() || horizontalCollision)) {
            setDeltaMovement(Vec3.ZERO);
        }
        setDeltaMovement(getDeltaMovement().scale(0.92));
        reapplyPosition();
        if (holding && level() instanceof ServerLevel sl) {
            fish(sl, owner);
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    private boolean lost(Player owner) {
        return !owner.isAlive() || owner.level() != level() || handWithRod(owner) == null || distanceToSqr(owner) > 1024.0;
    }

    static @Nullable InteractionHand handWithRod(Player p) {
        if (p.getMainHandItem().getItem() instanceof VoidRodItem) {
            return InteractionHand.MAIN_HAND;
        }
        return p.getOffhandItem().getItem() instanceof VoidRodItem ? InteractionHand.OFF_HAND : null;
    }

    /** Nothing solid between the bobber and the bottom of the world. */
    private boolean openVoidBelow() {
        BlockPos.MutableBlockPos p = blockPosition().mutable();
        for (int y = p.getY(); y >= level().getMinBuildHeight(); y--) {
            p.setY(y);
            BlockState s = level().getBlockState(p);
            if (!s.isAir() && !s.getCollisionShape(level(), p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void fish(ServerLevel level, Player owner) {
        if (biting()) {
            if (serpent()) {
                serpentTick(level, owner);
            } else if (--bite <= 0) {
                entityData.set(BITING, false);
                hooked = null;
                wait = -1;
            }
            return;
        }
        if (wait < 0) {
            int lo = Gear.ticks(ROD, "wait_min", 100);
            int hi = Gear.ticks(ROD, "wait_max", 400);
            InteractionHand rodHand = handWithRod(owner);
            ItemStack rodStack = rodHand != null ? owner.getItemInHand(rodHand) : ItemStack.EMPTY;
            int lure = enchLevel(level, rodStack, net.minecraft.world.item.enchantment.Enchantments.LURE);
            double speed = Math.max(0.25, 1.0 - lure * 0.2);
            int scaledLo = Math.max(20, (int) Math.round(lo * speed));
            int scaledHi = Math.max(scaledLo, (int) Math.round(hi * speed));
            wait = scaledLo + random.nextInt(Math.max(1, scaledHi - scaledLo + 1));
        }
        if (--wait > 0) {
            if (wait < 40 && random.nextInt(4) == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() - 0.4, getZ(), 2, 0.3, 0.2, 0.3, 0.01);
            }
            return;
        }
        hooked = VoidCatches.roll(random, level.getBiome(blockPosition()), getBlockX(), getY(), getBlockZ(), Gear.ticks(ROD, "tier", 1), owner,
            dev.finisterrae.port.Port.overworldTime(level));
        wait = -1;
        if (hooked == null) {
            return;
        }
        entityData.set(BITING, true);
        level.playSound(null, getX(), getY(), getZ(), FTSounds.ev("item.void_rod.bite"), SoundSource.NEUTRAL, hooked.serpent() ? 1.6F : 1.0F, 1.0F);
        entityData.set(SERPENT, hooked.serpent());
        bite = Gear.ticks(ROD, "bite_ticks", 30);
        tug = (float) Gear.get(ROD, "serpent_start", 0.5);
        tugTicks = 0;
        level.sendParticles(ParticleTypes.PORTAL, getX(), getY(), getZ(), hooked.serpent() ? 40 : 14, 0.3, 0.3, 0.3, 0.4);
    }

    private void serpentTick(ServerLevel level, Player owner) {
        tug -= (float) Gear.get(ROD, "serpent_drain", 0.006);
        if (tug <= 0 || ++tugTicks > Gear.ticks(ROD, "serpent_max_ticks", 200)) {
            InteractionHand hand = handWithRod(owner);
            if (hand != null) {
                owner.getItemInHand(hand).hurtAndBreak(Gear.ticks(ROD, "snap_damage", 5), owner, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
            }
            owner.displayClientMessage(Component.translatable("message.finisterrae.void_rod.snapped"), true);
            level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), FTSounds.ev("item.void_rod.snap"), SoundSource.NEUTRAL, 1.0F, 1.0F);
            discard();
            return;
        }
        Vec3 pull = new Vec3(getX() - owner.getX(), 0, getZ() - owner.getZ());
        if (pull.lengthSqr() > 1.0E-4) {
            double strength = Gear.get(ROD, "serpent_pull", 0.06) * (owner.isShiftKeyDown() ? 0.4 : 1.0);
            owner.push(pull.normalize().scale(strength));
            owner.hurtMarked = true;
        }
        if (tickCount % 3 == 0) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() - 0.3, getZ(), 3, 0.4, 0.2, 0.4, 0.05);
        }
        if (tickCount % 4 == 0) {
            owner.displayClientMessage(Component.translatable("message.finisterrae.void_rod.tug", bar(tug)), true);
        }
    }

    private static String bar(float f) {
        int n = Mth.clamp(Math.round(f * 20), 0, 20);
        return "|".repeat(n) + ".".repeat(20 - n);
    }

    /**
     * The angler used the rod while this bobber is out. Returns how much the rod is hurt; -1 means the line stays out
     * (a reel during a serpent fight).
     */
    public int use(ItemStack rod, Player owner) {
        if (!(level() instanceof ServerLevel level)) {
            return 0;
        }
        if (biting() && serpent() && hooked != null) {
            tug += (float) Gear.get(ROD, "serpent_reel", 0.08);
            if (tug < 1.0F) {
                owner.displayClientMessage(Component.translatable("message.finisterrae.void_rod.tug", bar(tug)), true);
                return -1;
            }
            owner.displayClientMessage(Component.translatable("message.finisterrae.void_rod.landed"), true);
            land(level, rod, owner, hooked);
            discard();
            return Gear.ticks(ROD, "serpent_damage", 3);
        }
        int dmg = onGround() ? 2 : 0;
        if (biting() && hooked != null) {
            land(level, rod, owner, hooked);
            dmg = 1;
        }
        discard();
        return dmg;
    }

    private static int enchLevel(ServerLevel level, ItemStack stack,
                                 net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key) {
        if (stack.isEmpty()) {
            return 0;
        }
        var reg = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var holder = reg.get(key).orElse(null);
        return holder == null ? 0 : stack.getEnchantmentLevel(holder);
    }

    private void land(ServerLevel level, ItemStack rod, Player owner, VoidCatches.Catch c) {
        level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), FTSounds.ev("item.void_rod.catch"), SoundSource.NEUTRAL, 1.0F, 1.0F);
        float luck = owner.getLuck() + enchLevel(level, rod, net.minecraft.world.item.enchantment.Enchantments.LUCK_OF_THE_SEA);
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, position())
            .withParameter(LootContextParams.TOOL, rod)
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .withParameter(LootContextParams.ATTACKING_ENTITY, owner)
            .withLuck(luck)
            .create(LootContextParamSets.FISHING);
        LootTable table = level.getServer().reloadableRegistries().getLootTable(c.lootTable());
        List<ItemStack> items = table.getRandomItems(params);
        for (ItemStack stack : items) {
            ItemEntity e = new ItemEntity(level, getX(), getY(), getZ(), stack);
            double xa = owner.getX() - getX();
            double ya = owner.getY() - getY();
            double za = owner.getZ() - getZ();
            e.setDeltaMovement(xa * 0.1, ya * 0.1 + Math.sqrt(Math.sqrt(xa * xa + ya * ya + za * za)) * 0.08, za * 0.1);
            level.addFreshEntity(e);
            level.addFreshEntity(new ExperienceOrb(level, owner.getX(), owner.getY() + 0.5, owner.getZ() + 0.5, random.nextInt(6) + 1));
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        forget();
        super.remove(reason);
    }

    @Override
    public void onClientRemoval() {
        forget();
    }

    private void forget() {
        Player owner = getPlayerOwner();
        if (owner != null) {
            (level().isClientSide() ? CLIENT : SERVER).remove(owner.getUUID(), this);
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag ioTag) {}

    @Override
    public void readAdditionalSaveData(CompoundTag ioTag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        Entity owner = getOwner();
        return new ClientboundAddEntityPacket(this, serverEntity, owner == null ? getId() : owner.getId());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (getPlayerOwner() == null) {
            discard();
        }
    }
}
