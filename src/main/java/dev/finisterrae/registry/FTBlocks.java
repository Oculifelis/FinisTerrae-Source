package dev.finisterrae.registry;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.block.PearlgrassBlock;
import dev.finisterrae.block.TidebloomBlock;
import dev.finisterrae.block.VoidGlassBlock;
import dev.finisterrae.block.VoidKelpBlock;
import dev.finisterrae.block.VoidKelpPlantBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FTBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    public static final DeferredBlock<Block> VOIDSLATE = cube("voidslate", Blocks.DEEPSLATE_TILES, 0);
    public static final DeferredBlock<Block> POLISHED_VOIDSLATE = cube("polished_voidslate", Blocks.POLISHED_DEEPSLATE, 0);
    public static final DeferredBlock<Block> VOIDSLATE_BRICKS = cube("voidslate_bricks", Blocks.POLISHED_BLACKSTONE_BRICKS, 0);
    public static final DeferredBlock<Block> CHISELED_VOIDSLATE = cube("chiseled_voidslate", Blocks.CHISELED_DEEPSLATE, 6);
    public static final DeferredBlock<Block> RUNE_VOIDSLATE = cube("rune_voidslate", Blocks.DEEPSLATE_TILES, 7);
    public static final DeferredBlock<Block> ROSE_RUNE_VOIDSLATE = cube("rose_rune_voidslate", Blocks.DEEPSLATE_TILES, 7);
    public static final DeferredBlock<Block> AETHER_MARBLE = cube("aether_marble", Blocks.CALCITE, 0);
    public static final DeferredBlock<RotatedPillarBlock> AETHER_PILLAR = reg("aether_pillar", RotatedPillarBlock::new, Blocks.QUARTZ_PILLAR, 0);
    public static final DeferredBlock<Block> VOID_GOLD = cube("void_gold", Blocks.GOLD_BLOCK, 0);
    public static final DeferredBlock<Block> VOID_IRON_BLOCK = cube("void_iron_block", Blocks.IRON_BLOCK, 0);
    public static final DeferredBlock<Block> LEVITATION_CRYSTAL = cube("levitation_crystal", Blocks.AMETHYST_BLOCK, 5);
    public static final DeferredBlock<Block> VOID_HEART = cube("void_heart", Blocks.SHROOMLIGHT, 15);
    public static final DeferredBlock<TransparentBlock> MEMBRANE = reg("membrane", TransparentBlock::new, Blocks.TINTED_GLASS, 0);
    public static final DeferredBlock<Block> GLOWVEIN_END_STONE = cube("glowvein_end_stone", Blocks.END_STONE, 6);
    public static final DeferredBlock<Block> VOID_FLOOR = cube("void_floor", Blocks.PURPUR_BLOCK, 0);
    public static final DeferredBlock<Block> VOID_TENDRIL = cube("void_tendril", Blocks.CHORUS_PLANT, 4);
    public static final DeferredBlock<Block> GLOW_CROWN = cube("glow_crown", Blocks.SEA_LANTERN, 15);
    public static final DeferredBlock<ColoredFallingBlock> VOID_SAND = reg("void_sand",
        p -> new ColoredFallingBlock(new ColorRGBA(0xFF3B3150), p), Blocks.SAND, 0);
    public static final DeferredBlock<VoidGlassBlock> VOID_GLASS = reg("void_glass", VoidGlassBlock::new, Blocks.GLASS, 0);

    // ---- End plants (Phase 2) ----
    public static final DeferredBlock<Block> PEARLGRASS_BLOCK = cube("pearlgrass_block", Blocks.END_STONE, 0);
    public static final DeferredBlock<PearlgrassBlock> PEARLGRASS = reg("pearlgrass", PearlgrassBlock::new, Blocks.SHORT_GRASS, 0);
    public static final DeferredBlock<TidebloomBlock> TIDEBLOOM = reg("tidebloom", TidebloomBlock::new, Blocks.DANDELION, 3);
    /** The kelp tip has no block item of its own: the void_kelp item places it. */
    public static final DeferredBlock<VoidKelpBlock> VOID_KELP = plant("void_kelp", VoidKelpBlock::new, Blocks.WEEPING_VINES, 4);
    public static final DeferredBlock<VoidKelpPlantBlock> VOID_KELP_PLANT = plant("void_kelp_plant", VoidKelpPlantBlock::new,
        Blocks.WEEPING_VINES_PLANT, 0);

    public static final DeferredBlock<StairBlock> VOIDSLATE_STAIRS = stairs("voidslate_stairs", VOIDSLATE);
    public static final DeferredBlock<SlabBlock> VOIDSLATE_SLAB = slab("voidslate_slab", VOIDSLATE);
    public static final DeferredBlock<WallBlock> VOIDSLATE_WALL = wall("voidslate_wall", VOIDSLATE);
    public static final DeferredBlock<StairBlock> POLISHED_VOIDSLATE_STAIRS = stairs("polished_voidslate_stairs", POLISHED_VOIDSLATE);
    public static final DeferredBlock<SlabBlock> POLISHED_VOIDSLATE_SLAB = slab("polished_voidslate_slab", POLISHED_VOIDSLATE);
    public static final DeferredBlock<WallBlock> POLISHED_VOIDSLATE_WALL = wall("polished_voidslate_wall", POLISHED_VOIDSLATE);
    public static final DeferredBlock<StairBlock> VOIDSLATE_BRICK_STAIRS = stairs("voidslate_brick_stairs", VOIDSLATE_BRICKS);
    public static final DeferredBlock<SlabBlock> VOIDSLATE_BRICK_SLAB = slab("voidslate_brick_slab", VOIDSLATE_BRICKS);
    public static final DeferredBlock<WallBlock> VOIDSLATE_BRICK_WALL = wall("voidslate_brick_wall", VOIDSLATE_BRICKS);
    /** The Void Citadel's roofs: 16 random looks like the bricks. */
    public static final DeferredBlock<Block> VOIDSLATE_ROOF_TILES = cube("voidslate_roof_tiles", Blocks.DEEPSLATE_TILES, 0);
    public static final DeferredBlock<StairBlock> VOIDSLATE_ROOF_TILE_STAIRS = stairs("voidslate_roof_tile_stairs", VOIDSLATE_ROOF_TILES);
    public static final DeferredBlock<SlabBlock> VOIDSLATE_ROOF_TILE_SLAB = slab("voidslate_roof_tile_slab", VOIDSLATE_ROOF_TILES);
    public static final DeferredBlock<StairBlock> AETHER_MARBLE_STAIRS = stairs("aether_marble_stairs", AETHER_MARBLE);
    public static final DeferredBlock<SlabBlock> AETHER_MARBLE_SLAB = slab("aether_marble_slab", AETHER_MARBLE);
    public static final DeferredBlock<WallBlock> AETHER_MARBLE_WALL = wall("aether_marble_wall", AETHER_MARBLE);
    public static final DeferredBlock<StairBlock> VOID_FLOOR_STAIRS = stairs("void_floor_stairs", VOID_FLOOR);
    public static final DeferredBlock<SlabBlock> VOID_FLOOR_SLAB = slab("void_floor_slab", VOID_FLOOR);

    // ---- Ashen Reach stone (Phase C) ----
    public static final DeferredBlock<Block> ASHEN_STONE = cube("ashen_stone", Blocks.BLACKSTONE, 0);
    public static final DeferredBlock<Block> POLISHED_ASHEN_STONE = cube("polished_ashen_stone", Blocks.POLISHED_BLACKSTONE, 0);
    public static final DeferredBlock<Block> ASHEN_BRICKS = cube("ashen_bricks", Blocks.POLISHED_BLACKSTONE_BRICKS, 0);
    public static final DeferredBlock<StairBlock> ASHEN_STONE_STAIRS = stairs("ashen_stone_stairs", ASHEN_STONE);
    public static final DeferredBlock<SlabBlock> ASHEN_STONE_SLAB = slab("ashen_stone_slab", ASHEN_STONE);
    public static final DeferredBlock<WallBlock> ASHEN_STONE_WALL = wall("ashen_stone_wall", ASHEN_STONE);
    public static final DeferredBlock<StairBlock> POLISHED_ASHEN_STONE_STAIRS = stairs("polished_ashen_stone_stairs", POLISHED_ASHEN_STONE);
    public static final DeferredBlock<SlabBlock> POLISHED_ASHEN_STONE_SLAB = slab("polished_ashen_stone_slab", POLISHED_ASHEN_STONE);
    public static final DeferredBlock<WallBlock> POLISHED_ASHEN_STONE_WALL = wall("polished_ashen_stone_wall", POLISHED_ASHEN_STONE);
    public static final DeferredBlock<StairBlock> ASHEN_BRICK_STAIRS = stairs("ashen_brick_stairs", ASHEN_BRICKS);
    public static final DeferredBlock<SlabBlock> ASHEN_BRICK_SLAB = slab("ashen_brick_slab", ASHEN_BRICKS);
    public static final DeferredBlock<WallBlock> ASHEN_BRICK_WALL = wall("ashen_brick_wall", ASHEN_BRICKS);

    // ---- Chorus Tangle wood (Phase C): a normal and a bleached set ----
    public static final WoodSet CHORUS_TANGLE = new WoodSet("chorus_tangle", MapColor.COLOR_PURPLE, MapColor.TERRACOTTA_BLACK);
    public static final WoodSet BLEACHED_CHORUS_TANGLE = new WoodSet("bleached_chorus_tangle", MapColor.TERRACOTTA_WHITE,
        MapColor.TERRACOTTA_LIGHT_GRAY);
    public static final List<WoodSet> WOOD_SETS = List.of(CHORUS_TANGLE, BLEACHED_CHORUS_TANGLE);

    // ---- Rim Lichen (Phase C): vanilla glow lichen's block with the mod's art; light, spreading and shearing come with it ----
    public static final DeferredBlock<GlowLichenBlock> RIM_LICHEN = reg("rim_lichen", GlowLichenBlock::new, Blocks.GLOW_LICHEN, 0);

    public static final DeferredBlock<TransparentBlock> SPECTRAL_CHORUS_PLANKS = ghost("spectral_chorus_planks", SoundType.WOOD, 0);
    public static final DeferredBlock<TransparentBlock> GLOWING_SPECTRAL_CHORUS_PLANKS = ghost("glowing_spectral_chorus_planks",
        SoundType.WOOD, 7);
    public static final DeferredBlock<TransparentBlock> SPECTRAL_ROT = ghost("spectral_rot", SoundType.DEEPSLATE, 3);
    public static final DeferredBlock<TransparentBlock> GHOST_SAILCLOTH = ghost("ghost_sailcloth", SoundType.WOOL, 0);

    /** Lets the vanilla sign block entities accept the mod's signs. Mod bus. */
    public static void signBlocks(BlockEntityTypeAddBlocksEvent event) {
        for (WoodSet w : WOOD_SETS) {
            event.modify(net.minecraft.world.level.block.entity.BlockEntityTypes.SIGN, w.sign.get(), w.wallSign.get());
            event.modify(net.minecraft.world.level.block.entity.BlockEntityTypes.HANGING_SIGN, w.hangingSign.get(), w.wallHangingSign.get());
        }
    }

    /** One wood set: log, wood, stripped log and wood, planks and everything made from planks, as in vanilla's cherry set. */
    public static final class WoodSet {
        public final String name;
        public final BlockSetType setType;
        public final WoodType woodType;
        public final DeferredBlock<RotatedPillarBlock> log, wood, strippedLog, strippedWood;
        public final DeferredBlock<Block> planks;
        public final DeferredBlock<StairBlock> stairs;
        public final DeferredBlock<SlabBlock> slab;
        public final DeferredBlock<FenceBlock> fence;
        public final DeferredBlock<FenceGateBlock> fenceGate;
        public final DeferredBlock<DoorBlock> door;
        public final DeferredBlock<TrapDoorBlock> trapdoor;
        public final DeferredBlock<ButtonBlock> button;
        public final DeferredBlock<PressurePlateBlock> pressurePlate;
        public final DeferredBlock<StandingSignBlock> sign;
        public final DeferredBlock<WallSignBlock> wallSign;
        public final DeferredBlock<CeilingHangingSignBlock> hangingSign;
        public final DeferredBlock<WallHangingSignBlock> wallHangingSign;

        WoodSet(String name, MapColor woodColor, MapColor barkColor) {
            this.name = name;
            this.setType = BlockSetType.register(new BlockSetType(FinisTerrae.MODID + ":" + name));
            this.woodType = WoodType.register(new WoodType(FinisTerrae.MODID + ":" + name, setType));
            BlockSetType st = setType;
            WoodType wt = woodType;
            log = reg(name + "_log", RotatedPillarBlock::new, Blocks.OAK_LOG, barkColor);
            wood = reg(name + "_wood", RotatedPillarBlock::new, Blocks.OAK_WOOD, barkColor);
            strippedLog = reg("stripped_" + name + "_log", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_LOG, woodColor);
            strippedWood = reg("stripped_" + name + "_wood", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_WOOD, woodColor);
            planks = reg(name + "_planks", Block::new, Blocks.OAK_PLANKS, woodColor);
            DeferredBlock<Block> pl = planks;
            stairs = reg(name + "_stairs", p -> new StairBlock(pl.get().defaultBlockState(), p), Blocks.OAK_STAIRS, woodColor);
            slab = reg(name + "_slab", SlabBlock::new, Blocks.OAK_SLAB, woodColor);
            fence = reg(name + "_fence", FenceBlock::new, Blocks.OAK_FENCE, woodColor);
            fenceGate = reg(name + "_fence_gate", p -> new FenceGateBlock(wt, p), Blocks.OAK_FENCE_GATE, woodColor);
            door = BLOCKS.registerBlock(name + "_door", p -> new DoorBlock(st, p), () -> props(Blocks.OAK_DOOR, woodColor));
            DeferredBlock<DoorBlock> dr = door;
            TAB.add(FTItems.ITEMS.registerItem(name + "_door", p -> new DoubleHighBlockItem(dr.get(), p),
                p -> p.useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)));
            trapdoor = reg(name + "_trapdoor", p -> new TrapDoorBlock(st, p), Blocks.OAK_TRAPDOOR, woodColor);
            button = reg(name + "_button", p -> new ButtonBlock(st, 30, p), Blocks.OAK_BUTTON, null);
            pressurePlate = reg(name + "_pressure_plate", p -> new PressurePlateBlock(st, p), Blocks.OAK_PRESSURE_PLATE, woodColor);
            sign = BLOCKS.registerBlock(name + "_sign", p -> new StandingSignBlock(wt, p), () -> props(Blocks.OAK_SIGN, woodColor));
            DeferredBlock<StandingSignBlock> sg = sign;
            wallSign = BLOCKS.registerBlock(name + "_wall_sign", p -> new WallSignBlock(wt, p),
                () -> props(Blocks.OAK_WALL_SIGN, woodColor).overrideLootTable(sg.get().getLootTable())
                    .overrideDescription(sg.get().getDescriptionId()));
            hangingSign = BLOCKS.registerBlock(name + "_hanging_sign", p -> new CeilingHangingSignBlock(wt, p),
                () -> props(Blocks.OAK_HANGING_SIGN, woodColor));
            DeferredBlock<CeilingHangingSignBlock> hs = hangingSign;
            wallHangingSign = BLOCKS.registerBlock(name + "_wall_hanging_sign", p -> new WallHangingSignBlock(wt, p),
                () -> props(Blocks.OAK_WALL_HANGING_SIGN, woodColor).overrideLootTable(hs.get().getLootTable())
                    .overrideDescription(hs.get().getDescriptionId()));
            DeferredBlock<WallSignBlock> ws = wallSign;
            DeferredBlock<WallHangingSignBlock> whs = wallHangingSign;
            TAB.add(FTItems.ITEMS.registerItem(name + "_sign", p -> new StandingAndWallBlockItem(sg.get(), ws.get(), Direction.DOWN, p),
                p -> p.stacksTo(16).useBlockDescriptionPrefix().signText()
                    .cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)));
            TAB.add(FTItems.ITEMS.registerItem(name + "_hanging_sign", p -> new HangingSignItem(hs.get(), whs.get(), p),
                p -> p.stacksTo(16).useBlockDescriptionPrefix().signText()
                    .cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS)));
        }

        private static BlockBehaviour.Properties props(Block kin, MapColor color) {
            BlockBehaviour.Properties q = BlockBehaviour.Properties.ofFullCopy(kin);
            return color == null ? q : q.mapColor(color);
        }

        private static <B extends Block> DeferredBlock<B> reg(String id, Function<BlockBehaviour.Properties, B> make, Block kin,
                                                              MapColor color) {
            DeferredBlock<B> b = BLOCKS.registerBlock(id, make, () -> props(kin, color));
            ResourceKey<ContextIntProvider> fuel = kin == Blocks.OAK_SLAB ? ContextIntProviders.COOKING_TIME_WOOD_SLABS
                : kin == Blocks.OAK_BUTTON ? ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL
                : ContextIntProviders.COOKING_TIME_WOOD_BLOCKS;
            TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b, p -> p.cookingFuel(fuel)));
            return b;
        }
    }

    private static DeferredBlock<TransparentBlock> ghost(String name, SoundType sound, int light) {
        DeferredBlock<TransparentBlock> b = BLOCKS.registerBlock(name, TransparentBlock::new, () -> {
            BlockBehaviour.Properties q = BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).sound(sound).strength(1.5F);
            return light > 0 ? q.lightLevel(s -> light) : q;
        });
        TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    private static <B extends Block> DeferredBlock<B> reg(String name, Function<BlockBehaviour.Properties, B> make, Block kin, int light) {
        DeferredBlock<B> b = BLOCKS.registerBlock(name, make, () -> {
            BlockBehaviour.Properties q = BlockBehaviour.Properties.ofFullCopy(kin);
            return light > 0 ? q.lightLevel(s -> light) : q;
        });
        TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    /** A block with no block item. */
    private static <B extends Block> DeferredBlock<B> plant(String name, Function<BlockBehaviour.Properties, B> make, Block kin, int light) {
        return BLOCKS.registerBlock(name, make, () -> {
            BlockBehaviour.Properties q = BlockBehaviour.Properties.ofFullCopy(kin);
            return light > 0 ? q.lightLevel(s -> light) : q;
        });
    }

    private static DeferredBlock<Block> cube(String name, Block kin, int light) {
        return reg(name, Block::new, kin, light);
    }

    private static DeferredBlock<StairBlock> stairs(String name, DeferredBlock<Block> base) {
        DeferredBlock<StairBlock> b = BLOCKS.registerBlock(name, p -> new StairBlock(base.get().defaultBlockState(), p),
            () -> BlockBehaviour.Properties.ofFullCopy(base.get()));
        TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    private static DeferredBlock<SlabBlock> slab(String name, DeferredBlock<Block> base) {
        DeferredBlock<SlabBlock> b = BLOCKS.registerBlock(name, SlabBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(base.get()));
        TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    private static DeferredBlock<WallBlock> wall(String name, DeferredBlock<Block> base) {
        DeferredBlock<WallBlock> b = BLOCKS.registerBlock(name, WallBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(base.get()).forceSolidOn());
        TAB.add(FTItems.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    private FTBlocks() {}
}
