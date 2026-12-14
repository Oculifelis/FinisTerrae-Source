package dev.finisterrae.phased;

import dev.finisterrae.world.gen.SettingsFeature;
import com.mojang.serialization.MapCodec;
import dev.finisterrae.config.FTModules;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phased.world.ChalkCliffFeature;
import dev.finisterrae.phased.world.LighthouseStructure;
import dev.finisterrae.phased.world.SeaStackFeature;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Lantern Cliffs content: bone chalk and black flint cliffs with sea stacks, the Void Lighthouse with its lens and wick,
 * void oil, and the Drift Ray. Tuning lives in data/finisterrae/finisterrae/{lighthouses,mounts,void_oil}.
 */
public final class FTPhaseD {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FinisTerrae.MODID);
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FinisTerrae.MODID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, FinisTerrae.MODID);
    public static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, FinisTerrae.MODID);

    public static final DeferredBlock<Block> BONE_CHALK = BLOCKS.registerBlock("bone_chalk", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.2F, 4.0F).requiresCorrectToolForDrops()
            .sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> BLACK_FLINT = BLOCKS.registerBlock("black_flint", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0F, 6.0F).requiresCorrectToolForDrops()
            .sound(SoundType.DEEPSLATE));
    public static final DeferredBlock<LighthouseLensBlock> LIGHTHOUSE_LENS = BLOCKS.registerBlock("lighthouse_lens",
        LighthouseLensBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 6.0F)
            .sound(SoundType.GLASS).noOcclusion().lightLevel(s -> s.getValue(LighthouseLensBlock.LIT) ? 15 : 3));
    public static final DeferredBlock<LighthouseWickBlock> LIGHTHOUSE_WICK = BLOCKS.registerBlock("lighthouse_wick",
        LighthouseWickBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0F, 6.0F)
            .sound(SoundType.METAL).lightLevel(s -> s.getValue(LighthouseWickBlock.LIT) ? 15 : 0));

    public static final Supplier<BlockEntityType<WickBlockEntity>> WICK_ENTITY = BLOCK_ENTITIES.register("lighthouse_wick",
        () -> new BlockEntityType<>(WickBlockEntity::new, LIGHTHOUSE_WICK.get()));

    public static final DeferredHolder<EntityType<?>, EntityType<DriftRay>> DRIFT_RAY = ENTITIES.registerEntityType("drift_ray",
        DriftRay::new, MobCategory.CREATURE, b -> b.sized(4.0F, 0.8F).eyeHeight(0.5F).clientTrackingRange(10));

    public static final DeferredItem<BlockItem> BONE_CHALK_ITEM = ITEMS.registerSimpleBlockItem(BONE_CHALK);
    public static final DeferredItem<BlockItem> BLACK_FLINT_ITEM = ITEMS.registerSimpleBlockItem(BLACK_FLINT);
    public static final DeferredItem<BlockItem> LIGHTHOUSE_LENS_ITEM = ITEMS.registerSimpleBlockItem(LIGHTHOUSE_LENS);
    public static final DeferredItem<BlockItem> LIGHTHOUSE_WICK_ITEM = ITEMS.registerSimpleBlockItem(LIGHTHOUSE_WICK);
    public static final DeferredItem<Item> VOID_OIL = ITEMS.registerItem("void_oil", Item::new,
        p -> p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
    public static final DeferredItem<Item> DRIFT_RAY_SADDLE = ITEMS.registerItem("drift_ray_saddle", Item::new,
        p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SpawnEggItem> DRIFT_RAY_SPAWN_EGG = ITEMS.registerItem("drift_ray_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(DRIFT_RAY.get()));

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<ChalkCliffFeature.Config>>> CHALK_CLIFFS = FEATURES.register("chalk_cliffs",
        () -> new ChalkCliffFeature(ChalkCliffFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<SeaStackFeature.Config>>> SEA_STACKS = FEATURES.register("sea_stacks",
        () -> new SeaStackFeature(SeaStackFeature.Config.CODEC).codec());
    public static final DeferredHolder<StructureType<?>, StructureType<LighthouseStructure>> VOID_LIGHTHOUSE =
        STRUCTURES.register("void_lighthouse", () -> () -> LighthouseStructure.CODEC);

    private FTPhaseD() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        STRUCTURES.register(modBus);
        modBus.addListener(FTPhaseD::attributes);
        modBus.addListener(FTPhaseD::placements);
        modBus.addListener(FTPhaseD::tabs);
        Lighthouses.init();
        VoidOil.init();
        Scorch.init();
        DriftRay.init();
        NeoForge.EVENT_BUS.addListener(Lighthouses::spawnCheck);
        if (FTModules.on(FTModules.VOID_OIL)) {
            NeoForge.EVENT_BUS.addListener(VoidOil::boil);
            NeoForge.EVENT_BUS.addListener(Scorch::use);
            NeoForge.EVENT_BUS.addListener(Scorch::tick);
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DRIFT_RAY.get(), DriftRay.attributes().build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(DRIFT_RAY.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            DriftRay::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(DRIFT_RAY_SPAWN_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(BONE_CHALK_ITEM.get());
            event.accept(BLACK_FLINT_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(LIGHTHOUSE_LENS_ITEM.get());
            event.accept(LIGHTHOUSE_WICK_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            for (DeferredItem<?> i : List.of(VOID_OIL, DRIFT_RAY_SADDLE)) {
                event.accept(i.get());
            }
        }
    }
}
