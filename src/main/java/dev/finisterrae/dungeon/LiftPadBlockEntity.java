package dev.finisterrae.dungeon;

import dev.finisterrae.registry.FTDungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Holds the lift's landing spot: the floor block it sets the player on, as an offset from the pad. */
public class LiftPadBlockEntity extends BlockEntity {
    public Vec3i target = new Vec3i(0, 0, 0);

    public LiftPadBlockEntity(BlockPos pos, BlockState state) {
        super(FTDungeon.LIFT_PAD_ENTITY.get(), pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        this.target = new Vec3i(in.getIntOr("tx", 0), in.getIntOr("ty", 0), in.getIntOr("tz", 0));
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("tx", this.target.getX());
        out.putInt("ty", this.target.getY());
        out.putInt("tz", this.target.getZ());
    }
}
