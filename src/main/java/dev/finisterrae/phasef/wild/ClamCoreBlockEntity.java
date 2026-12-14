package dev.finisterrae.phasef.wild;

import dev.finisterrae.phasef.FTPhaseF;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;

/**
 * The giant clam's core. Holds when the clam last started to open or shut, so clients can draw the lid, mantle and pearl
 * moving, and tells ClamWatcher when the clam is loaded or unloaded.
 */
public class ClamCoreBlockEntity extends BlockEntity {
    /** Game time the last move began; Long.MIN_VALUE for never. */
    public long start = Long.MIN_VALUE;
    /** True when the last move was opening. */
    public boolean opening;

    public ClamCoreBlockEntity(BlockPos pos, BlockState state) {
        super(FTPhaseF.CLAM_CORE.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueInput in = new ValueInput(ioTag, ioRegs);
        super.loadAdditional(ioTag, ioRegs);
        this.start = in.getLongOr("start", Long.MIN_VALUE);
        this.opening = in.getBooleanOr("opening", false);
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag, HolderLookup.Provider ioRegs) {
        ValueOutput out = new ValueOutput(ioTag, ioRegs);
        super.saveAdditional(ioTag, ioRegs);
        out.putLong("start", this.start);
        out.putBoolean("opening", this.opening);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel server) {
            ClamWatcher.add(server, this.worldPosition);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (this.level instanceof ServerLevel server) {
            ClamWatcher.remove(server, this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel server) {
            ClamWatcher.remove(server, this.worldPosition);
        }
    }
}
