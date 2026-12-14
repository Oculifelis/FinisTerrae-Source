package dev.finisterrae.block;

import com.mojang.serialization.MapCodec;
import dev.finisterrae.registry.FTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Short pearlgrass: the pale grass of Pearlgrass Downs. Grows on pearlgrass turf, end stone and void sand. */
public class PearlgrassBlock extends BushBlock {
    public static final MapCodec<PearlgrassBlock> CODEC = simpleCodec(PearlgrassBlock::new);
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(12.0, 0.0, 13.0);

    public PearlgrassBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return endSoil(state) || super.mayPlaceOn(state, level, pos);
    }

    static boolean endSoil(BlockState state) {
        return state.is(FTBlocks.PEARLGRASS_BLOCK.get()) || state.is(Blocks.END_STONE) || state.is(FTBlocks.VOID_SAND.get());
    }
}
