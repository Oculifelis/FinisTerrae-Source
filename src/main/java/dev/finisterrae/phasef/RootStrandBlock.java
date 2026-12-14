package dev.finisterrae.phasef;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Prototype: one cell of a hanging root that tapers and wanders. FACING is the rock side. The root enters the top of
 * the cell at SLOT (x = 2, 6, 10 or 14 px seen facing the rock) and leaves the bottom DELTA - 2 slots (4 px each) to
 * the side, so a run of cells draws a root that drifts diagonally. SIZE is its thickness (3, 5, 8 or 11 px); TAPER
 * thins it one size by the bottom of the cell; TIP ends it in a point with fine hair roots below. BEND is the DELTA of
 * the cell above whose run ends at this cell's top point, so the model can close the elbow between the two runs; 5 means
 * no root above (the top of a root, a fork or a hair root).
 */
public class RootStrandBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty SLOT = IntegerProperty.create("slot", 0, 3);
    public static final IntegerProperty DELTA = IntegerProperty.create("delta", 0, 4);
    public static final IntegerProperty SIZE = IntegerProperty.create("size", 0, 3);
    public static final BooleanProperty TAPER = BooleanProperty.create("taper");
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    public static final IntegerProperty BEND = IntegerProperty.create("bend", 0, 5);
    public static final int NO_BEND = 5;
    public static final MapCodec<RootStrandBlock> CODEC = simpleCodec(RootStrandBlock::new);
    private static final Map<Direction, VoxelShape> SHAPES = dev.finisterrae.port.Shapes26.rotateHorizontal(Block.box(2, 0, 0, 14, 16, 5));

    public RootStrandBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SLOT, 1)
            .setValue(DELTA, 2).setValue(SIZE, 2).setValue(TAPER, false).setValue(TIP, false)
            .setValue(BEND, NO_BEND));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SLOT, DELTA, SIZE, TAPER, TIP, BEND);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction f = ctx.getClickedFace().getAxis().isHorizontal() ? ctx.getClickedFace().getOpposite()
            : ctx.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, f);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }
}
