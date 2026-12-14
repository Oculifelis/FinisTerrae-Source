package dev.finisterrae.phasef.wild;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

/**
 * The giant clam's pearl. Lit while open, dark while shut. The core block of a clam made by world generation (core=true)
 * carries a ClamCoreBlockEntity; ClamWatcher swings every loaded clam open at dusk and shut at dawn (the End has no clock of
 * its own, so the overworld clock is read). While a clam is moving its core is drawn by the clam renderer instead of as a
 * block. A pearl placed by hand is a plain lit block with no clam.
 */
public class GiantPearlBlock extends Block implements EntityBlock {
    public static final MapCodec<GiantPearlBlock> CODEC = simpleCodec(GiantPearlBlock::new);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty CORE = BooleanProperty.create("core");
    public static final BooleanProperty MOVING = BooleanProperty.create("moving");
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty SIZE = IntegerProperty.create("size", 4, 6);
    /** Night on the overworld clock: from dusk (12500) to dawn (23500). */
    public static final long NIGHT_START = 12500L, NIGHT_END = 23500L;

    public GiantPearlBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, true).setValue(CORE, false).setValue(MOVING, false)
            .setValue(FACING, Direction.NORTH).setValue(SIZE, 4));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN, CORE, MOVING, FACING, SIZE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(MOVING) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(CORE) ? new ClamCoreBlockEntity(pos, state) : null;
    }

    /** The light a pearl gives: full while its clam is open and still, none otherwise. */
    public static int light(BlockState state) {
        return state.getValue(OPEN) && !state.getValue(MOVING) ? 15 : 0;
    }

    public static boolean isNight(Level level) {
        long t = Math.floorMod(dev.finisterrae.port.Port.overworldTime(level), 24000L);
        return t >= NIGHT_START && t < NIGHT_END;
    }
}
