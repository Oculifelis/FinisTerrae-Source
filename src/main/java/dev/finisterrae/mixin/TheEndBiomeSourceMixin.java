package dev.finisterrae.mixin;

import dev.finisterrae.phasef.Antipodes;
import dev.finisterrae.world.EndSliced;
import dev.finisterrae.world.EndSlices;
import dev.finisterrae.world.terrain.TerrainC;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets Terrain C's continent regions (TerrainC) own their columns, End biome slices (EndSlices) take part of the outer End biomes' area, and the Antipodes slab tops their own biome. */
@Mixin(TheEndBiomeSource.class)
public abstract class TheEndBiomeSourceMixin implements EndSliced {
    @Shadow @Final private Holder<Biome> end;

    @Unique
    private volatile List<EndSlices.Slice> finisterrae$slices = List.of();

    @Override
    public void finisterrae$setSlices(List<EndSlices.Slice> slices) {
        this.finisterrae$slices = slices;
    }

    @Override
    public List<EndSlices.Slice> finisterrae$slices() {
        return this.finisterrae$slices;
    }

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void finisterrae$addSlices(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        List<EndSlices.Slice> slices = this.finisterrae$slices;
        if (slices != null && !slices.isEmpty()) {
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), slices.stream().map(EndSlices.Slice::biome)));
        }
        if (Antipodes.activeFor((TheEndBiomeSource) (Object) this)) {
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), Antipodes.topBiomes().stream()));
        }
        if (TerrainC.activeFor((TheEndBiomeSource) (Object) this)) {
            cir.setReturnValue(Stream.concat(cir.getReturnValue(), TerrainC.regionBiomes().stream()).distinct());
        }
    }

    /** The top of an Antipodes slab takes its slab's top biome, ahead of vanilla and the slices. */
    @Inject(method = "getNoiseBiome", at = @At("HEAD"), cancellable = true)
    private void finisterrae$antipodes(int quartX, int quartY, int quartZ, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (Antipodes.activeFor((TheEndBiomeSource) (Object) this)) {
            Holder<Biome> top = Antipodes.biomeAt(QuartPos.toBlock(quartX), QuartPos.toBlock(quartY), QuartPos.toBlock(quartZ));
            if (top != null) {
                cir.setReturnValue(top);
            }
        }
    }

    @Inject(method = "getNoiseBiome", at = @At("RETURN"), cancellable = true)
    private void finisterrae$slice(int quartX, int quartY, int quartZ, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        List<EndSlices.Slice> slices = this.finisterrae$slices;
        Holder<Biome> vanilla = cir.getReturnValue();
        if (vanilla == this.end) {
            return;
        }
        int blockX = QuartPos.toBlock(quartX);
        int blockZ = QuartPos.toBlock(quartZ);
        TerrainC.State terrain = TerrainC.state();
        if (terrain != null && terrain.source() == (Object) this) {
            Holder<Biome> region = TerrainC.biomeAt(blockX, blockZ);
            if (region != null) {
                cir.setReturnValue(region);
                return;
            }
            if (!terrain.slicesInSea()) {
                return;
            }
        }
        if (slices == null || slices.isEmpty()) {
            return;
        }
        int sampleX = (SectionPos.blockToSectionCoord(blockX) * 2 + 1) * 8;
        int sampleZ = (SectionPos.blockToSectionCoord(blockZ) * 2 + 1) * 8;
        double height = sampler.erosion().compute(new DensityFunction.SinglePointContext(sampleX, QuartPos.toBlock(quartY), sampleZ));
        Holder<Biome> sliced = EndSlices.apply(slices, vanilla, height, blockX, blockZ);
        if (sliced != vanilla) {
            cir.setReturnValue(sliced);
        }
    }
}
