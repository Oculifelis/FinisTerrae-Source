package dev.finisterrae.ashen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Repaints a whole chunk of the Ashen Strata: island tops become the body block, and rock within face_depth of an open
 * side or underside shows tilted bands taken in turn from the bands list. With top_bands the tops show the bands too, cut
 * by the ground into stripes. The tilt turns slowly across the world, so each
 * island leans its own way. Columns near the biome's edge fade through the edge block back to plain end stone. Loose ash
 * gathers in patches on the tops. Runs once per chunk from the chunk's corner (an empty placement list).
 */
public class StrataFeature extends Feature<StrataFeature.Config> {
    private static final int M = 3; // margin read around the chunk for open faces

    public record Config(HolderSet<Biome> biomes, HolderSet<Block> replace, BlockState body, BlockState edge,
                         List<BlockState> bands, float bandThickness, float dip, float wobble, int faceDepth,
                         BlockState ash, float ashCover, int minY, boolean topBands) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(Config::biomes),
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replace").forGetter(Config::replace),
            BlockState.CODEC.fieldOf("body").forGetter(Config::body),
            BlockState.CODEC.fieldOf("edge").forGetter(Config::edge),
            BlockState.CODEC.listOf().fieldOf("bands").forGetter(Config::bands),
            Codec.floatRange(0.5F, 8F).fieldOf("band_thickness").forGetter(Config::bandThickness),
            Codec.floatRange(0F, 1.5F).fieldOf("dip").forGetter(Config::dip),
            Codec.floatRange(0F, 6F).fieldOf("wobble").forGetter(Config::wobble),
            Codec.intRange(1, M).fieldOf("face_depth").forGetter(Config::faceDepth),
            BlockState.CODEC.fieldOf("ash").forGetter(Config::ash),
            Codec.floatRange(0F, 1F).fieldOf("ash_cover").forGetter(Config::ashCover),
            Codec.INT.fieldOf("min_y").forGetter(Config::minY),
            Codec.BOOL.optionalFieldOf("top_bands", false).forGetter(Config::topBands)
        ).apply(i, Config::new));
    }

    private static long noiseSeed = Long.MIN_VALUE;
    private static SimplexNoise noise;

    public StrataFeature(Codec<Config> codec) {
        super(codec);
    }

    private static synchronized SimplexNoise noise(long seed) {
        if (noise == null || noiseSeed != seed) {
            noise = new SimplexNoise(new LegacyRandomSource(seed ^ 0x5A7A7AL));
            noiseSeed = seed;
        }
        return noise;
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        if (c.bands().isEmpty()) {
            return false;
        }
        SimplexNoise n = noise(level.getSeed());
        int x0 = (ctx.origin().getX() >> 4) << 4, z0 = (ctx.origin().getZ() >> 4) << 4;
        int yLo = Math.max(c.minY(), level.getMinBuildHeight()), yHi = level.getMaxBuildHeight() - 1;
        int w = 16 + 2 * M, h = yHi - yLo + 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        // how much of each column belongs to the biome, sampled on a 4-block grid and feathered by noise
        float[] blend = new float[256];
        boolean any = false;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = x0 + lx, z = z0 + lz;
                int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, x, z);
                int sy = Math.max(top, 60);
                int hits = 0;
                for (int dx = -4; dx <= 4; dx += 4) {
                    for (int dz = -4; dz <= 4; dz += 4) {
                        if (in(level, c.biomes(), p.set(x + dx * 2, sy, z + dz * 2))) {
                            hits++;
                        }
                    }
                }
                float f = hits / 9F + (float) n.getValue(x * 0.11, z * 0.11) * 0.18F;
                blend[lx * 16 + lz] = f;
                any |= f > 0.4F;
            }
        }
        if (!any) {
            return false;
        }

        // solid map of the chunk plus a margin, so open faces can be found without asking the level per block
        int top = yLo;
        for (int lx = -M; lx < 16 + M; lx++) {
            for (int lz = -M; lz < 16 + M; lz++) {
                top = Math.max(top, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                    x0 + lx, z0 + lz));
            }
        }
        yHi = Math.min(yHi, top + 1);
        h = yHi - yLo + 1;
        if (h <= 1) {
            return false;
        }
        boolean[] solid = new boolean[w * w * h];
        for (int lx = 0; lx < w; lx++) {
            for (int lz = 0; lz < w; lz++) {
                for (int y = yLo; y <= yHi; y++) {
                    BlockState s = level.getBlockState(p.set(x0 + lx - M, y, z0 + lz - M));
                    solid[(lx * w + lz) * h + (y - yLo)] = !s.isAir() && s.getFluidState().isEmpty() && s.canOcclude();
                }
            }
        }

        // the tilt: a slowly turning direction across the world
        double ang = n.getValue(x0 / 512.0, z0 / 512.0) * Math.PI * 2;
        double dx = Math.cos(ang) * c.dip(), dz = Math.sin(ang) * c.dip();
        int nb = c.bands().size();
        int d = c.faceDepth();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                float f = blend[lx * 16 + lz];
                if (f <= 0.4F) {
                    continue;
                }
                boolean full = f > 0.72F;
                int x = x0 + lx, z = z0 + lz;
                double wob = n.getValue(x * 0.045, z * 0.045) * c.wobble();
                int ax = lx + M, az = lz + M;
                for (int y = yHi - 1; y >= yLo; y--) {
                    if (!solid[(ax * w + az) * h + (y - yLo)]) {
                        continue;
                    }
                    p.set(x, y, z);
                    BlockState here = level.getBlockState(p);
                    if (!here.is(c.replace())) {
                        continue;
                    }
                    boolean openAbove = y + 1 > yHi || !solid[(ax * w + az) * h + (y + 1 - yLo)];
                    int face = openFace(solid, w, h, ax, az, y - yLo, d);
                    BlockState put;
                    if (!full) {
                        if (!openAbove && face == 0) {
                            continue;
                        }
                        put = c.edge();
                    } else if (openAbove && !c.topBands()) {
                        put = c.body();
                    } else if (face > 0 || openAbove) {
                        double v = (y + dx * x + dz * z + wob) / c.bandThickness();
                        put = c.bands().get(Math.floorMod(Mth.floor(v), nb));
                    } else {
                        put = c.body();
                    }
                    level.setBlock(p, put, 2);
                    if (openAbove && full && c.ashCover() > 0 && y + 1 < level.getMaxBuildHeight() - 1) {
                        double a = n.getValue(x * 0.09 + 31.7, z * 0.09 - 12.3);
                        double t = 1 - 2 * c.ashCover();
                        if (a > t && level.getBlockState(p.set(x, y + 1, z)).isAir()) {
                            int layers = Mth.clamp(1 + (int) ((a - t) * 6), 1, 3);
                            BlockState ash = c.ash().hasProperty(SnowLayerBlock.LAYERS)
                                ? c.ash().setValue(SnowLayerBlock.LAYERS, layers) : c.ash();
                            level.setBlock(p, ash, 2);
                        }
                    }
                }
            }
        }
        return true;
    }

    private static boolean in(WorldGenLevel level, HolderSet<Biome> set, BlockPos pos) {
        Holder<Biome> b = level.getBiome(pos);
        return set.contains(b);
    }

    /** Distance (1..d) to the nearest open block sideways or below, or 0 when none is that close. */
    private static int openFace(boolean[] solid, int w, int h, int ax, int az, int yi, int d) {
        for (int k = 1; k <= d; k++) {
            if (!at(solid, w, h, ax + k, az, yi) || !at(solid, w, h, ax - k, az, yi) || !at(solid, w, h, ax, az + k, yi)
                || !at(solid, w, h, ax, az - k, yi) || !at(solid, w, h, ax, az, yi - k)) {
                return k;
            }
        }
        return 0;
    }

    private static boolean at(boolean[] solid, int w, int h, int ax, int az, int yi) {
        if (yi < 0) {
            return true;
        }
        if (yi >= h || ax < 0 || az < 0 || ax >= w || az >= w) {
            return yi < h;
        }
        return solid[(ax * w + az) * h + yi];
    }
}
