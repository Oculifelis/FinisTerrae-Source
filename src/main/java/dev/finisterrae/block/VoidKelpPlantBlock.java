package dev.finisterrae.block;

import com.mojang.serialization.MapCodec;
import dev.finisterrae.registry.FTBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The stalk of void kelp, between the rim and the growing tip. */
public class VoidKelpPlantBlock extends GrowingPlantBodyBlock {
    public static final MapCodec<VoidKelpPlantBlock> CODEC = simpleCodec(VoidKelpPlantBlock::new);
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(12.0, 0.0, 16.0);

    public VoidKelpPlantBlock(BlockBehaviour.Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
    }

    @Override
    public MapCodec<VoidKelpPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return FTBlocks.VOID_KELP.get();
    }
}
