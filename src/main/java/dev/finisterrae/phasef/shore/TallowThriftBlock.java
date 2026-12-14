package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Tallow Thrift: a Lantern Cliffs flower whose bulb turns redder as a player gets close. The block entity holds nothing and
 * never ticks; it only gives the client renderer a place to draw the bulb's glow, and only within a few blocks of the camera.
 */
public class TallowThriftBlock extends ShorePlantBlock implements EntityBlock {
    private final MapCodec<TallowThriftBlock> codec;

    public TallowThriftBlock(BlockBehaviour.Properties properties, TagKey<Block> soil, VoxelShape shape) {
        super(properties, soil, shape);
        this.codec = simpleCodec(p -> new TallowThriftBlock(p, soil, shape));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return codec;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TallowThriftBlockEntity(pos, state);
    }
}
