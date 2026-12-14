package dev.finisterrae.phasef;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Root looks for the Fallow rim. The root curtain feature grows them when its config lists looks (one look per arc of
 * the rim), and the root shots grow them on demand. Taproots: a thick root over the lip that tapers down through four
 * sizes, drifting diagonally, forking into thinner roots and ending in many fine hair-root tufts.
 * Coordinates on the face: u runs along the rim to the right seen from outside, k outward from the rim column, y up.
 */
public final class RootLooks {
    private RootLooks() {}

    /** One face of the rim: the rim column at (x, z), rock toward rock. */
    private record Face(WorldGenLevel level, RandomSource rand, int x, int z, Direction rock, BlockState wood,
                        List<BlockPos> made) {
        Direction out() {
            return rock.getOpposite();
        }

        Direction along() {
            return rock.getClockWise();
        }

        BlockPos at(int u, int k, int y) {
            return new BlockPos(x + along().getStepX() * u + out().getStepX() * k, y,
                z + along().getStepZ() * u + out().getStepZ() * k);
        }

        boolean air(BlockPos p) {
            return !level.isOutsideBuildHeight(p.getY()) && level.ensureCanWrite(p) && level.getBlockState(p).isAir();
        }

        boolean solid(BlockPos p) {
            BlockState s = level.getBlockState(p);
            return !s.isAir() && !(s.getBlock() instanceof RootStrandBlock) && !(s.getBlock() instanceof RootCreeperBlock);
        }

        /** The k of the air cell lying on the rock face at (u, y), searching near k; MIN_VALUE where no rock is. */
        int plane(int u, int y, int near) {
            for (int k = near - 3; k <= near + 3; k++) {
                if (!solid(at(u, k, y)) && solid(at(u, k - 1, y))) {
                    return k;
                }
            }
            return Integer.MIN_VALUE;
        }

        void put(BlockPos p, BlockState s) {
            level.setBlock(p, s, 2);
            made.add(p);
        }

        void log(int u, int k, int y, Direction.Axis axis) {
            BlockPos p = at(u, k, y);
            if (!level.isOutsideBuildHeight(y) && level.ensureCanWrite(p)
                && (level.getBlockState(p).isAir() || k <= 0)) {
                put(p, wood.trySetValue(RotatedPillarBlock.AXIS, axis));
            }
        }
    }

    private static Face face(WorldGenLevel level, RandomSource rand, int x, int z, int ox, int oz, BlockState wood) {
        Direction rock = ox > 0 ? Direction.WEST : ox < 0 ? Direction.EAST : oz > 0 ? Direction.NORTH : Direction.SOUTH;
        return new Face(level, rand, x, z, rock, wood, new ArrayList<>());
    }

    /** Wood crawling in over the top to the rim and a knuckle over the lip, as the current curtains have. */
    private static void lip(Face f, int top, int crawl) {
        Direction.Axis axis = f.out().getAxis();
        for (int k = -crawl; k <= 0; k++) {
            f.log(0, k, top, axis);
            if (k % 3 == -1 && f.rand().nextBoolean()) {
                f.log(0, k, top + 1, axis);
            }
        }
        f.log(0, 0, top + 1, axis);
        f.log(0, 1, top + 1, axis);
    }

    // ------------------------------------------------------------------ strands

    private record Seed(int u, int slot, int k, int y, int size, int len, double lean, double fork, double hair) {}

    /** Grows one tapering strand and then every fork and hair root it set off. */
    private static void strand(Face f, Seed first) {
        List<Seed> todo = new ArrayList<>();
        todo.add(first);
        RandomSource r = f.rand();
        while (!todo.isEmpty() && f.made().size() < 4000) {
            Seed s = todo.remove(0);
            int u = s.u(), slot = s.slot(), k = s.k(), y = s.y();
            double lean = s.lean();
            int bend = RootStrandBlock.NO_BEND;
            for (int i = 0; i < s.len(); i++) {
                BlockPos p = f.at(u, k, y);
                int pk = f.plane(u, y, k);
                if (pk != Integer.MIN_VALUE && Math.abs(pk - k) <= 1) {
                    if (pk != k) {
                        bend = RootStrandBlock.NO_BEND;     // stepped off the plane: no shared joint
                    }
                    k = pk;                     // follow the face
                    p = f.at(u, k, y);
                } else if (f.solid(p)) {
                    break;
                }
                if (!f.air(p)) {
                    break;
                }
                int sz = sizeAt(s.size(), i, s.len());
                boolean tip = i == s.len() - 1;
                boolean taper = !tip && sizeAt(s.size(), i + 1, s.len()) < sz;
                int max = sz >= 3 ? 1 : 2;
                lean = Mth.clamp(lean * 0.85 + r.nextGaussian() * 0.55, -1.8, 1.8);
                int dd = Mth.clamp((int) Math.round(lean), -max, max);
                f.put(p, FTPhaseF.FALLOW_ROOT_STRAND.get().defaultBlockState().setValue(RootStrandBlock.FACING, f.rock())
                    .setValue(RootStrandBlock.SLOT, slot).setValue(RootStrandBlock.DELTA, dd + 2)
                    .setValue(RootStrandBlock.SIZE, sz).setValue(RootStrandBlock.TAPER, taper)
                    .setValue(RootStrandBlock.TIP, tip).setValue(RootStrandBlock.BEND, bend));
                if (tip) {
                    break;
                }
                int x16 = 2 + 4 * slot + 4 * dd;
                int side = r.nextBoolean() ? 1 : -1;
                if (sz >= 1 && i >= 1 && r.nextFloat() < s.fork()) {
                    // a fork, one size thinner, splitting off to one side
                    int bx = x16 + side * 12;
                    todo.add(new Seed(u + Math.floorDiv(bx, 16), (Math.floorMod(bx, 16) - 2) / 4, k, y - 1, sz - 1,
                        Math.max(3, (int) ((s.len() - i) * (0.4 + 0.3 * r.nextFloat()))), side * 1.8, s.fork() * 0.6,
                        s.hair()));
                } else if (sz >= 1 && r.nextFloat() < s.hair()) {
                    // a short hair root ending in a tuft
                    int bx = x16 + side * 8;
                    todo.add(new Seed(u + Math.floorDiv(bx, 16), (Math.floorMod(bx, 16) - 2) / 4, k, y - 1, 0,
                        2 + r.nextInt(3), side * 1.6, 0, 0));
                }
                bend = dd + 2;
                u += Math.floorDiv(x16, 16);
                slot = (Math.floorMod(x16, 16) - 2) / 4;
                y--;
            }
        }
    }

    /** Thickness along a root of len cells that starts at size s0: thick near the top, thin for the last third. */
    private static int sizeAt(int s0, int i, int len) {
        double t = 1.0 - i / (double) Math.max(1, len);
        return Mth.clamp((int) Math.ceil(s0 * Math.pow(t, 0.9) - 0.15), 0, s0);
    }

    private static int slot(RandomSource r) {
        return 1 + r.nextInt(2);
    }

    // ------------------------------------------------------------------ the look

    /** A: one or two taproots over the lip. */
    public static List<BlockPos> taproots(WorldGenLevel level, RandomSource r, int x, int z, int ox, int oz, int top,
                                          BlockState wood) {
        Face f = face(level, r, x, z, ox, oz, wood);
        lip(f, top, 4);
        strand(f, new Seed(0, slot(r), 1, top, 3, 16 + r.nextInt(10), r.nextGaussian(), 0.2, 0.4));
        if (r.nextFloat() < 0.6F) {
            int side = r.nextBoolean() ? 1 : -1;
            strand(f, new Seed(side, slot(r), 1, top - 1, 2, 9 + r.nextInt(8), side * 0.8, 0.15, 0.45));
        }
        return f.made();
    }
}
