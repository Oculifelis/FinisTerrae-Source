package dev.finisterrae.dungeon;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The Citadel's dungeon tables, all read from datapacks under data/&lt;ns&gt;/finisterrae/:
 * <ul>
 * <li>seal_doors/&lt;door&gt;.json: the seals a door needs, how far it reaches, and which boss drops which seal.</li>
 * <li>dungeon_spawners/&lt;room&gt;.json: a room's group, the range that wakes it and the minutes before it refills.</li>
 * <li>boss_tuning/&lt;boss&gt;.json: respawn minutes, arena range, bag and every number of the boss's moves.</li>
 * </ul>
 * The values in code are only fallbacks for missing fields.
 */
public final class DungeonData {
    public static final DataTable<JsonObject> SEAL_DOORS = DataTables.registerJson(FinisTerrae.id("seal_doors"), "finisterrae/seal_doors");
    public static final DataTable<JsonObject> SPAWNERS = DataTables.registerJson(FinisTerrae.id("dungeon_spawners"), "finisterrae/dungeon_spawners");
    public static final DataTable<JsonObject> BOSSES = DataTables.registerJson(FinisTerrae.id("boss_tuning"), "finisterrae/boss_tuning");

    /** The door the Citadel's sockets belong to unless a template names another. */
    public static final ResourceLocation CITADEL_DOOR = FinisTerrae.id("citadel");

    private DungeonData() {}

    /** Loads the class so the tables are registered before the first world loads. */
    public static void init() {
    }

    public static double boss(ResourceLocation boss, String field, double fallback) {
        return BOSSES.number(boss, field, fallback);
    }

    public static double boss(String boss, String field, double fallback) {
        return boss(FinisTerrae.id(boss), field, fallback);
    }

    public static @Nullable String bossString(ResourceLocation boss, String field) {
        JsonObject o = BOSSES.raw(boss);
        return o != null && o.has(field) && o.get(field).isJsonPrimitive() ? o.get(field).getAsString() : null;
    }

    public static List<ResourceLocation> ids(@Nullable JsonObject o, String field) {
        List<ResourceLocation> out = new ArrayList<>();
        if (o != null && o.get(field) instanceof JsonArray a) {
            for (JsonElement e : a) {
                ResourceLocation id = ResourceLocation.tryParse(e.getAsString());
                if (id != null) {
                    out.add(id);
                }
            }
        }
        return out;
    }

    public static double num(@Nullable JsonObject o, String field, double fallback) {
        return o != null && o.has(field) && o.get(field).isJsonPrimitive() ? o.get(field).getAsDouble() : fallback;
    }

    /** One spawn group line: an entity type and how many of it the room holds. */
    public record Group(ResourceLocation entity, int count) {}

    public static List<Group> groups(@Nullable JsonObject room) {
        List<Group> out = new ArrayList<>();
        if (room != null && room.get("groups") instanceof JsonArray a) {
            for (JsonElement e : a) {
                JsonObject g = e.getAsJsonObject();
                ResourceLocation id = ResourceLocation.tryParse(g.get("entity").getAsString());
                if (id != null) {
                    out.add(new Group(id, (int) num(g, "count", 1)));
                }
            }
        }
        return out;
    }

    /** Every seal the given boss drops, over all doors. */
    public static List<ResourceLocation> sealsDroppedBy(ResourceLocation boss) {
        List<ResourceLocation> out = new ArrayList<>();
        for (JsonObject door : SEAL_DOORS.rawEntries().values()) {
            if (door.get("drops") instanceof JsonObject drops && drops.has(boss.toString())) {
                ResourceLocation seal = ResourceLocation.tryParse(drops.get(boss.toString()).getAsString());
                if (seal != null && !out.contains(seal)) {
                    out.add(seal);
                }
            }
        }
        return out;
    }
}
