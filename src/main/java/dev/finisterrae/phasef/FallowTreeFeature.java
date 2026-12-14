package dev.finisterrae.phasef;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * The Fallow's one giant: a bare white tree at the middle of each Fallow slab, grown by {@link FallowTreeShape}. It is
 * far wider than a feature may write from one chunk, so this feature runs in every Fallow chunk: each one works out the
 * whole tree for its slab (the same tree every time, from the world seed and the slab centre, kept in a small cache) and
 * writes only the blocks that fall inside itself. Every size is in the configured feature; a size given as [min, max]
 * is picked per tree. Blocks go only into air (roots may replace ground), never further than REACH from the centre.
 */
public class FallowTreeFeature extends Feature<FallowTreeFeature.Config> {
    public static final int REACH = 44;

    /** A size: one number, or [min, max] picked per tree. */
    private static Codec<FallowTreeShape.Range> range(double lo, double hi) {
        return Codec.either(Codec.DOUBLE, Codec.DOUBLE.listOf()).comapFlatMap(e -> e.map(
            v -> check(new FallowTreeShape.Range(v, v), lo, hi),
            l -> l.size() != 2 ? DataResult.error(() -> "a range is a number or [min, max]")
                : check(new FallowTreeShape.Range(l.get(0), l.get(1)), lo, hi)),
            r -> r.min() == r.max() ? Either.left(r.min()) : Either.right(List.of(r.min(), r.max())));
    }

    private static DataResult<FallowTreeShape.Range> check(FallowTreeShape.Range r, double lo, double hi) {
        if (r.min() > r.max() || r.min() < lo || r.max() > hi) {
            return DataResult.error(() -> "range " + r.min() + ".." + r.max() + " must lie within " + lo + ".." + hi);
        }
        return DataResult.success(r);
    }

    private static final Codec<FallowTreeShape.Trunk> TRUNK = RecordCodecBuilder.create(i -> i.group(
        range(6, 40).fieldOf("height").forGetter(FallowTreeShape.Trunk::height),
        range(0.5, 6).fieldOf("radius").forGetter(FallowTreeShape.Trunk::radius),
        Codec.doubleRange(0, 0.9).fieldOf("taper").forGetter(FallowTreeShape.Trunk::taper),
        range(0, 6).fieldOf("lean").forGetter(FallowTreeShape.Trunk::lean),
        range(0, 9).fieldOf("lobes").forGetter(FallowTreeShape.Trunk::lobes),
        Codec.doubleRange(0, 0.8).fieldOf("lobe_depth").forGetter(FallowTreeShape.Trunk::lobeDepth),
        range(0, 4).fieldOf("twist").forGetter(FallowTreeShape.Trunk::twist),
        Codec.doubleRange(0, 6).fieldOf("base_flare").forGetter(FallowTreeShape.Trunk::flare),
        Codec.doubleRange(0.5, 12).fieldOf("flare_height").forGetter(FallowTreeShape.Trunk::flareHeight),
        range(0, 9).fieldOf("buttresses").forGetter(FallowTreeShape.Trunk::buttresses),
        Codec.doubleRange(0, 14).fieldOf("buttress_height").forGetter(FallowTreeShape.Trunk::buttressHeight),
        range(1, 16).fieldOf("buttress_reach").forGetter(FallowTreeShape.Trunk::buttressReach),
        range(0, 16).fieldOf("burls").forGetter(FallowTreeShape.Trunk::burls)
    ).apply(i, FallowTreeShape.Trunk::new));

    private static final Codec<FallowTreeShape.Crown> CROWN = RecordCodecBuilder.create(i -> i.group(
        range(4, 34).fieldOf("spread").forGetter(FallowTreeShape.Crown::spread),
        range(4, 40).fieldOf("height").forGetter(FallowTreeShape.Crown::height),
        range(50, 4000).fieldOf("points").forGetter(FallowTreeShape.Crown::points),
        range(0, 12).fieldOf("billows").forGetter(FallowTreeShape.Crown::billows),
        Codec.doubleRange(0.8, 4).fieldOf("step").forGetter(FallowTreeShape.Crown::step),
        Codec.doubleRange(2, 30).fieldOf("influence").forGetter(FallowTreeShape.Crown::influence),
        Codec.doubleRange(1, 10).fieldOf("kill").forGetter(FallowTreeShape.Crown::kill),
        Codec.doubleRange(1.5, 4).fieldOf("pipe").forGetter(FallowTreeShape.Crown::pipe),
        Codec.doubleRange(0, 3).fieldOf("droop").forGetter(FallowTreeShape.Crown::droop),
        range(0, 6).fieldOf("twigs").forGetter(FallowTreeShape.Crown::twigs)
    ).apply(i, FallowTreeShape.Crown::new));

    private static final Codec<FallowTreeShape.Roots> ROOTS = RecordCodecBuilder.create(i -> i.group(
        range(0, 16).fieldOf("count").forGetter(FallowTreeShape.Roots::count),
        range(0, REACH).fieldOf("reach").forGetter(FallowTreeShape.Roots::reach),
        Codec.doubleRange(0, 1.5).fieldOf("wander").forGetter(FallowTreeShape.Roots::wander),
        range(0, 40).fieldOf("hang").forGetter(FallowTreeShape.Roots::hang),
        Codec.doubleRange(0, 1).fieldOf("arch").forGetter(FallowTreeShape.Roots::arch)
    ).apply(i, FallowTreeShape.Roots::new));

    private static final Codec<FallowTreeShape.Hangs> HANGS = RecordCodecBuilder.create(i -> i.group(
        range(0, 400).fieldOf("filaments").forGetter(FallowTreeShape.Hangs::filaments),
        range(1, 24).fieldOf("length").forGetter(FallowTreeShape.Hangs::length),
        range(0, 40).fieldOf("tendrils").forGetter(FallowTreeShape.Hangs::tendrils)
    ).apply(i, FallowTreeShape.Hangs::new));

    private static final Codec<FallowTreeShape.Pods> PODS = RecordCodecBuilder.create(i -> i.group(
        range(0, 48).fieldOf("clusters").forGetter(FallowTreeShape.Pods::clusters),
        range(1, 12).fieldOf("size").forGetter(FallowTreeShape.Pods::size),
        range(0, 8).fieldOf("stalk").forGetter(FallowTreeShape.Pods::stalk)
    ).apply(i, FallowTreeShape.Pods::new));

    public record Config(BlockState wood, BlockState pod, BlockState filament, FallowTreeShape.Trunk trunk,
                         FallowTreeShape.Crown crown, FallowTreeShape.Roots roots, FallowTreeShape.Hangs hangs,
                         FallowTreeShape.Pods pods) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("wood").forGetter(Config::wood),
            BlockState.CODEC.fieldOf("pod").forGetter(Config::pod),
            BlockState.CODEC.fieldOf("filament").forGetter(Config::filament),
            TRUNK.fieldOf("trunk").forGetter(Config::trunk),
            CROWN.fieldOf("crown").forGetter(Config::crown),
            ROOTS.fieldOf("roots").forGetter(Config::roots),
            HANGS.fieldOf("hangs").forGetter(Config::hangs),
            PODS.fieldOf("pods").forGetter(Config::pods)
        ).apply(i, Config::new));

        FallowTreeShape.Params params() {
            return new FallowTreeShape.Params(trunk, crown, roots, hangs, pods);
        }

        BlockState state(int kind, char axis) {
            return switch (kind) {
                case FallowTreeShape.POD -> pod;
                case FallowTreeShape.FILAMENT -> dev.finisterrae.port.Port.trySet(filament, "tip", false);
                case FallowTreeShape.FILAMENT_TIP -> dev.finisterrae.port.Port.hangTip(filament);
                default -> wood.trySetValue(RotatedPillarBlock.AXIS,
                    axis == 'x' ? Direction.Axis.X : axis == 'z' ? Direction.Axis.Z : Direction.Axis.Y);
            };
        }
    }

    /** One slab's tree, split by chunk: per chunk, pairs of (local x | local z << 4 | kind << 8 | axis << 10 | over << 12, y). */
    private record Tree(Map<Long, int[]> byChunk) {}

    private record Key(int cx, int cz, long seed, Config config) {}

    private static final int CACHED = 4;
    private static final Map<Key, Tree> CACHE = new LinkedHashMap<>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, Tree> e) {
            return size() > CACHED;
        }
    };

    public FallowTreeFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        int chunkX = ctx.origin().getX() >> 4, chunkZ = ctx.origin().getZ() >> 4;
        Optional<Antipodes.Slab> found = Antipodes.slabFor(ctx.origin().getX(), ctx.origin().getZ());
        if (found.isEmpty() || found.get().top().isEmpty()) {
            return false;
        }
        Antipodes.Slab slab = found.get();
        int cx = slab.centerX(), cz = slab.centerZ();
        if ((chunkX << 4) + 15 < cx - REACH || (chunkX << 4) > cx + REACH
            || (chunkZ << 4) + 15 < cz - REACH || (chunkZ << 4) > cz + REACH) {
            return false;
        }
        Config c = ctx.config();
        int[] blocks = treeFor(slab, c).byChunk.get(chunkKey(chunkX, chunkZ));
        if (blocks == null) {
            return false;
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (int k = 0; k < blocks.length; k += 2) {
            int v = blocks[k], y = blocks[k + 1];
            if (level.isOutsideBuildHeight(y)) {
                continue;
            }
            m.set((chunkX << 4) + (v & 15), y, (chunkZ << 4) + ((v >> 4) & 15));
            if (write(level, m, c, c.state((v >> 8) & 3, "xyz".charAt((v >> 10) & 3)), (v & 4096) != 0)) {
                placed++;
            }
        }
        return placed > 0;
    }

    private static boolean write(WorldGenLevel level, BlockPos pos, Config c, BlockState s, boolean overGround) {
        BlockState here = level.getBlockState(pos);
        if (here.isAir() || (overGround && !here.is(c.wood().getBlock()))) {
            level.setBlock(pos, s, 2);
            return true;
        }
        return false;
    }

    private static Tree treeFor(Antipodes.Slab slab, Config c) {
        Key key = new Key(slab.centerX(), slab.centerZ(), Antipodes.seed(), c);
        synchronized (CACHE) {
            Tree t = CACHE.get(key);
            if (t != null) {
                return t;
            }
        }
        // grown outside the lock: two chunks asking at once may both grow it, and get the very same tree
        Map<Long, int[]> lists = new HashMap<>();
        Map<Long, int[]> sizes = new HashMap<>();
        FallowTreeShape.Ground ground = (x, z) -> {
            Antipodes.Column col = Antipodes.column(slab, x, z);
            return col == null ? FallowTreeShape.NO_GROUND : col.top() + 1;
        };
        FallowTreeShape.grow(c.params(), slab.centerX(), slab.centerZ(), REACH, ground,
            rand(key.seed ^ (slab.centerX() * 0x9E3779B97F4A7C15L) ^ (slab.centerZ() * 0xC2B2AE3D27D4EB4FL)),
            (x, y, z, kind, axis, over) -> {
                long ck = chunkKey(x >> 4, z >> 4);
                int[] a = lists.computeIfAbsent(ck, q -> new int[64]);
                int[] n = sizes.computeIfAbsent(ck, q -> new int[1]);
                if (n[0] + 2 > a.length) {
                    a = java.util.Arrays.copyOf(a, a.length * 2);
                    lists.put(ck, a);
                }
                int ax = axis == 'x' ? 0 : axis == 'y' ? 1 : 2;
                a[n[0]++] = (x & 15) | (z & 15) << 4 | kind << 8 | ax << 10 | (over ? 4096 : 0);
                a[n[0]++] = y;
            });
        Map<Long, int[]> byChunk = new HashMap<>();
        lists.forEach((ck, a) -> byChunk.put(ck, java.util.Arrays.copyOf(a, sizes.get(ck)[0])));
        Tree t = new Tree(byChunk);
        synchronized (CACHE) {
            CACHE.putIfAbsent(key, t);
            return CACHE.get(key);
        }
    }

    /**
     * Grows a whole tree at once on column (cx, cz) of a loaded level, on the level's own surface, writing every block.
     * For tests and commands only; world generation goes through {@link #place}. Returns the number of blocks written.
     */
    public static int growWhole(WorldGenLevel level, Config c, int cx, int cz, long seed) {
        int[] placed = {0};
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        FallowTreeShape.Ground ground = (x, z) -> {
            int h = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            return h <= level.getMinBuildHeight() ? FallowTreeShape.NO_GROUND : h;
        };
        FallowTreeShape.grow(c.params(), cx, cz, REACH, ground, rand(seed), (x, y, z, kind, axis, over) -> {
            if (!level.isOutsideBuildHeight(y) && write(level, m.set(x, y, z), c, c.state(kind, axis), over)) {
                placed[0]++;
            }
        });
        return placed[0];
    }

    private static FallowTreeShape.Rand rand(long seed) {
        Random r = new Random(seed);
        return new FallowTreeShape.Rand() {
            @Override
            public double next() {
                return r.nextDouble();
            }

            @Override
            public int nextInt(int bound) {
                return r.nextInt(bound);
            }
        };
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }
}
