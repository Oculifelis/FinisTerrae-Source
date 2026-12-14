package dev.finisterrae.phasef;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class HaloRingFeature extends Feature<HaloRingFeature.Config> {
    private static final int REACH = 23;

    public record Config(BlockState shard, BlockState tip, BlockState grass, int radius, int height, int shards,
                         int shardLength, int meadowRadius) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("shard").forGetter(Config::shard),
            BlockState.CODEC.fieldOf("tip").forGetter(Config::tip),
            BlockState.CODEC.fieldOf("grass").forGetter(Config::grass),
            Codec.intRange(4, REACH - 2).fieldOf("radius").forGetter(Config::radius),
            Codec.intRange(2, 48).fieldOf("height").forGetter(Config::height),
            Codec.intRange(3, 64).fieldOf("shards").forGetter(Config::shards),
            Codec.intRange(1, 12).fieldOf("shard_length").forGetter(Config::shardLength),
            Codec.intRange(0, REACH).fieldOf("meadow_radius").forGetter(Config::meadowRadius)
        ).apply(i, Config::new));
    }

    public HaloRingFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        RandomSource rand = ctx.random();
        int cx = ((ctx.origin().getX() >> 4) << 4) + 8, cz = ((ctx.origin().getZ() >> 4) << 4) + 8;
        int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        if (ground <= level.getMinBuildHeight()) {
            return false;
        }
        int placed = 0;

        // pale grass under the ring
        int m = c.meadowRadius();
        for (int dx = -m; dx <= m; dx++) {
            for (int dz = -m; dz <= m; dz++) {
                if (dx * dx + dz * dz > m * m + m) {
                    continue;
                }
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx + dx, cz + dz);
                BlockPos p = new BlockPos(cx + dx, h - 1, cz + dz);
                if (h > level.getMinBuildHeight() && level.getBlockState(p).is(Blocks.END_STONE)) {
                    level.setBlock(p, c.grass(), 2);
                    placed++;
                }
            }
        }

        // the ring: shards spaced evenly round a level circle, each a short upright crystal, thick in the middle
        int ringY = ground + c.height();
        double yaw0 = rand.nextDouble() * Math.PI * 2;
        int len = c.shardLength();
        for (int k = 0; k < c.shards(); k++) {
            double a = yaw0 + Math.PI * 2 * k / c.shards();
            int sx = (int) Math.floor(cx + 0.5 + Math.cos(a) * c.radius());
            int sz = (int) Math.floor(cz + 0.5 + Math.sin(a) * c.radius());
            int bottom = ringY - len / 2;
            for (int i = 0; i < len; i++) {
                BlockPos p = new BlockPos(sx, bottom + i, sz);
                placed += air(level, cx, cz, p, c.shard());
                if (len >= 4 && i >= len / 3 && i < len - len / 3) {
                    placed += air(level, cx, cz, p.east(), c.shard());
                    placed += air(level, cx, cz, p.west(), c.shard());
                    placed += air(level, cx, cz, p.north(), c.shard());
                    placed += air(level, cx, cz, p.south(), c.shard());
                }
            }
            placed += air(level, cx, cz, new BlockPos(sx, bottom + len, sz), c.tip());
            placed += air(level, cx, cz, new BlockPos(sx, bottom - 1, sz), c.tip());
        }
        return placed > 0;
    }

    private static int air(WorldGenLevel level, int cx, int cz, BlockPos p, BlockState s) {
        if (Math.abs(p.getX() - cx) > REACH || Math.abs(p.getZ() - cz) > REACH || level.isOutsideBuildHeight(p.getY())
            || !level.getBlockState(p).isAir()) {
            return 0;
        }
        level.setBlock(p, s, 2);
        return 1;
    }
}
