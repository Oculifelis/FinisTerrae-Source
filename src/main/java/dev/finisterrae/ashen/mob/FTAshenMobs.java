package dev.finisterrae.ashen.mob;

import dev.finisterrae.FinisTerrae;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import dev.finisterrae.port.reg.DeferredHolder;
import dev.finisterrae.port.reg.DeferredItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import dev.finisterrae.port.Reg;
import dev.finisterrae.port.reg.DeferredRegister;

/**
 * The ashen biome mobs: ash moth, ledge lurker and ash grazer (Ashen Strata), crater toad, ash heron and ember beetle
 * (Ember Craters), with their
 * spawn eggs and drops. Where they spawn is data (biome modifiers on the tags finisterrae:spawns_&lt;mob&gt;), stats and
 * behaviour numbers are in mob_tuning/&lt;mob&gt;.json, drops in loot_table/entities.
 */
public final class FTAshenMobs {
    public static final dev.finisterrae.port.Entities ENTITIES = dev.finisterrae.port.Entities.create(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<AshMoth>> ASH_MOTH = ENTITIES.registerEntityType("ash_moth",
        AshMoth::new, MobCategory.AMBIENT, 0.5F, b -> b.sized(0.9F, 0.9F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<LedgeLurker>> LEDGE_LURKER = ENTITIES.registerEntityType("ledge_lurker",
        LedgeLurker::new, MobCategory.MONSTER, 0.35F, b -> b.sized(1.4F, 0.5F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<CraterToad>> CRATER_TOAD = ENTITIES.registerEntityType("crater_toad",
        CraterToad::new, MobCategory.MONSTER, 0.6F, b -> b.sized(0.8F, 0.8F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<AshHeron>> ASH_HERON = ENTITIES.registerEntityType("ash_heron",
        AshHeron::new, MobCategory.CREATURE, 1.75F, b -> b.sized(0.7F, 1.9F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<AshGrazer>> ASH_GRAZER = ENTITIES.registerEntityType("ash_grazer",
        AshGrazer::new, MobCategory.CREATURE, 1.4F, b -> b.sized(1.3F, 1.6F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<EmberBeetle>> EMBER_BEETLE = ENTITIES.registerEntityType("ember_beetle",
        EmberBeetle::new, MobCategory.CREATURE, 0.45F, b -> b.sized(1.1F, 0.7F).clientTrackingRange(8));

    public static final DeferredItem<SpawnEggItem> ASH_MOTH_SPAWN_EGG = Reg.item(ITEMS, "ash_moth_spawn_egg",
        p -> new ForgeSpawnEggItem(ASH_MOTH, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> LEDGE_LURKER_SPAWN_EGG = Reg.item(ITEMS, "ledge_lurker_spawn_egg",
        p -> new ForgeSpawnEggItem(LEDGE_LURKER, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> CRATER_TOAD_SPAWN_EGG = Reg.item(ITEMS, "crater_toad_spawn_egg",
        p -> new ForgeSpawnEggItem(CRATER_TOAD, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> ASH_HERON_SPAWN_EGG = Reg.item(ITEMS, "ash_heron_spawn_egg",
        p -> new ForgeSpawnEggItem(ASH_HERON, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> ASH_GRAZER_SPAWN_EGG = Reg.item(ITEMS, "ash_grazer_spawn_egg",
        p -> new ForgeSpawnEggItem(ASH_GRAZER, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> EMBER_BEETLE_SPAWN_EGG = Reg.item(ITEMS, "ember_beetle_spawn_egg",
        p -> new ForgeSpawnEggItem(EMBER_BEETLE, -1, -1, p));

    public static final DeferredItem<Item> MOTH_DUST_BOTTLE = Reg.simpleItem(ITEMS, "moth_dust_bottle",
        p -> p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
    public static final DeferredItem<Item> LURKER_SHELL_PIECE = Reg.simpleItem(ITEMS, "lurker_shell_piece");
    public static final DeferredItem<Item> FIRE_GLAND = Reg.simpleItem(ITEMS, "fire_gland", p -> p.fireResistant());
    public static final DeferredItem<Item> SCORCHED_FEATHER = Reg.simpleItem(ITEMS, "scorched_feather", p -> p.fireResistant());
    public static final DeferredItem<Item> ASH_FIBRE = Reg.simpleItem(ITEMS, "ash_fibre");
    public static final DeferredItem<Item> EMBER_CORE = Reg.simpleItem(ITEMS, "ember_core", p -> p.fireResistant());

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

    private static void placements(SpawnPlacementRegisterEvent event) {
        var ground = net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND;
        var map = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var op = SpawnPlacementRegisterEvent.Operation.REPLACE;
        event.register(ASH_MOTH.get(), net.minecraft.world.entity.SpawnPlacements.Type.NO_RESTRICTIONS, map, AshMoth::canSpawn, op);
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
