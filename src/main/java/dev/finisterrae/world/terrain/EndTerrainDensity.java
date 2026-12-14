package dev.finisterrae.world.terrain;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * finisterrae:end_terrain. Wraps the vanilla End density ("argument") and lays Terrain C's continents over it: vanilla in
 * the void sea, the continent column on land, a blend across the coast. Worked out per block, so terrace steps and cliff
 * edges stay sharp. "scale" sets how far from the surface the land density reaches full strength, in blocks.
 * <pre>
 * {"type": "finisterrae:end_terrain", "argument": {vanilla End final density}, "scale": 6.0, "strength": 0.5}
 * </pre>
 */
public record EndTerrainDensity(DensityFunction argument, double scale, double strength) implements DensityFunction {
    public static final MapCodec<EndTerrainDensity> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        DensityFunction.CODEC.fieldOf("argument").forGetter(EndTerrainDensity::argument),
        Codec.DOUBLE.optionalFieldOf("scale", 6.0).forGetter(EndTerrainDensity::scale),
        Codec.DOUBLE.optionalFieldOf("strength", 0.5).forGetter(EndTerrainDensity::strength)
    ).apply(i, EndTerrainDensity::new));
    /** Kept for callers that registered the 26.2 name. */
    public static final MapCodec<EndTerrainDensity> MAP_CODEC = CODEC;

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        return new Sampler(argument.compileSampler(context), scale, strength);
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction a = rule.rewrite(argument);
        return a == argument ? this : new EndTerrainDensity(a, scale, strength);
    }

    @Override
    public Interval range() {
        Interval a = argument.range();
        return Interval.of(Math.min((float) -strength, a.min()), Math.max((float) strength, a.max()));
    }

    @Override
    public @DensityFunction.Axes int domainAxes() {
        return ALL_AXES;
    }

    @Override
    public MapCodec<EndTerrainDensity> codec() {
        return CODEC;
    }

    record Sampler(DensitySampler argument, double scale, double strength) implements DensitySampler {
        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            TerrainField field = TerrainC.field();
            if (field == null) {
                return argument.sampleValue(context, blockX, blockY, blockZ);
            }
            TerrainField.Column c = ColumnCache.get(field, blockX, blockZ);
            if (c.land <= 0) {
                return argument.sampleValue(context, blockX, blockY, blockZ);
            }
            double y = blockY;
            double land;
            if (c.hole) {
                land = -strength;
            } else {
                double d = Math.min(c.top - y, y - c.bot);
                d = Math.min(d, c.lam * 600.0);
                land = Math.max(-1.0, Math.min(1.0, d / scale)) * strength;
            }
            if (c.land >= 1) {
                return (float) land;
            }
            return (float) (argument.sampleValue(context, blockX, blockY, blockZ) * (1 - c.land) + land * c.land);
        }
    }
}
