package dev.finisterrae.dungeon;



import net.minecraft.core.HolderLookup;import net.minecraft.nbt.CompoundTag;import dev.finisterrae.registry.FTDungeon;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.AABB;

/**
 * A boss arena's hidden marker. The first survival player in range brings the boss in. After the boss dies the
 * arena stays empty until a player walks in at least respawn_minutes (boss_tuning) after the kill. A boss already
 * standing in the arena (the golem placed by the template) is adopted instead of doubled.
 */
public class BossMarkerBlockEntity extends BlockEntity implements MarkerBlock.TickingMarker {
    /** persistent-data key on a boss that holds its marker's position */
    /** killedAt while the boss lives or has not spawned yet. */
    public static final long ALIVE = Long.MIN_VALUE;
    public static final String HOME = "finisterrae:home";

    public ResourceLocation boss = ResourceLocation.withDefaultNamespace("empty");
    public boolean spawnedOnce;
    /** game time the boss was last killed; -1 while it lives or has never been killed */
    public long killedAt = ALIVE;
    private int missingSeconds;

    public BossMarkerBlockEntity(BlockPos pos, BlockState state) {
        super(FTDungeon.BOSS_MARKER_ENTITY.get(), pos, state);
    }

    public double range() {
        return DungeonData.boss(this.boss, "range", 28.0);
    }

    @Override
    public void secondTick(ServerLevel level) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(this.boss).orElse(null);
        if (type == null) {
            return;
        }
        BlockPos o = this.worldPosition;
        double range = range();
        if (level.getNearestPlayer(o.getX() + 0.5, o.getY() + 0.5, o.getZ() + 0.5, range,
            EntitySelector.NO_CREATIVE_OR_SPECTATOR) == null) {
            return;
        }
        List<Entity> alive = level.getEntitiesOfClass(Entity.class, new AABB(o).inflate(range + 48.0),
            e -> e.getType() == type && e.isAlive());
        if (!alive.isEmpty()) {
            this.missingSeconds = 0;
            for (Entity e : alive) {
                if (!e.getPersistentData().contains(HOME)) {
                    e.getPersistentData().putLong(HOME, o.asLong());
                }
            }
            if (!this.spawnedOnce || this.killedAt != ALIVE) {
                this.spawnedOnce = true;
                this.killedAt = ALIVE;
                this.setChanged();
            }
            return;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        // Recover from softlock if a boss fell into the void or died while this chunk was unloaded.
        if (this.spawnedOnce && this.killedAt == ALIVE) {
            if (++this.missingSeconds >= 10) {
                this.missingSeconds = 0;
                this.spawnedOnce = false;
                this.setChanged();
            } else {
                return;
            }
        }
        long wait = (long) (DungeonData.boss(this.boss, "respawn_minutes", 20.0) * 1200.0);
        if (!this.spawnedOnce || (this.killedAt != ALIVE && level.getGameTime() - this.killedAt >= wait)) {
            spawn(level, type);
        }
    }

    /** Brings the boss in at the marker and tags it with this arena. */
    public void spawn(ServerLevel level, EntityType<?> type) {
        long home = this.worldPosition.asLong();
        Spawning.summon(level, type, 1, this.worldPosition, 2, e -> e.getPersistentData().putLong(HOME, home));
        this.spawnedOnce = true;
        this.killedAt = ALIVE;
        this.setChanged();
    }

    /** Called when the boss tagged with this arena dies. */
    public void onBossDeath(ServerLevel level, LivingEntity boss) {
        this.spawnedOnce = true;
        this.killedAt = level.getGameTime();
        this.setChanged();
        double lift = DungeonData.boss(this.boss, "lift_radius", 0.0);
        if (lift > 0.0) {
            LiftPadBlock.activateAround(level, this.worldPosition, (int) lift);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueInput in = new ValueInput(ioTag, ioRegs);
        super.loadAdditional(ioTag, ioRegs);
        in.getString("boss").map(ResourceLocation::tryParse).ifPresent(id -> this.boss = id);
        this.spawnedOnce = in.getBooleanOr("spawned_once", false);
        this.killedAt = in.getLongOr("killed_at", ALIVE);
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueOutput out = new ValueOutput(ioTag, ioRegs);
        super.saveAdditional(ioTag, ioRegs);
        out.putString("boss", this.boss.toString());
        out.putBoolean("spawned_once", this.spawnedOnce);
        out.putLong("killed_at", this.killedAt);
    }
}
