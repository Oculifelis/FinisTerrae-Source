package dev.finisterrae.port.client;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** The camera facts the newer submit methods are handed. */
public class CameraRenderState {
    public Vec3 pos = Vec3.ZERO;
    public final Quaternionf orientation = new Quaternionf();

    public static CameraRenderState of(Camera camera) {
        CameraRenderState s = new CameraRenderState();
        if (camera != null) {
            s.pos = camera.getPosition();
            s.orientation.set(camera.rotation());
        }
        return s;
    }

    public double distanceToSqr(double x, double y, double z) {
        return this.pos.distanceToSqr(x, y, z);
    }
}
