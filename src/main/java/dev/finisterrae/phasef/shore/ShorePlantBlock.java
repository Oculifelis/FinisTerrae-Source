package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A small shore plant that grows only on the blocks in its soil tag (Rim Barnacles, the knotted chorus plants). */
public class ShorePlantBlock extends VegetationBlock {
    private final TagKey<Block> soil;
    private final VoxelShape shape;
    private final MapCodec<ShorePlantBlock> codec;

    public ShorePlantBlock(BlockBehaviour.Properties properties, TagKey<Block> soil, VoxelShape shape) {
        super(properties);
        this.soil = soil;
        this.shape = shape;
        this.codec = simpleCodec(p -> new ShorePlantBlock(p, soil, shape));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return codec;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soil);
    }
}
