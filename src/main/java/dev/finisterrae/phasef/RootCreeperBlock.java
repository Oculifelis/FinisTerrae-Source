package dev.finisterrae.phasef;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Fallow root lying against a rock face, the way roots run over an exposed cliff. FACING is the side the rock is on.
 * The root reaches up, down, left and right (seen facing the rock) toward any root of this kind on the same face, so
 * a run of them reads as one root that creeps down, wanders sideways and forks. Up also joins a wood block above (the
 * root knuckle over the rim).
 */
public class RootCreeperBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final MapCodec<RootCreeperBlock> CODEC = simpleCodec(RootCreeperBlock::new);
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.box(2, 0, 0, 14, 16, 5));

    public RootCreeperBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(UP, false)
            .setValue(DOWN, false).setValue(LEFT, false).setValue(RIGHT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, UP, DOWN, LEFT, RIGHT);
    }

    /** The side on the left of a root on a face whose rock is toward facing, seen from outside looking at the rock. */
    public static Direction left(Direction facing) {
        return facing.getCounterClockWise();
    }

    private static boolean joins(LevelReader level, BlockPos pos, Direction d, Direction facing) {
        BlockState n = level.getBlockState(pos.relative(d));
        return (n.getBlock() instanceof RootCreeperBlock && n.getValue(FACING) == facing)
            || (d == Direction.UP && n.getBlock() instanceof RotatedPillarBlock);
    }

    /** s with its arms set from the roots around pos. */
    public static BlockState connected(BlockState s, LevelReader level, BlockPos pos) {
        Direction f = s.getValue(FACING);
        return s.setValue(UP, joins(level, pos, Direction.UP, f)).setValue(DOWN, joins(level, pos, Direction.DOWN, f))
            .setValue(LEFT, joins(level, pos, left(f), f)).setValue(RIGHT, joins(level, pos, left(f).getOpposite(), f));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction f = ctx.getClickedFace().getAxis().isHorizontal() ? ctx.getClickedFace().getOpposite()
            : ctx.getHorizontalDirection();
        return connected(defaultBlockState().setValue(FACING, f), ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction d, BlockPos npos, BlockState neighbour, RandomSource random) {
        return connected(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }
}
