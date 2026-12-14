package dev.finisterrae.phasef.shore;


import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The six shore biomes' own blocks and features: Rim Barnacles, the knotted chorus plants, Cliff Lanterns, Drift Roots,
 * salt reeds, tall pearlgrass, void salt, and the shore_piece feature that builds every landmark (serpent bones, barrows, tangle trees,
 * salt pillars, ruins, rafts, wrecks, rift anchors). Where and how often each landmark appears is datapack JSON in
 * data/finisterrae/worldgen/placed_feature/shore_*.json.
 */
public final class FTShore {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, FinisTerrae.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FinisTerrae.MODID);
    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    public static final TagKey<Block> BARNACLE_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("rim_barnacle_soil"));
    public static final TagKey<Block> KNOTTED_CHORUS_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("knotted_chorus_soil"));
    public static final TagKey<Block> SALT_REED_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("salt_reed_soil"));
    public static final TagKey<Block> TALL_PEARLGRASS_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("tall_pearlgrass_soil"));
    public static final TagKey<Block> TALLOW_GRASS_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("tallow_grass_soil"));

    public static final DeferredBlock<ShorePlantBlock> RIM_BARNACLES = Reg.block(BLOCKS, "rim_barnacles",
        p -> new ShorePlantBlock(p, BARNACLE_SOIL, dev.finisterrae.port.Shapes26.column(12.0, 0.0, 7.0)),
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).noCollission().instabreak()
            .sound(SoundType.SMALL_AMETHYST_BUD).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    static { item(RIM_BARNACLES); }

    /** Knotted chorus plants, bulb colours 1 to 6. They grow in pairs: 1 with 5, 2 with 3, 4 with 6. */
    public static final List<DeferredBlock<ShorePlantBlock>> KNOTTED_CHORUS = new ArrayList<>();
    static {
        for (int i = 1; i <= 6; i++) {
            DeferredBlock<ShorePlantBlock> b = Reg.block(BLOCKS, "knotted_chorus_plant_" + i,
                p -> new ShorePlantBlock(p, KNOTTED_CHORUS_SOIL, dev.finisterrae.port.Shapes26.column(12.0, 0.0, 14.0)),
                () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().instabreak()
                    .sound(SoundType.AZALEA).offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> 3)
                    .pushReaction(PushReaction.DESTROY));
            KNOTTED_CHORUS.add(b);
            item(b);
        }
    }

    public static final DeferredBlock<CliffLanternBlock> CLIFF_LANTERN = Reg.block(BLOCKS, "cliff_lantern", CliffLanternBlock::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLOW_LICHEN).mapColor(MapColor.COLOR_ORANGE).lightLevel(s -> 9));
    static { item(CLIFF_LANTERN); }

    public static final DeferredBlock<HangingHeadBlock> DRIFT_ROOTS = Reg.block(BLOCKS, "drift_roots",
        p -> new HangingHeadBlock(p, FTShore::driftRootsPlant),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES).mapColor(MapColor.TERRACOTTA_WHITE).sound(SoundType.HANGING_ROOTS));
    public static final DeferredBlock<HangingBodyBlock> DRIFT_ROOTS_PLANT = Reg.block(BLOCKS, "drift_roots_plant",
        p -> new HangingBodyBlock(p, DRIFT_ROOTS::get),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.TERRACOTTA_WHITE).sound(SoundType.HANGING_ROOTS));
    static { item(DRIFT_ROOTS); }

    public static final DeferredBlock<SaltReedsBlock> SALT_REEDS = Reg.block(BLOCKS, "salt_reeds",
        p -> new SaltReedsBlock(p, SALT_REED_SOIL),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_PINK));
    static {
        TAB.add(Reg.item(ITEMS, "salt_reeds", p -> new DoubleHighBlockItem(SALT_REEDS.get(), p), p -> p));
    }

    /** Tall pearlgrass: the two block tall pearlgrass of the Pearlgrass Downs meadows. */
    public static final DeferredBlock<SaltReedsBlock> TALL_PEARLGRASS = Reg.block(BLOCKS, "tall_pearlgrass",
        p -> new SaltReedsBlock(p, TALL_PEARLGRASS_SOIL),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_PURPLE));
    static {
        TAB.add(Reg.item(ITEMS, "tall_pearlgrass", p -> new DoubleHighBlockItem(TALL_PEARLGRASS.get(), p), p -> p));
    }

    // ---------------- Content pass after round shore-3: Lantern Cliffs palette A and one plant set per biome ----------------

    /** Flint turf: the near-black slate turf of Lantern Cliffs. Drops end stone unless mined with Silk Touch. */
    public static final DeferredBlock<Block> FLINT_TURF = Reg.block(BLOCKS, "flint_turf", Block::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.COLOR_BLACK).sound(SoundType.NYLIUM));
    static { item(FLINT_TURF); }
    public static final DeferredBlock<ShorePlantBlock> TALLOW_GRASS = plant("tallow_grass", TALLOW_GRASS_SOIL, 13.0, MapColor.COLOR_YELLOW, SoundType.GRASS, 0);
    public static final DeferredBlock<SaltReedsBlock> TALL_TALLOW_GRASS = Reg.block(BLOCKS, "tall_tallow_grass",
        p -> new SaltReedsBlock(p, TALLOW_GRASS_SOIL),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_YELLOW));
    static {
        TAB.add(Reg.item(ITEMS, "tall_tallow_grass", p -> new DoubleHighBlockItem(TALL_TALLOW_GRASS.get(), p), p -> p));
    }
    /** Tallow Thrift: its bulb glows redder as a player comes close (drawn client side by TallowThriftGlowRenderer). */
    public static final DeferredBlock<TallowThriftBlock> TALLOW_THRIFT = Reg.block(BLOCKS, "tallow_thrift",
        p -> new TallowThriftBlock(p, TALLOW_GRASS_SOIL, dev.finisterrae.port.Shapes26.column(12.0, 0.0, 13.0)),
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak().replaceable()
            .sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> 4).pushReaction(PushReaction.DESTROY));
    static { item(TALLOW_THRIFT); }
    /** Never placed: the five glow steps drawn over a nearby Tallow Thrift bulb. No item, no loot. */
    public static final DeferredBlock<TallowThriftGlowBlock> TALLOW_THRIFT_GLOW = Reg.block(BLOCKS, "tallow_thrift_glow",
        TallowThriftGlowBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollission().noOcclusion().instabreak().replaceable()
            .pushReaction(PushReaction.DESTROY));
    public static final Supplier<BlockEntityType<TallowThriftBlockEntity>> TALLOW_THRIFT_BE = BLOCK_ENTITIES.register("tallow_thrift",
        () -> BlockEntityType.Builder.of(TallowThriftBlockEntity::new, TALLOW_THRIFT.get()).build(null));

    public static final DeferredBlock<ShorePlantBlock> BRINE_WORT = plant("brine_wort", BARNACLE_SOIL, 12.0, MapColor.TERRACOTTA_CYAN, SoundType.WET_GRASS, 0);
    public static final DeferredBlock<ShorePlantBlock> BONE_FAN = plant("bone_fan", BARNACLE_SOIL, 5.0, MapColor.TERRACOTTA_WHITE, SoundType.BONE_BLOCK, 0);
    public static final DeferredBlock<ShorePlantBlock> PEARL_BELLS = plant("pearl_bells", TALL_PEARLGRASS_SOIL, 11.0, MapColor.SNOW, SoundType.GRASS, 3);
    public static final DeferredBlock<ShorePlantBlock> DOWNS_FERN = plant("downs_fern", TALL_PEARLGRASS_SOIL, 13.0, MapColor.COLOR_LIGHT_GRAY, SoundType.GRASS, 0);
    public static final DeferredBlock<ShorePlantBlock> TANGLE_SPROUTS = plant("tangle_sprouts", KNOTTED_CHORUS_SOIL, 4.0, MapColor.COLOR_MAGENTA, SoundType.NETHER_SPROUTS, 0);
    public static final DeferredBlock<ShorePlantBlock> ASH_BLOOM = plant("ash_bloom", SALT_REED_SOIL, 11.0, MapColor.COLOR_GRAY, SoundType.GRASS, 2);
    public static final DeferredBlock<ShorePlantBlock> SALT_BUDS = plant("salt_buds", SALT_REED_SOIL, 4.0, MapColor.COLOR_PINK, SoundType.SMALL_AMETHYST_BUD, 1);
    public static final DeferredBlock<ShorePlantBlock> DRIFTBLOOM = plant("driftbloom", TALL_PEARLGRASS_SOIL, 11.0, MapColor.COLOR_LIGHT_BLUE, SoundType.GRASS, 3);

    /** Tangle creeper: a violet vine hanging from chorus tangle boughs, with coral buds. */
    public static final DeferredBlock<HangingHeadBlock> TANGLE_CREEPER = Reg.block(BLOCKS, "tangle_creeper",
        p -> new HangingHeadBlock(p, FTShore::tangleCreeperPlant),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES).mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 2));
    public static final DeferredBlock<HangingBodyBlock> TANGLE_CREEPER_PLANT = Reg.block(BLOCKS, "tangle_creeper_plant",
        p -> new HangingBodyBlock(p, TANGLE_CREEPER::get),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 2));
    static { item(TANGLE_CREEPER); }

    public static final DeferredItem<Item> VOID_SALT = Reg.simpleItem(ITEMS, "void_salt");
    static { TAB.add(VOID_SALT); }
    public static final DeferredBlock<DropExperienceBlock> VOID_SALT_ORE = Reg.block(BLOCKS, "void_salt_ore",
        p -> new DropExperienceBlock(UniformInt.of(0, 2), p),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.COLOR_PINK).requiresCorrectToolForDrops());
    static { item(VOID_SALT_ORE); }
    public static final DeferredBlock<Block> VOID_SALT_BLOCK = Reg.block(BLOCKS, "void_salt_block", Block::new,
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE).mapColor(MapColor.COLOR_PINK).requiresCorrectToolForDrops());
    static { item(VOID_SALT_BLOCK); }

    public static final DeferredHolder<Feature<?>, ShorePieceFeature> SHORE_PIECE = FEATURES.register("shore_piece",
        () -> new ShorePieceFeature(ShorePieceFeature.Config.CODEC));

    private static DeferredBlock<ShorePlantBlock> plant(String name, TagKey<Block> soil, double height, MapColor color, SoundType sound, int light) {
        DeferredBlock<ShorePlantBlock> b = Reg.block(BLOCKS, name,
            p -> new ShorePlantBlock(p, soil, dev.finisterrae.port.Shapes26.column(12.0, 0.0, height)),
            () -> BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().replaceable().sound(sound)
                .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> light).pushReaction(PushReaction.DESTROY));
        item(b);
        return b;
    }

    private static Block tangleCreeperPlant() {
        return TANGLE_CREEPER_PLANT.get();
    }

    private static Block driftRootsPlant() {
        return DRIFT_ROOTS_PLANT.get();
    }

    private static void item(DeferredBlock<? extends Block> b) {
        DeferredItem<BlockItem> i = ITEMS.registerSimpleBlockItem(b);
        TAB.add(i);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(FTShore::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            for (DeferredItem<? extends Item> i : TAB) {
                event.accept(i.get());
            }
        }
    }

    private FTShore() {}
}
