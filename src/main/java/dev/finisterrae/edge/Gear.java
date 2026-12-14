package dev.finisterrae.edge;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;

/**
 * Numbers for the void edge gear, read from datapacks: data/&lt;ns&gt;/finisterrae/gear/&lt;item&gt;.json, keyed by the
 * item's id. /reload applies a change. The values in code are only the fallback when a field is missing.
 */
public final class Gear {
    public static final DataTable<JsonObject> TABLE = DataTables.registerJson(FinisTerrae.id("gear"), "finisterrae/gear");

    private Gear() {}

    public static void init() {
    }

    public static double get(String item, String field, double fallback) {
        return TABLE.number(FinisTerrae.id(item), field, fallback);
    }

    public static int ticks(String item, String field, int fallback) {
        return (int) Math.round(get(item, field, fallback));
    }
}
