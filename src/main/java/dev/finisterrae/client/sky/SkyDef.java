package dev.finisterrae.client.sky;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

/**
 * One End sky, read from assets/&lt;ns&gt;/finisterrae_sky/&lt;name&gt;.json. Fields read: "style" (one of {@link #STYLES}),
 * "seed" (int), "colors" {deep, mid, glow, accent, accent2} as "#rrggbb", "fog" "#rrggbb", "biomes" [ids],
 * "default" (bool, the sky for biomes no file names).
 */
public record SkyDef(ResourceLocation id, int style, int seed, float[] palette, float[] fog, List<ResourceLocation> biomes, boolean isDefault, float[] dripTops) {
    public static final List<String> STYLES = List.of("main_island", "highlands", "midlands", "barrens", "halo", "pearlgrass",
        "fallow", "rimward", "nacre", "ebb", "ossarium", "sepia", "lantern");
    private static final String[] KEYS = {"deep", "mid", "glow", "accent", "accent2"};
    private static final float[] NO_DRIPS = new float[SkyNoise.DRIP_COLS];

    static {
        java.util.Arrays.fill(NO_DRIPS, -10F);
    }

    public static SkyDef parse(ResourceLocation id, JsonObject o) {
        String styleName = o.get("style").getAsString().toLowerCase(Locale.ROOT);
        int style = STYLES.indexOf(styleName);
        if (style < 0) throw new IllegalArgumentException("unknown sky style " + styleName);
        int seed = o.has("seed") ? o.get("seed").getAsInt() : 0;
        JsonObject colors = o.getAsJsonObject("colors");
        float[] pal = new float[15];
        for (int i = 0; i < 5; i++) {
            float[] c = hex(colors.get(KEYS[i]).getAsString());
            System.arraycopy(c, 0, pal, i * 3, 3);
        }
        float[] fog = o.has("fog") ? hex(o.get("fog").getAsString())
            : new float[] {pal[0] * 0.4F + pal[3] * 0.6F, pal[1] * 0.4F + pal[4] * 0.6F, pal[2] * 0.4F + pal[5] * 0.6F};
        List<ResourceLocation> biomes = new ArrayList<>();
        if (o.has("biomes")) {
            JsonArray arr = o.getAsJsonArray("biomes");
            for (JsonElement e : arr) biomes.add(ResourceLocation.parse(e.getAsString()));
        }
        boolean def = o.has("default") && o.get("default").getAsBoolean();
        float[] drips = styleName.equals("sepia") ? SkyNoise.sepiaDripTops(seed) : NO_DRIPS;
        return new SkyDef(id, style, seed, pal, fog, List.copyOf(biomes), def, drips);
    }

    static float[] hex(String s) {
        String h = s.startsWith("#") ? s.substring(1) : s;
        int v = Integer.parseInt(h, 16);
        return new float[] {((v >> 16) & 255) / 255F, ((v >> 8) & 255) / 255F, (v & 255) / 255F};
    }
}
