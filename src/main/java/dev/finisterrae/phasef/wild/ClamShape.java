package dev.finisterrae.phasef.wild;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The giant clam's shape round its pearl. The pearl sits at the shell's rim plane; facing points out of the clam's mouth,
 * away from the hinge. The lower shell is a dish of radius size and depth about 0.7 * size; the lid is a flatter dome that
 * swings up about the back edge by OPEN_ANGLE degrees when the clam opens. An open clam also shows a ring of mantle just
 * inside the rim, and its pearl sits one block higher, so the core block is then the pearl's bottom cell.
 */
public final class ClamShape {
    public static final int OPEN_ANGLE = 40;
    /** How long the clam takes to open or shut, in ticks. */
    public static final int MOVE_TICKS = 40;

    private ClamShape() {}

    static double depth(int size) {
        return size * 0.7 + 0.5;
    }

    static double height(int size) {
        return size * 0.5 + 0.5;
    }

    private static boolean shell(double u, double v, double y, double r, double h) {
        double outer = (u * u + v * v) / (r * r) + y * y / (h * h);
        double ri = r - 1.2, hi = h - 1.2;
        double inner = (u * u + v * v) / (ri * ri) + y * y / (hi * hi);
        return outer <= 1.0 && inner > 1.0;
    }

    private static boolean inside(double u, double v, double y, double r, double h) {
        double ri = r - 1.2, hi = h - 1.2;
        return (u * u + v * v) / (ri * ri) + y * y / (hi * hi) <= 1.0;
    }

    /** The lower shell's cells, as offsets from the pearl. */
    public static List<BlockPos> bowl(int size, Direction facing) {
        double d = depth(size);
        List<BlockPos> out = new ArrayList<>();
        for (int y = -(int) Math.ceil(d); y <= 0; y++) {
            for (int u = -size; u <= size; u++) {
                for (int v = -size; v <= size; v++) {
                    if (shell(u, v, y, size, d)) {
                        out.add(offset(facing, u, v, y));
                    }
                }
            }
        }
        return out;
    }

    /** The open air inside the closed clam, lower dish and lid both, as offsets from the pearl. */
    public static List<BlockPos> hollow(int size, Direction facing) {
        double d = depth(size), h = height(size);
        List<BlockPos> out = new ArrayList<>();
        for (int y = -(int) Math.ceil(d); y <= (int) Math.ceil(h); y++) {
            for (int u = -size; u <= size; u++) {
                for (int v = -size; v <= size; v++) {
                    if (inside(u, v, y, size, y <= 0 ? d : h)) {
                        out.add(offset(facing, u, v, y));
                    }
                }
            }
        }
        return out;
    }

    /** The lid's cells, shut or swung open, as offsets from the pearl. */
    public static List<BlockPos> lid(int size, Direction facing, boolean open) {
        double h = height(size);
        double t = Math.toRadians(open ? OPEN_ANGLE : 0);
        double cos = Math.cos(t), sin = Math.sin(t);
        double[] hinge = hinge(size);
        double hu = hinge[0], hy = hinge[1];
        int reach = (int) Math.ceil(size * 2 + h);
        List<BlockPos> out = new ArrayList<>();
        for (int y = 1; y <= reach; y++) {
            for (int u = -size - (int) Math.ceil(h) - 1; u <= size; u++) {
                for (int v = -size; v <= size; v++) {
                    double a = u - hu, b = y - hy;
                    double lu = a * cos + b * sin + hu;
                    double ly = -a * sin + b * cos + hy;
                    if (ly > 0.5 && shell(lu, v, ly, size, h)) {
                        out.add(offset(facing, u, v, y));
                    }
                }
            }
        }
        return out;
    }

    /** The pearl's cells: a small cross round the core, raised one block while the clam is open. */
    public static List<BlockPos> pearl(boolean open) {
        int c = open ? 1 : 0;
        return List.of(new BlockPos(0, c, 0), new BlockPos(1, c, 0), new BlockPos(-1, c, 0), new BlockPos(0, c, 1), new BlockPos(0, c, -1),
            new BlockPos(0, c + 1, 0), new BlockPos(0, c - 1, 0));
    }

    /** The mantle's cells while open: a ring on the rim plane just inside the lower shell (never on a shell cell), as offsets from the pearl. */
    public static List<BlockPos> mantle(int size, Direction facing) {
        double ri = size - 1.2;
        List<BlockPos> out = new ArrayList<>();
        for (int u = -size; u <= size; u++) {
            for (int v = -size; v <= size; v++) {
                double r = Math.sqrt(u * u + v * v);
                if (r > ri - 1.25 && r <= ri && r > 1.6) {
                    out.add(offset(facing, u, v, 0));
                }
            }
        }
        return out;
    }

    /** The lid's hinge in cell steps from the pearl's cell: {along facing, up}. Cell steps count from cell centres. */
    public static double[] hinge(int size) {
        return new double[] {-size + 0.5, 0.5};
    }

    static BlockPos offset(Direction facing, int u, int v, int y) {
        Direction side = facing.getClockWise();
        return new BlockPos(facing.getStepX() * u + side.getStepX() * v, y, facing.getStepZ() * u + side.getStepZ() * v);
    }
}
