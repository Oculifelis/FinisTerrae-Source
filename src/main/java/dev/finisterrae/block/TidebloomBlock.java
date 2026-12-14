package dev.finisterrae.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tidebloom: a drooping End flower whose bell turns to face the nearest island edge. It looks again on random ticks. */
public class TidebloomBlock extends BushBlock {
    public static final MapCodec<TidebloomBlock> CODEC = simpleCodec(TidebloomBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(8.0, 0.0, 12.0);
    private static final int REACH = 16;
    private static final int DROP = 10;

    public TidebloomBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return PearlgrassBlock.endSoil(state) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction d = nearestEdge(context.getLevel(), context.getClickedPos());
        return defaultBlockState().setValue(FACING, d != null ? d : context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction d = nearestEdge(level, pos);
        if (d != null && d != state.getValue(FACING)) {
            level.setBlock(pos, state.setValue(FACING, d), Block.UPDATE_CLIENTS);
        }
    }

    /** The horizontal direction to the closest spot within reach where the ground drops away into the void, or null. */
    public static Direction nearestEdge(BlockGetter level, BlockPos pos) {
        Direction best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int i = 1; i <= REACH && i < bestDist; i++) {
                if (open(level, pos.relative(d, i))) {
                    best = d;
                    bestDist = i;
                    break;
                }
            }
        }
        return best;
    }

    private static boolean open(BlockGetter level, BlockPos column) {
        for (int y = 1; y >= -DROP; y--) {
            if (!level.getBlockState(column.above(y)).isAir()) {
                return false;
            }
        }
        return true;
    }
}
