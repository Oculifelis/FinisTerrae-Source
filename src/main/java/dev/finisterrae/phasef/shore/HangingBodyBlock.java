package dev.finisterrae.phasef.shore;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The stalk of a hanging plant, between the block it hangs from and its growing tip. */
public class HangingBodyBlock extends GrowingPlantBodyBlock {
    private static final VoxelShape SHAPE = dev.finisterrae.port.Shapes26.column(12.0, 0.0, 16.0);
    private final Supplier<? extends GrowingPlantHeadBlock> head;
    private final MapCodec<HangingBodyBlock> codec;

    public HangingBodyBlock(BlockBehaviour.Properties properties, Supplier<? extends GrowingPlantHeadBlock> head) {
        super(properties, Direction.DOWN, SHAPE, false);
        this.head = head;
        this.codec = simpleCodec(p -> new HangingBodyBlock(p, head));
    }

    @Override
    protected MapCodec<? extends GrowingPlantBodyBlock> codec() {
        return codec;
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return head.get();
    }
}
