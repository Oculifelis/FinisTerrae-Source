package dev.finisterrae.phasef.wild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * A house-size giant clam on an island rim, its mouth to the void and its lower shell sunk into the ground. It is made shut;
 * ClamWatcher opens it at night once its chunk loads (the core block entity registers it). Needs open void within search blocks of the spot.
 */
public class GiantClamFeature extends Feature<GiantClamFeature.Config> {
    public record Config(BlockState shell, BlockState pearl, int minSize, int maxSize, int search) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("shell").forGetter(Config::shell),
            BlockState.CODEC.fieldOf("pearl").forGetter(Config::pearl),
            Codec.intRange(4, 6).fieldOf("min_size").forGetter(Config::minSize),
            Codec.intRange(4, 6).fieldOf("max_size").forGetter(Config::maxSize),
            Codec.intRange(4, 16).optionalFieldOf("search", 12).forGetter(Config::search)
        ).apply(i, Config::new));
    }

    public GiantClamFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        RandomSource random = ctx.random();
        BlockPos o = ctx.origin();
        if (!(c.pearl().getBlock() instanceof GiantPearlBlock)) {
            return false;
        }
        int size = c.minSize() + random.nextInt(Math.max(1, c.maxSize() - c.minSize() + 1));
        if (Rim.top(level, o.getX(), o.getZ()) <= level.getMinBuildHeight() + 8) {
            return false;
        }
        int found = Rim.nearestVoid(level, o.getX(), o.getZ(), 2, c.search());
        if (found < 0) {
            return false;
        }
        Direction facing = Direction.from2DDataValue(found & 3);
        int back = Math.max(0, (found >> 2) - (size - 2));
        int px = o.getX() + facing.getStepX() * back, pz = o.getZ() + facing.getStepZ() * back;
        int top = Rim.top(level, px, pz);
        if (top <= level.getMinBuildHeight() + 8) {
            return false;
        }
        BlockPos core = new BlockPos(px, top + 1, pz);
        List<BlockPos> bowl = ClamShape.bowl(size, facing);
        List<BlockPos> lid = ClamShape.lid(size, facing, false);
        List<BlockPos> openLid = ClamShape.lid(size, facing, true);
        List<BlockPos> mantle = ClamShape.mantle(size, facing);
        for (List<BlockPos> part : List.of(bowl, lid, openLid, mantle)) {
            for (BlockPos off : part) {
                if (!Rim.inReach(o.getX(), o.getZ(), core.getX() + off.getX(), core.getZ() + off.getZ())) {
                    return false;
                }
            }
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (BlockPos off : ClamShape.hollow(size, facing)) {
            m.setWithOffset(core, off);
            if (!level.getBlockState(m).isAir()) {
                level.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        for (BlockPos off : bowl) {
            level.setBlock(m.setWithOffset(core, off), c.shell(), 2);
        }
        for (BlockPos off : lid) {
            level.setBlock(m.setWithOffset(core, off), c.shell(), 2);
        }
        BlockState pearl = c.pearl().setValue(GiantPearlBlock.OPEN, false).setValue(GiantPearlBlock.CORE, false)
            .setValue(GiantPearlBlock.MOVING, false);
        for (BlockPos off : ClamShape.pearl(false)) {
            level.setBlock(m.setWithOffset(core, off), pearl, 2);
        }
        level.setBlock(core, pearl.setValue(GiantPearlBlock.CORE, true).setValue(GiantPearlBlock.FACING, facing)
            .setValue(GiantPearlBlock.SIZE, size), 2);
        return true;
    }
}
