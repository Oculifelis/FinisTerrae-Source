package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The growing tip of a plant that hangs from the underside of a block and grows down into the void (Drift Roots). */
public class HangingHeadBlock extends GrowingPlantHeadBlock {
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(10.0, 4.0, 16.0);
    private final Supplier<? extends Block> body;
    private final MapCodec<HangingHeadBlock> codec;

    public HangingHeadBlock(BlockBehaviour.Properties properties, Supplier<? extends Block> body) {
        super(properties, Direction.DOWN, SHAPE, false, 0.06);
        this.body = body;
        this.codec = simpleCodec(p -> new HangingHeadBlock(p, body));
    }

    @Override
    protected MapCodec<? extends GrowingPlantHeadBlock> codec() {
        return codec;
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1 + random.nextInt(2);
    }

    @Override
    protected Block getBodyBlock() {
        return body.get();
    }

    /** The body block this tip leaves behind as it grows, for features that lay out whole strands. */
    public Block bodyBlock() {
        return body.get();
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }
}
