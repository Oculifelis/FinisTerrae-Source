package dev.finisterrae.phasef.shore;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phased.FTPhaseD;
import dev.finisterrae.phasef.FTPhaseF;
import dev.finisterrae.registry.FTBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Every landmark of the six shore biomes, picked by kind. The placed features in data/finisterrae/worldgen/placed_feature
 * (shore_*.json) set where and how often each kind appears. Every piece keeps its writes within 23 blocks of its chunk's
 * centre, inside the generation region.
 * <ul>
 * <li>rim_band: the solid void sand band of Rimward Shallows, stepping down one block at the very edge (once per chunk).</li>
 * <li>serpent_bones: a half-buried Void Serpent skeleton of void bone with ribs and a skull.</li>
 * <li>barrow: a low pearlgrass turf mound crowned with nacre shell, with a loot chest buried inside.</li>
 * <li>lone_tree, tangle_tree: a small knotted chorus tangle tree (bleached or purple) with a crown of knotted chorus plants.</li>
 * <li>giant_tangle_tree: a 2x2 chorus tangle trunk with six boughs and buttress roots.</li>
 * <li>fallen_trunk: a bleached chorus tangle log lying on the ground.</li>
 * <li>salt_pillar, ashen_ruin: void salt ore pillars on ashen footings, and broken L-shaped ashen brick walls.</li>
 * <li>cliff_lanterns, shingle, keeper_ruin: glowing vines down cliff faces, black flint shingle at a cliff foot, a ruined hut.</li>
 * <li>raft, drift_roots, wreck, rift_anchor: floating rock rafts, roots under rafts, wreck debris, voidslate rune rings.</li>
 * <li>barnacle_rock, hummock, pearl_cairn: barnacled end stone boulders, pearlgrass mounds, nacre and chalk cairns.</li>
 * <li>knot_bush, tangle_arch: a low knotted chorus bush, a chorus tangle log arch.</li>
 * <li>salt_spikes, ash_cairn: short void salt spikes, an ashen stone cairn in ash lichen.</li>
 * <li>lantern_post, chalk_scree: a bleached post with a hanging lantern, bone chalk scree at cliff feet.</li>
 * <li>islet: a small floating pearlgrass rock beside the islands with roots below.</li>
 * </ul>
 */
public class ShorePieceFeature extends Feature<ShorePieceFeature.Config> {
    public record Config(String kind) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("kind").forGetter(Config::kind)
        ).apply(i, Config::new));
    }

    static final int REACH = 23;
    private static final ResourceKey<LootTable> BARROW_LOOT = ResourceKey.create(Registries.LOOT_TABLE, FinisTerrae.id("chests/shell_barrow"));
    /** Knotted chorus plant colour pairs (1-based): the two colours a tree or patch mixes. */
    /** Loot of the keeper's wake bier; only placed with Ars Moriendi loaded (its biome modifier carries the condition). */
    private static final ResourceKey<LootTable> WAKE_LOOT = ResourceKey.create(Registries.LOOT_TABLE, FinisTerrae.id("chests/keepers_wake"));
    private static final TagKey<Block> TANGLE_LOGS = TagKey.create(Registries.BLOCK, FinisTerrae.id("chorus_tangle_logs"));
    private static final TagKey<Block> BLEACHED_LOGS = TagKey.create(Registries.BLOCK, FinisTerrae.id("bleached_chorus_tangle_logs"));
    private static final int[][] PAIRS = {{1, 5}, {2, 3}, {4, 6}};

    public ShorePieceFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        Piece p = new Piece(ctx.level(), ctx.random(), ctx.origin());
        return switch (ctx.config().kind()) {
            case "rim_band" -> p.rimBand();
            case "serpent_bones" -> p.serpentBones();
            case "barrow" -> p.barrow();
            case "lone_tree" -> p.knotTree(true, 4 + p.r.nextInt(3), 1);
            case "tangle_tree" -> p.knotTree(false, 4 + p.r.nextInt(3), 1 + p.r.nextInt(2));
            case "giant_tangle_tree" -> p.giantTree();
            case "fallen_trunk" -> p.fallenTrunk();
            case "salt_pillar" -> p.saltPillar();
            case "ashen_ruin" -> p.ashenRuin();
            case "cliff_lanterns" -> p.cliffLanterns();
            case "shingle" -> p.shingle();
            case "keeper_ruin" -> p.keeperRuin();
            case "raft" -> p.raft();
            case "drift_roots" -> p.driftRoots();
            case "wreck" -> p.wreck();
            case "rift_anchor" -> p.riftAnchor();
            case "barnacle_rock" -> p.barnacleRock();
            case "hummock" -> p.hummock();
            case "pearl_cairn" -> p.pearlCairn();
            case "knot_bush" -> p.knotBush();
            case "tangle_arch" -> p.tangleArch();
            case "salt_spikes" -> p.saltSpikes();
            case "ash_cairn" -> p.ashCairn();
            case "lantern_post" -> p.lanternPost();
            case "chalk_scree" -> p.chalkScree();
            case "islet" -> p.islet();
            case "tide_pool" -> p.pool(FTBlocks.VOID_SAND.get(), FTBlocks.VOID_SAND.get(),
                FTShore.BRINE_WORT.get(), FTShore.BONE_FAN.get(), FTShore.RIM_BARNACLES.get());
            case "rim_stack" -> p.rimStack();
            case "dew_pond" -> p.pool(FTBlocks.PEARLGRASS_BLOCK.get(), FTPhaseD.BONE_CHALK.get(),
                FTShore.PEARL_BELLS.get(), FTShore.DOWNS_FERN.get(), FTShore.TALL_PEARLGRASS.get());
            case "chalk_outcrop" -> p.outcrop();
            case "downs_bush" -> p.downsBush();
            case "chorus_spire" -> p.chorusSpire();
            case "tangle_creepers" -> p.tangleCreepers();
            case "salt_vent" -> p.saltVent();
            case "ash_dune" -> p.ashDune();
            case "salt_arch" -> p.arch(FTShore.VOID_SALT_BLOCK.get(), FTBlocks.ASHEN_STONE.get(), FTShore.SALT_BUDS.get());
            case "chalk_arch" -> p.arch(FTPhaseD.BONE_CHALK.get(), FTPhaseD.BLACK_FLINT.get(), FTShore.TALLOW_GRASS.get());
            case "cairn_light" -> p.cairnLight();
            case "drift_tree" -> p.driftTree();
            case "floating_spire" -> p.floatingSpire();
            case "keeper_wake" -> p.keeperWake();
            default -> false;
        };
    }

    /** One placement: the level, the random source and the write window round the origin's chunk. */
    static final class Piece {
        final WorldGenLevel level;
        final RandomSource r;
        final BlockPos o;
        final int cx, cz;
        final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();

        Piece(WorldGenLevel level, RandomSource r, BlockPos o) {
            this.level = level;
            this.r = r;
            this.o = o;
            this.cx = ((o.getX() >> 4) << 4) + 8;
            this.cz = ((o.getZ() >> 4) << 4) + 8;
        }

        int top(int x, int z) {
            return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        }

        boolean isVoid(int x, int z) {
            return top(x, z) <= level.getMinBuildHeight();
        }

        boolean in(int x, int z) {
            return Math.abs(x - cx) <= REACH && Math.abs(z - cz) <= REACH;
        }

        BlockState get(int x, int y, int z) {
            return level.getBlockState(m.set(x, y, z));
        }

        /** Sets a block if in reach, whatever is there. */
        boolean put(int x, int y, int z, BlockState s) {
            if (!in(x, z) || y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight() - 1) {
                return false;
            }
            level.setBlock(m.set(x, y, z), s, 2);
            return true;
        }

        /** Sets a block only into air or a replaceable plant. */
        boolean soft(int x, int y, int z, BlockState s) {
            if (!in(x, z)) {
                return false;
            }
            BlockState at = get(x, y, z);
            if (!at.isAir() && !at.canBeReplaced()) {
                return false;
            }
            return put(x, y, z, s);
        }

        /** The ground top of a column, or Integer.MIN_VALUE over the void or on a non-solid surface. */
        int ground(int x, int z) {
            int t = top(x, z);
            if (t <= level.getMinBuildHeight() + 2) {
                return Integer.MIN_VALUE;
            }
            // Walk down through plants so the surface is the solid block under them.
            for (int i = 0; i < 4 && !get(x, t, z).isSolid(); i++) {
                t--;
            }
            return get(x, t, z).isSolid() ? t : Integer.MIN_VALUE;
        }

        BlockState log(Block b, Direction.Axis axis) {
            BlockState s = b.defaultBlockState();
            return s.hasProperty(RotatedPillarBlock.AXIS) ? s.setValue(RotatedPillarBlock.AXIS, axis) : s;
        }

        BlockState knot(int[] pair) {
            return FTShore.KNOTTED_CHORUS.get(pair[r.nextInt(2)] - 1).get().defaultBlockState();
        }

        // ---------------- Rimward Shallows ----------------

        boolean rimBand() {
            int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
            BlockState sand = FTBlocks.VOID_SAND.get().defaultBlockState();
            int placed = 0;
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    int x = x0 + dx, z = z0 + dz;
                    int t = top(x, z);
                    if (t <= level.getMinBuildHeight() + 4) {
                        continue;
                    }
                    if (!level.getBiome(m.set(x, t, z)).is(ResourceKey.create(Registries.BIOME, FinisTerrae.id("rimward_shallows")))) {
                        continue;
                    }
                    int d = edgeDistance(x, z, 6);
                    if (d < 0) {
                        continue;
                    }
                    int g = t;
                    while (g > t - 3 && !get(x, g, z).isSolid()) {
                        g--;
                    }
                    if (!get(x, g, z).isSolid()) {
                        continue;
                    }
                    if (d <= 2) {
                        // The very edge steps down one block.
                        for (int y = g + 1; y <= t; y++) {
                            put(x, y, z, Blocks.AIR.defaultBlockState());
                        }
                        put(x, g, z, Blocks.AIR.defaultBlockState());
                        g--;
                    }
                    for (int k = 0; k < 2; k++) {
                        int y = g - k;
                        BlockState at = get(x, y, z);
                        if (!(at.is(Blocks.END_STONE) || at.is(FTBlocks.VOID_SAND.get()) || at.is(FTBlocks.PEARLGRASS_BLOCK.get()))) {
                            break;
                        }
                        if (!get(x, y - 1, z).isSolid()) {
                            break;
                        }
                        put(x, y, z, sand);
                        placed++;
                    }
                }
            }
            return placed > 0;
        }

        /** Distance to open void along the 8 compass directions, up to max, or -1. */
        int edgeDistance(int x, int z, int max) {
            for (int d = 1; d <= max; d++) {
                for (int i = 0; i < 8; i++) {
                    int sx = i < 4 ? Direction.from2DDataValue(i).getStepX() : (i == 4 || i == 5 ? 1 : -1);
                    int sz = i < 4 ? Direction.from2DDataValue(i).getStepZ() : (i == 4 || i == 6 ? 1 : -1);
                    if (isVoid(x + sx * d, z + sz * d)) {
                        return d;
                    }
                }
            }
            return -1;
        }

        boolean serpentBones() {
            int len = 13 + r.nextInt(5);
            boolean alongX = r.nextBoolean();
            int sign = r.nextBoolean() ? 1 : -1;
            int ox = o.getX() - (alongX ? sign * len / 2 : 0), oz = o.getZ() - (alongX ? 0 : sign * len / 2);
            double phase = r.nextDouble() * 6.28;
            Block bone = FTPhaseF.VOID_BONE.get();
            Direction.Axis spineAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
            Direction.Axis ribAxis = alongX ? Direction.Axis.Z : Direction.Axis.X;
            int placed = 0;
            int hx = 0, hz = 0, hy = Integer.MIN_VALUE;
            for (int i = 0; i < len; i++) {
                int sway = (int) Math.round(Math.sin(i * 0.55 + phase) * 2.0);
                int x = ox + (alongX ? sign * i : sway), z = oz + (alongX ? sway : sign * i);
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    continue;
                }
                // Half buried: the spine dips into the ground and rises out of it in a slow wave.
                int y = g + (Math.sin(i * 0.4 + phase) > -0.2 ? 1 : 0);
                if (put(x, y, z, log(bone, spineAxis))) {
                    placed++;
                }
                if (i % 3 == 1 && i < len - 2) {
                    for (int s = -1; s <= 1; s += 2) {
                        int rx = x + (alongX ? 0 : s * 2), rz = z + (alongX ? s * 2 : 0);
                        int rg = ground(rx, rz);
                        if (rg == Integer.MIN_VALUE) {
                            continue;
                        }
                        soft(rx, rg + 1, rz, log(bone, Direction.Axis.Y));
                        soft(rx, rg + 2, rz, log(bone, Direction.Axis.Y));
                        int ix = x + (alongX ? 0 : s), iz = z + (alongX ? s : 0);
                        soft(ix, rg + 3, iz, log(bone, ribAxis));
                    }
                }
                hx = x;
                hz = z;
                hy = y;
            }
            if (hy != Integer.MIN_VALUE) {
                // The skull at the far end: a bone chalk jaw under a void bone crown.
                int fx = alongX ? sign : 0, fz = alongX ? 0 : sign;
                int sx = hx + fx * 2, sz = hz + fz * 2;
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        int x = sx + a, z = sz + b;
                        int g = ground(x, z);
                        if (g == Integer.MIN_VALUE) {
                            continue;
                        }
                        soft(x, g + 1, z, FTPhaseD.BONE_CHALK.get().defaultBlockState());
                        if (Math.abs(a) + Math.abs(b) < 2 || r.nextInt(3) > 0) {
                            soft(x, g + 2, z, log(bone, spineAxis));
                        }
                        placed++;
                    }
                }
            }
            return placed > 4;
        }

        // ---------------- Pearlgrass Downs ----------------

        boolean barrow() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 6) >= 0) {
                return false;
            }
            int rad = 2 + r.nextInt(2);
            int h = 1 + r.nextInt(2);
            BlockState turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            BlockState shell = FTPhaseF.NACRE_SHELL.get().defaultBlockState();
            for (int a = -rad - 1; a <= rad + 1; a++) {
                for (int b = -rad - 1; b <= rad + 1; b++) {
                    double d = Math.sqrt(a * a + b * b);
                    int layers = (int) Math.round((h + 0.6) * (1 - d / (rad + 1.2)));
                    if (layers <= 0) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE) {
                        continue;
                    }
                    for (int k = 1; k <= layers; k++) {
                        put(x, g + k, z, turf);
                    }
                    soft(x, g + layers + 1, z, Blocks.AIR.defaultBlockState());
                }
            }
            // The cache sits in the barrow's heart, under the turf.
            BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(r));
            put(x0, g0 + 1, z0, chest);
            RandomizableContainer.setBlockEntityLootTable(level, r, new BlockPos(x0, g0 + 1, z0), BARROW_LOOT);
            int crown = g0 + (int) Math.round(h + 0.6) + 1;
            put(x0, crown, z0, shell);
            put(x0, crown + 1, z0, shell);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (r.nextInt(3) > 0) {
                    int x = x0 + d.getStepX(), z = z0 + d.getStepZ();
                    int y = top(x, z) + 1;
                    soft(x, y, z, shell);
                }
            }
            return true;
        }

        // ---------------- Chorus tangle trees ----------------

        /** A small knotted tree: a trunk that steps sideways now and then, crowned with wood knots carrying knotted plants. */
        boolean knotTree(boolean bleached, int height, int spread) {
            int x = o.getX(), z = o.getZ();
            int g = ground(x, z);
            if (g == Integer.MIN_VALUE || !in(x, z)) {
                return false;
            }
            var set = bleached ? FTBlocks.BLEACHED_CHORUS_TANGLE : FTBlocks.CHORUS_TANGLE;
            Block logB = set.log.get(), woodB = set.wood.get();
            int[] pair = PAIRS[r.nextInt(PAIRS.length)];
            int y = g + 1;
            for (int i = 0; i < height; i++, y++) {
                if (i > 0 && i < height - 1 && r.nextFloat() < 0.35F) {
                    Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                    put(x, y, z, log(logB, Direction.Axis.Y));
                    x += d.getStepX();
                    z += d.getStepZ();
                    put(x, y, z, log(logB, d.getAxis()));
                    continue;
                }
                put(x, y, z, log(logB, Direction.Axis.Y));
            }
            crown(x, y - 1, z, woodB, pair, spread);
            return true;
        }

        /** Wood knots round a crown point, each touching the last, with knotted plants on every knot that has air above. */
        void crown(int x, int y, int z, Block woodB, int[] pair, int spread) {
            List<int[]> knots = new ArrayList<>();
            knots.add(new int[] {x, y, z});
            int tries = 3 + spread * 3;
            for (int i = 0; i < tries; i++) {
                int[] from = knots.get(r.nextInt(knots.size()));
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                int nx = from[0] + d.getStepX(), nz = from[2] + d.getStepZ(), ny = from[1] + (r.nextInt(3) == 0 ? 1 : 0);
                if (Math.abs(nx - x) > spread || Math.abs(nz - z) > spread) {
                    continue;
                }
                if (ny != from[1]) {
                    // A knot one higher stands on the one it grew from.
                    nx = from[0];
                    nz = from[2];
                }
                if (soft(nx, ny, nz, woodB.defaultBlockState())) {
                    knots.add(new int[] {nx, ny, nz});
                }
            }
            for (int[] k : knots) {
                if (get(k[0], k[1] + 1, k[2]).isAir() && r.nextInt(5) > 0) {
                    soft(k[0], k[1] + 1, k[2], knot(pair));
                }
            }
        }

        boolean giantTree() {
            int x0 = o.getX(), z0 = o.getZ();
            int g = Integer.MIN_VALUE;
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    int gg = ground(x0 + a, z0 + b);
                    if (gg == Integer.MIN_VALUE) {
                        return false;
                    }
                    g = Math.max(g, gg);
                }
            }
            if (edgeDistance(x0, z0, 8) >= 0) {
                return false;
            }
            var set = FTBlocks.CHORUS_TANGLE;
            Block logB = set.log.get(), woodB = set.wood.get();
            int[] pair = PAIRS[r.nextInt(PAIRS.length)];
            int height = 11 + r.nextInt(4);
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    int gg = ground(x0 + a, z0 + b);
                    for (int y = gg + 1; y <= g + height; y++) {
                        put(x0 + a, y, z0 + b, log(logB, Direction.Axis.Y));
                    }
                }
            }
            crown(x0, g + height + 1, z0, woodB, pair, 2);
            // Six boughs, each rising one block every two steps and ending in a knot cluster.
            double ang = r.nextDouble() * Math.PI * 2;
            for (int i = 0; i < 6; i++) {
                double a = ang + i * Math.PI / 3 + (r.nextDouble() - 0.5) * 0.5;
                double dx = Math.cos(a), dz = Math.sin(a);
                double bx = x0 + 0.5 + dx * 1.2, bz = z0 + 0.5 + dz * 1.2;
                int by = g + 7 + r.nextInt(4);
                int len = 4 + r.nextInt(2);
                Direction.Axis ax = Math.abs(dx) > Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;
                int lx = 0, lz = 0;
                for (int s = 1; s <= len; s++) {
                    lx = (int) Math.floor(bx + dx * s);
                    lz = (int) Math.floor(bz + dz * s);
                    if (s % 2 == 0) {
                        by++;
                    }
                    soft(lx, by, lz, log(logB, ax));
                }
                crown(lx, by, lz, woodB, pair, 2);
            }
            // Buttress roots from each side, sloping into the ground.
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int bx = x0 + (d.getStepX() > 0 ? 1 : 0) + d.getStepX();
                int bz = z0 + (d.getStepZ() > 0 ? 1 : 0) + d.getStepZ();
                if (d.getAxis() == Direction.Axis.X) {
                    bz += r.nextInt(2);
                } else {
                    bx += r.nextInt(2);
                }
                for (int s = 0; s < 3; s++) {
                    int x = bx + d.getStepX() * s, z = bz + d.getStepZ() * s;
                    int gg = ground(x, z);
                    if (gg == Integer.MIN_VALUE) {
                        break;
                    }
                    int h = 2 - s;
                    for (int k = 0; k <= h; k++) {
                        put(x, gg + 1 + k - (s == 2 ? 1 : 0), z, log(logB, k == h ? d.getAxis() : Direction.Axis.Y));
                    }
                }
            }
            return true;
        }

        boolean fallenTrunk() {
            int len = 4 + r.nextInt(3);
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Block logB = FTBlocks.BLEACHED_CHORUS_TANGLE.log.get();
            int[] pair = PAIRS[r.nextInt(PAIRS.length)];
            int x = o.getX(), z = o.getZ();
            int g0 = ground(x, z);
            if (g0 == Integer.MIN_VALUE) {
                return false;
            }
            int placed = 0;
            for (int s = 0; s < len; s++) {
                int px = x + d.getStepX() * s, pz = z + d.getStepZ() * s;
                int g = ground(px, pz);
                if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 2) {
                    break;
                }
                if (soft(px, g + 1, pz, log(logB, d.getAxis()))) {
                    placed++;
                    if (r.nextInt(4) == 0) {
                        soft(px, g + 2, pz, knot(pair));
                    }
                }
            }
            return placed >= 3;
        }

        // ---------------- Ashen Reach ----------------

        boolean saltPillar() {
            int x = o.getX(), z = o.getZ();
            int g = ground(x, z);
            if (g == Integer.MIN_VALUE || edgeDistance(x, z, 3) >= 0) {
                return false;
            }
            int h = 4 + r.nextInt(4);
            BlockState ore = FTShore.VOID_SALT_ORE.get().defaultBlockState();
            BlockState salt = FTShore.VOID_SALT_BLOCK.get().defaultBlockState();
            BlockState ash = FTBlocks.ASHEN_STONE.get().defaultBlockState();
            for (int k = 1; k <= h; k++) {
                put(x, g + k, z, ore);
            }
            put(x, g + h + 1, z, salt);
            if (r.nextBoolean()) {
                put(x, g + h + 2, z, salt);
            }
            // Ashen footings on two sides, and a crust of salt round the foot.
            Direction a = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Direction b = a.getClockWise();
            for (Direction d : new Direction[] {a, b}) {
                int fx = x + d.getStepX(), fz = z + d.getStepZ();
                int fg = ground(fx, fz);
                if (fg != Integer.MIN_VALUE) {
                    for (int k = 1; k <= 2; k++) {
                        put(fx, fg + k, fz, ash);
                    }
                }
            }
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (d != a && d != b) {
                    int fx = x + d.getStepX(), fz = z + d.getStepZ();
                    int fg = ground(fx, fz);
                    if (fg != Integer.MIN_VALUE) {
                        put(fx, fg, fz, salt);
                        if (r.nextBoolean()) {
                            soft(fx, fg + 1, fz, ore);
                        }
                    }
                }
            }
            return true;
        }

        boolean ashenRuin() {
            int x0 = o.getX(), z0 = o.getZ();
            if (ground(x0, z0) == Integer.MIN_VALUE || edgeDistance(x0, z0, 4) >= 0) {
                return false;
            }
            BlockState bricks = FTBlocks.ASHEN_BRICKS.get().defaultBlockState();
            BlockState polished = FTBlocks.POLISHED_ASHEN_STONE.get().defaultBlockState();
            BlockState slab = FTBlocks.ASHEN_BRICK_SLAB.get().defaultBlockState();
            Direction run = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Direction side = r.nextBoolean() ? run.getClockWise() : run.getCounterClockWise();
            int placed = 0;
            placed += wall(x0, z0, run, 9, bricks, polished, slab);
            placed += wall(x0, z0, side, 6, bricks, polished, slab);
            // Loose bricks scattered round the walls.
            for (int i = 0; i < 7; i++) {
                int x = x0 + r.nextInt(11) - 5, z = z0 + r.nextInt(11) - 5;
                int g = ground(x, z);
                if (g != Integer.MIN_VALUE) {
                    soft(x, g + 1, z, r.nextInt(3) == 0 ? slab : bricks);
                }
            }
            return placed > 4;
        }

        int wall(int x0, int z0, Direction d, int len, BlockState bricks, BlockState polished, BlockState slab) {
            int placed = 0;
            for (int s = 0; s < len; s++) {
                int x = x0 + d.getStepX() * s, z = z0 + d.getStepZ() * s;
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    break;
                }
                // Tallest near the corner, broken and lower toward the end.
                int h = Math.max(0, (int) Math.round(4.2 - s * 0.45 + r.nextInt(3) - 1));
                put(x, g, z, polished);
                for (int k = 1; k <= h; k++) {
                    put(x, g + k, z, bricks);
                    placed++;
                }
                if (h > 0 && r.nextInt(3) == 0) {
                    soft(x, g + h + 1, z, slab);
                }
            }
            return placed;
        }

        // ---------------- Lantern Cliffs ----------------

        boolean cliffLanterns() {
            int vines = 0;
            for (int t = 0; t < 40 && vines < 6; t++) {
                int x = o.getX() + r.nextInt(15) - 7, z = o.getZ() + r.nextInt(15) - 7;
                int g = top(x, z);
                if (g <= level.getMinBuildHeight() + 4) {
                    continue;
                }
                Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                int nx = x + d.getStepX(), nz = z + d.getStepZ();
                int ng = top(nx, nz);
                if (g - ng < 4 || !in(nx, nz)) {
                    continue;
                }
                // Hang down the face of (x, z) from inside the lower neighbour column.
                Direction face = d.getOpposite();
                BlockState vine = FTShore.CLIFF_LANTERN.get().defaultBlockState().setValue(MultifaceBlock.getFaceProperty(face), true);
                int len = 3 + r.nextInt(6);
                int y = g - 1 - r.nextInt(2);
                int placed = 0;
                for (int k = 0; k < len && y - k > ng; k++) {
                    int yy = y - k;
                    if (!get(nx, yy, nz).isAir() || !get(x, yy, z).isFaceSturdy(level, m.set(x, yy, z), d.getOpposite())) {
                        break;
                    }
                    put(nx, yy, nz, vine);
                    placed++;
                }
                if (placed > 0) {
                    vines++;
                }
            }
            return vines > 0;
        }

        boolean shingle() {
            // Look for a cliff foot: a column with a neighbour at least 4 higher close by.
            int fx = Integer.MIN_VALUE, fz = 0;
            for (int t = 0; t < 30 && fx == Integer.MIN_VALUE; t++) {
                int x = o.getX() + r.nextInt(13) - 6, z = o.getZ() + r.nextInt(13) - 6;
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    continue;
                }
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (top(x + d.getStepX() * 2, z + d.getStepZ() * 2) - g >= 4) {
                        fx = x;
                        fz = z;
                        break;
                    }
                }
            }
            if (fx == Integer.MIN_VALUE) {
                return false;
            }
            BlockState flint = FTPhaseD.BLACK_FLINT.get().defaultBlockState();
            BlockState barnacles = FTShore.RIM_BARNACLES.get().defaultBlockState();
            int rad = 3 + r.nextInt(2);
            int g0 = ground(fx, fz);
            int placed = 0;
            for (int a = -rad; a <= rad; a++) {
                for (int b = -rad; b <= rad; b++) {
                    if (a * a + b * b > rad * rad + r.nextInt(3)) {
                        continue;
                    }
                    int x = fx + a, z = fz + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 2 || !in(x, z)) {
                        continue;
                    }
                    put(x, g, z, flint);
                    placed++;
                    BlockState above = get(x, g + 1, z);
                    if (!above.isAir() && above.canBeReplaced()) {
                        put(x, g + 1, z, Blocks.AIR.defaultBlockState());
                    }
                    if (r.nextFloat() < 0.28F) {
                        soft(x, g + 1, z, barnacles);
                    }
                }
            }
            return placed > 0;
        }

        boolean keeperRuin() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 4) >= 0) {
                return false;
            }
            BlockState chalk = FTPhaseD.BONE_CHALK.get().defaultBlockState();
            BlockState planks = FTBlocks.BLEACHED_CHORUS_TANGLE.planks.get().defaultBlockState();
            BlockState slab = FTBlocks.BLEACHED_CHORUS_TANGLE.slab.get().defaultBlockState();
            int door = r.nextInt(4);
            int placed = 0;
            for (int a = -2; a <= 2; a++) {
                for (int b = -2; b <= 2; b++) {
                    boolean ring = Math.abs(a) == 2 || Math.abs(b) == 2;
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 2) {
                        continue;
                    }
                    if (!ring) {
                        // The floor inside the hut: chalk flags, partly lost.
                        if (r.nextInt(3) > 0) {
                            put(x, g, z, chalk);
                        }
                        for (int k = 1; k <= 3; k++) {
                            BlockState at = get(x, g0 + k, z);
                            if (!at.isAir() && (at.canBeReplaced() || !at.isSolid())) {
                                put(x, g0 + k, z, Blocks.AIR.defaultBlockState());
                            }
                        }
                        continue;
                    }
                    boolean doorway = (door == 0 && a == 0 && b == -2) || (door == 1 && a == 0 && b == 2)
                        || (door == 2 && a == -2 && b == 0) || (door == 3 && a == 2 && b == 0);
                    for (int y = g + 1; y <= g0; y++) {
                        put(x, y, z, chalk);
                    }
                    put(x, g0 + 1, z, chalk);
                    placed++;
                    if (doorway) {
                        continue;
                    }
                    boolean corner = Math.abs(a) == 2 && Math.abs(b) == 2;
                    int h = corner ? 3 : r.nextInt(4);
                    for (int k = 2; k <= h + 1; k++) {
                        put(x, g0 + k, z, planks);
                    }
                    if (!corner && h > 0 && r.nextInt(3) == 0) {
                        soft(x, g0 + h + 2, z, slab);
                    }
                }
            }
            return placed > 8;
        }

        // ---------------- Drift Isles ----------------

        /** A floating rock raft over open void, near the islands' level, with a pearlgrass top and roots underneath. */
        boolean raft() {
            int x0 = o.getX(), z0 = o.getZ();
            if (!isVoid(x0, z0)) {
                return false;
            }
            int near = Integer.MIN_VALUE;
            for (int d = 4; d <= 16 && near == Integer.MIN_VALUE; d += 4) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    int t = top(x0 + dir.getStepX() * d, z0 + dir.getStepZ() * d);
                    if (t > level.getMinBuildHeight() + 4) {
                        near = t;
                        break;
                    }
                }
            }
            if (near == Integer.MIN_VALUE) {
                return false;
            }
            int y0 = near - 3 + r.nextInt(5);
            double rx = 2.5 + r.nextDouble() * 2.5, rz = 2.0 + r.nextDouble() * 2.0;
            BlockState stone = Blocks.END_STONE.defaultBlockState();
            BlockState turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            int placed = 0;
            for (int a = -6; a <= 6; a++) {
                for (int b = -6; b <= 6; b++) {
                    double e = (a * a) / (rx * rx) + (b * b) / (rz * rz);
                    if (e > 1.0) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    if (!isVoid(x, z) || !in(x, z)) {
                        continue;
                    }
                    int thick = 1 + (int) Math.round((1 - e) * 2.5);
                    put(x, y0, z, turf);
                    for (int k = 1; k <= thick; k++) {
                        put(x, y0 - k, z, stone);
                    }
                    if (r.nextFloat() < 0.55F) {
                        hangRoots(x, y0 - thick - 1, z, 2 + r.nextInt(5));
                    }
                    if (r.nextFloat() < 0.2F) {
                        put(x, y0 + 1, z, FTBlocks.PEARLGRASS.get().defaultBlockState());
                    }
                    placed++;
                }
            }
            return placed > 6;
        }

        void hangRoots(int x, int y, int z, int len) {
            BlockState body = FTShore.DRIFT_ROOTS_PLANT.get().defaultBlockState();
            BlockState head = FTShore.DRIFT_ROOTS.get().defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, 20 + r.nextInt(5));
            int k = 0;
            while (k < len && get(x, y - k, z).isAir()) {
                k++;
            }
            for (int i = 0; i < k; i++) {
                put(x, y - i, z, i == k - 1 ? head : body);
            }
        }

        /** Roots hanging under the undersides of the islands round the origin. */
        boolean driftRoots() {
            int placed = 0;
            for (int t = 0; t < 28; t++) {
                int x = o.getX() + r.nextInt(15) - 7, z = o.getZ() + r.nextInt(15) - 7;
                if (!in(x, z)) {
                    continue;
                }
                int y = top(x, z);
                if (y <= level.getMinBuildHeight() + 4) {
                    continue;
                }
                int floor = Math.max(level.getMinBuildHeight() + 1, y - 48);
                while (y > floor && !get(x, y, z).isAir()) {
                    y--;
                }
                if (y <= floor || !get(x, y + 1, z).isFaceSturdy(level, m.set(x, y + 1, z), Direction.DOWN)) {
                    continue;
                }
                hangRoots(x, y, z, 2 + r.nextInt(5));
                placed++;
            }
            return placed > 0;
        }

        boolean wreck() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE) {
                return false;
            }
            var set = FTBlocks.BLEACHED_CHORUS_TANGLE;
            BlockState planks = set.planks.get().defaultBlockState();
            BlockState slab = set.slab.get().defaultBlockState();
            Block mastB = set.strippedLog.get();
            Direction run = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Direction side = run.getClockWise();
            int len = 5 + r.nextInt(2);
            // A tilted deck: the low end sinks into the ground.
            for (int s = 0; s < len; s++) {
                for (int w = 0; w < 2; w++) {
                    int x = x0 + run.getStepX() * s + side.getStepX() * w, z = z0 + run.getStepZ() * s + side.getStepZ() * w;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE || r.nextInt(6) == 0) {
                        continue;
                    }
                    int y = g + (s < 2 ? 0 : 1);
                    put(x, y, z, s == len - 1 ? slab : planks);
                }
            }
            // A broken mast with a cross spar and chains hanging from it.
            int mx = x0 + run.getStepX() * 2, mz = z0 + run.getStepZ() * 2;
            int mg = ground(mx, mz);
            if (mg == Integer.MIN_VALUE) {
                return true;
            }
            int mh = 3 + r.nextInt(4);
            for (int k = 1; k <= mh + 1; k++) {
                put(mx, mg + k, mz, log(mastB, Direction.Axis.Y));
            }
            int sy = mg + mh;
            BlockState chain = Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
            for (int s = -1; s <= 1; s += 2) {
                int sx = mx + side.getStepX() * s, sz = mz + side.getStepZ() * s;
                soft(sx, sy, sz, log(mastB, side.getAxis()));
                int len2 = 2 + r.nextInt(3);
                for (int k = 1; k <= len2 && get(sx, sy - k, sz).isAir(); k++) {
                    put(sx, sy - k, sz, chain);
                }
            }
            return true;
        }

        boolean riftAnchor() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE) {
                return false;
            }
            boolean alongX = r.nextBoolean();
            int cy = g0 + 7;
            BlockState slate = FTBlocks.VOIDSLATE.get().defaultBlockState();
            BlockState rune = FTBlocks.RUNE_VOIDSLATE.get().defaultBlockState();
            BlockState membrane = FTBlocks.MEMBRANE.get().defaultBlockState();
            int i = 0;
            for (int a = -3; a <= 3; a++) {
                for (int b = -3; b <= 3; b++) {
                    double d = Math.sqrt(a * a + b * b);
                    int x = x0 + (alongX ? a : 0), z = z0 + (alongX ? 0 : a);
                    int y = cy + b;
                    if (d > 2.5 && d <= 3.4) {
                        put(x, y, z, (i++ % 4 == 0) ? rune : slate);
                    } else if (d <= 2.5) {
                        put(x, y, z, membrane);
                    }
                }
            }
            // Two chains tie the ring down to the ground on either side.
            BlockState chain = Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
            for (int s = -2; s <= 2; s += 4) {
                int x = x0 + (alongX ? s : 0), z = z0 + (alongX ? 0 : s);
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    continue;
                }
                for (int y = cy - 3; y > g; y--) {
                    if (!get(x, y, z).isAir()) {
                        continue;
                    }
                    put(x, y, z, chain);
                }
                put(x, g, z, rune);
            }
            return true;
        }
        // ---------------- Density pass: small features ----------------

        /** Places a two block tall plant on (x, g, z) when both blocks above are free and the soil takes it. */
        void tall(int x, int g, int z, Block plant) {
            if (!in(x, z) || !get(x, g + 1, z).isAir() || !get(x, g + 2, z).isAir()) {
                return;
            }
            BlockState s = plant.defaultBlockState();
            if (!s.canSurvive(level, m.set(x, g + 1, z))) {
                return;
            }
            DoublePlantBlock.placeAt(level, s, new BlockPos(x, g + 1, z), 2);
        }

        boolean barnacleRock() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE) {
                return false;
            }
            double rad = 1.4 + r.nextDouble() * 1.4;
            BlockState stone = Blocks.END_STONE.defaultBlockState();
            BlockState sand = FTBlocks.VOID_SAND.get().defaultBlockState();
            BlockState barnacles = FTShore.RIM_BARNACLES.get().defaultBlockState();
            int placed = 0;
            int ir = (int) Math.ceil(rad);
            for (int a = -ir; a <= ir; a++) {
                for (int b = -ir; b <= ir; b++) {
                    for (int c = -1; c <= ir; c++) {
                        double d = Math.sqrt(a * a + b * b + c * c * 1.6);
                        if (d > rad + r.nextDouble() * 0.5) {
                            continue;
                        }
                        if (put(x0 + a, g0 + c, z0 + b, r.nextInt(3) == 0 ? sand : stone)) {
                            placed++;
                        }
                    }
                }
            }
            for (int a = -ir - 1; a <= ir + 1; a++) {
                for (int b = -ir - 1; b <= ir + 1; b++) {
                    int x = x0 + a, z = z0 + b;
                    int t = top(x, z);
                    if (r.nextFloat() < 0.45F && get(x, t, z).isSolid()) {
                        soft(x, t + 1, z, barnacles);
                    }
                }
            }
            return placed > 3;
        }

        boolean hummock() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 4) >= 0) {
                return false;
            }
            double rx = 2.5 + r.nextDouble() * 2.5, rz = 2.0 + r.nextDouble() * 2.0;
            int h = 1 + r.nextInt(2);
            BlockState turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            Block tallGrass = FTShore.TALL_PEARLGRASS.get();
            BlockState grass = FTBlocks.PEARLGRASS.get().defaultBlockState();
            BlockState bloom = FTBlocks.TIDEBLOOM.get().defaultBlockState();
            int placed = 0;
            for (int a = -6; a <= 6; a++) {
                for (int b = -6; b <= 6; b++) {
                    double e = (a * a) / (rx * rx) + (b * b) / (rz * rz);
                    if (e > 1.0) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 2) {
                        continue;
                    }
                    int layers = (int) Math.round(h * (1 - e) + 0.3);
                    for (int k = 1; k <= layers; k++) {
                        put(x, g + k, z, turf);
                    }
                    int y = g + layers;
                    for (int k = 1; k <= 2; k++) {
                        BlockState at = get(x, y + k, z);
                        if (!at.isAir() && at.canBeReplaced()) {
                            put(x, y + k, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                    float f = r.nextFloat();
                    if (f < 0.42F) {
                        tall(x, y, z, tallGrass);
                    } else if (f < 0.78F) {
                        soft(x, y + 1, z, grass);
                    } else if (f < 0.88F) {
                        soft(x, y + 1, z, bloom);
                    }
                    placed++;
                }
            }
            return placed > 6;
        }

        boolean pearlCairn() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 3) >= 0) {
                return false;
            }
            BlockState shell = FTPhaseF.NACRE_SHELL.get().defaultBlockState();
            BlockState chalk = FTPhaseD.BONE_CHALK.get().defaultBlockState();
            int h = 3 + r.nextInt(3);
            int x = x0, z = z0;
            for (int k = 1; k <= h; k++) {
                put(x, g0 + k, z, k == h || k % 2 == 0 ? shell : chalk);
                if (k == 2 && r.nextBoolean()) {
                    // The stack leans one step partway up.
                    Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                    x += d.getStepX();
                    z += d.getStepZ();
                    put(x, g0 + k, z, shell);
                }
            }
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int fx = x0 + d.getStepX(), fz = z0 + d.getStepZ();
                int fg = ground(fx, fz);
                if (fg != Integer.MIN_VALUE && r.nextInt(3) > 0) {
                    soft(fx, fg + 1, fz, r.nextBoolean() ? shell : chalk);
                }
            }
            for (int i = 0; i < 6; i++) {
                int fx = x0 + r.nextInt(7) - 3, fz = z0 + r.nextInt(7) - 3;
                int fg = ground(fx, fz);
                if (fg != Integer.MIN_VALUE) {
                    soft(fx, fg + 1, fz, FTBlocks.TIDEBLOOM.get().defaultBlockState());
                }
            }
            return true;
        }

        boolean knotBush() {
            int x = o.getX(), z = o.getZ();
            int g = ground(x, z);
            if (g == Integer.MIN_VALUE) {
                return false;
            }
            var set = r.nextInt(3) == 0 ? FTBlocks.BLEACHED_CHORUS_TANGLE : FTBlocks.CHORUS_TANGLE;
            put(x, g + 1, z, log(set.log.get(), Direction.Axis.Y));
            crown(x, g + 1, z, set.wood.get(), PAIRS[r.nextInt(PAIRS.length)], 1 + r.nextInt(2));
            return true;
        }

        boolean tangleArch() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 5) >= 0) {
                return false;
            }
            Direction run = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            int span = 5 + r.nextInt(4);
            int rise = 3 + r.nextInt(3);
            int ex = x0 + run.getStepX() * span, ez = z0 + run.getStepZ() * span;
            int g1 = ground(ex, ez);
            if (g1 == Integer.MIN_VALUE || Math.abs(g1 - g0) > 3) {
                return false;
            }
            Block logB = (r.nextBoolean() ? FTBlocks.CHORUS_TANGLE : FTBlocks.BLEACHED_CHORUS_TANGLE).log.get();
            int[] pair = PAIRS[r.nextInt(PAIRS.length)];
            int prevY = Integer.MIN_VALUE;
            for (int s = 0; s <= span; s++) {
                double t = s / (double) span;
                int base = (int) Math.round(g0 + (g1 - g0) * t);
                int y = base + 1 + (int) Math.round(Math.sin(t * Math.PI) * rise);
                int x = x0 + run.getStepX() * s, z = z0 + run.getStepZ() * s;
                if (s == 0 || s == span) {
                    // The feet go down to the ground.
                    for (int yy = base + 1; yy < y; yy++) {
                        put(x, yy, z, log(logB, Direction.Axis.Y));
                    }
                }
                if (prevY != Integer.MIN_VALUE && prevY != y) {
                    // Fill the climb between steps so the arch is one joined log.
                    int lo = Math.min(prevY, y), hi = Math.max(prevY, y);
                    int fx = y > prevY ? x : x - run.getStepX(), fz = y > prevY ? z : z - run.getStepZ();
                    for (int yy = lo; yy <= hi; yy++) {
                        put(fx, yy, fz, log(logB, Direction.Axis.Y));
                    }
                }
                put(x, y, z, log(logB, prevY == y ? run.getAxis() : Direction.Axis.Y));
                if (r.nextInt(3) == 0) {
                    soft(x, y + 1, z, knot(pair));
                }
                prevY = y;
            }
            return true;
        }

        boolean saltSpikes() {
            int x0 = o.getX(), z0 = o.getZ();
            if (ground(x0, z0) == Integer.MIN_VALUE) {
                return false;
            }
            BlockState ore = FTShore.VOID_SALT_ORE.get().defaultBlockState();
            BlockState salt = FTShore.VOID_SALT_BLOCK.get().defaultBlockState();
            int n = 3 + r.nextInt(5);
            int placed = 0;
            for (int i = 0; i < n; i++) {
                int x = x0 + r.nextInt(7) - 3, z = z0 + r.nextInt(7) - 3;
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    continue;
                }
                int h = 1 + r.nextInt(3);
                put(x, g, z, salt);
                for (int k = 1; k <= h; k++) {
                    put(x, g + k, z, k == h ? salt : ore);
                }
                placed++;
            }
            return placed > 0;
        }

        boolean ashCairn() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 3) >= 0) {
                return false;
            }
            BlockState stone = FTBlocks.ASHEN_STONE.get().defaultBlockState();
            BlockState polished = FTBlocks.POLISHED_ASHEN_STONE.get().defaultBlockState();
            BlockState slab = FTBlocks.ASHEN_BRICK_SLAB.get().defaultBlockState();
            BlockState lichen = FTPhaseF.ASH_LICHEN.get().defaultBlockState();
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE) {
                        continue;
                    }
                    put(x, g, z, lichen);
                    if (Math.abs(a) + Math.abs(b) == 1 && r.nextInt(3) > 0) {
                        put(x, g + 1, z, stone);
                    }
                }
            }
            int h = 2 + r.nextInt(3);
            for (int k = 1; k <= h; k++) {
                put(x0, g0 + k, z0, k % 2 == 0 ? polished : stone);
            }
            put(x0, g0 + h + 1, z0, slab);
            // A ring of ash lichen spreads round the cairn.
            for (int i = 0; i < 14; i++) {
                int x = x0 + r.nextInt(9) - 4, z = z0 + r.nextInt(9) - 4;
                int g = ground(x, z);
                if (g != Integer.MIN_VALUE && get(x, g, z).is(FTBlocks.ASHEN_STONE.get())) {
                    put(x, g, z, lichen);
                }
            }
            return true;
        }

        boolean lanternPost() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 2) >= 0) {
                return false;
            }
            Block postB = FTBlocks.BLEACHED_CHORUS_TANGLE.strippedLog.get();
            Direction arm = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            int h = 3 + r.nextInt(2);
            put(x0, g0, z0, FTPhaseD.BONE_CHALK.get().defaultBlockState());
            for (int k = 1; k <= h; k++) {
                put(x0, g0 + k, z0, log(postB, Direction.Axis.Y));
            }
            int ax = x0 + arm.getStepX(), az = z0 + arm.getStepZ();
            put(ax, g0 + h, az, log(postB, arm.getAxis()));
            if (get(ax, g0 + h - 1, az).isAir()) {
                put(ax, g0 + h - 1, az, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
            }
            return true;
        }

        boolean chalkScree() {
            BlockState chalk = FTPhaseD.BONE_CHALK.get().defaultBlockState();
            BlockState flint = FTPhaseD.BLACK_FLINT.get().defaultBlockState();
            int placed = 0;
            for (int t = 0; t < 24; t++) {
                int x = o.getX() + r.nextInt(13) - 6, z = o.getZ() + r.nextInt(13) - 6;
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE) {
                    continue;
                }
                boolean foot = false;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (top(x + d.getStepX() * 2, z + d.getStepZ() * 2) - g >= 3) {
                        foot = true;
                        break;
                    }
                }
                if (!foot && r.nextInt(4) > 0) {
                    continue;
                }
                put(x, g, z, r.nextInt(3) == 0 ? flint : chalk);
                if (r.nextInt(3) == 0) {
                    soft(x, g + 1, z, r.nextInt(3) == 0 ? flint : chalk);
                }
                placed++;
            }
            return placed > 0;
        }

        /** A small floating rock near the islands' level, with tall pearlgrass and tidebloom on top and roots below. */
        boolean islet() {
            int x0 = o.getX(), z0 = o.getZ();
            if (!isVoid(x0, z0)) {
                return false;
            }
            int near = Integer.MIN_VALUE;
            for (int d = 3; d <= 12 && near == Integer.MIN_VALUE; d += 3) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    int t = top(x0 + dir.getStepX() * d, z0 + dir.getStepZ() * d);
                    if (t > level.getMinBuildHeight() + 4) {
                        near = t;
                        break;
                    }
                }
            }
            if (near == Integer.MIN_VALUE) {
                return false;
            }
            int y0 = near - 6 + r.nextInt(12);
            double rad = 1.2 + r.nextDouble() * 1.3;
            BlockState stone = Blocks.END_STONE.defaultBlockState();
            BlockState turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            int placed = 0;
            for (int a = -3; a <= 3; a++) {
                for (int b = -3; b <= 3; b++) {
                    double d = Math.sqrt(a * a + b * b);
                    if (d > rad) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    if (!isVoid(x, z) || !in(x, z)) {
                        continue;
                    }
                    int thick = 1 + (int) Math.round((1 - d / rad) * 2.0);
                    put(x, y0, z, turf);
                    for (int k = 1; k <= thick; k++) {
                        put(x, y0 - k, z, stone);
                    }
                    if (r.nextFloat() < 0.6F) {
                        hangRoots(x, y0 - thick - 1, z, 2 + r.nextInt(4));
                    }
                    float f = r.nextFloat();
                    if (f < 0.3F) {
                        tall(x, y0, z, FTShore.TALL_PEARLGRASS.get());
                    } else if (f < 0.6F) {
                        put(x, y0 + 1, z, FTBlocks.PEARLGRASS.get().defaultBlockState());
                    } else if (f < 0.75F) {
                        put(x, y0 + 1, z, FTBlocks.TIDEBLOOM.get().defaultBlockState());
                    }
                    placed++;
                }
            }
            return placed > 2;
        }
    
        // ---------------- Content pass after round shore-3 ----------------

        /** Scatters plants on solid ground round (x0, z0) wherever each can live; two block plants go in whole. */
        int flora(int x0, int z0, int rad, int tries, Block... plants) {
            int placed = 0;
            for (int t = 0; t < tries; t++) {
                int x = x0 + r.nextInt(rad * 2 + 1) - rad, z = z0 + r.nextInt(rad * 2 + 1) - rad;
                if (!in(x, z)) {
                    continue;
                }
                int g = ground(x, z);
                if (g == Integer.MIN_VALUE || !get(x, g + 1, z).isAir()) {
                    continue;
                }
                Block b = plants[r.nextInt(plants.length)];
                if (b instanceof DoublePlantBlock) {
                    tall(x, g, z, b);
                    placed++;
                    continue;
                }
                BlockState s = b.defaultBlockState();
                if (s.canSurvive(level, m.set(x, g + 1, z)) && put(x, g + 1, z, s)) {
                    placed++;
                }
            }
            return placed;
        }

        /** A shallow pool sunk into flat ground: water two deep in the middle, a ring of rim blocks, plants round the edge. */
        boolean pool(Block rimB, Block bedB, Block... plants) {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 7) >= 0) {
                return false;
            }
            double rx = 2.0 + r.nextDouble() * 2.0, rz = 1.8 + r.nextDouble() * 1.6;
            for (int a = -6; a <= 6; a++) {
                for (int b = -6; b <= 6; b++) {
                    double e = (a * a) / (rx * rx) + (b * b) / (rz * rz);
                    if (e <= 1.8) {
                        int g = ground(x0 + a, z0 + b);
                        if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 1 || !in(x0 + a, z0 + b)) {
                            return false;
                        }
                    }
                }
            }
            BlockState water = Blocks.WATER.defaultBlockState(), air = Blocks.AIR.defaultBlockState();
            BlockState rim = rimB.defaultBlockState(), bed = bedB.defaultBlockState();
            for (int a = -6; a <= 6; a++) {
                for (int b = -6; b <= 6; b++) {
                    double e = (a * a) / (rx * rx) + (b * b) / (rz * rz);
                    int x = x0 + a, z = z0 + b;
                    if (e <= 1.0) {
                        int depth = e < 0.45 ? 2 : 1;
                        for (int k = 0; k < depth; k++) {
                            put(x, g0 - k, z, water);
                        }
                        put(x, g0 - depth, z, bed);
                        for (int k = 1; k <= 3; k++) {
                            put(x, g0 + k, z, air);
                        }
                    } else if (e <= 1.8) {
                        // The ring holds the water in at its level and the block under it.
                        put(x, g0, z, rim);
                        put(x, g0 - 1, z, bed);
                        BlockState above = get(x, g0 + 1, z);
                        if (!above.isAir() && !above.canBeReplaced()) {
                            continue;
                        }
                        put(x, g0 + 1, z, air);
                        if (r.nextFloat() < 0.55F) {
                            Block p = plants[r.nextInt(plants.length)];
                            if (p instanceof DoublePlantBlock) {
                                tall(x, g0, z, p);
                            } else if (p.defaultBlockState().canSurvive(level, m.set(x, g0 + 1, z))) {
                                put(x, g0 + 1, z, p.defaultBlockState());
                            }
                        }
                    }
                }
            }
            return true;
        }

        /** A tapering end stone stack banded with void sand, barnacles on its ledges and bone fans at its foot. */
        boolean rimStack() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE) {
                return false;
            }
            int h = 5 + r.nextInt(5);
            double base = 1.6 + r.nextDouble();
            BlockState stone = Blocks.END_STONE.defaultBlockState(), sand = FTBlocks.VOID_SAND.get().defaultBlockState();
            BlockState barnacles = FTShore.RIM_BARNACLES.get().defaultBlockState();
            double lx = 0, lz = 0;
            for (int k = -1; k <= h; k++) {
                double rad = base * (1.0 - Math.max(0, k) / (double) (h + 2)) + 0.3;
                if (k > 1 && r.nextInt(3) == 0) {
                    // The stack leans a little as it rises.
                    lx += (r.nextDouble() - 0.5) * 0.8;
                    lz += (r.nextDouble() - 0.5) * 0.8;
                }
                boolean band = k > 0 && k % 3 == 0;
                int ir = (int) Math.ceil(rad) + 1;
                for (int a = -ir; a <= ir; a++) {
                    for (int b = -ir; b <= ir; b++) {
                        double d = Math.sqrt((a - lx) * (a - lx) + (b - lz) * (b - lz));
                        if (d <= rad + r.nextDouble() * 0.3) {
                            put(x0 + a, g0 + k, z0 + b, band || r.nextInt(6) == 0 ? sand : stone);
                        }
                    }
                }
            }
            for (int a = -4; a <= 4; a++) {
                for (int b = -4; b <= 4; b++) {
                    int x = x0 + a, z = z0 + b;
                    int t = top(x, z);
                    if (t > g0 + 1 && r.nextFloat() < 0.5F && get(x, t, z).isSolid()) {
                        soft(x, t + 1, z, barnacles);
                    }
                }
            }
            flora(x0, z0, 4, 14, FTShore.BONE_FAN.get(), FTShore.BRINE_WORT.get(), FTShore.RIM_BARNACLES.get());
            return true;
        }

        /** A half-buried bone chalk boulder with a turf cap, in ferns and pearl bells. */
        boolean outcrop() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 3) >= 0) {
                return false;
            }
            double rx = 1.6 + r.nextDouble() * 1.6, rz = 1.4 + r.nextDouble() * 1.2, ry = 1.4 + r.nextDouble() * 1.4;
            BlockState chalk = FTPhaseD.BONE_CHALK.get().defaultBlockState(), turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            BlockState stone = Blocks.END_STONE.defaultBlockState();
            for (int a = -4; a <= 4; a++) {
                for (int b = -4; b <= 4; b++) {
                    int topY = Integer.MIN_VALUE;
                    for (int c = -1; c <= 4; c++) {
                        double e = (a * a) / (rx * rx) + (b * b) / (rz * rz) + (c * c) / (ry * ry);
                        if (e > 1.0 + r.nextDouble() * 0.15) {
                            continue;
                        }
                        put(x0 + a, g0 + c, z0 + b, r.nextInt(5) == 0 ? stone : chalk);
                        topY = g0 + c;
                    }
                    if (topY > g0 && r.nextInt(3) > 0) {
                        put(x0 + a, topY, z0 + b, turf);
                        if (r.nextInt(3) == 0) {
                            soft(x0 + a, topY + 1, z0 + b, FTBlocks.PEARLGRASS.get().defaultBlockState());
                        }
                    }
                }
            }
            flora(x0, z0, 5, 18, FTShore.DOWNS_FERN.get(), FTShore.PEARL_BELLS.get(), FTShore.DOWNS_FERN.get(), FTShore.TALL_PEARLGRASS.get());
            return true;
        }

        /** A low bleached knot bush ringed with pearl bells and ferns. */
        boolean downsBush() {
            int x = o.getX(), z = o.getZ();
            int g = ground(x, z);
            if (g == Integer.MIN_VALUE || !in(x, z)) {
                return false;
            }
            var set = FTBlocks.BLEACHED_CHORUS_TANGLE;
            put(x, g + 1, z, set.wood.get().defaultBlockState());
            crown(x, g + 1, z, set.wood.get(), PAIRS[r.nextInt(PAIRS.length)], 1);
            flora(x, z, 3, 12, FTShore.PEARL_BELLS.get(), FTShore.DOWNS_FERN.get());
            return true;
        }

        /** A tall twisting tangle log spire with short boughs, creepers hanging from them and knotted plants on top. */
        boolean chorusSpire() {
            int x = o.getX(), z = o.getZ();
            int g = ground(x, z);
            if (g == Integer.MIN_VALUE || !in(x, z) || edgeDistance(x, z, 3) >= 0) {
                return false;
            }
            var set = FTBlocks.CHORUS_TANGLE;
            Block logB = set.log.get(), woodB = set.wood.get();
            int[] pair = PAIRS[r.nextInt(PAIRS.length)];
            int h = 9 + r.nextInt(7);
            int y = g + 1;
            // A wood foot so the spire stands on more than one block.
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (r.nextInt(3) > 0) {
                    put(x + d.getStepX(), g + 1, z + d.getStepZ(), woodB.defaultBlockState());
                }
            }
            for (int i = 0; i < h; i++, y++) {
                put(x, y, z, log(logB, Direction.Axis.Y));
                if (i > 2 && i % 3 == 0) {
                    // A short bough with a creeper under its tip.
                    Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                    int len = 1 + r.nextInt(2);
                    int bx = x, bz = z;
                    for (int k = 1; k <= len; k++) {
                        bx = x + d.getStepX() * k;
                        bz = z + d.getStepZ() * k;
                        put(bx, y, bz, log(logB, d.getAxis()));
                    }
                    soft(bx, y + 1, bz, knot(pair));
                    hangCreeper(bx, y - 1, bz, 2 + r.nextInt(4));
                }
                if (i > 3 && i < h - 2 && r.nextFloat() < 0.25F) {
                    Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
                    x += d.getStepX();
                    z += d.getStepZ();
                    put(x, y, z, log(logB, d.getAxis()));
                }
            }
            crown(x, y - 1, z, woodB, pair, 1);
            flora(o.getX(), o.getZ(), 3, 10, FTShore.TANGLE_SPROUTS.get());
            return true;
        }

        void hangCreeper(int x, int y, int z, int len) {
            BlockState body = FTShore.TANGLE_CREEPER_PLANT.get().defaultBlockState();
            BlockState head = FTShore.TANGLE_CREEPER.get().defaultBlockState().setValue(GrowingPlantHeadBlock.AGE, 20 + r.nextInt(5));
            int k = 0;
            while (k < len && get(x, y - k, z).isAir()) {
                k++;
            }
            for (int i = 0; i < k; i++) {
                put(x, y - i, z, i == k - 1 ? head : body);
            }
        }

        /** Creepers under the undersides of chorus tangle wood round the origin. */
        boolean tangleCreepers() {
            int placed = 0;
            for (int t = 0; t < 40; t++) {
                int x = o.getX() + r.nextInt(17) - 8, z = o.getZ() + r.nextInt(17) - 8;
                if (!in(x, z)) {
                    continue;
                }
                int y = top(x, z);
                int floor = y - 16;
                boolean wood = false;
                for (; y > floor; y--) {
                    BlockState at = get(x, y, z);
                    if (at.is(TANGLE_LOGS) || at.is(BLEACHED_LOGS)) {
                        wood = true;
                    } else if (wood && at.isAir()) {
                        break;
                    } else {
                        wood = false;
                    }
                }
                if (y <= floor || !get(x, y, z).isAir() || !get(x, y - 1, z).isAir()) {
                    continue;
                }
                hangCreeper(x, y, z, 2 + r.nextInt(5));
                placed++;
            }
            return placed > 0;
        }

        /** A low cratered cone of ashen stone with a void salt throat, salt buds round the lip and ash blooms on its slopes. */
        boolean saltVent() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 5) >= 0) {
                return false;
            }
            double rad = 3.0 + r.nextDouble() * 1.5;
            int h = 2 + r.nextInt(2);
            BlockState ash = FTBlocks.ASHEN_STONE.get().defaultBlockState(), salt = FTShore.VOID_SALT_BLOCK.get().defaultBlockState();
            BlockState ore = FTShore.VOID_SALT_ORE.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
            int ir = (int) Math.ceil(rad);
            for (int a = -ir; a <= ir; a++) {
                for (int b = -ir; b <= ir; b++) {
                    double d = Math.sqrt(a * a + b * b);
                    if (d > rad) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE) {
                        continue;
                    }
                    if (d < 1.2) {
                        // The throat: a salt-floored hole down into the ground.
                        for (int k = 0; k <= 2; k++) {
                            put(x, g0 - k, z, air);
                        }
                        put(x, g0 - 3, z, salt);
                        continue;
                    }
                    int lift = (int) Math.round(h * Math.min(1.0, (rad - d) / (rad - 1.2)) * (d < 2.2 ? 1.0 : 0.8));
                    for (int k = 1; k <= lift; k++) {
                        put(x, g + k, z, d < 2.2 ? (r.nextInt(3) == 0 ? ore : salt) : ash);
                    }
                    if (d < 2.4 && lift > 0 && r.nextInt(2) == 0) {
                        soft(x, g + lift + 1, z, FTShore.SALT_BUDS.get().defaultBlockState());
                    }
                }
            }
            flora(x0, z0, 6, 14, FTShore.ASH_BLOOM.get(), FTShore.SALT_BUDS.get(), FTShore.SALT_REEDS.get());
            return true;
        }

        /** A long low ridge of ashen stone under ash lichen, steeper on its lee side. */
        boolean ashDune() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 4) >= 0) {
                return false;
            }
            boolean alongX = r.nextBoolean();
            double ra = 5.0 + r.nextDouble() * 3.0, rb = 1.8 + r.nextDouble() * 1.2;
            int h = 2 + r.nextInt(2);
            BlockState ash = FTBlocks.ASHEN_STONE.get().defaultBlockState(), lichen = FTPhaseF.ASH_LICHEN.get().defaultBlockState();
            int placed = 0;
            for (int a = -8; a <= 8; a++) {
                for (int b = -8; b <= 8; b++) {
                    double u = alongX ? a : b, v = alongX ? b : a;
                    double vb = v < 0 ? rb * 1.4 : rb;
                    double e = (u * u) / (ra * ra) + (v * v) / (vb * vb);
                    if (e > 1.0) {
                        continue;
                    }
                    int x = x0 + a, z = z0 + b;
                    int g = ground(x, z);
                    if (g == Integer.MIN_VALUE || Math.abs(g - g0) > 2) {
                        continue;
                    }
                    int layers = (int) Math.round(h * (1 - e) + 0.2);
                    for (int k = 1; k <= layers; k++) {
                        put(x, g + k, z, k == layers ? lichen : ash);
                    }
                    if (layers > 0 && get(x, g + layers + 1, z).canBeReplaced()) {
                        put(x, g + layers + 1, z, Blocks.AIR.defaultBlockState());
                        if (r.nextInt(6) == 0) {
                            soft(x, g + layers + 1, z, FTShore.ASH_BLOOM.get().defaultBlockState());
                        }
                    }
                    placed++;
                }
            }
            return placed > 8;
        }

        /** A rough two block thick arch of the given stone, flecked with a second stone, with plants on its back. */
        boolean arch(Block mainB, Block fleckB, Block plant) {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || edgeDistance(x0, z0, 4) >= 0) {
                return false;
            }
            Direction run = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Direction side = run.getClockWise();
            int span = 6 + r.nextInt(5);
            int rise = 4 + r.nextInt(3);
            int ex = x0 + run.getStepX() * span, ez = z0 + run.getStepZ() * span;
            if (!in(ex, ez)) {
                return false;
            }
            int g1 = ground(ex, ez);
            if (g1 == Integer.MIN_VALUE || Math.abs(g1 - g0) > 3) {
                return false;
            }
            BlockState main = mainB.defaultBlockState(), fleck = fleckB.defaultBlockState();
            for (int s = 0; s <= span; s++) {
                double t = s / (double) span;
                int base = (int) Math.round(g0 + (g1 - g0) * t);
                int y = base + 1 + (int) Math.round(Math.sin(t * Math.PI) * rise);
                int x = x0 + run.getStepX() * s, z = z0 + run.getStepZ() * s;
                boolean foot = s <= 1 || s >= span - 1;
                int from = foot ? base - 1 : y - 1;
                int topY = y + (foot ? 0 : 1);
                for (int w = 0; w <= 1; w++) {
                    int wx = x + side.getStepX() * w, wz = z + side.getStepZ() * w;
                    for (int yy = from; yy <= topY; yy++) {
                        put(wx, yy, wz, r.nextInt(5) == 0 ? fleck : main);
                    }
                    if (r.nextInt(3) == 0) {
                        BlockState p = plant.defaultBlockState();
                        if (get(wx, topY + 1, wz).isAir() && p.canSurvive(level, m.set(wx, topY + 1, wz))) {
                            put(wx, topY + 1, wz, p);
                        }
                    }
                }
            }
            return true;
        }

        /** A black flint cairn with a bone chalk cap holding a lantern, tallow thrift round its foot. */
        boolean cairnLight() {
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE || !in(x0, z0) || edgeDistance(x0, z0, 2) >= 0) {
                return false;
            }
            BlockState flint = FTPhaseD.BLACK_FLINT.get().defaultBlockState(), chalk = FTPhaseD.BONE_CHALK.get().defaultBlockState();
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (Math.abs(a) + Math.abs(b) == 2 && r.nextBoolean()) {
                        continue;
                    }
                    int g = ground(x0 + a, z0 + b);
                    if (g != Integer.MIN_VALUE) {
                        put(x0 + a, g + 1, z0 + b, flint);
                    }
                }
            }
            int h = 2 + r.nextInt(2);
            for (int k = 2; k <= h; k++) {
                put(x0, g0 + k, z0, k == h ? chalk : flint);
            }
            put(x0, g0 + h + 1, z0, Blocks.LANTERN.defaultBlockState());
            flora(x0, z0, 4, 14, FTShore.TALLOW_THRIFT.get(), FTShore.TALLOW_GRASS.get(), FTShore.TALL_TALLOW_GRASS.get());
            return true;
        }

        /** A bleached tangle tree whose crown trails drift roots, with driftblooms round its foot. */
        boolean driftTree() {
            if (!knotTree(true, 4 + r.nextInt(3), 2)) {
                return false;
            }
            int x0 = o.getX(), z0 = o.getZ();
            for (int a = -3; a <= 3; a++) {
                for (int b = -3; b <= 3; b++) {
                    int x = x0 + a, z = z0 + b;
                    if (!in(x, z)) {
                        continue;
                    }
                    int y = top(x, z);
                    for (int k = 0; k < 10; k++, y--) {
                        if (get(x, y, z).is(BLEACHED_LOGS) && get(x, y - 1, z).isAir() && get(x, y - 2, z).isAir()) {
                            if (r.nextInt(2) == 0) {
                                hangRoots(x, y - 1, z, 1 + r.nextInt(3));
                            }
                            break;
                        }
                    }
                }
            }
            flora(x0, z0, 4, 12, FTShore.DRIFTBLOOM.get(), FTBlocks.PEARLGRASS.get());
            return true;
        }

        /** A floating inverted spire over the void near the islands: a turf top, a stone point below and roots off it. */
        boolean floatingSpire() {
            int x0 = o.getX(), z0 = o.getZ();
            if (!isVoid(x0, z0) || !in(x0, z0)) {
                return false;
            }
            int near = Integer.MIN_VALUE;
            for (int d = 4; d <= 14 && near == Integer.MIN_VALUE; d += 2) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    int t = top(x0 + dir.getStepX() * d, z0 + dir.getStepZ() * d);
                    if (t > level.getMinBuildHeight() + 4) {
                        near = t;
                        break;
                    }
                }
            }
            if (near == Integer.MIN_VALUE) {
                return false;
            }
            int y0 = near - 4 + r.nextInt(10);
            double rad = 2.4 + r.nextDouble() * 1.4;
            int depth = 6 + r.nextInt(5);
            BlockState stone = Blocks.END_STONE.defaultBlockState(), turf = FTBlocks.PEARLGRASS_BLOCK.get().defaultBlockState();
            int placed = 0;
            int ir = (int) Math.ceil(rad);
            for (int a = -ir; a <= ir; a++) {
                for (int b = -ir; b <= ir; b++) {
                    double d = Math.sqrt(a * a + b * b);
                    int x = x0 + a, z = z0 + b;
                    if (d > rad || !isVoid(x, z) || !in(x, z)) {
                        continue;
                    }
                    int len = (int) Math.round(depth * Math.pow(1 - d / (rad + 0.4), 1.6)) + 1;
                    put(x, y0, z, turf);
                    for (int k = 1; k <= len; k++) {
                        put(x, y0 - k, z, stone);
                    }
                    placed++;
                }
            }
            if (placed <= 6) {
                return placed > 0;
            }
            // Plants and roots after the whole body is down, so each checks real neighbours.
            for (int a = -ir; a <= ir; a++) {
                for (int b = -ir; b <= ir; b++) {
                    int x = x0 + a, z = z0 + b;
                    if (!in(x, z) || !get(x, y0, z).is(FTBlocks.PEARLGRASS_BLOCK.get())) {
                        continue;
                    }
                    int k = 1;
                    while (k < 16 && !get(x, y0 - k, z).isAir()) {
                        k++;
                    }
                    if (r.nextFloat() < 0.4F) {
                        hangRoots(x, y0 - k, z, 2 + r.nextInt(5));
                    }
                    float f = r.nextFloat();
                    if (f < 0.25F) {
                        tall(x, y0, z, FTShore.TALL_PEARLGRASS.get());
                    } else if (f < 0.5F) {
                        soft(x, y0 + 1, z, FTShore.DRIFTBLOOM.get().defaultBlockState());
                    } else if (f < 0.7F) {
                        soft(x, y0 + 1, z, FTBlocks.PEARLGRASS.get().defaultBlockState());
                    }
                }
            }
            return true;
        }

        /** The keeper's ruin laid out for a wake: a bier with a chest in the middle and bone lanterns on two corners. */
        boolean keeperWake() {
            if (!keeperRuin()) {
                return false;
            }
            int x0 = o.getX(), z0 = o.getZ();
            int g0 = ground(x0, z0);
            if (g0 == Integer.MIN_VALUE) {
                return true;
            }
            BlockState slab = FTBlocks.BLEACHED_CHORUS_TANGLE.slab.get().defaultBlockState();
            Direction face = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            Direction cw = face.getClockWise();
            if (put(x0, g0 + 1, z0, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, face))) {
                RandomizableContainer.setBlockEntityLootTable(level, r, new BlockPos(x0, g0 + 1, z0), WAKE_LOOT);
            }
            put(x0 + cw.getStepX(), g0 + 1, z0 + cw.getStepZ(), slab);
            put(x0 - cw.getStepX(), g0 + 1, z0 - cw.getStepZ(), slab);
            Block lantern = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("arsmoriendi:bone_lantern")).orElse(Blocks.SOUL_LANTERN);
            BlockState ls = lantern.defaultBlockState();
            if (ls.hasProperty(BlockStateProperties.HANGING)) {
                ls = ls.setValue(BlockStateProperties.HANGING, false);
            }
            int[][] corners = {{-2, -2}, {2, 2}, {-2, 2}, {2, -2}};
            int lit = 0;
            for (int[] c : corners) {
                int x = x0 + c[0], z = z0 + c[1];
                if (!in(x, z)) {
                    continue;
                }
                int t = top(x, z);
                if (lit < 2 && get(x, t, z).isSolid() && get(x, t + 1, z).isAir()) {
                    put(x, t + 1, z, ls);
                    lit++;
                }
            }
            return true;
        }
    }
}
