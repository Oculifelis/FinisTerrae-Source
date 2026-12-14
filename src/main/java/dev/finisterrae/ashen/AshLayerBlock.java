package dev.finisterrae.ashen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Loose ash lying in layers like snow. It never melts. */
public class AshLayerBlock extends SnowLayerBlock {
    public static final MapCodec<AshLayerBlock> CODEC = simpleCodec(AshLayerBlock::new);

    public AshLayerBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<SnowLayerBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return false;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
    }
}
