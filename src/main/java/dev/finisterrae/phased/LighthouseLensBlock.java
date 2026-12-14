package dev.finisterrae.phased;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The lighthouse lens. A lit wick nearby lights it; it goes dark with the wick. */
public class LighthouseLensBlock extends Block {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public LighthouseLensBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(LIT);
    }
}
