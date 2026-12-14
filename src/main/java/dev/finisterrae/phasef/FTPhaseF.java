package dev.finisterrae.phasef;

import dev.finisterrae.world.gen.SettingsFeature;
import com.mojang.serialization.MapCodec;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.wild.BiomeCoverFeature;
import dev.finisterrae.phasef.wild.BuriedCacheFeature;
import dev.finisterrae.phasef.wild.ClamCoreBlockEntity;
import dev.finisterrae.phasef.wild.ClamWatcher;
import dev.finisterrae.phasef.wild.GiantClamFeature;
import dev.finisterrae.phasef.wild.GiantPearlBlock;
import dev.finisterrae.phasef.wild.OssariumStructure;
import dev.finisterrae.phasef.wild.TitanPiece;
import dev.finisterrae.phasef.wild.VoidPoolFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import dev.finisterrae.world.gen.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Fallow and The Halo, the two tops of the Antipodes slab: pale meadows under one enormous bare white tree, or under
 * one wide ring of glowing crystal shards. Fallow wood and fallow pods, the giant tree, the root curtains round a Fallow slab's rim, and halo ring features (tuned in
 * data/finisterrae/worldgen/configured_feature/giant_fallow_tree.json and halo_ring.json) the slab top table (data/finisterrae/finisterrae/slab_tops) that picks Halo or Fallow for each slab, and the Antipodes
 * slabs themselves (Antipodes, sized in data/finisterrae/finisterrae/antipodes/slab.json).
 */
public final class FTPhaseF {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, FinisTerrae.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FinisTerrae.MODID);

    public static final DeferredBlock<RotatedPillarBlock> FALLOW_WOOD = BLOCKS.registerBlock("fallow_wood",
        RotatedPillarBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 3.0F)
            .sound(SoundType.BONE_BLOCK));
    public static final DeferredItem<BlockItem> FALLOW_WOOD_ITEM = ITEMS.registerSimpleBlockItem(FALLOW_WOOD);
    public static final DeferredBlock<FallowPodBlock> FALLOW_POD = BLOCKS.registerBlock("fallow_pod", FallowPodBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6F).lightLevel(s -> 13)
            .sound(SoundType.SHROOMLIGHT).noOcclusion());
    public static final DeferredItem<BlockItem> FALLOW_POD_ITEM = ITEMS.registerSimpleBlockItem(FALLOW_POD);

    // Wild End blocks (Ossarium, The Ebb, Nacre, Sepia). Registered and in the creative tab; the biomes come later.
    public static final DeferredBlock<RotatedPillarBlock> VOID_BONE = BLOCKS.registerBlock("void_bone", RotatedPillarBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.XYLOPHONE)
            .requiresCorrectToolForDrops().strength(2.0F).sound(SoundType.BONE_BLOCK));
    public static final DeferredItem<BlockItem> VOID_BONE_ITEM = ITEMS.registerSimpleBlockItem(VOID_BONE);
    public static final DeferredBlock<MarrowCoralBlock> MARROW_CORAL = coral("marrow_coral");
    public static final DeferredItem<BlockItem> MARROW_CORAL_ITEM = ITEMS.registerSimpleBlockItem(MARROW_CORAL);
    public static final DeferredBlock<MarrowCoralBlock> MARROW_HORN_CORAL = coral("marrow_horn_coral");
    public static final DeferredItem<BlockItem> MARROW_HORN_CORAL_ITEM = ITEMS.registerSimpleBlockItem(MARROW_HORN_CORAL);
    public static final DeferredBlock<ColoredFallingBlock> EBB_SAND = BLOCKS.registerBlock("ebb_sand",
        p -> new ColoredFallingBlock(new ColorRGBA(0xFFB3AFC2), p), () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_BLUE).instrument(NoteBlockInstrument.SNARE).strength(0.5F).sound(SoundType.SAND));
    public static final DeferredItem<BlockItem> EBB_SAND_ITEM = ITEMS.registerSimpleBlockItem(EBB_SAND);
    public static final DeferredBlock<Block> NACRE_SHELL = BLOCKS.registerBlock("nacre_shell", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops().strength(0.75F).sound(SoundType.CALCITE));
    public static final DeferredItem<BlockItem> NACRE_SHELL_ITEM = ITEMS.registerSimpleBlockItem(NACRE_SHELL);
    public static final DeferredBlock<Block> DRIED_INK_STONE = BLOCKS.registerBlock("dried_ink_stone", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.TUFF));
    public static final DeferredItem<BlockItem> DRIED_INK_STONE_ITEM = ITEMS.registerSimpleBlockItem(DRIED_INK_STONE);
    public static final DeferredBlock<Block> BAKED_INK_STONE = BLOCKS.registerBlock("baked_ink_stone", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.DEEPSLATE));
    public static final DeferredItem<BlockItem> BAKED_INK_STONE_ITEM = ITEMS.registerSimpleBlockItem(BAKED_INK_STONE);
    /** One block; the blockstate picks one of five fossil looks at random per position. */
    public static final DeferredBlock<Block> FOSSIL_END_STONE = BLOCKS.registerBlock("fossil_end_stone", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops().strength(3.0F, 9.0F));
    public static final DeferredItem<BlockItem> FOSSIL_END_STONE_ITEM = ITEMS.registerSimpleBlockItem(FOSSIL_END_STONE);
    /** Ground covers laid on End stone by world generation; they drop End stone unless mined with Silk Touch. */
    public static final DeferredBlock<Block> END_MOSS = groundCover("end_moss", MapColor.COLOR_GREEN, SoundType.MOSS);
    public static final DeferredItem<BlockItem> END_MOSS_ITEM = ITEMS.registerSimpleBlockItem(END_MOSS);
    public static final DeferredBlock<Block> ASH_LICHEN = groundCover("ash_lichen", MapColor.COLOR_LIGHT_GRAY, SoundType.NYLIUM);
    public static final DeferredItem<BlockItem> ASH_LICHEN_ITEM = ITEMS.registerSimpleBlockItem(ASH_LICHEN);
    public static final DeferredBlock<Block> MARROW_NYLIUM = groundCover("marrow_nylium", MapColor.COLOR_MAGENTA, SoundType.NYLIUM);
    public static final DeferredItem<BlockItem> MARROW_NYLIUM_ITEM = ITEMS.registerSimpleBlockItem(MARROW_NYLIUM);

    /** The giant clam's pearl: lit while the clam is open. Only clam cores made by world generation keep time. */
    public static final DeferredBlock<GiantPearlBlock> GIANT_PEARL = BLOCKS.registerBlock("giant_pearl", GiantPearlBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.3F).sound(SoundType.FROGLIGHT)
            .lightLevel(GiantPearlBlock::light));
    public static final DeferredItem<BlockItem> GIANT_PEARL_ITEM = ITEMS.registerSimpleBlockItem(GIANT_PEARL);
    /** The soft pink flesh that rolls out over an open giant clam's rim. */
    public static final DeferredBlock<Block> CLAM_MANTLE = BLOCKS.registerBlock("clam_mantle", Block::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5F).sound(SoundType.WET_GRASS));
    public static final DeferredItem<BlockItem> CLAM_MANTLE_ITEM = ITEMS.registerSimpleBlockItem(CLAM_MANTLE);
    /** The core of a clam placed by world generation: keeps the clam's last move so it can be drawn moving. */
    public static final Supplier<BlockEntityType<ClamCoreBlockEntity>> CLAM_CORE = BLOCK_ENTITIES.register("clam_core",
        () -> new BlockEntityType<>(ClamCoreBlockEntity::new, GIANT_PEARL.get()));

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE,
        FinisTerrae.MODID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE,
        FinisTerrae.MODID);
    public static final DeferredHolder<StructureType<?>, StructureType<OssariumStructure>> OSSARIUM_TITAN = STRUCTURE_TYPES.register(
        "ossarium_titan", () -> () -> OssariumStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> TITAN_PIECE = STRUCTURE_PIECES.register("titan",
        () -> (StructurePieceType.ContextlessType) TitanPiece::new);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<BiomeCoverFeature.Config>>> BIOME_COVER = FEATURES.register("biome_cover",
        () -> new BiomeCoverFeature(BiomeCoverFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<VoidPoolFeature.Config>>> VOID_POOL = FEATURES.register("void_pool",
        () -> new VoidPoolFeature(VoidPoolFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<BuriedCacheFeature.Config>>> BURIED_CACHE = FEATURES.register("buried_cache",
        () -> new BuriedCacheFeature(BuriedCacheFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<GiantClamFeature.Config>>> GIANT_CLAM = FEATURES.register("giant_clam",
        () -> new GiantClamFeature(GiantClamFeature.Config.CODEC).codec());
    // Roots lying against the rim rock for the root curtains: a thick root and a thin rootlet for its forks and ends
    public static final DeferredBlock<RootCreeperBlock> FALLOW_ROOT = root("fallow_root");
    public static final DeferredBlock<RootCreeperBlock> FALLOW_ROOTLET = root("fallow_rootlet");
    public static final DeferredItem<BlockItem> FALLOW_ROOT_ITEM = ITEMS.registerSimpleBlockItem(FALLOW_ROOT);
    public static final DeferredItem<BlockItem> FALLOW_ROOTLET_ITEM = ITEMS.registerSimpleBlockItem(FALLOW_ROOTLET);
    // Taproots over the rim: tapering strands that drift down the face at an angle
    public static final DeferredBlock<RootStrandBlock> FALLOW_ROOT_STRAND = BLOCKS.registerBlock("fallow_root_strand",
        RootStrandBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.8F)
            .sound(SoundType.HANGING_ROOTS).noOcclusion().noCollision());
    public static final DeferredItem<BlockItem> FALLOW_ROOT_STRAND_ITEM = ITEMS.registerSimpleBlockItem(FALLOW_ROOT_STRAND);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<FallowTreeFeature.Config>>> GIANT_FALLOW_TREE = FEATURES.register("giant_fallow_tree",
        () -> new FallowTreeFeature(FallowTreeFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<FallowRootCurtainFeature.Config>>> FALLOW_ROOT_CURTAIN = FEATURES.register("fallow_root_curtain",
        () -> new FallowRootCurtainFeature(FallowRootCurtainFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<NoneFeatureConfiguration>>> ABYSSAL_UNDERSIDE = FEATURES.register("abyssal_underside",
        () -> new AbyssalUndersideFeature(NoneFeatureConfiguration.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<HaloRingFeature.Config>>> HALO_RING = FEATURES.register("halo_ring",
        () -> new HaloRingFeature(HaloRingFeature.Config.CODEC).codec());
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<NoneFeatureConfiguration>>> ANTIPODES_CENTERPIECE = FEATURES.register("antipodes_centerpiece",
        () -> new AntipodesCenterpieceFeature(NoneFeatureConfiguration.CODEC).codec());

    private FTPhaseF() {}

    /** A coral plant that keeps without water (like a living coral that never dies), waterloggable. */
    private static DeferredBlock<MarrowCoralBlock> coral(String name) {
        return BLOCKS.registerBlock(name, MarrowCoralBlock::new, () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK)
            .noCollision().instabreak().sound(SoundType.WET_GRASS).pushReaction(PushReaction.POPPED));
    }

    private static DeferredBlock<RootCreeperBlock> root(String name) {
        return BLOCKS.registerBlock(name, RootCreeperBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_WHITE).strength(0.8F).sound(SoundType.HANGING_ROOTS).noOcclusion().noCollision());
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        STRUCTURE_TYPES.register(modBus);
        STRUCTURE_PIECES.register(modBus);
        modBus.addListener(FTPhaseF::tabs);
        dev.finisterrae.phasef.critter.FTCritters.register(modBus);
        SlabTops.init();
        Antipodes.init();
        ClamWatcher.init();
    }

    private static DeferredBlock<Block> groundCover(String name, MapColor color, SoundType sound) {
        return BLOCKS.registerBlock(name, Block::new, () -> BlockBehaviour.Properties.of().mapColor(color)
            .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F, 9.0F).sound(sound));
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(FALLOW_WOOD_ITEM.get());
            event.accept(FALLOW_POD_ITEM.get());
            event.accept(VOID_BONE_ITEM.get());
            event.accept(FOSSIL_END_STONE_ITEM.get());
            event.accept(END_MOSS_ITEM.get());
            event.accept(ASH_LICHEN_ITEM.get());
            event.accept(MARROW_NYLIUM_ITEM.get());
            event.accept(MARROW_CORAL_ITEM.get());
            event.accept(MARROW_HORN_CORAL_ITEM.get());
            event.accept(EBB_SAND_ITEM.get());
            event.accept(NACRE_SHELL_ITEM.get());
            event.accept(DRIED_INK_STONE_ITEM.get());
            event.accept(BAKED_INK_STONE_ITEM.get());
            event.accept(GIANT_PEARL_ITEM.get());
            event.accept(CLAM_MANTLE_ITEM.get());
            event.accept(FALLOW_ROOT_ITEM.get());
            event.accept(FALLOW_ROOTLET_ITEM.get());
        }
    }
}
