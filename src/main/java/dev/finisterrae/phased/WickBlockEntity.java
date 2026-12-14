package dev.finisterrae.phased;

import java.util.List;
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
 * Burn time left in the wick, in ticks. The beam is read from the LIT state; the colours of a lens from the
 * lighthouse_lenses table are synced to the client with the block entity.
 */
public class WickBlockEntity extends BlockEntity {
    /** One coloured band of the beam, counted in blocks. */
    public static final class Section {
        private final int color;
        private int height = 1;

        public Section(int color) {
            this.color = color;
        }

        void increaseHeight() {
            this.height++;
        }

        public int getColor() {
            return this.color;
        }

        public int getHeight() {
            return this.height;
        }
    }

    private int burn;
    private List<Section> beam = List.of();
    private boolean beamLit;
    /** Beam colours from the best lens near the wick; empty for the plain beam. */
    private int[] colors = new int[0];
    private int rangeBonus;

    public WickBlockEntity(BlockPos pos, BlockState state) {
        super(FTPhaseD.WICK_ENTITY.get(), pos, state);
    }

    public int burn() {
        return this.burn;
    }

    /** Extra guard range from the best lens near this wick. */
    public int rangeBonus() {
        return this.rangeBonus;
    }

    public int[] beamColors() {
        return this.colors.clone();
    }

    /** Sets the burn time directly (tests and commands). */
    public void setBurn(ServerLevel level, int ticks) {
        this.burn = Math.max(0, ticks);
        this.setChanged();
        this.setLit(level, this.burn > 0);
    }

    /** Adds one item's burn time, up to the cap. False when the wick is already full. */
    public boolean addFuel(ServerLevel level) {
        return this.addFuel(level, Lighthouses.burnTicks());
    }

    /** Adds this many ticks of burn time, up to the cap. False when the wick is already full. */
    public boolean addFuel(ServerLevel level, int ticks) {
        int max = Lighthouses.maxBurnTicks();
        if (this.burn >= max) {
            return false;
        }
        this.burn = Math.min(max, this.burn + ticks);
        this.setChanged();
        this.setLit(level, true);
        return true;
    }

    /** Burns one tick; every second keeps the lens state and the lit-wick list in step with the burn time. */
    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, WickBlockEntity wick) {
        if (wick.burn > 0) {
            wick.burn--;
            if (wick.burn % 200 == 0) {
                wick.setChanged();
            }
        }
        boolean out = wick.burn == 0 && state.getValue(LighthouseWickBlock.LIT);
        if (out || Math.floorMod(level.getGameTime() + pos.asLong(), 20L) == 0L) {
            wick.setLit(level, wick.burn > 0);
        }
    }

    private void setLit(ServerLevel level, boolean lit) {
        BlockState state = this.getBlockState();
        if (state.getValue(LighthouseWickBlock.LIT) != lit) {
            level.setBlock(this.worldPosition, state.setValue(LighthouseWickBlock.LIT, lit), 3);
            lightLenses(level, this.worldPosition, lit);
            this.readLenses(level);
        } else if (level.getGameTime() % 100L < 20L) {
            lightLenses(level, this.worldPosition, lit);
            this.readLenses(level);
        }
        Lighthouses.track(level, this.worldPosition, lit, Lighthouses.range() + this.rangeBonus);
    }

    /** Finds the lens near the wick with the biggest range bonus and takes its bonus and beam colours. */
    public void readLenses(ServerLevel level) {
        int r = Lighthouses.lensRadius();
        Lighthouses.Lens best = Lighthouses.Lens.NONE;
        for (BlockPos p : BlockPos.betweenClosed(this.worldPosition.offset(-r, -r, -r), this.worldPosition.offset(r, r, r))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof LighthouseLensBlock) {
                Lighthouses.Lens l = Lighthouses.lens(s);
                if (l.rangeBonus() > best.rangeBonus() || best.colors().length == 0 && l.colors().length > 0) {
                    best = l;
                }
            }
        }
        if (best.rangeBonus() != this.rangeBonus || !java.util.Arrays.equals(best.colors(), this.colors)) {
            this.rangeBonus = best.rangeBonus();
            this.colors = best.colors();
            this.beam = List.of();
            this.setChanged();
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    private static void lightLenses(ServerLevel level, BlockPos center, boolean lit) {
        int r = Lighthouses.lensRadius();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof LighthouseLensBlock && s.getValue(LighthouseLensBlock.LIT) != lit) {
                level.setBlock(p, s.setValue(LighthouseLensBlock.LIT, lit), 3);
            }
        }
    }

    /** Puts out the lenses around a removed wick that no other lit wick reaches. */
    static void darkenOrphanLenses(ServerLevel level, BlockPos center) {
        int r = Lighthouses.lensRadius();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof LighthouseLensBlock && s.getValue(LighthouseLensBlock.LIT) && !litWickNear(level, p, center, r)) {
                level.setBlock(p, s.setValue(LighthouseLensBlock.LIT, false), 3);
            }
        }
    }

    private static boolean litWickNear(ServerLevel level, BlockPos lens, BlockPos except, int r) {
        for (BlockPos p : BlockPos.betweenClosed(lens.offset(-r, -r, -r), lens.offset(r, r, r))) {
            if (!p.equals(except)) {
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof LighthouseWickBlock && s.getValue(LighthouseWickBlock.LIT)) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Section> getBeamSections() {
        boolean lit = this.getBlockState().getValue(LighthouseWickBlock.LIT);
        if (lit != this.beamLit || lit && this.beam.isEmpty()) {
            this.beamLit = lit;
            if (lit && this.level != null) {
                int h = Math.min(1024, this.level.getMaxBuildHeight() - 1 - this.worldPosition.getY());
                int[] cs = this.colors.length == 0 ? new int[] {Lighthouses.BEAM_COLOR} : this.colors;
                int band = Math.max(1, h / cs.length);
                List<Section> out = new java.util.ArrayList<>();
                for (int k = 0; k < cs.length; k++) {
                    Section s = new Section(cs[k]);
                    int len = k == cs.length - 1 ? h - band * k : band;
                    for (int i = 1; i < len; i++) {
                        s.increaseHeight();
                    }
                    out.add(s);
                }
                this.beam = List.copyOf(out);
            } else {
                this.beam = List.of();
            }
        }
        return this.beam;
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel sl) {
            Lighthouses.track(sl, this.worldPosition, false);
        }
        super.setRemoved();
    }

    @Override
    public void load(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level != null ? this.level.registryAccess() : null);
        super.load(ioTag);
        this.burn = in.getIntOr("Burn", 0);
        this.rangeBonus = in.getIntOr("LensBonus", 0);
        this.colors = in.getIntArray("BeamColors").orElse(new int[0]);
        this.beam = List.of();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level != null ? this.level.registryAccess() : null);
        super.saveAdditional(ioTag);
        out.putInt("Burn", this.burn);
        out.putInt("LensBonus", this.rangeBonus);
        out.putIntArray("BeamColors", this.colors);
    }

    /** The beam is drawn up to y 1024, so the render box reaches that high. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        BlockPos pos = this.getBlockPos();
        return new net.minecraft.world.phys.AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, 1024, pos.getZ() + 1.0);
    }
}
