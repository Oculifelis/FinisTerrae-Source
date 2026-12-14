package dev.finisterrae.ashen.mob;

import dev.finisterrae.FinisTerrae;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The ashen biome mobs: ash moth, ledge lurker and ash grazer (Ashen Strata), crater toad, ash heron and ember beetle
 * (Ember Craters), with their
 * spawn eggs and drops. Where they spawn is data (biome modifiers on the tags finisterrae:spawns_&lt;mob&gt;), stats and
 * behaviour numbers are in mob_tuning/&lt;mob&gt;.json, drops in loot_table/entities.
 */
public final class FTAshenMobs {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<AshMoth>> ASH_MOTH = ENTITIES.registerEntityType("ash_moth",
        AshMoth::new, MobCategory.AMBIENT, b -> b.sized(0.9F, 0.9F).eyeHeight(0.5F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<LedgeLurker>> LEDGE_LURKER = ENTITIES.registerEntityType("ledge_lurker",
        LedgeLurker::new, MobCategory.MONSTER, b -> b.sized(1.4F, 0.5F).eyeHeight(0.35F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<CraterToad>> CRATER_TOAD = ENTITIES.registerEntityType("crater_toad",
        CraterToad::new, MobCategory.MONSTER, b -> b.sized(0.8F, 0.8F).eyeHeight(0.6F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<AshHeron>> ASH_HERON = ENTITIES.registerEntityType("ash_heron",
        AshHeron::new, MobCategory.CREATURE, b -> b.sized(0.7F, 1.9F).eyeHeight(1.75F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<AshGrazer>> ASH_GRAZER = ENTITIES.registerEntityType("ash_grazer",
        AshGrazer::new, MobCategory.CREATURE, b -> b.sized(1.3F, 1.6F).eyeHeight(1.4F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<EmberBeetle>> EMBER_BEETLE = ENTITIES.registerEntityType("ember_beetle",
        EmberBeetle::new, MobCategory.CREATURE, b -> b.sized(1.1F, 0.7F).eyeHeight(0.45F).clientTrackingRange(8));

    public static final DeferredItem<SpawnEggItem> ASH_MOTH_SPAWN_EGG = ITEMS.registerItem("ash_moth_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(ASH_MOTH.get()));
    public static final DeferredItem<SpawnEggItem> LEDGE_LURKER_SPAWN_EGG = ITEMS.registerItem("ledge_lurker_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(LEDGE_LURKER.get()));
    public static final DeferredItem<SpawnEggItem> CRATER_TOAD_SPAWN_EGG = ITEMS.registerItem("crater_toad_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(CRATER_TOAD.get()));
    public static final DeferredItem<SpawnEggItem> ASH_HERON_SPAWN_EGG = ITEMS.registerItem("ash_heron_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(ASH_HERON.get()));
    public static final DeferredItem<SpawnEggItem> ASH_GRAZER_SPAWN_EGG = ITEMS.registerItem("ash_grazer_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(ASH_GRAZER.get()));
    public static final DeferredItem<SpawnEggItem> EMBER_BEETLE_SPAWN_EGG = ITEMS.registerItem("ember_beetle_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(EMBER_BEETLE.get()));

    public static final DeferredItem<Item> MOTH_DUST_BOTTLE = ITEMS.registerSimpleItem("moth_dust_bottle",
        p -> p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
    public static final DeferredItem<Item> LURKER_SHELL_PIECE = ITEMS.registerSimpleItem("lurker_shell_piece");
    public static final DeferredItem<Item> FIRE_GLAND = ITEMS.registerSimpleItem("fire_gland", p -> p.fireResistant());
    public static final DeferredItem<Item> SCORCHED_FEATHER = ITEMS.registerSimpleItem("scorched_feather", p -> p.fireResistant());
    public static final DeferredItem<Item> ASH_FIBRE = ITEMS.registerSimpleItem("ash_fibre");
    public static final DeferredItem<Item> EMBER_CORE = ITEMS.registerSimpleItem("ember_core", p -> p.fireResistant().cookingFuel(
        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CONTEXT_INT_PROVIDER,
            dev.finisterrae.FinisTerrae.id("cooking/time_ember_core"))));

    private FTAshenMobs() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(FTAshenMobs::attributes);
        modBus.addListener(FTAshenMobs::placements);
        modBus.addListener(FTAshenMobs::tabs);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ASH_MOTH.get(), AshMoth.attributes(6.0, 0.3).build());
        event.put(LEDGE_LURKER.get(), LedgeLurker.attributes().build());
        event.put(CRATER_TOAD.get(), CraterToad.attributes().build());
        event.put(ASH_HERON.get(), AshHeron.attributes().build());
        event.put(ASH_GRAZER.get(), AshGrazer.attributes().build());
        event.put(EMBER_BEETLE.get(), EmberBeetle.attributes().build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        var ground = SpawnPlacementTypes.ON_GROUND;
        var map = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var op = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(ASH_MOTH.get(), SpawnPlacementTypes.NO_RESTRICTIONS, map, AshMoth::canSpawn, op);
        event.register(LEDGE_LURKER.get(), ground, map, LedgeLurker::canSpawn, op);
        event.register(CRATER_TOAD.get(), ground, map, CraterToad::canSpawn, op);
        event.register(ASH_HERON.get(), ground, map, AshHeron::canSpawn, op);
        event.register(ASH_GRAZER.get(), ground, map, AshGrazer::canSpawn, op);
        event.register(EMBER_BEETLE.get(), ground, map, EmberBeetle::canSpawn, op);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ASH_MOTH_SPAWN_EGG.get());
            event.accept(LEDGE_LURKER_SPAWN_EGG.get());
            event.accept(CRATER_TOAD_SPAWN_EGG.get());
            event.accept(ASH_HERON_SPAWN_EGG.get());
            event.accept(ASH_GRAZER_SPAWN_EGG.get());
            event.accept(EMBER_BEETLE_SPAWN_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(MOTH_DUST_BOTTLE.get());
            event.accept(LURKER_SHELL_PIECE.get());
            event.accept(FIRE_GLAND.get());
            event.accept(SCORCHED_FEATHER.get());
            event.accept(ASH_FIBRE.get());
            event.accept(EMBER_CORE.get());
        }
    }
}
