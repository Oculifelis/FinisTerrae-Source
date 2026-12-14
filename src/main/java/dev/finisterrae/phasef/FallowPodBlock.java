package dev.finisterrae.phasef;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A fallow pod: the giant tree's glowing ochre seed case, drifting in the air past its branch tips. */
public class FallowPodBlock extends Block {
    public static final MapCodec<FallowPodBlock> CODEC = simpleCodec(FallowPodBlock::new);
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(12.0, 1.0, 15.0);

    public FallowPodBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
