package dev.finisterrae.world.terrain;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * finisterrae:end_terrain. Wraps the vanilla End density ("argument") and lays Terrain C's continents over it: vanilla in
 * the void sea, the continent column on land, a blend across the coast. Worked out per block, so terrace steps and cliff
 * edges stay sharp. "scale" sets how far from the surface the land density reaches full strength, in blocks.
 * <pre>
 * {"type": "finisterrae:end_terrain", "argument": {vanilla End final density}, "scale": 6.0, "strength": 0.5}
 * </pre>
 */
public record EndTerrainDensity(DensityFunction argument, double scale, double strength) implements DensityFunction {
    public static final MapCodec<EndTerrainDensity> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument").forGetter(EndTerrainDensity::argument),
        Codec.DOUBLE.optionalFieldOf("scale", 6.0).forGetter(EndTerrainDensity::scale),
        Codec.DOUBLE.optionalFieldOf("strength", 0.5).forGetter(EndTerrainDensity::strength)
    ).apply(i, EndTerrainDensity::new));
    public static final KeyDispatchDataCodec<EndTerrainDensity> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    @Override
    public double compute(FunctionContext ctx) {
        TerrainField field = TerrainC.field();
        if (field == null) {
            return argument.compute(ctx);
        }
        TerrainField.Column c = ColumnCache.get(field, ctx.blockX(), ctx.blockZ());
        if (c.land <= 0) {
            return argument.compute(ctx);
        }
        double y = ctx.blockY();
        double land;
        if (c.hole) {
            land = -strength;
        } else {
            double d = Math.min(c.top - y, y - c.bot);
            d = Math.min(d, c.lam * 600.0);
            land = Math.max(-1.0, Math.min(1.0, d / scale)) * strength;
        }
        if (c.land >= 1) {
            return land;
        }
        return argument.compute(ctx) * (1 - c.land) + land * c.land;
    }

    @Override
    public void fillArray(double[] out, ContextProvider provider) {
        provider.fillAllDirectly(out, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new EndTerrainDensity(argument.mapAll(visitor), scale, strength));
    }

    @Override
    public double minValue() {
        return Math.min(-strength, argument.minValue());
    }

    @Override
    public double maxValue() {
        return Math.max(strength, argument.maxValue());
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
