package dev.finisterrae.phasef.landmark;

import dev.finisterrae.world.gen.SettingsFeature;
import com.mojang.serialization.MapCodec;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.shore.HangingBodyBlock;
import dev.finisterrae.phasef.shore.HangingHeadBlock;
import dev.finisterrae.phasef.shore.SaltReedsBlock;
import dev.finisterrae.phasef.shore.ShorePlantBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The biome landmark pass: the drifting stones the landmarks are built from, the plants that grow on and under them,
 * and the landmark feature itself. Which landmark grows in which biome, how often, how big and from which blocks is all
 * datapack JSON (data/finisterrae/worldgen/configured_feature/landmark_*.json and placed_feature/landmark_*.json).
 */
public final class FTLandmarks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, FinisTerrae.MODID);
    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    /** Everything the landmark plants may root in. */
    public static final TagKey<Block> PLANT_SOIL = TagKey.create(Registries.BLOCK, FinisTerrae.id("landmark_plant_soil"));

    // ---------------- stones ----------------
    public static final DeferredBlock<DriftBlock> PEARLSTONE = drift("pearlstone", Blocks.CALCITE, MapColor.TERRACOTTA_WHITE, 6, 8, 0.05, 0);
    public static final DeferredBlock<DriftBlock> DRIFTSTONE = drift("driftstone", Blocks.TUFF, MapColor.TERRACOTTA_LIGHT_BLUE, 6, 8, 0, 0);
    public static final DeferredBlock<DriftBlock> BLOOM_CAP = drift("bloom_cap", Blocks.RED_MUSHROOM_BLOCK, MapColor.TERRACOTTA_PINK, 3, 5, 0, 3);
    public static final DeferredBlock<Block> BLOOM_STEM = plain("bloom_stem", Blocks.MUSHROOM_STEM, MapColor.WOOL, 0);
    public static final DeferredBlock<DriftBlock> CHORUS_PITH = drift("chorus_pith", Blocks.WARPED_WART_BLOCK, MapColor.COLOR_PURPLE, 6, 6, 0, 0);
    public static final DeferredBlock<DriftBlock> STREAKED_CHALK = drift("streaked_chalk", Blocks.DRIPSTONE_BLOCK, MapColor.QUARTZ, 6, 9, 0.03, 0);
    public static final DeferredBlock<DriftBlock> CHORUS_CRAG = drift("chorus_crag", Blocks.END_STONE, MapColor.TERRACOTTA_MAGENTA, 5, 6, 0.03, 0);
    public static final DeferredBlock<DriftBlock> FUSED_ASH_GLASS = drift("fused_ash_glass", Blocks.AMETHYST_BLOCK, MapColor.COLOR_GRAY, 6, 6, 0, 0);
    public static final DeferredBlock<DriftBlock> STRATA_STONE = BLOCKS.registerBlock("strata_stone",
        p -> new DriftBlock(p, 5, 14, 0, true),
        () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA).mapColor(MapColor.TERRACOTTA_ORANGE));
    static { item(STRATA_STONE); }
    public static final DeferredBlock<Block> EMBER_CRUST = plain("ember_crust", Blocks.MAGMA_BLOCK, MapColor.NETHER, 4);
    public static final DeferredBlock<DriftBlock> WEATHERED_BONE = drift("weathered_bone", Blocks.BONE_BLOCK, MapColor.SAND, 6, 8, 0, 0);
    public static final DeferredBlock<DriftBlock> INK_CAP = drift("ink_cap", Blocks.BROWN_MUSHROOM_BLOCK, MapColor.COLOR_BLACK, 6, 5, 0.1, 0);
    public static final DeferredBlock<DriftBlock> SEPIA_SHALE = drift("sepia_shale", Blocks.DEEPSLATE, MapColor.COLOR_BROWN, 6, 9, 0, 0);
    public static final DeferredBlock<DriftBlock> NACRE = drift("nacre", Blocks.POLISHED_DIORITE, MapColor.QUARTZ, 8, 4, 0.06, 0);
    public static final DeferredBlock<DriftBlock> BRINE_CRUST = drift("brine_crust", Blocks.DIORITE, MapColor.TERRACOTTA_WHITE, 6, 10, 0, 0);
    public static final DeferredBlock<DriftBlock> CONCH_SHELL = drift("conch_shell", Blocks.CALCITE, MapColor.TERRACOTTA_PINK, 4, 5, 0, 0);
    public static final DeferredBlock<DriftBlock> UNDERGLOW_ROCK = drift("underglow_rock", Blocks.BLACKSTONE, MapColor.COLOR_BLUE, 6, 9, 0, 2);
    public static final DeferredBlock<DriftBlock> HALO_STONE = drift("halo_stone", Blocks.SANDSTONE, MapColor.GOLD, 6, 6, 0, 0);
    public static final DeferredBlock<DriftBlock> FALLOW_LOAM = drift("fallow_loam", Blocks.ROOTED_DIRT, MapColor.DIRT, 5, 8, 0, 0);

    // ---------------- ground plants ----------------
    public static final DeferredBlock<ShorePlantBlock> PEARL_PUFFS = plant("pearl_puffs", 8, 0, MapColor.SNOW, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> SEA_THRIFT = plant("sea_thrift", 12, 0, MapColor.COLOR_PINK, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> CAP_SPROUTS = plant("cap_sprouts", 7, 0, MapColor.TERRACOTTA_PINK, SoundType.FUNGUS);
    public static final DeferredBlock<ShorePlantBlock> CURL_FERN = plant("curl_fern", 13, 4, MapColor.COLOR_MAGENTA, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> CLIFF_BELL = plant("cliff_bell", 12, 8, MapColor.COLOR_ORANGE, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> CINDER_GRASS = plant("cinder_grass", 12, 0, MapColor.COLOR_GRAY, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> EMBER_CUP = plant("ember_cup", 9, 10, MapColor.COLOR_ORANGE, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> ASH_THORN = plant("ash_thorn", 13, 0, MapColor.COLOR_BLACK, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> WISP_GRASS = plant("wisp_grass", 12, 0, MapColor.COLOR_LIGHT_GRAY, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> COAL_MOSS = plant("coal_moss", 5, 4, MapColor.COLOR_BLACK, SoundType.MOSS);
    public static final DeferredBlock<ShorePlantBlock> SMOKE_BLOOM = plant("smoke_bloom", 13, 7, MapColor.COLOR_RED, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> BONE_FERN = plant("bone_fern", 13, 0, MapColor.SAND, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> QUILL_GRASS = plant("quill_grass", 13, 0, MapColor.COLOR_BROWN, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> INK_LILY = plant("ink_lily", 12, 0, MapColor.COLOR_BLACK, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> OSSICLE_GRASS = plant("ossicle_grass", 10, 0, MapColor.SAND, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> SHELL_FAN = plant("shell_fan", 10, 0, MapColor.TERRACOTTA_PINK, SoundType.WET_GRASS);
    public static final DeferredBlock<ShorePlantBlock> SALT_ANEMONE = plant("salt_anemone", 9, 0, MapColor.TERRACOTTA_WHITE, SoundType.WET_GRASS);
    public static final DeferredBlock<ShorePlantBlock> TIDE_WORT = plant("tide_wort", 12, 7, MapColor.COLOR_CYAN, SoundType.WET_GRASS);
    public static final DeferredBlock<ShorePlantBlock> URCHIN_CLUSTER = plant("urchin_cluster", 7, 0, MapColor.COLOR_PURPLE, SoundType.WET_GRASS);
    public static final DeferredBlock<ShorePlantBlock> HALO_MOSS = plant("halo_moss", 5, 0, MapColor.GOLD, SoundType.MOSS);
    public static final DeferredBlock<ShorePlantBlock> STAR_LILY = plant("star_lily", 12, 8, MapColor.COLOR_YELLOW, SoundType.GRASS);
    public static final DeferredBlock<ShorePlantBlock> PALE_TOADSTOOL = plant("pale_toadstool", 9, 0, MapColor.WOOL, SoundType.FUNGUS);

    // ---------------- wall plants: clings to any side of a block, like glow lichen ----------------
    public static final DeferredBlock<GlowLichenBlock> CLIFF_LICHEN = BLOCKS.registerBlock("cliff_lichen", GlowLichenBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).replaceable().noCollision().strength(0.2F)
            .sound(SoundType.GLOW_LICHEN).ignitedByLava().pushReaction(PushReaction.POPPED));
    static { item(CLIFF_LICHEN); }

    // ---------------- two block tall plants ----------------
    public static final DeferredBlock<SaltReedsBlock> LANTERN_REED = tall("lantern_reed", 10, MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<SaltReedsBlock> VEIL_GRASS = tall("veil_grass", 0, MapColor.WOOL);
    public static final DeferredBlock<SaltReedsBlock> HOOK_SPROUTS = tall("hook_sprouts", 0, MapColor.COLOR_MAGENTA);
    public static final DeferredBlock<SaltReedsBlock> MARROW_STALK = tall("marrow_stalk", 0, MapColor.COLOR_PINK);
    public static final DeferredBlock<SaltReedsBlock> LACE_WEED = tall("lace_weed", 0, MapColor.TERRACOTTA_WHITE);
    public static final DeferredBlock<SaltReedsBlock> PEARL_KELP = tall("pearl_kelp", 0, MapColor.COLOR_LIGHT_GREEN);

    // ---------------- hanging plants: the tip, then the body it leaves behind ----------------
    public static final DeferredBlock<HangingHeadBlock> TASSEL_VINE = BLOCKS.registerBlock("tassel_vine",
        p -> new HangingHeadBlock(p, FTLandmarks::tasselVinePlant), () -> hangProps(7, MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<HangingBodyBlock> TASSEL_VINE_PLANT = BLOCKS.registerBlock("tassel_vine_plant",
        p -> new HangingBodyBlock(p, TASSEL_VINE::get), () -> bodyProps(7, MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<HangingHeadBlock> POD_LANTERN = BLOCKS.registerBlock("pod_lantern",
        p -> new HangingHeadBlock(p, FTLandmarks::podLanternPlant), () -> hangProps(10, MapColor.COLOR_ORANGE));
    public static final DeferredBlock<HangingBodyBlock> POD_LANTERN_PLANT = BLOCKS.registerBlock("pod_lantern_plant",
        p -> new HangingBodyBlock(p, POD_LANTERN::get), () -> bodyProps(0, MapColor.COLOR_PURPLE));
    public static final DeferredBlock<HangingHeadBlock> INK_DRIP = BLOCKS.registerBlock("ink_drip",
        p -> new HangingHeadBlock(p, FTLandmarks::inkDripPlant), () -> hangProps(0, MapColor.COLOR_BLACK));
    public static final DeferredBlock<HangingBodyBlock> INK_DRIP_PLANT = BLOCKS.registerBlock("ink_drip_plant",
        p -> new HangingBodyBlock(p, INK_DRIP::get), () -> bodyProps(0, MapColor.COLOR_BLACK));
    public static final DeferredBlock<HangingHeadBlock> LANTERN_BULB = BLOCKS.registerBlock("lantern_bulb",
        p -> new HangingHeadBlock(p, FTLandmarks::lanternBulbPlant), () -> hangProps(12, MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<HangingBodyBlock> LANTERN_BULB_PLANT = BLOCKS.registerBlock("lantern_bulb_plant",
        p -> new HangingBodyBlock(p, LANTERN_BULB::get), () -> bodyProps(0, MapColor.COLOR_BLUE));
    public static final DeferredBlock<HangingHeadBlock> CHORUS_TASSEL = BLOCKS.registerBlock("chorus_tassel",
        p -> new HangingHeadBlock(p, FTLandmarks::chorusTasselPlant), () -> hangProps(0, MapColor.COLOR_PURPLE));
    public static final DeferredBlock<HangingBodyBlock> CHORUS_TASSEL_PLANT = BLOCKS.registerBlock("chorus_tassel_plant",
        p -> new HangingBodyBlock(p, CHORUS_TASSEL::get), () -> bodyProps(0, MapColor.COLOR_PURPLE));
    public static final DeferredBlock<HangingHeadBlock> SHADE_MOSS = BLOCKS.registerBlock("shade_moss",
        p -> new HangingHeadBlock(p, FTLandmarks::shadeMossPlant), () -> hangProps(0, MapColor.COLOR_BLUE));
    public static final DeferredBlock<HangingBodyBlock> SHADE_MOSS_PLANT = BLOCKS.registerBlock("shade_moss_plant",
        p -> new HangingBodyBlock(p, SHADE_MOSS::get), () -> bodyProps(0, MapColor.COLOR_BLUE));
    public static final DeferredBlock<HangingHeadBlock> ROOT_TASSEL = BLOCKS.registerBlock("root_tassel",
        p -> new HangingHeadBlock(p, FTLandmarks::rootTasselPlant), () -> hangProps(0, MapColor.TERRACOTTA_WHITE));
    public static final DeferredBlock<HangingBodyBlock> ROOT_TASSEL_PLANT = BLOCKS.registerBlock("root_tassel_plant",
        p -> new HangingBodyBlock(p, ROOT_TASSEL::get), () -> bodyProps(0, MapColor.TERRACOTTA_WHITE));
    static {
        item(TASSEL_VINE);
        item(POD_LANTERN);
        item(INK_DRIP);
        item(LANTERN_BULB);
        item(CHORUS_TASSEL);
        item(SHADE_MOSS);
        item(ROOT_TASSEL);
    }

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<SettingsFeature.Placed<LandmarkFeature.Config>>> LANDMARK = FEATURES.register("landmark",
        () -> new LandmarkFeature(LandmarkFeature.Config.CODEC).codec());

    private static DeferredBlock<DriftBlock> drift(String name, Block kin, MapColor color, int bands, double scale, double rise, int light) {
        DeferredBlock<DriftBlock> b = BLOCKS.registerBlock(name, p -> new DriftBlock(p, bands, scale, rise, false),
            () -> BlockBehaviour.Properties.ofFullCopy(kin).mapColor(color).lightLevel(s -> light));
        item(b);
        return b;
    }

    private static DeferredBlock<Block> plain(String name, Block kin, MapColor color, int light) {
        DeferredBlock<Block> b = BLOCKS.registerBlock(name, Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(kin).mapColor(color).lightLevel(s -> light));
        item(b);
        return b;
    }

    private static DeferredBlock<ShorePlantBlock> plant(String name, double height, int light, MapColor color, SoundType sound) {
        DeferredBlock<ShorePlantBlock> b = BLOCKS.registerBlock(name,
            p -> new ShorePlantBlock(p, PLANT_SOIL, Block.column(12.0, 0.0, height)),
            () -> BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().replaceable().sound(sound)
                .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> light).pushReaction(PushReaction.POPPED));
        item(b);
        return b;
    }

    private static DeferredBlock<SaltReedsBlock> tall(String name, int light, MapColor color) {
        DeferredBlock<SaltReedsBlock> b = BLOCKS.registerBlock(name, p -> new SaltReedsBlock(p, PLANT_SOIL),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(color).lightLevel(s -> light));
        TAB.add(ITEMS.registerItem(name, p -> new DoubleHighBlockItem(b.get(), p), p -> p.useBlockDescriptionPrefix()));
        return b;
    }

    private static BlockBehaviour.Properties hangProps(int light, MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES).mapColor(color).sound(SoundType.HANGING_ROOTS)
            .lightLevel(s -> light);
    }

    private static BlockBehaviour.Properties bodyProps(int light, MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT).mapColor(color).sound(SoundType.HANGING_ROOTS)
            .lightLevel(s -> light);
    }

    private static Block tasselVinePlant() {
        return TASSEL_VINE_PLANT.get();
    }

    private static Block podLanternPlant() {
        return POD_LANTERN_PLANT.get();
    }

    private static Block inkDripPlant() {
        return INK_DRIP_PLANT.get();
    }

    private static Block lanternBulbPlant() {
        return LANTERN_BULB_PLANT.get();
    }

    private static Block chorusTasselPlant() {
        return CHORUS_TASSEL_PLANT.get();
    }

    private static Block shadeMossPlant() {
        return SHADE_MOSS_PLANT.get();
    }

    private static Block rootTasselPlant() {
        return ROOT_TASSEL_PLANT.get();
    }

    private static void item(DeferredBlock<? extends Block> b) {
        TAB.add(ITEMS.registerSimpleBlockItem(b));
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURES.register(modBus);
        VoidBrine.register(modBus);
        modBus.addListener(FTLandmarks::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            for (DeferredItem<? extends Item> i : TAB) {
                event.accept(i.get());
            }
        }
    }

    private FTLandmarks() {}
}
