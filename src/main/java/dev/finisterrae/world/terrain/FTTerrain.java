package dev.finisterrae.world.terrain;

import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraftforge.eventbus.api.IEventBus;
import dev.finisterrae.port.reg.DeferredHolder;
import dev.finisterrae.port.reg.DeferredRegister;

/** Registers the Terrain C density function type and its server start hook. */
public final class FTTerrain {
    public static final DeferredRegister<com.mojang.serialization.Codec<? extends DensityFunction>> DENSITY_TYPES =
        DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, FinisTerrae.MODID);
    public static final DeferredHolder<com.mojang.serialization.Codec<? extends DensityFunction>, com.mojang.serialization.Codec<EndTerrainDensity>> END_TERRAIN =
        DENSITY_TYPES.register("end_terrain", () -> EndTerrainDensity.MAP_CODEC.codec());

    private FTTerrain() {}

    public static void register(IEventBus modBus) {
        DENSITY_TYPES.register(modBus);
        TerrainC.init();
    }
}
