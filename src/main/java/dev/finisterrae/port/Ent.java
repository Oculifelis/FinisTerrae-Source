package dev.finisterrae.port;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.phys.Vec3;

/** Small entity helpers for calls newer versions have built in. */
public final class Ent {
    private Ent() {}

    public static void push(Entity e, Vec3 v) {
        e.push(v.x, v.y, v.z);
    }

    public static boolean undead(Entity e) {
        return e instanceof LivingEntity l && l.getMobType() == MobType.UNDEAD;
    }

    public static void ignite(Entity e, double seconds) {
        e.setSecondsOnFire((int) Math.ceil(seconds));
    }

    public static int lerpDiscrete(float t, int a, int b) {
        int d = b - a;
        return a + net.minecraft.util.Mth.floor(t * (d - 1)) + (t > 0.0F ? 1 : 0);
    }

    /** Newer versions' melee box: the mob's box (joined with its vehicle's) widened by the default attack reach. */
    public static net.minecraft.world.phys.AABB attackBox(net.minecraft.world.entity.Mob mob) {
        Entity vehicle = mob.getVehicle();
        net.minecraft.world.phys.AABB own = mob.getBoundingBox();
        net.minecraft.world.phys.AABB box = own;
        if (vehicle != null) {
            net.minecraft.world.phys.AABB v = vehicle.getBoundingBox();
            box = new net.minecraft.world.phys.AABB(Math.min(own.minX, v.minX), own.minY, Math.min(own.minZ, v.minZ),
                Math.max(own.maxX, v.maxX), own.maxY, Math.max(own.maxZ, v.maxZ));
        }
        double reach = Math.sqrt(2.04F) - 0.6F;
        return box.inflate(reach, 0.0, reach);
    }
}
