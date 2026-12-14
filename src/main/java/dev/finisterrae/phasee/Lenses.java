package dev.finisterrae.phasee;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.compat.Curios;
import java.util.Comparator;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Shard Lens rules, read from data/&lt;ns&gt;/finisterrae/lens_rules/lens.json (synced to clients): "range", in blocks
 * from the holder's eyes. A lens works held in either hand or worn in a Curios slot (head). Which rifts it shows is worked
 * out here on either side; the client marks them through walls in the rift renderer.
 */
public final class Lenses {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("lens_rules"), "finisterrae/lens_rules").synced();
    public static final ResourceLocation RULES = FinisTerrae.id("lens");

    private Lenses() {}

    /** Loads the class at mod setup so the data table registers before the first datapack load. */
    static void init() {
    }

    public static double range() {
        return Math.max(0.0, TABLE.number(RULES, "range", 64));
    }

    private static boolean lens(ItemStack s) {
        return s.getItem() instanceof ShardLensItem;
    }

    /** True when the player holds a Shard Lens in either hand or wears one in a Curios slot. */
    public static boolean active(Player p) {
        return lens(p.getMainHandItem()) || lens(p.getOffhandItem()) || !Curios.find(p, Lenses::lens).isEmpty();
    }

    /** True when an open rift is within lens range of {@code eye}. */
    public static boolean inRange(Vec3 eye, Rift rift) {
        double r = range();
        return rift.isAlive() && rift.ended() == null && rift.position().add(0, rift.getBbHeight() * 0.5, 0).distanceToSqr(eye) <= r * r;
    }

    /** Every open rift within lens range of {@code eye}, nearest first (no lens check). */
    public static List<Rift> riftsAround(Level level, Vec3 eye) {
        double r = range();
        return level.getEntitiesOfClass(Rift.class, new AABB(eye, eye).inflate(r), rift -> inRange(eye, rift)).stream()
            .sorted(Comparator.comparingDouble(rift -> rift.distanceToSqr(eye))).toList();
    }

    /** The open rifts a player's lens shows: none without a lens. */
    public static List<Rift> shown(Player p) {
        return active(p) ? riftsAround(p.level(), p.getEyePosition()) : List.of();
    }
}
