package dev.finisterrae.dungeon;



import net.minecraft.core.HolderLookup;import net.minecraft.nbt.CompoundTag;import dev.finisterrae.registry.FTDungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;

/** Holds the lift's landing spot: the floor block it sets the player on, as an offset from the pad. */
public class LiftPadBlockEntity extends BlockEntity {
    public Vec3i target = new Vec3i(0, 0, 0);

    public LiftPadBlockEntity(BlockPos pos, BlockState state) {
        super(FTDungeon.LIFT_PAD_ENTITY.get(), pos, state);
    }

    @Override
    public void load(CompoundTag ioTag) {
        ValueInput in = new ValueInput(ioTag, this.level != null ? this.level.registryAccess() : null);
        super.load(ioTag);
        this.target = new Vec3i(in.getIntOr("tx", 0), in.getIntOr("ty", 0), in.getIntOr("tz", 0));
    }

    @Override
    protected void saveAdditional(CompoundTag ioTag) {
        ValueOutput out = new ValueOutput(ioTag, this.level != null ? this.level.registryAccess() : null);
        super.saveAdditional(ioTag);
        out.putInt("tx", this.target.getX());
        out.putInt("ty", this.target.getY());
        out.putInt("tz", this.target.getZ());
    }
}
