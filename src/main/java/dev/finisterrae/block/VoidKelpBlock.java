package dev.finisterrae.block;

import com.mojang.serialization.MapCodec;
import dev.finisterrae.registry.FTBlocks;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The growing tip of void kelp: hangs from the underside of an island rim and grows down into the void. */
public class VoidKelpBlock extends GrowingPlantHeadBlock {
    public static final MapCodec<VoidKelpBlock> CODEC = simpleCodec(VoidKelpBlock::new);
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(8.0, 4.0, 16.0);

    public VoidKelpBlock(BlockBehaviour.Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.08);
    }

    @Override
    public MapCodec<VoidKelpBlock> codec() {
        return CODEC;
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1 + random.nextInt(3);
    }

    @Override
    protected Block getBodyBlock() {
        return FTBlocks.VOID_KELP_PLANT.get();
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }
}
