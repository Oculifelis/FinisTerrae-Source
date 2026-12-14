package dev.finisterrae.entity;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;

/**
 * Every Finis Terrae mob's numbers, read from datapacks: data/&lt;ns&gt;/finisterrae/mob_tuning/&lt;mob&gt;.json, one file per
 * mob, keyed by the mob's id. A pack can change any field and /reload applies it. The values in code are only the
 * fallback when a field is missing.
 */
public final class Tuning {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("mob_tuning"), "finisterrae/mob_tuning");

    private Tuning() {}

    /** Loads the class so the table is registered before the first world loads. */
    public static void init() {
    }

    public static double get(String mob, String field, double fallback) {
        return TABLE.number(FinisTerrae.id(mob), field, fallback);
    }

    public static int ticks(String mob, String field, int fallback) {
        return (int) Math.round(get(mob, field, fallback));
    }
}
