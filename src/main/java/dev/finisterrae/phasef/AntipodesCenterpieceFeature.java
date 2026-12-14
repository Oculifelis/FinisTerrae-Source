package dev.finisterrae.phasef;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Grows the slab top's centrepiece (SlabTops) once per Antipodes slab, in the one chunk that holds the slab's centre.
 * Every other chunk of a slab top biome does nothing.
 */
public class AntipodesCenterpieceFeature extends Feature<NoneFeatureConfiguration> {
    public AntipodesCenterpieceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        BlockPos o = ctx.origin();
        Optional<Antipodes.Slab> slab = Antipodes.slabFor(o.getX(), o.getZ());
        if (slab.isEmpty() || !holdsCentre(slab.get(), o.getX(), o.getZ())) {
            return false;
        }
        return place(ctx.level(), ctx.chunkGenerator(), ctx.random(), slab.get());
    }

    /** Whether the chunk of this block holds the slab's centre. */
    public static boolean holdsCentre(Antipodes.Slab slab, int x, int z) {
        return x >> 4 == slab.centerX() >> 4 && z >> 4 == slab.centerZ() >> 4;
    }

    static boolean place(WorldGenLevel level, net.minecraft.world.level.chunk.ChunkGenerator generator,
                         net.minecraft.util.RandomSource random, Antipodes.Slab slab) {
        if (slab.top().isEmpty() || slab.top().get().centerpiece().isEmpty()) {
            return false;
        }
        Optional<net.minecraft.core.Holder.Reference<PlacedFeature>> feature = level.registryAccess()
            .lookupOrThrow(Registries.PLACED_FEATURE)
            .get(ResourceKey.create(Registries.PLACED_FEATURE, slab.top().get().centerpiece().get()));
        if (feature.isEmpty()) {
            return false;
        }
        Antipodes.Column c = Antipodes.column(slab, slab.centerX(), slab.centerZ());
        int y = c == null ? slab.topY() + 1 : c.top() + 1;
        return feature.get().value().place(level, generator, random, new BlockPos(slab.centerX(), y, slab.centerZ()));
    }
}
