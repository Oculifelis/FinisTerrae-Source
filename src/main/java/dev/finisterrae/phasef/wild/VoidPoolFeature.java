package dev.finisterrae.phasef.wild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * A shallow round pool sunk into the island top, lined with liner and filled with fluid, deepest in the middle. With
 * spill_chance, a pool that lies within spill_search blocks of open void gets a channel cut to the rim, and its fluid pours
 * over the edge and falls away into the void. Pools on ground steeper than two blocks are skipped.
 */
public class VoidPoolFeature extends Feature<VoidPoolFeature.Config> {
    public record Config(BlockState liner, BlockState fluid, int minRadius, int maxRadius, int maxDepth, int spillChance,
                         int spillSearch) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("liner").forGetter(Config::liner),
            BlockState.CODEC.fieldOf("fluid").forGetter(Config::fluid),
            Codec.intRange(1, 7).fieldOf("min_radius").forGetter(Config::minRadius),
            Codec.intRange(1, 7).fieldOf("max_radius").forGetter(Config::maxRadius),
            Codec.intRange(1, 4).fieldOf("max_depth").forGetter(Config::maxDepth),
            Codec.intRange(0, 100).optionalFieldOf("spill_chance", 0).forGetter(Config::spillChance),
            Codec.intRange(1, 12).optionalFieldOf("spill_search", 10).forGetter(Config::spillSearch)
        ).apply(i, Config::new));
    }

    public VoidPoolFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> ctx) {
        WorldGenLevel level = ctx.level();
        Config c = ctx.config();
        RandomSource random = ctx.random();
        BlockPos o = ctx.origin();
        int floor = level.getMinBuildHeight();
        int top = Rim.top(level, o.getX(), o.getZ());
        if (top <= floor + 4) {
            return false;
        }
        int r = c.minRadius() + random.nextInt(Math.max(1, c.maxRadius() - c.minRadius() + 1));
        double wobble = random.nextDouble() * Math.PI * 2;
        Set<Long> cells = new HashSet<>();
        for (int dx = -r - 1; dx <= r + 1; dx++) {
            for (int dz = -r - 1; dz <= r + 1; dz++) {
                double a = Math.atan2(dz, dx);
                double rr = r + 0.4 + 0.7 * Math.sin(a * 3 + wobble);
                if (dx * dx + dz * dz > rr * rr) {
                    continue;
                }
                int x = o.getX() + dx, z = o.getZ() + dz;
                if (!Rim.inReach(o.getX(), o.getZ(), x, z)) {
                    return false;
                }
                int t = Rim.top(level, x, z);
                if (t <= floor || t < top - 2 || t > top + 2) {
                    return false;
                }
                cells.add(BlockPos.asLong(x, 0, z));
            }
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        double rs = (r + 1.5) * (r + 1.5);
        for (long key : cells) {
            int x = BlockPos.getX(key), z = BlockPos.getZ(key);
            int dx = x - o.getX(), dz = z - o.getZ();
            int depth = Math.max(1, (int) Math.round(c.maxDepth() * (1.0 - (dx * dx + dz * dz) / rs)));
            fillColumn(level, c, m, x, z, top, depth);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                int nx = x + dir.getStepX(), nz = z + dir.getStepZ();
                if (!cells.contains(BlockPos.asLong(nx, 0, nz))) {
                    wall(level, c, m, nx, nz, top, depth);
                }
            }
        }
        if (c.spillChance() > 0 && random.nextInt(100) < c.spillChance()) {
            spill(level, c, o, r, top);
        }
        return true;
    }

    private static void fillColumn(WorldGenLevel level, Config c, BlockPos.MutableBlockPos m, int x, int z, int top, int depth) {
        for (int y = top + 1; y <= top + 3; y++) {
            m.set(x, y, z);
            if (!level.getBlockState(m).isAir()) {
                level.setBlock(m, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        for (int y = top - depth + 1; y <= top; y++) {
            level.setBlock(m.set(x, y, z), c.fluid(), 2);
        }
        level.setBlock(m.set(x, top - depth, z), c.liner(), 2);
    }

    /** Keeps the fluid in: any open side next to the pool gets liner, and the rim ring takes the liner's look. */
    private static void wall(WorldGenLevel level, Config c, BlockPos.MutableBlockPos m, int x, int z, int top, int depth) {
        for (int y = top - depth + 1; y <= top; y++) {
            m.set(x, y, z);
            BlockState s = level.getBlockState(m);
            if (s.getFluidState().isEmpty() && (y == top || !s.isSolid())) {
                level.setBlock(m, c.liner(), 2);
            }
        }
    }

    private static void spill(WorldGenLevel level, Config c, BlockPos o, int r, int top) {
        int found = Rim.nearestVoid(level, o.getX(), o.getZ(), r + 3, r + c.spillSearch());
        if (found < 0) {
            return;
        }
        int dist = found >> 2;
        Direction dir = Direction.from2DDataValue(found & 3);
        Direction side = dir.getClockWise();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int d = 1; d <= dist; d++) {
            if (!Rim.inReach(o.getX(), o.getZ(), o.getX() + dir.getStepX() * (d + 1), o.getZ() + dir.getStepZ() * (d + 1))) {
                return;
            }
        }
        int lastX = o.getX(), lastZ = o.getZ();
        for (int d = 1; d < dist; d++) {
            int x = o.getX() + dir.getStepX() * d, z = o.getZ() + dir.getStepZ() * d;
            int t = Rim.top(level, x, z);
            if (t < top - 1) {
                return;
            }
            if (d > r - 1) {
                fillColumn(level, c, m, x, z, top, 1);
                wall(level, c, m, x + side.getStepX(), z + side.getStepZ(), top, 1);
                wall(level, c, m, x - side.getStepX(), z - side.getStepZ(), top, 1);
            }
            lastX = x;
            lastZ = z;
        }
        // The rim cell's fluid flows out into the open void column on its first tick and falls from there.
        level.scheduleTick(new BlockPos(lastX, top, lastZ), c.fluid().getFluidState().getType(), 1);
    }
}
