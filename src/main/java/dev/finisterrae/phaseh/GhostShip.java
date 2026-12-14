package dev.finisterrae.phaseh;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.phasef.wild.GiantPearlBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * The ghost ship itself. It is never ridden while it moves: sailing in, leaving and sinking it is only drawn (every block
 * of the template as a moving block, like the giant clam's lid), and while docked it is real blocks placed into the air
 * beside a Drift Isle. The entity sits at the template origin and runs the fight: crew waves while any soul lantern burns,
 * the Pale Wraith Captain once all are out, the list as the captain weakens, leaving at dawn or when every player has gone,
 * the hold chest once the captain dies, and sinking after it is looted.
 */
public class GhostShip extends Entity {
    public static final int SAILING = 0, DOCKED = 1, LEAVING = 2, SINKING = 3;
    private static final String T = "ghost_ship";
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(GhostShip.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIST = SynchedEntityData.defineId(GhostShip.class, EntityDataSerializers.INT);
    /** quarter turns clockwise from +x that the bow faces */
    private static final EntityDataAccessor<Integer> HEADING = SynchedEntityData.defineId(GhostShip.class, EntityDataSerializers.INT);

    private BlockPos dock = BlockPos.ZERO;
    private int modeTicks;
    private int waveTimer;
    private int absentTicks;
    private int listTimer;
    private boolean captainSpawned;
    private boolean captainDead;
    /** The hold chest: placed once the captain falls, gone when the ship sinks. */
    private boolean holdPlaced;
    private BlockPos holdPos;
    private int holdTicks;
    public static final ResourceLocation HOLD_LOOT = FinisTerrae.id("chests/ghost_ship_hold");
    private boolean sawNight;
    /** client: tickCount when the mode last changed */
    public int clientModeStart;

    public GhostShip(EntityType<? extends GhostShip> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    /** A ship facing +x that sails in from 96 blocks astern and docks with its template origin at {@code dock}. */
    public static GhostShip sailTo(ServerLevel level, BlockPos dock) {
        return sailTo(level, new GhostShipArrivals.Dock(dock, 0));
    }

    /** A ship that sails in from 96 blocks astern and docks at {@code dock}, its bow turned to the dock's heading. */
    public static GhostShip sailTo(ServerLevel level, GhostShipArrivals.Dock dock) {
        GhostShip s = new GhostShip(FTPhaseH.GHOST_SHIP.get(), level);
        s.dock = dock.origin().immutable();
        s.entityData.set(HEADING, Math.floorMod(dock.heading(), 4));
        s.moveAlong(-Tuning.get(T, "sail_distance", 96.0), 0.0);
        level.addFreshEntity(s);
        return s;
    }

    /** Puts the entity {@code along} blocks bowward of the dock and {@code dy} above it. */
    private void moveAlong(double along, double dy) {
        Direction bow = this.bow();
        this.setPos(this.dock.getX() + bow.getStepX() * along, this.dock.getY() + dy, this.dock.getZ() + bow.getStepZ() * along);
    }

    public int heading() {
        return this.entityData.get(HEADING);
    }

    public Rotation rotation() {
        return GhostShipArrivals.rotation(this.heading());
    }

    /** The way the bow points. */
    public Direction bow() {
        return this.rotation().rotate(Direction.EAST);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(MODE, SAILING);
        this.entityData.define(LIST, 0);
        this.entityData.define(HEADING, 0);
    }

    public int mode() {
        return this.entityData.get(MODE);
    }

    /** blocks the bow has dropped (0 when level) */
    public int list() {
        return this.entityData.get(LIST);
    }

    public BlockPos dock() {
        return this.dock;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MODE.equals(key)) {
            this.clientModeStart = this.tickCount;
        }
    }

    private void setMode(int mode) {
        this.entityData.set(MODE, mode);
        this.modeTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.modeTicks++;
        int sail = Tuning.ticks(T, "sail_ticks", 400);
        double dist = Tuning.get(T, "sail_distance", 96.0);
        switch (this.mode()) {
            case SAILING -> {
                float t = Mth.clamp(this.modeTicks / (float) sail, 0.0F, 1.0F);
                float e = 1.0F - (1.0F - t) * (1.0F - t);
                this.moveAlong(-dist * (1.0F - e), 0.0);
                this.creak(level);
                if (t >= 1.0F) {
                    this.setPos(this.dock.getX(), this.dock.getY(), this.dock.getZ());
                    this.place(level, 0);
                    this.setMode(DOCKED);
                    level.playSound(null, this.blockPosition(), FTSounds.ev("entity.ghost_ship.dock"), SoundSource.HOSTILE, 2.0F, 1.0F);
                }
            }
            case DOCKED -> this.fight(level);
            case LEAVING -> {
                float t = this.modeTicks / (float) sail;
                this.moveAlong(dist * t * t, -4.0 * t);
                this.creak(level);
                if (t >= 1.0F) {
                    this.discard();
                }
            }
            case SINKING -> {
                if (this.modeTicks >= Tuning.ticks(T, "sink_ticks", 200)) {
                    MinecraftForge.EVENT_BUS.post(new GhostShipSunkEvent(level, this.dock));
                    this.discard();
                }
            }
            default -> this.discard();
        }
    }

    private void fight(ServerLevel level) {
        if (this.modeTicks % 20 != 0) {
            return;
        }
        AABB area = this.shipBox().inflate(Tuning.get(T, "player_range", 48.0));
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, area, p -> p.isAlive() && !p.isSpectator());
        this.absentTicks = players.isEmpty() ? this.absentTicks + 20 : 0;
        boolean night = GiantPearlBlock.isNight(level);
        this.sawNight |= night;
        if (!this.captainDead && (this.absentTicks >= Tuning.ticks(T, "absent_leave_ticks", 200) || (this.sawNight && !night))) {
            this.leave(level);
            return;
        }
        if (!this.captainSpawned) {
            if (this.litLanterns(level) > 0) {
                this.waves(level);
            } else {
                this.spawnCaptain(level);
            }
            return;
        }
        PaleWraithCaptain captain = this.captain(level);
        if (captain == null) {
            if (this.captainDead) {
                this.afterFight(level, players);
            } else {
                // unloaded or removed by a command: a new captain takes the deck
                this.spawnCaptain(level);
            }
            return;
        }
        float frac = captain.getHealth() / Math.max(1.0F, captain.getMaxHealth());
        int maxList = Tuning.ticks(T, "list_max_blocks", 3);
        if (frac <= Tuning.get(T, "low_health", 0.3) && this.list() < maxList) {
            this.listTimer += 20;
            if (this.list() == 0 || this.listTimer >= Tuning.ticks(T, "list_step_ticks", 200)) {
                this.listTimer = 0;
                this.relist(level, this.list() + 1);
            }
        }
        if (this.list() > 0) {
            double slide = Tuning.get(T, "list_slide", 0.04) * this.list();
            for (ServerPlayer p : players) {
                if (this.shipBox().contains(p.position())) {
                    p.push(slide * this.bow().getStepX(), 0.0, slide * this.bow().getStepZ());
                    p.hurtMarked = true;
                }
            }
        }
    }

    // ---- crew ----

    private void waves(ServerLevel level) {
        this.waveTimer += 20;
        if (this.waveTimer < Tuning.ticks(T, "wave_interval_ticks", 200)) {
            return;
        }
        this.waveTimer = 0;
        int alive = level.getEntitiesOfClass(ShipCrew.class, this.shipBox().inflate(16.0), ShipCrew::isAlive).size();
        int room = Tuning.ticks(T, "max_crew_alive", 12) - alive;
        int[] counts = {Tuning.ticks(T, "wave_deckhands", 3), Tuning.ticks(T, "wave_shades", 1), Tuning.ticks(T, "wave_wisps", 1)};
        List<EntityType<ShipCrew>> types = List.of(FTPhaseH.BONE_DECKHAND.get(), FTPhaseH.DECKHAND_SHADE.get(), FTPhaseH.LANTERN_WISP.get());
        for (int k = 0; k < 3; k++) {
            for (int n = 0; n < counts[k] && room > 0; n++, room--) {
                BlockPos cell = this.deckCell(level, null);
                if (cell == null) {
                    return;
                }
                ShipCrew c = types.get(k).create(level);
                if (c == null) {
                    continue;
                }
                c.moveTo(cell.getX() + 0.5, cell.getY() - 1.8, cell.getZ() + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
                c.rise();
                c.setPersistenceRequired();
                level.addFreshEntity(c);
                level.playSound(null, cell, FTSounds.ev("entity.ghost_ship.crew_rise"), SoundSource.HOSTILE, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
                level.sendParticles(ParticleTypes.SOUL, cell.getX() + 0.5, cell.getY() + 0.2, cell.getZ() + 0.5, 8, 0.3, 0.1, 0.3, 0.02);
            }
        }
    }

    private void spawnCaptain(ServerLevel level) {
        PaleWraithCaptain c = FTPhaseH.PALE_WRAITH_CAPTAIN.get().create(level);
        BlockPos cell = this.deckCell(level, null);
        if (c == null || cell == null) {
            return;
        }
        c.moveTo(cell.getX() + 0.5, cell.getY(), cell.getZ() + 0.5, 0.0F, 0.0F);
        c.setShip(this);
        c.setPersistenceRequired();
        level.addFreshEntity(c);
        this.captainSpawned = true;
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX(), c.getY() + 1.5, c.getZ(), 60, 0.6, 1.2, 0.6, 0.05);
        level.playSound(null, c.blockPosition(), FTSounds.ev("entity.ghost_ship.captain_rise"), SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    /**
     * Once the captain is down the hold chest appears on the keel floor and the ship stays docked. It sinks when the hold
     * is emptied and nobody is aboard, when every player has left, or after hold_ticks.
     */
    private void afterFight(ServerLevel level, List<ServerPlayer> players) {
        if (!this.holdPlaced) {
            this.holdPlaced = true;
            this.holdTicks = 0;
            this.placeHold(level);
            if (this.holdPos == null) {
                this.sink(level);
            }
            return;
        }
        this.holdTicks += 20;
        AABB aboardBox = this.shipBox().inflate(1.0, 3.0, 1.0);
        boolean aboard = players.stream().anyMatch(p -> aboardBox.contains(p.position()));
        if (this.absentTicks >= Tuning.ticks(T, "absent_leave_ticks", 200) || this.holdTicks >= Tuning.ticks(T, "hold_ticks", 6000)
            || (!aboard && this.holdTaken(level))) {
            this.sink(level);
        }
    }

    /** The hull groans now and then while the ship is under way. */
    private void creak(ServerLevel level) {
        if (this.modeTicks % 40 == 0) {
            level.playSound(null, this.blockPosition(), FTSounds.ev("entity.ghost_ship.creak"), SoundSource.HOSTILE, 2.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void placeHold(ServerLevel level) {
        ShipTemplate t = ShipTemplate.get();
        BlockPos w = t.hold == null ? null : this.world(t.hold);
        if (w == null || !level.isLoaded(w) || !level.getBlockState(w).isAir()) {
            w = this.deckCell(level, null);
        }
        if (w == null || !level.isLoaded(w)) {
            return;
        }
        Direction facing = this.rotation().rotate(Direction.NORTH);
        level.setBlock(w, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), Block.UPDATE_ALL);
        net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.setLootTable(level, this.random, w, HOLD_LOOT);
        this.holdPos = w;
        level.playSound(null, w, FTSounds.ev("entity.ghost_ship.hold_appear"), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.SOUL, w.getX() + 0.5, w.getY() + 0.8, w.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.02);
    }

    /** True once the hold has been opened and emptied, or the chest is gone. */
    private boolean holdTaken(ServerLevel level) {
        if (this.holdPos == null) {
            return true;
        }
        BlockEntity be = level.getBlockEntity(this.holdPos);
        if (!(be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c)) {
            return true;
        }
        return !c.saveWithoutMetadata().contains("LootTable") && c.isEmpty();
    }

    /** The hold chest's spot, or null before the captain falls. */
    public BlockPos holdPos() {
        return this.holdPos;
    }

    /** Takes the hold chest away with whatever is left in it, so nothing spills into the void. */
    private void removeHold(ServerLevel level) {
        if (this.holdPos == null) {
            return;
        }
        if (level.isLoaded(this.holdPos) && level.getBlockState(this.holdPos).getBlock() instanceof ChestBlock) {
            if (level.getBlockEntity(this.holdPos) instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c) {
                c.setLootTable(null, 0L);
                c.clearContent();
            }
            level.setBlock(this.holdPos, Blocks.AIR.defaultBlockState(), FLAGS);
        }
        this.holdPos = null;
    }

    /** Called by the captain as it dies. */
    void captainDied() {
        this.captainDead = true;
    }

    public PaleWraithCaptain captain(ServerLevel level) {
        List<PaleWraithCaptain> c = level.getEntitiesOfClass(PaleWraithCaptain.class, this.shipBox().inflate(48.0),
            e -> e.isAlive() && this.getUUID().equals(e.shipId()));
        return c.isEmpty() ? null : c.get(0);
    }

    /** A free deck cell in world space, the one nearest {@code near} when given, else a random one. */
    public BlockPos deckCell(ServerLevel level, Vec3 near) {
        ShipTemplate t = ShipTemplate.get();
        if (t.deck.isEmpty()) {
            return null;
        }
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 12; i++) {
            BlockPos off = t.deck.get(this.random.nextInt(t.deck.size()));
            BlockPos w = this.world(off);
            if (!level.getBlockState(w).isAir() || !level.getBlockState(w.above()).isAir()) {
                continue;
            }
            double d = near == null ? 0.0 : near.distanceToSqr(Vec3.atBottomCenterOf(w));
            if (d < bestD) {
                best = w;
                bestD = d;
                if (near == null) {
                    break;
                }
            }
        }
        return best;
    }

    /** World spots of the cannon ports on both sides of the deck. */
    public List<BlockPos> cannonPorts() {
        ShipTemplate t = ShipTemplate.get();
        java.util.ArrayList<BlockPos> out = new java.util.ArrayList<>();
        for (BlockPos p : t.portSide) {
            out.add(this.world(p));
        }
        for (BlockPos p : t.starboardSide) {
            out.add(this.world(p));
        }
        return out;
    }

    // ---- blocks ----

    /** World position of a template offset with the current list applied (the bow drops as it lists). */
    public BlockPos world(BlockPos off) {
        return this.world(off, this.list());
    }

    private BlockPos world(BlockPos off, int list) {
        ShipTemplate t = ShipTemplate.get();
        int len = Math.max(1, t.maxX - t.minX);
        int drop = list == 0 ? 0 : (int) Math.floor((off.getX() - t.minX) * (double) list / len);
        return this.dock.offset(new BlockPos(off.getX(), off.getY() - drop, off.getZ()).rotate(this.rotation()));
    }

    public int litLanterns(ServerLevel level) {
        ShipTemplate t = ShipTemplate.get();
        int lit = 0;
        for (int i : t.lanterns) {
            BlockState s = level.getBlockState(this.world(t.offsets.get(i)));
            if (s.getBlock() instanceof ShipSoulLanternBlock && s.getValue(ShipSoulLanternBlock.LIT)) {
                lit++;
            }
        }
        return lit;
    }

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** Places the ship into air only, with {@code lit} lanterns burning (the tuning count when lit is 0 on first docking). */
    private void place(ServerLevel level, int list) {
        ShipTemplate t = ShipTemplate.get();
        int lit = Math.min(t.lanterns.size(), Tuning.ticks(T, "lanterns", 6));
        for (int i = 0; i < t.size(); i++) {
            BlockPos w = this.world(t.offsets.get(i), list);
            if (level.isLoaded(w) && level.getBlockState(w).isAir()) {
                level.setBlock(w, t.placed(i, this.captainSpawned ? 0 : lit).rotate(this.rotation()), FLAGS);
            }
        }
    }

    /** Removes every ship block still standing where the ship put it. */
    private void remove(ServerLevel level, int list) {
        ShipTemplate t = ShipTemplate.get();
        for (int i = 0; i < t.size(); i++) {
            BlockPos w = this.world(t.offsets.get(i), list);
            BlockState now = level.getBlockState(w);
            BlockState was = t.states.get(i);
            if (now.getBlock() == was.getBlock() || now.getBlock() instanceof ShipSoulLanternBlock) {
                level.setBlock(w, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), FLAGS);
            }
        }
    }

    private void relist(ServerLevel level, int list) {
        this.remove(level, this.list());
        this.entityData.set(LIST, list);
        this.place(level, list);
        level.playSound(null, this.world(new BlockPos(ShipTemplate.get().maxX, 0, 0)), FTSounds.ev("entity.ghost_ship.list"), SoundSource.BLOCKS, 2.0F, 1.0F);
    }

    private void clearCrew(ServerLevel level) {
        for (ShipCrew c : level.getEntitiesOfClass(ShipCrew.class, this.shipBox().inflate(48.0), Entity::isAlive)) {
            c.discard();
        }
        PaleWraithCaptain cap = this.captain(level);
        if (cap != null) {
            cap.discard();
        }
    }

    /** Dawn came or every player left: the crew vanish and the ship sails off. A later ship starts fresh. */
    public void leave(ServerLevel level) {
        this.clearCrew(level);
        this.remove(level, this.list());
        this.entityData.set(LIST, 0);
        this.setMode(LEAVING);
    }

    private void sink(ServerLevel level) {
        this.removeHold(level);
        this.clearCrew(level);
        this.remove(level, this.list());
        this.setMode(SINKING);
        level.playSound(null, this.blockPosition(), FTSounds.ev("entity.ghost_ship.sink"), SoundSource.BLOCKS, 3.0F, 1.0F);
    }

    public AABB shipBox() {
        return this.box(Vec3.atLowerCornerOf(this.dock), 0.0);
    }

    /** The template's bounds turned to the heading, placed at {@code at}, with {@code below} extra blocks underneath. */
    private AABB box(Vec3 at, double below) {
        ShipTemplate t = ShipTemplate.get();
        BlockPos a = new BlockPos(t.minX, t.minY, t.minZ).rotate(this.rotation());
        BlockPos b = new BlockPos(t.maxX, t.maxY, t.maxZ).rotate(this.rotation());
        return new AABB(at.x + Math.min(a.getX(), b.getX()), at.y + t.minY - below, at.z + Math.min(a.getZ(), b.getZ()),
            at.x + Math.max(a.getX(), b.getX()) + 1, at.y + t.maxY + 1, at.z + Math.max(a.getZ(), b.getZ()) + 1);
    }

    /** Box around every block of the ship at the entity's current spot, for the renderer's culling. */
    public AABB renderBox() {
        return this.box(this.position(), 30.0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 256.0 * 256.0;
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
    protected void readAdditionalSaveData(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level().registryAccess());
        this.dock = new BlockPos(in.getIntOr("dock_x", 0), in.getIntOr("dock_y", 0), in.getIntOr("dock_z", 0));
        this.entityData.set(MODE, in.getIntOr("mode", SAILING));
        this.entityData.set(LIST, in.getIntOr("list", 0));
        this.entityData.set(HEADING, Math.floorMod(in.getIntOr("heading", 0), 4));
        this.modeTicks = in.getIntOr("mode_ticks", 0);
        this.waveTimer = in.getIntOr("wave_timer", 0);
        this.captainSpawned = in.getBooleanOr("captain_spawned", false);
        this.captainDead = in.getBooleanOr("captain_dead", false);
        this.sawNight = in.getBooleanOr("saw_night", false);
        this.holdPlaced = in.getBooleanOr("hold_placed", false);
        this.holdTicks = in.getIntOr("hold_ticks", 0);
        this.holdPos = in.getBooleanOr("has_hold", false)
            ? new BlockPos(in.getIntOr("hold_x", 0), in.getIntOr("hold_y", 0), in.getIntOr("hold_z", 0)) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level().registryAccess());
        out.putInt("dock_x", this.dock.getX());
        out.putInt("dock_y", this.dock.getY());
        out.putInt("dock_z", this.dock.getZ());
        out.putInt("mode", this.mode());
        out.putInt("list", this.list());
        out.putInt("heading", this.heading());
        out.putInt("mode_ticks", this.modeTicks);
        out.putInt("wave_timer", this.waveTimer);
        out.putBoolean("captain_spawned", this.captainSpawned);
        out.putBoolean("captain_dead", this.captainDead);
        out.putBoolean("saw_night", this.sawNight);
        out.putBoolean("hold_placed", this.holdPlaced);
        out.putInt("hold_ticks", this.holdTicks);
        out.putBoolean("has_hold", this.holdPos != null);
        if (this.holdPos != null) {
            out.putInt("hold_x", this.holdPos.getX());
            out.putInt("hold_y", this.holdPos.getY());
            out.putInt("hold_z", this.holdPos.getZ());
        }
    }
}
