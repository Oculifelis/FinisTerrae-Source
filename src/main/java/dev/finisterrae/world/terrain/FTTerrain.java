package dev.finisterrae.world.terrain;

import com.mojang.serialization.MapCodec;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the Terrain C density function type and its server start hook. */
public final class FTTerrain {
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_TYPES =
        DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, FinisTerrae.MODID);
    public static final DeferredHolder<MapCodec<? extends DensityFunction>, MapCodec<EndTerrainDensity>> END_TERRAIN =
        DENSITY_TYPES.register("end_terrain", () -> EndTerrainDensity.MAP_CODEC);

    private FTTerrain() {}

    public static void register(IEventBus modBus) {
        DENSITY_TYPES.register(modBus);
        TerrainC.init();
    }
}
