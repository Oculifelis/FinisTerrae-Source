package dev.finisterrae;

import dev.finisterrae.entity.FTMobs;
import dev.finisterrae.entity.Tuning;
import dev.finisterrae.edge.Gear;
import dev.finisterrae.edge.VoidCatches;
import dev.finisterrae.registry.FTBlocks;
import dev.finisterrae.registry.FTEntities;
import dev.finisterrae.registry.FTItems;
import dev.finisterrae.registry.FTStructures;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/** Finis Terrae: new creatures, places and dangers for the End. Every mob's numbers are datapack data (see Tuning). */
@Mod(FinisTerrae.MODID)
public final class FinisTerrae {
    public static final String MODID = "finisterrae";

    public FinisTerrae() {
        IEventBus modBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        dev.finisterrae.config.FTModules.init();
        dev.finisterrae.config.ModuleCondition.register();
        dev.finisterrae.client.sky.SkyConfig.init();
        dev.finisterrae.sound.FTSounds.SOUNDS.register(modBus);
        FTBlocks.BLOCKS.register(modBus);
        FTEntities.ENTITIES.register(modBus);
        dev.finisterrae.port.Armor.register(modBus);
        FTItems.ITEMS.register(modBus);
        FTStructures.TYPES.register(modBus);
        FTStructures.PIECES.register(modBus);
        FTStructures.PROCESSORS.register(modBus);
        dev.finisterrae.registry.FTDungeon.register(modBus);
        dev.finisterrae.gear.FTGear.register(modBus);
        dev.finisterrae.gear.FTRareGear.register(modBus);
        dev.finisterrae.gear.FTNewGear.register(modBus);
        dev.finisterrae.phased.FTPhaseD.register(modBus);
        dev.finisterrae.phasee.FTPhaseE.register(modBus);
        dev.finisterrae.phasef.FTPhaseF.register(modBus);
        dev.finisterrae.phasef.shore.FTShore.register(modBus);
        dev.finisterrae.phasef.landmark.FTLandmarks.register(modBus);
        dev.finisterrae.link.FTLink.register(modBus);
        dev.finisterrae.phaseg.FTPhaseG.register(modBus);
        dev.finisterrae.phaseh.FTPhaseH.register(modBus);
        dev.finisterrae.world.terrain.FTTerrain.register(modBus);
        dev.finisterrae.ashen.FTAshen.register(modBus);
        dev.finisterrae.ashen.mob.FTAshenMobs.register(modBus);
        modBus.register(FTMobs.class);
        modBus.addListener(FTBlocks::signBlocks);
        dev.finisterrae.port.AttackSounds.register();
        dev.finisterrae.port.DataMaps.register();
        dev.finisterrae.port.CompatPacks.register(modBus);
        Tuning.init();
        dev.finisterrae.sound.FTBossMusic.init();
        Gear.init();
        VoidCatches.init();
        dev.finisterrae.edge.VoidTransmutation.init();
        if (dev.finisterrae.config.FTModules.on(dev.finisterrae.config.FTModules.VOID_TRANSMUTATION)) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(dev.finisterrae.edge.VoidTransmutation.class);
        }
        if (dev.finisterrae.config.FTModules.on(dev.finisterrae.config.FTModules.VOID_DIVING)) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(dev.finisterrae.phasef.VoidDiving.class);
        }
        dev.finisterrae.world.EndSlices.init();
        dev.finisterrae.compat.FTViews.init();
        dev.finisterrae.dungeon.DungeonData.init();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(dev.finisterrae.dungeon.DungeonEvents.class);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
