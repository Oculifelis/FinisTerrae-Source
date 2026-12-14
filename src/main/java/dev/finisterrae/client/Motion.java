package dev.finisterrae.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import dev.finisterrae.FinisTerrae;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;

/**
 * A looping motion clip from assets/&lt;ns&gt;/motion/&lt;mob&gt;/&lt;clip&gt;.json: a list of cosine terms, each adding
 * {@code offset + amp * cos(360 * cycles * t / length + phase)} to one bone channel (rot in degrees, pos in pixels,
 * scale as a factor added to 1, axis 0/1/2 = x/y/z, model space with +y down). Resource packs can replace the files.
 */
public final class Motion {
    private static final Map<String, Motion> CACHE = new HashMap<>();
    private static final Motion EMPTY = new Motion(1.0F, List.of());

    private static final int ROT = 0, POS = 1, SCALE = 2;

    private record Term(String bone, int ch, int axis, float amp, float cycles, float phase, float offset) {}

    private final float length;
    private final List<Term> terms;

    private Motion(float length, List<Term> terms) {
        this.length = length;
        this.terms = terms;
    }

    /** The clip, loaded on first use (and again after a resource reload clears the cache). */
    public static Motion get(String mob, String clip) {
        return CACHE.computeIfAbsent(mob + "/" + clip, k -> load(mob, clip));
    }

    public static void clear() {
        CACHE.clear();
    }

    private static Motion load(String mob, String clip) {
        try {
            Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(FinisTerrae.id("motion/" + mob + "/" + clip + ".json"));
            if (r.isEmpty()) {
                LogUtils.getLogger().warn("Finis Terrae: motion {}/{} is missing", mob, clip);
                return EMPTY;
            }
            try (Reader in = r.get().openAsReader()) {
                JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                List<Term> terms = new ArrayList<>();
                for (JsonElement e : o.getAsJsonArray("terms")) {
                    JsonObject t = e.getAsJsonObject();
                    String ch = t.get("ch").getAsString();
                    terms.add(new Term(t.get("bone").getAsString(), "rot".equals(ch) ? ROT : "scale".equals(ch) ? SCALE : POS, t.get("axis").getAsInt(),
                        t.get("amp").getAsFloat(), t.get("cycles").getAsFloat(), t.get("phase").getAsFloat(),
                        t.has("offset") ? t.get("offset").getAsFloat() : 0.0F));
                }
                return new Motion(Math.max(0.05F, o.get("length").getAsFloat()), terms);
            }
        } catch (Exception ex) {
            LogUtils.getLogger().warn("Finis Terrae: motion {}/{} could not be read", mob, clip, ex);
            return EMPTY;
        }
    }

    /** The clip's length in seconds. */
    public float length() {
        return this.length;
    }

    /** Adds the clip at {@code seconds}, scaled by {@code weight}, onto the bones (which hold their rest pose already). */
    public void apply(Map<String, ModelPart> bones, float seconds, float weight) {
        if (weight <= 0.0F) {
            return;
        }
        for (Term t : this.terms) {
            ModelPart p = bones.get(t.bone);
            if (p == null) {
                continue;
            }
            float v = weight * (t.offset + t.amp * Mth.cos((360.0F * t.cycles * seconds / this.length + t.phase) * Mth.DEG_TO_RAD));
            if (t.ch == ROT) {
                v *= Mth.DEG_TO_RAD;
                switch (t.axis) {
                    case 0 -> p.xRot += v;
                    case 1 -> p.yRot += v;
                    default -> p.zRot += v;
                }
            } else if (t.ch == SCALE) {
                switch (t.axis) {
                    case 0 -> p.xScale += v;
                    case 1 -> p.yScale += v;
                    default -> p.zScale += v;
                }
            } else {
                switch (t.axis) {
                    case 0 -> p.x += v;
                    case 1 -> p.y += v;
                    default -> p.z += v;
                }
            }
        }
    }
}
