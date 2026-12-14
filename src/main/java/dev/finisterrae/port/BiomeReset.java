package dev.finisterrae.port;

import com.fundamentum.biome.FeaturesPerStepReset;
import com.fundamentum.biome.PossibleBiomesReset;
import dev.finisterrae.mixin.BiomeSourceInvoker;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;

/** Makes a biome source count its possible biomes again and the generator rebuild its per-step feature order. */
public final class BiomeReset {
    private BiomeReset() {}

    public static void refresh(BiomeSource source, ChunkGenerator generator) {
        BiomeSourceInvoker collect = (BiomeSourceInvoker) source;
        ((PossibleBiomesReset) source).fundamentum$resetPossibleBiomes(collect::finisterrae$collectPossibleBiomes);
        ((FeaturesPerStepReset) generator).fundamentum$refreshFeaturesPerStep();
    }
}
