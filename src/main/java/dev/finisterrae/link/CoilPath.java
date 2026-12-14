package dev.finisterrae.link;

import java.util.ArrayDeque;
import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The line the Outer Coil's head has swum along, newest point first. The renderer hangs each ring on this line a fixed
 * distance behind the face, so the body follows the exact path the head took. Client side only in practice; plain maths.
 */
public final class CoilPath {
    private static final double STEP = 0.25;
    private static final int MAX = 600;

    private final ArrayDeque<Vec3> points = new ArrayDeque<>();

    /** Adds the head's position once it has moved a quarter block. The first call lays a straight line out behind it. */
    public void record(Vec3 head, float yaw) {
        if (this.points.isEmpty()) {
            Vec3 back = new Vec3(Mth.sin(yaw * Mth.DEG_TO_RAD), 0.0, -Mth.cos(yaw * Mth.DEG_TO_RAD));
            for (int k = 0; k < 240; k++) {
                this.points.addLast(head.add(back.scale(k * STEP)));
            }
            return;
        }
        if (head.distanceToSqr(this.points.peekFirst()) >= STEP * STEP) {
            this.points.addFirst(head);
            while (this.points.size() > MAX) {
                this.points.removeLast();
            }
        }
    }

    public boolean isEmpty() {
        return this.points.isEmpty();
    }

    /**
     * For each i, pos[i] is the point i * spacing behind the head along the path and dir[i] the unit heading there (toward
     * the head). Past the end of the recorded line the body runs straight on.
     */
    public void sample(Vec3 head, double spacing, Vec3[] pos, Vec3[] dir) {
        int n = pos.length;
        Vec3 a = head;
        Vec3 heading = new Vec3(0.0, 0.0, 1.0);
        double walked = 0.0;
        int i = 0;
        Iterator<Vec3> it = this.points.iterator();
        while (i < n && it.hasNext()) {
            Vec3 b = it.next();
            Vec3 ab = b.subtract(a);
            double len = ab.length();
            if (len < 1.0E-4) {
                continue;
            }
            heading = ab.scale(-1.0 / len);
            while (i < n && i * spacing <= walked + len) {
                double u = (i * spacing - walked) / len;
                pos[i] = a.add(ab.scale(u));
                dir[i] = heading;
                i++;
            }
            walked += len;
            a = b;
        }
        for (; i < n; i++) {
            pos[i] = a.subtract(heading.scale(i * spacing - walked));
            dir[i] = heading;
        }
    }
}
