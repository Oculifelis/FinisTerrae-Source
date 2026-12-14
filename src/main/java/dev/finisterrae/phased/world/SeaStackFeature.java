package dev.finisterrae.phased.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Tall needle sea stacks standing in the void just off an island rim, some joined to a twin by an arch (StackShape). The
 * stack goes at the chunk centre when that column is open void and land lies within search blocks; its base sits
 * base_offset blocks under the nearest land top. Blocks go only into air.
 */
public class SeaStackFeature extends Feature<SeaStackFeature.Config> {
    private static final int[][] DIRS = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
    private static final int REACH = 23;

    public record Config(BlockState chalk, BlockState flint, int minHeight, int maxHeight, int minRadius, int maxRadius,
                         int twinChance, int archChance, int seamSpacing, int leanEvery, int search, int baseOffset)
        implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("chalk").forGetter(Config::chalk),
            BlockState.CODEC.fieldOf("flint").forGetter(Config::flint),
            Codec.intRange(8, 80).fieldOf("min_height").forGetter(Config::minHeight),
            Codec.intRange(8, 80).fieldOf("max_height").forGetter(Config::maxHeight),
            Codec.intRange(2, 8).fieldOf("min_radius").forGetter(Config::minRadius),
            Codec.intRange(2, 8).fieldOf("max_radius").forGetter(Config::maxRadius),
            Codec.intRange(0, 100).fieldOf("twin_chance").forGetter(Config::twinChance),
            Codec.intRange(0, 100).fieldOf("arch_chance").forGetter(Config::archChance),
            Codec.intRange(2, 32).fieldOf("seam_spacing").forGetter(Config::seamSpacing),
            Codec.intRange(1, 64).fieldOf("lean_every").forGetter(Config::leanEvery),
            Codec.intRange(4, 24).fieldOf("search").forGetter(Config::search),
            Codec.intRange(0, 32).fieldOf("base_offset").forGetter(Config::baseOffset)
        ).apply(i, (a, b, c, d, e, f, g, h, k, l, m, n) -> new Config(a, b, c, d, e, f, g, h, k, l, m, n)));

        StackShape.Params params() {
            return new StackShape.Params(this.minHeight, Math.max(this.minHeight, this.maxHeight), this.minRadius,
                Math.max(this.minRadius, this.maxRadius), this.twinChance, this.archChance, this.seamSpacing, this.leanEvery);
        }
    }

    public SeaStackFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        int cx = ((ctx.origin().getX() >> 4) << 4) + 8, cz = ((ctx.origin().getZ() >> 4) << 4) + 8;
        int floor = level.getMinBuildHeight();
        if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz) > floor) {
            return false;
        }
        int land = -1;
        for (int d = 4; d <= c.search() && land < 0; d += 2) {
            for (int[] dir : DIRS) {
                int k = dir[0] != 0 && dir[1] != 0 ? d * 7 / 10 : d;
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dir[0] * k, cz + dir[1] * k);
                if (h > floor) {
                    land = Math.max(land, h);
                }
            }
        }
        if (land < 0) {
            return false;
        }
        int baseY = land - c.baseOffset();
        long seed = StackShape.mix(level.getSeed() ^ BlockPos.asLong(cx, 0, cz)) >>> 1;
        Map<BlockPos, Boolean> cells = StackShape.shape(seed, c.params());
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (Map.Entry<BlockPos, Boolean> e : cells.entrySet()) {
            BlockPos p = e.getKey();
            if (Math.abs(p.getX()) > REACH || Math.abs(p.getZ()) > REACH) {
                continue;
            }
            m.set(cx + p.getX(), baseY + p.getY(), cz + p.getZ());
            if (level.isOutsideBuildHeight(m.getY()) || !level.getBlockState(m).isAir()) {
                continue;
            }
            level.setBlock(m, e.getValue() ? c.flint() : c.chalk(), 2);
            placed++;
        }
        return placed > 0;
    }
}
