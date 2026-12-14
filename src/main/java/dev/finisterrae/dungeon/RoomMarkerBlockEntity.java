package dev.finisterrae.dungeon;



import net.minecraft.core.HolderLookup;import net.minecraft.nbt.CompoundTag;import com.google.gson.JsonObject;
import dev.finisterrae.registry.FTDungeon;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.world.phys.AABB;

/**
 * A room's hidden spawn marker. The first survival player within range wakes the room: each group in the room's
 * dungeon_spawners entry is topped up to its count. Once nobody has been in range for the refill time, the room
 * refills on the next visit. Creative and spectator players never wake a room.
 */
public class RoomMarkerBlockEntity extends BlockEntity implements MarkerBlock.TickingMarker {
    public ResourceLocation room = ResourceLocation.withDefaultNamespace("empty");
    /** true while the room's group is out; cleared when the room has stood empty for the refill time */
    public boolean spawned;
    /** game time a player was last in range */
    public long lastOccupied;

    public RoomMarkerBlockEntity(BlockPos pos, BlockState state) {
        super(FTDungeon.ROOM_MARKER_ENTITY.get(), pos, state);
    }

    @Override
    public void secondTick(ServerLevel level) {
        JsonObject data = DungeonData.SPAWNERS.raw(this.room);
        if (data == null) {
            return;
        }
        double range = DungeonData.num(data, "range", 16.0);
        long now = level.getGameTime();
        BlockPos o = this.worldPosition;
        boolean occupied = level.getNearestPlayer(o.getX() + 0.5, o.getY() + 0.5, o.getZ() + 0.5, range,
            e -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && Math.abs(e.getY() - o.getY()) <= 6.0) != null;
        if (occupied) {
            this.lastOccupied = now;
            if (!this.spawned && level.getDifficulty() != Difficulty.PEACEFUL) {
                this.spawned = true;
                fill(level, data, range);
            }
            this.setChanged();
        } else if (this.spawned && now - this.lastOccupied >= (long) (DungeonData.num(data, "refill_minutes", 20.0) * 1200.0)) {
            this.spawned = false;
            this.setChanged();
        }
    }

    /** Tops every group up to its count, counting what is still alive in and around the room. */
    private void fill(ServerLevel level, JsonObject data, double range) {
        AABB box = new AABB(this.worldPosition).inflate(range + 8.0);
        for (DungeonData.Group g : DungeonData.groups(data)) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(g.entity()).orElse(null);
            if (type == null) {
                continue;
            }
            List<Entity> alive = level.getEntitiesOfClass(Entity.class, box, e -> e.getType() == type && e.isAlive());
            Spawning.summon(level, type, g.count() - alive.size(), this.worldPosition, (int) DungeonData.num(data, "spread", 4.0), null);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueInput in = new ValueInput(ioTag, ioRegs);
        super.loadAdditional(ioTag, ioRegs);
        in.getString("room").map(ResourceLocation::tryParse).ifPresent(id -> this.room = id);
        this.spawned = in.getBooleanOr("spawned", false);
        this.lastOccupied = in.getLongOr("last_occupied", 0L);
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueOutput out = new ValueOutput(ioTag, ioRegs);
        super.saveAdditional(ioTag, ioRegs);
        out.putString("room", this.room.toString());
        out.putBoolean("spawned", this.spawned);
        out.putLong("last_occupied", this.lastOccupied);
    }
}
