package dev.finisterrae.dungeon;



import net.minecraft.core.HolderLookup;import net.minecraft.nbt.CompoundTag;import dev.finisterrae.sound.FTSounds;
import com.google.gson.JsonObject;
import dev.finisterrae.registry.FTDungeon;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;

/**
 * Holds the seals set into one socket. Any socket of a door takes any seal the door still lacks, so a pack that asks
 * for more seals than there are sockets still works. Once every seal the door lists is set, each seal wall within the
 * door's radius turns to air for good.
 */
public class SealSocketBlockEntity extends BlockEntity {
    public ResourceLocation door = DungeonData.CITADEL_DOOR;
    public final List<ResourceLocation> seals = new ArrayList<>();

    public SealSocketBlockEntity(BlockPos pos, BlockState state) {
        super(FTDungeon.SEAL_SOCKET_ENTITY.get(), pos, state);
    }

    private JsonObject doorData() {
        return DungeonData.SEAL_DOORS.raw(this.door);
    }

    public int radius() {
        return (int) DungeonData.num(doorData(), "radius", 16.0);
    }

    /** Every socket of this door near this one, this one included. */
    public List<SealSocketBlockEntity> doorSockets() {
        List<SealSocketBlockEntity> out = new ArrayList<>();
        int r = radius();
        for (var be : DungeonBlocks.blockEntitiesAround(this.level, this.worldPosition, r)) {
            if (be instanceof SealSocketBlockEntity s && s.door.equals(this.door)) {
                out.add(s);
            }
        }
        return out;
    }

    public Set<ResourceLocation> setSeals() {
        Set<ResourceLocation> have = new HashSet<>();
        for (SealSocketBlockEntity s : doorSockets()) {
            have.addAll(s.seals);
        }
        return have;
    }

    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty() || this.level == null) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return DungeonData.ids(doorData(), "seals").contains(id) && !setSeals().contains(id);
    }

    /** Sets a seal in and opens the door when the set is complete. */
    public void insert(ServerLevel level, Item seal) {
        this.seals.add(BuiltInRegistries.ITEM.getKey(seal));
        level.setBlock(this.worldPosition, this.getBlockState().setValue(SealSocketBlock.FILLED, true), 3);
        this.setChanged();
        level.playSound(null, this.worldPosition, FTSounds.ev("block.seal_socket.fill"), SoundSource.BLOCKS, 1.0F, 1.0F);
        if (setSeals().containsAll(DungeonData.ids(doorData(), "seals"))) {
            open(level);
        }
    }

    /** Removes every seal wall within the door's radius. Returns how many blocks went. */
    public int open(ServerLevel level) {
        int r = radius();
        int removed = 0;
        BlockPos o = this.worldPosition;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, -r, -r), o.offset(r, r, r))) {
            if (level.getBlockState(p).is(FTDungeon.SEAL_WALL.get())) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                removed++;
            }
        }
        if (removed > 0) {
            level.playSound(null, o, FTSounds.ev("block.seal_socket.open"), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return removed;
    }

    @Override
    protected void loadAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueInput in = new ValueInput(ioTag, ioRegs);
        super.loadAdditional(ioTag, ioRegs);
        in.getString("door").map(ResourceLocation::tryParse).ifPresent(id -> this.door = id);
        this.seals.clear();
        in.getString("seals").ifPresent(s -> {
            for (String part : s.split(",")) {
                ResourceLocation id = part.isBlank() ? null : ResourceLocation.tryParse(part.trim());
                if (id != null) {
                    this.seals.add(id);
                }
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueOutput out = new ValueOutput(ioTag, ioRegs);
        super.saveAdditional(ioTag, ioRegs);
        out.putString("door", this.door.toString());
        out.putString("seals", String.join(",", this.seals.stream().map(ResourceLocation::toString).toList()));
    }
}
