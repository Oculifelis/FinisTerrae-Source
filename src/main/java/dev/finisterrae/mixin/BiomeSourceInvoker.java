package dev.finisterrae.mixin;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reaches a biome source's own biome list, so a reset can count it again with the mod's added biomes. */
@Mixin(BiomeSource.class)
public interface BiomeSourceInvoker {
    @Invoker("collectPossibleBiomes")
    Stream<Holder<Biome>> finisterrae$collectPossibleBiomes();
}
