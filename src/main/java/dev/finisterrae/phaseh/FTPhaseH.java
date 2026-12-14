package dev.finisterrae.phaseh;



import net.neoforged.neoforge.common.DeferredSpawnEggItem;import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import dev.finisterrae.config.FTModules;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The ghost ship: a spectral ship that sails in on new moons (or when the Spectral Bell is rung at a lit lighthouse), docks
 * by a Drift Isle, raises its crew until its soul lanterns are snuffed, then brings out the Pale Wraith Captain. Numbers
 * live in data/finisterrae/finisterrae/mob_tuning/{ghost_ship,pale_wraith_captain,bone_deckhand,deckhand_shade,lantern_wisp}.json;
 * the new moon arrival is a server config toggle. Also the Drift Isles landmarks (Drift Wreck and Anchor Stone variants).
 */
public final class FTPhaseH {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final dev.finisterrae.port.Entities ENTITIES = dev.finisterrae.port.Entities.create(FinisTerrae.MODID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE,
        FinisTerrae.MODID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE,
        FinisTerrae.MODID);
    public static final DeferredHolder<StructureType<?>, StructureType<DriftLandmarkStructure>> DRIFT_LANDMARK = STRUCTURE_TYPES.register(
        "drift_landmark", () -> () -> DriftLandmarkStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> DRIFT_LANDMARK_PIECE = STRUCTURE_PIECES.register(
        "drift_landmark", () -> (StructurePieceType.ContextlessType) DriftLandmarkPiece::new);

    public static final DeferredBlock<ShipSoulLanternBlock> SHIP_SOUL_LANTERN = Reg.block(BLOCKS, "ship_soul_lantern",
        ShipSoulLanternBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1.0F, 3600000.0F)
            .sound(SoundType.LANTERN).noOcclusion().pushReaction(PushReaction.BLOCK)
            .lightLevel(s -> s.getValue(ShipSoulLanternBlock.LIT) ? 10 : 0));

    public static final DeferredHolder<EntityType<?>, EntityType<GhostShip>> GHOST_SHIP = ENTITIES.registerEntityType("ghost_ship",
        GhostShip::new, MobCategory.MISC, b -> b.sized(2.0F, 2.0F).noSummon().fireImmune().clientTrackingRange(16).updateInterval(2));
    public static final DeferredHolder<EntityType<?>, EntityType<PaleWraithCaptain>> PALE_WRAITH_CAPTAIN =
        ENTITIES.registerEntityType("pale_wraith_captain", PaleWraithCaptain::new, MobCategory.MONSTER,
            b -> b.sized(1.4F, 3.4F).eyeHeight(3.0F).fireImmune().clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<ShipCrew>> BONE_DECKHAND = ENTITIES.registerEntityType("bone_deckhand",
        (t, l) -> new ShipCrew(t, l, ShipCrew.Kind.BONE), MobCategory.MONSTER, b -> b.sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ShipCrew>> DECKHAND_SHADE = ENTITIES.registerEntityType("deckhand_shade",
        (t, l) -> new ShipCrew(t, l, ShipCrew.Kind.SHADE), MobCategory.MONSTER, b -> b.sized(0.7F, 2.2F).eyeHeight(1.9F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ShipCrew>> LANTERN_WISP = ENTITIES.registerEntityType("lantern_wisp",
        (t, l) -> new ShipCrew(t, l, ShipCrew.Kind.WISP), MobCategory.MONSTER, b -> b.sized(0.7F, 0.9F).eyeHeight(0.5F).clientTrackingRange(8));

    public static final DeferredItem<BlockItem> SHIP_SOUL_LANTERN_ITEM = ITEMS.registerSimpleBlockItem(SHIP_SOUL_LANTERN);
    public static final DeferredItem<SpectralBellItem> SPECTRAL_BELL = Reg.item(ITEMS, "spectral_bell", SpectralBellItem::new,
        p -> p.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<SpawnEggItem> PALE_WRAITH_CAPTAIN_SPAWN_EGG = Reg.item(ITEMS, "pale_wraith_captain_spawn_egg",
        p -> new DeferredSpawnEggItem(PALE_WRAITH_CAPTAIN, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> BONE_DECKHAND_SPAWN_EGG = Reg.item(ITEMS, "bone_deckhand_spawn_egg",
        p -> new DeferredSpawnEggItem(BONE_DECKHAND, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> DECKHAND_SHADE_SPAWN_EGG = Reg.item(ITEMS, "deckhand_shade_spawn_egg",
        p -> new DeferredSpawnEggItem(DECKHAND_SHADE, -1, -1, p));
    public static final DeferredItem<SpawnEggItem> LANTERN_WISP_SPAWN_EGG = Reg.item(ITEMS, "lantern_wisp_spawn_egg",
        p -> new DeferredSpawnEggItem(LANTERN_WISP, -1, -1, p));

    private FTPhaseH() {}

    public static void register(IEventBus modBus, ModContainer container) {
        GhostShipConfig.init();
        BLOCKS.register(modBus);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        STRUCTURE_PIECES.register(modBus);
        modBus.addListener(FTPhaseH::attributes);
        modBus.addListener(FTPhaseH::tabs);
        if (FTModules.on(FTModules.GHOST_SHIP)) {
            NeoForge.EVENT_BUS.addListener(GhostShipArrivals::tick);
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(PALE_WRAITH_CAPTAIN.get(), PaleWraithCaptain.attributes().build());
        event.put(BONE_DECKHAND.get(), ShipCrew.attributes(ShipCrew.Kind.BONE).build());
        event.put(DECKHAND_SHADE.get(), ShipCrew.attributes(ShipCrew.Kind.SHADE).build());
        event.put(LANTERN_WISP.get(), ShipCrew.attributes(ShipCrew.Kind.WISP).build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(PALE_WRAITH_CAPTAIN_SPAWN_EGG.get());
            event.accept(BONE_DECKHAND_SPAWN_EGG.get());
            event.accept(DECKHAND_SHADE_SPAWN_EGG.get());
            event.accept(LANTERN_WISP_SPAWN_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SPECTRAL_BELL.get());
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(SHIP_SOUL_LANTERN_ITEM.get());
        }
    }
}
