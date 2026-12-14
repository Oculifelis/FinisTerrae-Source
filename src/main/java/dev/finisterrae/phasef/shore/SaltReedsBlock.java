package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A two block tall shore plant on its own soil tag: salt reeds (Ashen Reach) and tall pearlgrass (Pearlgrass Downs). */
public class SaltReedsBlock extends DoublePlantBlock {
    private final TagKey<Block> soil;
    private final MapCodec<SaltReedsBlock> codec;

    public SaltReedsBlock(BlockBehaviour.Properties properties, TagKey<Block> soil) {
        super(properties);
        this.soil = soil;
        this.codec = simpleCodec(p -> new SaltReedsBlock(p, soil));
    }

    @Override
    public MapCodec<? extends DoublePlantBlock> codec() {
        return codec;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soil);
    }
}
