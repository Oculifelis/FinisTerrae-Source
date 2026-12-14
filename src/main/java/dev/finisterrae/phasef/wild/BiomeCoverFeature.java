package dev.finisterrae.phasef.wild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Covers the ground of one biome: in every column of the chunk whose surface lies in that biome, the top depth blocks that
 * are in the replace list turn into top (the first) and under (the rest). Coverage below 1 leaves noise-shaped gaps of
 * about scale blocks; salt gives each cover its own gaps. Only surfaces from min_y to max_y are covered. A block with open air under it is never replaced, so falling covers never hang over the void.
 */
public class BiomeCoverFeature extends Feature<BiomeCoverFeature.Config> {
    public record Config(ResourceKey<Biome> biome, BlockState top, BlockState under, int depth, List<Block> replace,
                         float coverage, int scale, int minY, int maxY, long salt) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceKey.codec(Registries.BIOME).fieldOf("biome").forGetter(Config::biome),
            BlockState.CODEC.fieldOf("top").forGetter(Config::top),
            BlockState.CODEC.fieldOf("under").forGetter(Config::under),
            Codec.intRange(1, 8).fieldOf("depth").forGetter(Config::depth),
            BuiltInRegistries.BLOCK.byNameCodec().listOf().fieldOf("replace").forGetter(Config::replace),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("coverage", 1.0F).forGetter(Config::coverage),
            Codec.intRange(2, 256).optionalFieldOf("scale", 16).forGetter(Config::scale),
            Codec.INT.optionalFieldOf("min_y", Integer.MIN_VALUE).forGetter(Config::minY),
            Codec.INT.optionalFieldOf("max_y", Integer.MAX_VALUE).forGetter(Config::maxY),
            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(Config::salt)
        ).apply(i, Config::new));
    }

    public BiomeCoverFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        int x0 = (ctx.origin().getX() >> 4) << 4, z0 = (ctx.origin().getZ() >> 4) << 4;
        int floor = level.getMinBuildHeight();
        SimplexNoise noise = c.coverage() < 1.0F ? new SimplexNoise(new XoroshiroRandomSource(level.getSeed() ^ 0x5EB1A_C0FEL ^ c.salt() * 0x9E3779B97F4A7C15L)) : null;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = x0 + dx, z = z0 + dz;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (top <= floor || top < c.minY() || top > c.maxY()) {
                    continue;
                }
                if (noise != null && (noise.getValue(x / (double) c.scale(), z / (double) c.scale()) + 1.0) * 0.5 >= c.coverage()) {
                    continue;
                }
                m.set(x, top, z);
                if (!level.getBiome(m).is(c.biome())) {
                    continue;
                }
                for (int d = 0; d < c.depth(); d++) {
                    m.setY(top - d);
                    if (!c.replace().contains(level.getBlockState(m).getBlock())) {
                        break;
                    }
                    below.set(x, top - d - 1, z);
                    if (level.getBlockState(below).isAir()) {
                        break;
                    }
                    level.setBlock(m, d == 0 ? c.top() : c.under(), 2);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
