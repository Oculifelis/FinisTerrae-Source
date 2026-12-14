package dev.finisterrae.phasef;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Root curtains round the rim of a Fallow slab: at rim columns, a root crawls out over the top, spills over the lip, then
 * creeps down the slab's outer face, wandering along it and forking into thinner rootlets. Rim columns are found from
 * the slab shape itself (Antipodes.column), so the curtains follow the rim however it wanders.
 */
public class FallowRootCurtainFeature extends Feature<FallowRootCurtainFeature.Config> {
    /**
     * Below the lip, root and rootlet blocks lie on the rock face: they creep down it for hang_min to hang_max blocks,
     * step sideways along it with chance wander per block, fork off rootlets with chance branch, turn thin for the last
     * part (thick is the share that stays thick) and, where the rock ends, hang on for up to tail blocks.
     */
    public record Config(BlockState wood, float chance, int crawl, int hangMin, int hangMax, float pairChance,
                         BlockState root, BlockState rootlet, float branch, float wander, int tail,
                         float thick, List<Look> looks) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("wood").forGetter(Config::wood),
            Codec.floatRange(0, 1).fieldOf("chance").forGetter(Config::chance),
            Codec.intRange(0, 12).fieldOf("crawl").forGetter(Config::crawl),
            Codec.intRange(0, 48).fieldOf("hang_min").forGetter(Config::hangMin),
            Codec.intRange(0, 64).fieldOf("hang_max").forGetter(Config::hangMax),
            Codec.floatRange(0, 1).fieldOf("pair_chance").forGetter(Config::pairChance),
            BlockState.CODEC.fieldOf("root").forGetter(Config::root),
            BlockState.CODEC.fieldOf("rootlet").forGetter(Config::rootlet),
            Codec.floatRange(0, 1).optionalFieldOf("branch", 0.2F).forGetter(Config::branch),
            Codec.floatRange(0, 1).optionalFieldOf("wander", 0.3F).forGetter(Config::wander),
            Codec.intRange(0, 16).optionalFieldOf("tail", 2).forGetter(Config::tail),
            Codec.floatRange(0, 1).optionalFieldOf("thick", 0.6F).forGetter(Config::thick),
            Look.CODEC.listOf().optionalFieldOf("looks", List.of()).forGetter(Config::looks)
        ).apply(i, Config::new));
    }

    /**
     * One root look grown over the rim instead of the creeping curtain, at chance per rim column. When looks are given,
     * the slab's rim is split into that many equal arcs, the first starting due north of the slab's centre and the
     * rest following clockwise, and each arc grows only its own look.
     */
    public record Look(String style, float chance) {
        public static final Codec<Look> CODEC = RecordCodecBuilder.create(i -> i.group(
            dev.finisterrae.port.Codecs.validate(Codec.STRING, s -> STYLES.contains(s) ? com.mojang.serialization.DataResult.success(s)
                : com.mojang.serialization.DataResult.error(() -> "unknown root look " + s + ", expected one of " + STYLES))
                .fieldOf("style").forGetter(Look::style),
            Codec.floatRange(0, 1).fieldOf("chance").forGetter(Look::chance)
        ).apply(i, Look::new));
    }

    /** The look styles: taproots and the creeping curtain itself. */
    public static final List<String> STYLES = List.of("taproots", "curtain");

    /** The look of the rim arc holding column (x, z) of this slab, or null when no looks are set. */
    public static Look lookAt(Config c, Antipodes.Slab slab, int x, int z) {
        int n = c.looks().size();
        if (n == 0) {
            return null;
        }
        // compass angle from north, clockwise: north 0, east 90, south 180, west 270
        double deg = Math.toDegrees(Math.atan2(x - slab.centerX(), -(z - slab.centerZ())));
        if (deg < 0) {
            deg += 360;
        }
        return c.looks().get(Math.min(n - 1, (int) (deg / (360.0 / n))));
    }

    public FallowRootCurtainFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        BlockPos o = ctx.origin();
        Optional<Antipodes.Slab> found = Antipodes.slabFor(o.getX(), o.getZ());
        if (found.isEmpty()) {
            return false;
        }
        Antipodes.Slab slab = found.get();
        Config c = ctx.config();
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        int x0 = (o.getX() >> 4) << 4, z0 = (o.getZ() >> 4) << 4;
        int placed = 0;
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                Antipodes.Column col = Antipodes.column(slab, x, z);
                if (col == null) {
                    continue;
                }
                double ax = x - slab.centerX(), az = z - slab.centerZ();
                int ox = Math.abs(ax) >= Math.abs(az) ? (int) Math.signum(ax) : 0;
                int oz = ox == 0 ? (int) Math.signum(az) : 0;
                if ((ox == 0 && oz == 0) || Antipodes.column(slab, x + ox, z + oz) != null) {
                    continue;
                }
                Look look = lookAt(c, slab, x, z);
                if (look != null && !look.style().equals("curtain")) {
                    if (rand.nextFloat() < look.chance()) {
                        placed += RootLooks.taproots(level, rand, x, z, ox, oz, col.top(), c.wood()).size();
                    }
                    continue;
                }
                if (rand.nextFloat() >= (look != null ? look.chance() : c.chance())) {
                    continue;
                }
                placed += curtain(level, rand, c, slab, x, z, ox, oz, col);
                if (rand.nextFloat() < c.pairChance()) {
                    int sx = oz != 0 ? 1 : 0, sz = ox != 0 ? 1 : 0;
                    Antipodes.Column side = Antipodes.column(slab, x + sx, z + sz);
                    if (side != null && Antipodes.column(slab, x + sx + ox, z + sz + oz) == null) {
                        placed += curtain(level, rand, c, slab, x + sx, z + sz, ox, oz, side);
                    }
                }
            }
        }
        return placed > 0;
    }

    /** One root: over the top toward the rim, over the lip and down the face. */
    public static int curtain(WorldGenLevel level, RandomSource rand, Config c, Antipodes.Slab slab, int x, int z, int ox,
                               int oz, Antipodes.Column rim) {
        int[] placed = {0};
        Direction.Axis along = ox != 0 ? Direction.Axis.X : Direction.Axis.Z;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        // crawl in across the top, sunk into it, now and then arching up out of it
        for (int k = c.crawl(); k >= 1; k--) {
            Antipodes.Column in = Antipodes.column(slab, x - ox * k, z - oz * k);
            if (in != null) {
                set(level, m.set(x - ox * k, in.top(), z - oz * k), c.wood(), along, true, placed);
                if (k % 3 == 1 && rand.nextBoolean()) {
                    set(level, m.set(x - ox * k, in.top() + 1, z - oz * k), c.wood(), along, false, placed);
                }
            }
        }
        // over the lip
        set(level, m.set(x, rim.top(), z), c.wood(), along, true, placed);
        set(level, m.set(x, rim.top() + 1, z), c.wood(), along, false, placed);
        set(level, m.set(x + ox, rim.top() + 1, z + oz), c.wood(), along, false, placed);
        int fx = x + ox, fz = z + oz;
        int len = c.hangMin() + (c.hangMax() > c.hangMin() ? rand.nextInt(c.hangMax() - c.hangMin() + 1) : 0);
        Direction rock = ox > 0 ? Direction.WEST : ox < 0 ? Direction.EAST : oz > 0 ? Direction.NORTH : Direction.SOUTH;
        List<BlockPos> made = new ArrayList<>();
        creep(level, rand, c, new BlockPos(fx, rim.top(), fz), rock, len, Math.round(len * c.thick()), null, made);
        for (BlockPos p : made) {
            level.setBlock(p, RootCreeperBlock.connected(level.getBlockState(p), level, p), 2);
        }
        return placed[0] + made.size();
    }

    /**
     * One root lying on the rock face (rock on side rock of it), from start for up to len blocks, thick for the first
     * thickFor of them: mostly down the face, now and then a step sideways along it, forking rootlets off to the sides.
     * Where the rock below runs out it hangs on for a short tail. side, when given, is the way a fork leans.
     */
    private static void creep(WorldGenLevel level, RandomSource rand, Config c, BlockPos start, Direction rock, int len,
                              int thickFor, Direction side, List<BlockPos> made) {
        BlockState thick = c.root().trySetValue(RootCreeperBlock.FACING, rock);
        BlockState thin = c.rootlet().trySetValue(RootCreeperBlock.FACING, rock);
        Direction left = RootCreeperBlock.left(rock);
        Direction lean = side != null ? side : rand.nextBoolean() ? left : left.getOpposite();
        BlockPos p = start;
        int flat = 0;
        for (int i = 0; i < len; i++) {
            if (!free(level, p)) {
                return;
            }
            level.setBlock(p, i < thickFor ? thick : thin, 2);
            made.add(p);
            if (side == null && i >= 1 && i < len - 2 && rand.nextFloat() < c.branch()) {
                Direction d = rand.nextBoolean() ? left : left.getOpposite();
                BlockPos b = p.relative(d);
                if (free(level, b) && onRock(level, b, rock)) {
                    creep(level, rand, c, b, rock, 2 + rand.nextInt(Math.max(1, (len - i) / 2 + 1)), 0, d, made);
                }
            }
            if (i == len - 1) {
                return;
            }
            // a fork leans its way more often than a main root wanders
            if (rand.nextFloat() < (side != null ? 0.5F : c.wander())) {
                if (rand.nextFloat() < 0.25F && side == null) {
                    lean = lean.getOpposite();
                }
                BlockPos s = p.relative(lean);
                if (free(level, s) && onRock(level, s, rock)) {
                    p = s;
                    continue;
                }
            }
            BlockPos down = p.below();
            if (free(level, down) && onRock(level, down, rock)) {
                p = down;
                flat = 0;
                continue;
            }
            // along the foot of the face for a block or two at most, never a long level run
            boolean moved = false;
            for (Direction d : new Direction[] {lean, lean.getOpposite()}) {
                BlockPos s = p.relative(d);
                if (!moved && flat < 2 && free(level, s) && onRock(level, s, rock)) {
                    p = s;
                    lean = d;
                    moved = true;
                }
            }
            flat++;
            if (!moved) {
                // the rock is gone below: hang on for a short tail and stop
                int t = c.tail() <= 0 ? 0 : c.tail() / 2 + rand.nextInt(c.tail() / 2 + 1);
                for (int k = 1; k <= t && free(level, p.below(k)); k++) {
                    level.setBlock(p.below(k), thin, 2);
                    made.add(p.below(k));
                }
                return;
            }
        }
    }

    private static boolean free(WorldGenLevel level, BlockPos p) {
        return !level.isOutsideBuildHeight(p.getY()) && level.ensureCanWrite(p) && level.getBlockState(p).isAir();
    }

    private static boolean onRock(WorldGenLevel level, BlockPos p, Direction rock) {
        BlockState s = level.getBlockState(p.relative(rock));
        return !s.isAir() && !(s.getBlock() instanceof RootCreeperBlock);
    }

    private static void set(WorldGenLevel level, BlockPos p, BlockState wood, Direction.Axis axis, boolean overGround,
                            int[] placed) {
        if (level.isOutsideBuildHeight(p.getY()) || !level.ensureCanWrite(p)) {
            return;
        }
        BlockState here = level.getBlockState(p);
        if (here.isAir() || (overGround && !here.is(wood.getBlock()))) {
            level.setBlock(p, wood.trySetValue(RotatedPillarBlock.AXIS, axis), 2);
            placed[0]++;
        }
    }
}
