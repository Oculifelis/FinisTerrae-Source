package dev.finisterrae.port;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Block.column / Block.boxZ style shape helpers from newer versions. */
public final class Shapes26 {
    private Shapes26() {}

    public static VoxelShape column(double width, double minY, double maxY) {
        return column(width, width, minY, maxY);
    }

    public static VoxelShape column(double widthX, double widthZ, double minY, double maxY) {
        double hx = widthX / 2.0, hz = widthZ / 2.0;
        return Block.box(8.0 - hx, minY, 8.0 - hz, 8.0 + hx, maxY, 8.0 + hz);
    }

    /** The shape facing north, turned to face each horizontal direction (clockwise seen from above). */
    public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north) {
        Map<Direction, VoxelShape> out = new EnumMap<>(Direction.class);
        out.put(Direction.NORTH, north);
        out.put(Direction.EAST, turn(north, 1));
        out.put(Direction.SOUTH, turn(north, 2));
        out.put(Direction.WEST, turn(north, 3));
        return out;
    }

    private static VoxelShape turn(VoxelShape shape, int quarters) {
        VoxelShape out = Shapes.empty();
        for (AABB b : shape.toAabbs()) {
            double x0 = b.minX, z0 = b.minZ, x1 = b.maxX, z1 = b.maxZ;
            for (int i = 0; i < quarters; i++) {
                double nx0 = 1.0 - z1, nx1 = 1.0 - z0, nz0 = x0, nz1 = x1;
                x0 = nx0; x1 = nx1; z0 = nz0; z1 = nz1;
            }
            out = Shapes.or(out, Shapes.box(x0, b.minY, z0, x1, b.maxY, z1));
        }
        return out.optimize();
    }
}
