package dev.finisterrae.entity;

import dev.finisterrae.registry.FTEntities;
import dev.finisterrae.registry.FTItems;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

/**
 * Mod-bus wiring for the mobs: attributes, spawn rules and spawn eggs. The biomes they spawn in are data
 * (data/finisterrae/neoforge/biome_modifier/), and so are their drops (loot_table/entities/).
 */
public final class FTMobs {
    private FTMobs() {}

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(FTEntities.VOID_SERPENT.get(), VoidSerpent.attributes().build());
        event.put(FTEntities.VEILWING.get(), Veilwing.attributes().build());
        event.put(FTEntities.SHULKER_GOLEM.get(), ShulkerGolem.attributes().build());
        event.put(FTEntities.VOID_LOUSE.get(), VoidLouse.attributes().build());
        event.put(FTEntities.SHORE_SKITTER.get(), ShoreSkitter.attributes().build());
        event.put(FTEntities.RIMHOOK.get(), Rimhook.attributes().build());
        event.put(FTEntities.RIFT_NARWHAL.get(), RiftNarwhal.attributes().build());
        event.put(FTEntities.VOID_FISH.get(), VoidFish.attributes().build());
        event.put(FTEntities.RUNE_WISP.get(), RuneWisp.attributes().build());
        event.put(FTEntities.VOIDSLATE_SENTINEL.get(), CitadelMob.attributes(CitadelMob.VOIDSLATE_SENTINEL).build());
        event.put(FTEntities.VOIDSLATE_BEAM_SENTINEL.get(), CitadelMob.attributes(CitadelMob.VOIDSLATE_BEAM_SENTINEL).build());
        event.put(FTEntities.CHAIN_WARDEN.get(), CitadelMob.attributes(CitadelMob.CHAIN_WARDEN).build());
        event.put(FTEntities.RELIQUARY_WARDEN.get(), CitadelMob.attributes(CitadelMob.RELIQUARY_WARDEN).build());
        event.put(FTEntities.HUSK_KNIGHT.get(), CitadelMob.attributes(CitadelMob.HUSK_KNIGHT).build());
        event.put(FTEntities.CHAINED_THRALL.get(), CitadelMob.attributes(CitadelMob.CHAINED_THRALL).build());
        event.put(FTEntities.GLOOMSHELL.get(), CitadelMob.attributes(CitadelMob.GLOOMSHELL).build());
        event.put(FTEntities.ORRERY.get(), CitadelMob.attributes(CitadelMob.ORRERY).build());
    }

    @SubscribeEvent
    public static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(FTEntities.VOID_SERPENT.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VoidSerpent::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.VEILWING.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Veilwing::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.VOID_LOUSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VoidLouse::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.SHORE_SKITTER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            ShoreSkitter::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.RIMHOOK.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Rimhook::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.RIFT_NARWHAL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            RiftNarwhal::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FTEntities.VOID_FISH.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VoidFish::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    public static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(FTItems.VOID_SERPENT_SPAWN_EGG.get());
            event.accept(FTItems.VEILWING_SPAWN_EGG.get());
            event.accept(FTItems.SHULKER_GOLEM_SPAWN_EGG.get());
            event.accept(FTItems.VOID_LOUSE_SPAWN_EGG.get());
            event.accept(FTItems.RIMHOOK_SPAWN_EGG.get());
            event.accept(FTItems.RIFT_NARWHAL_SPAWN_EGG.get());
            event.accept(FTItems.SHORE_SKITTER_SPAWN_EGG.get());
            event.accept(FTItems.RUNE_WISP_SPAWN_EGG.get());
            event.accept(FTItems.VOIDSLATE_SENTINEL_SPAWN_EGG.get());
            event.accept(FTItems.VOIDSLATE_BEAM_SENTINEL_SPAWN_EGG.get());
            event.accept(FTItems.CHAIN_WARDEN_SPAWN_EGG.get());
            event.accept(FTItems.RELIQUARY_WARDEN_SPAWN_EGG.get());
            event.accept(FTItems.HUSK_KNIGHT_SPAWN_EGG.get());
            event.accept(FTItems.CHAINED_THRALL_SPAWN_EGG.get());
            event.accept(FTItems.GLOOMSHELL_SPAWN_EGG.get());
            event.accept(FTItems.ORRERY_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            dev.finisterrae.registry.FTBlocks.TAB.forEach(i -> event.accept(i.get()));
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FTItems.VOID_ROD.get());
            event.accept(FTItems.KELP_TETHER.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(FTItems.DRIFTFIN.get());
            event.accept(FTItems.COOKED_DRIFTFIN.get());
            FTItems.FISH.values().forEach(i -> event.accept(i.get()));
            FTItems.FISH_BUCKETS.values().forEach(i -> event.accept(i.get()));
            event.accept(FTItems.MARROW_OIL.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(FTItems.SERPENTSCALE_BOOTS.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(FTItems.VOID_KELP.get());
            event.accept(FTItems.SERPENT_SCALE.get());
            event.accept(FTItems.RIMHOOK_FANG.get());
        }
    }
}
