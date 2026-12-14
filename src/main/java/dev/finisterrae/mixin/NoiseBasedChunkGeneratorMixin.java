package dev.finisterrae.mixin;

import dev.finisterrae.phasef.Antipodes;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lays the Antipodes slabs into End chunks right after the surface is built, before any feature runs. */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {
    @Inject(method = "buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/material/rule/MaterialRule;)V",
        at = @At("TAIL"))
    private void finisterrae$antipodes(ChunkAccess chunk, NoiseChunk noiseChunk, RandomState random, BiomeManager biomes, Set<Holder<Biome>> possibleBiomes,
            MaterialRule materialRule, CallbackInfo ci) {
        // Antipodes only turns on at server start when the End noise settings still use finisterrae:end_terrain.
        if (Antipodes.activeFor(((ChunkGenerator) (Object) this).getBiomeSource())) {
            Antipodes.fill(chunk);
        }
    }
}
