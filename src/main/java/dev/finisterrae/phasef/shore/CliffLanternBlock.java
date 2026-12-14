package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Cliff Lanterns: a glowing vine that clings to the faces of the Lantern Cliffs, one block per face like glow lichen. */
public class CliffLanternBlock extends MultifaceBlock {
    public static final MapCodec<CliffLanternBlock> CODEC = simpleCodec(CliffLanternBlock::new);

    public CliffLanternBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends MultifaceBlock> codec() {
        return CODEC;
    }
}
