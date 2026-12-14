package dev.finisterrae.phasef.shore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Marks a Tallow Thrift so the client can draw its bulb glow. Holds no data and never ticks. */
public class TallowThriftBlockEntity extends BlockEntity {
    public TallowThriftBlockEntity(BlockPos pos, BlockState state) {
        super(FTShore.TALLOW_THRIFT_BE.get(), pos, state);
    }
}
