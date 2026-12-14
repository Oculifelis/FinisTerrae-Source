package dev.finisterrae.phased.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Turns island rims into bone chalk cliffs with black flint seams. For every column of the chunk it finds the nearest
 * open void within edge_distance; the closer the edge, the deeper the chalk runs (up to depth blocks below the top).
 * Only blocks in the replace tag change, so turf stays on top. Seams are level bands every seam_spacing blocks, broken
 * here and there. Placed once per chunk.
 */
public class ChalkCliffFeature extends Feature<ChalkCliffFeature.Config> {
    private static final int[][] DIRS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    public record Config(BlockState chalk, BlockState flint, TagKey<Block> replace, int edgeDistance, int depth, int seamSpacing)
        implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("chalk").forGetter(Config::chalk),
            BlockState.CODEC.fieldOf("flint").forGetter(Config::flint),
            TagKey.codec(Registries.BLOCK).fieldOf("replace").forGetter(Config::replace),
            Codec.intRange(2, 16).fieldOf("edge_distance").forGetter(Config::edgeDistance),
            Codec.intRange(1, 96).fieldOf("depth").forGetter(Config::depth),
            Codec.intRange(2, 32).fieldOf("seam_spacing").forGetter(Config::seamSpacing)
        ).apply(i, Config::new));
    }

    public ChalkCliffFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        int x0 = (ctx.origin().getX() >> 4) << 4, z0 = (ctx.origin().getZ() >> 4) << 4;
        int floor = level.getMinBuildHeight();
        long seed = level.getSeed();
        boolean any = false;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = x0 + dx, z = z0 + dz;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (top <= floor) {
                    continue;
                }
                int edge = edgeDistance(level, x, z, c.edgeDistance(), floor);
                if (edge < 0) {
                    continue;
                }
                int depth = c.depth() * (c.edgeDistance() + 1 - edge) / (c.edgeDistance() + 1);
                for (int y = top; y > top - depth && y > floor; y--) {
                    m.set(x, y, z);
                    BlockState s = level.getBlockState(m);
                    if (!s.is(c.replace())) {
                        continue;
                    }
                    long hv = StackShape.hash3(seed, x, y, z);
                    boolean seam = Math.floorMod(y, c.seamSpacing()) == 0 && hv % 5 != 0
                        || Math.floorMod(y, c.seamSpacing()) == 1 && hv % 7 == 0;
                    level.setBlock(m, seam ? c.flint() : c.chalk(), 2);
                    any = true;
                }
            }
        }
        return any;
    }

    /** Distance (in steps of 2) to the nearest column with nothing in it, or -1 when none is within reach. */
    private static int edgeDistance(WorldGenLevel level, int x, int z, int reach, int floor) {
        for (int d = 2; d <= reach; d += 2) {
            for (int[] dir : DIRS) {
                int k = dir[0] != 0 && dir[1] != 0 ? d * 7 / 10 : d;
                if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x + dir[0] * k, z + dir[1] * k) <= floor) {
                    return d;
                }
            }
        }
        return -1;
    }
}
