package dev.finisterrae.phasef.shore;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Never placed in a world: the client draws one of its five steps over a Tallow Thrift bulb, step 5 the reddest, so the
 * glow is a baked model and costs no more than one small block per nearby flower.
 */
public class TallowThriftGlowBlock extends Block {
    public static final int STEPS = 5;
    public static final IntegerProperty STEP = IntegerProperty.create("step", 1, STEPS);

    public TallowThriftGlowBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STEP, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STEP);
    }
}
