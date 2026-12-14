package dev.finisterrae.sound;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.fundamentum.music.BossMusic;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Boss tracks, read from datapacks: data/&lt;ns&gt;/finisterrae/boss_music/&lt;mob&gt;.json, keyed by the boss's entity id,
 * with "sound" (a sound event id), "fade_in" and "fade_out" (ticks). A boss with no file plays no track of its own.
 * The track starts when a player starts seeing the boss bar and stops when the bar leaves them.
 */
public final class FTBossMusic {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("boss_music"), "finisterrae/boss_music");

    private FTBossMusic() {
    }

    /** Loads the class so the table is registered before the first world loads. */
    public static void init() {
    }

    private static @Nullable JsonObject rule(LivingEntity boss) {
        JsonObject o = TABLE.raw(BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()));
        return o != null && o.has("sound") ? o : null;
    }

    private static int ticks(JsonObject o, String field) {
        return o.has(field) ? Math.max(1, o.get(field).getAsInt()) : 40;
    }

    public static void start(ServerPlayer player, LivingEntity boss) {
        JsonObject o = rule(boss);
        if (o != null) {
            BossMusic.play(player, ResourceLocation.parse(o.get("sound").getAsString()), ticks(o, "fade_in"), boss);
        }
    }

    public static void stop(ServerPlayer player, LivingEntity boss) {
        JsonObject o = rule(boss);
        if (o == null) {
            return;
        }
        ResourceLocation now = BossMusic.current(player);
        if (now != null && now.equals(ResourceLocation.parse(o.get("sound").getAsString()))) {
            BossMusic.stop(player, ticks(o, "fade_out"));
        }
    }
}
