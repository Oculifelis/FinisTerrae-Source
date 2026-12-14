package dev.finisterrae.phasef.critter;



import net.neoforged.neoforge.common.DeferredSpawnEggItem;import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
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
 * The Phase F critters: vertebra crab, nacre crab, bell jelly, bone moth, marrow mite and glow ink squid, with their spawn
 * eggs, attributes and spawn rules. Where they spawn is data: each has a biome modifier keyed on the biome tag
 * finisterrae:spawns_&lt;critter&gt;. Stats in mob_tuning, drops in loot_table/entities, squid looks in squid_variants.
 */
public final class FTCritters {
    public static final dev.finisterrae.port.Entities ENTITIES = dev.finisterrae.port.Entities.create(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Crawler>> VERTEBRA_CRAB = ENTITIES.registerEntityType("vertebra_crab",
        (t, l) -> new Crawler(t, l, "vertebra_crab"), MobCategory.CREATURE, b -> b.sized(0.7F, 0.4F).eyeHeight(0.3F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Crawler>> NACRE_CRAB = ENTITIES.registerEntityType("nacre_crab",
        (t, l) -> new Crawler(t, l, "nacre_crab"), MobCategory.CREATURE, b -> b.sized(1.2F, 0.4F).eyeHeight(0.3F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Drifter>> BELL_JELLY = ENTITIES.registerEntityType("bell_jelly",
        (t, l) -> new Drifter(t, l, "bell_jelly"), MobCategory.AMBIENT, b -> b.sized(0.5F, 1.3F).eyeHeight(1.0F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<Drifter>> BONE_MOTH = ENTITIES.registerEntityType("bone_moth",
        (t, l) -> new Drifter(t, l, "bone_moth"), MobCategory.AMBIENT, b -> b.sized(0.9F, 0.6F).eyeHeight(0.35F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<MarrowMite>> MARROW_MITE = ENTITIES.registerEntityType("marrow_mite",
        MarrowMite::new, MobCategory.MONSTER, b -> b.sized(0.6F, 0.6F).eyeHeight(0.4F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<GlowInkSquid>> GLOW_INK_SQUID = ENTITIES.registerEntityType("glow_ink_squid",
        GlowInkSquid::new, MobCategory.AMBIENT, b -> b.sized(0.8F, 0.8F).eyeHeight(0.4F).clientTrackingRange(10));

    public static final DeferredItem<SpawnEggItem> VERTEBRA_CRAB_SPAWN_EGG = Reg.item(ITEMS, "vertebra_crab_spawn_egg",
        p -> new DeferredSpawnEggItem(VERTEBRA_CRAB, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> NACRE_CRAB_SPAWN_EGG = Reg.item(ITEMS, "nacre_crab_spawn_egg",
        p -> new DeferredSpawnEggItem(NACRE_CRAB, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> BELL_JELLY_SPAWN_EGG = Reg.item(ITEMS, "bell_jelly_spawn_egg",
        p -> new DeferredSpawnEggItem(BELL_JELLY, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> BONE_MOTH_SPAWN_EGG = Reg.item(ITEMS, "bone_moth_spawn_egg",
        p -> new DeferredSpawnEggItem(BONE_MOTH, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> MARROW_MITE_SPAWN_EGG = Reg.item(ITEMS, "marrow_mite_spawn_egg",
        p -> new DeferredSpawnEggItem(MARROW_MITE, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> GLOW_INK_SQUID_SPAWN_EGG = Reg.item(ITEMS, "glow_ink_squid_spawn_egg",
        p -> new DeferredSpawnEggItem(GLOW_INK_SQUID, -1, -1, p));

    private FTCritters() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(FTCritters::attributes);
        modBus.addListener(FTCritters::placements);
        modBus.addListener(FTCritters::tabs);
        GlowInkSquid.init();
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(VERTEBRA_CRAB.get(), Crawler.attributes(6.0, 0.22).build());
        event.put(NACRE_CRAB.get(), Crawler.attributes(10.0, 0.2).build());
        event.put(BELL_JELLY.get(), Drifter.attributes(6.0, 0.12).build());
        event.put(BONE_MOTH.get(), Drifter.attributes(4.0, 0.3).build());
        event.put(MARROW_MITE.get(), MarrowMite.attributes().build());
        event.put(GLOW_INK_SQUID.get(), Drifter.attributes(10.0, 0.2).build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        var ground = SpawnPlacementTypes.ON_GROUND;
        var air = SpawnPlacementTypes.NO_RESTRICTIONS;
        var map = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var op = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(VERTEBRA_CRAB.get(), ground, map, Crawler::canSpawn, op);
        event.register(NACRE_CRAB.get(), ground, map, Crawler::canSpawn, op);
        event.register(MARROW_MITE.get(), ground, map, MarrowMite::canSpawn, op);
        event.register(BELL_JELLY.get(), air, map, Drifter::canSpawn, op);
        event.register(BONE_MOTH.get(), air, map, Drifter::canSpawn, op);
        event.register(GLOW_INK_SQUID.get(), air, map, Drifter::canSpawn, op);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(VERTEBRA_CRAB_SPAWN_EGG.get());
            event.accept(NACRE_CRAB_SPAWN_EGG.get());
            event.accept(BELL_JELLY_SPAWN_EGG.get());
            event.accept(BONE_MOTH_SPAWN_EGG.get());
            event.accept(MARROW_MITE_SPAWN_EGG.get());
            event.accept(GLOW_INK_SQUID_SPAWN_EGG.get());
        }
    }
}
