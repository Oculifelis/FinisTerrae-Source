package dev.finisterrae.phasef;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BaseCoralPlantBlock;

/**
 * Marrow coral: a coral plant that never dies out of water. Unlike vanilla coral its default state is dry, so features and
 * commands that place the default state do not spill water; placing it by hand still waterlogs it in water.
 */
public class MarrowCoralBlock extends BaseCoralPlantBlock {
    public static final MapCodec<BaseCoralPlantBlock> CODEC = simpleCodec(MarrowCoralBlock::new);

    public MarrowCoralBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    public MapCodec<BaseCoralPlantBlock> codec() {
        return CODEC;
    }
}
