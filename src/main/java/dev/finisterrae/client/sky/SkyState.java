package dev.finisterrae.client.sky;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

/**
 * Which skies show where the player is. Biomes are sampled on a grid round the player, weighted by distance, and each
 * sky's share eases toward its target every tick, so crossing a biome edge fades from one sky to the next. The two
 * strongest skies are drawn and mixed.
 */
public final class SkyState {
    private static final int GRID = 3;          // samples from -GRID..GRID on each axis
    private static final int STEP = 16;         // blocks between samples
    private static final double SIGMA = 28.0;   // blocks
    private static final float EASE = 0.04F;    // share of the gap closed per tick

    private static final Map<SkyDef, Float> weights = new HashMap<>();
    private static @Nullable ResourceLocation forced;
    private static @Nullable SkyDef a, b;
    private static float wB;
    private static final float[] fog = new float[3];
    private static boolean hasFog;

    private SkyState() {}

    /** Test hook: show only this sky (by definition id), or null to go back to biomes, easing from the forced sky. */
    public static void force(@Nullable ResourceLocation skyId) {
        forced = skyId;
        if (skyId != null) weights.clear();
    }

    static void reset() {
        weights.clear();
        a = null;
        b = null;
        hasFog = false;
    }

    public static void tick(@Nullable Level level, @Nullable BlockPos at) {
        if (level == null || at == null || level.dimension() != Level.END) {
            reset();
            return;
        }
        Map<SkyDef, Float> target = new HashMap<>();
        SkyDef pinned = forced == null ? null : SkyData.get(forced);
        if (pinned != null) {
            target.put(pinned, 1F);
        } else {
            double total = 0;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int dx = -GRID; dx <= GRID; dx++) {
                for (int dz = -GRID; dz <= GRID; dz++) {
                    double d2 = (dx * dx + dz * dz) * (double) (STEP * STEP);
                    float w = (float) Math.exp(-d2 / (2 * SIGMA * SIGMA));
                    p.set(at.getX() + dx * STEP, at.getY(), at.getZ() + dz * STEP);
                    Holder<Biome> biome = level.getBiome(p);
                    SkyDef sky = SkyData.forBiome(biome.unwrapKey().map(ResourceKey::location).orElse(null));
                    if (sky == null) continue;
                    target.merge(sky, w, Float::sum);
                    total += w;
                }
            }
            if (total > 0) {
                for (Map.Entry<SkyDef, Float> e : target.entrySet()) e.setValue((float) (e.getValue() / total));
            }
        }
        boolean snap = weights.isEmpty() || pinned != null;
        for (SkyDef d : target.keySet()) weights.putIfAbsent(d, 0F);
        for (Iterator<Map.Entry<SkyDef, Float>> it = weights.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<SkyDef, Float> e = it.next();
            float t = target.getOrDefault(e.getKey(), 0F);
            float w = snap ? t : e.getValue() + (t - e.getValue()) * EASE;
            if (w < 0.002F && t == 0F) it.remove();
            else e.setValue(w);
        }
        SkyDef first = null, second = null;
        float w1 = 0, w2 = 0;
        float r = 0, g = 0, bl = 0, sum = 0;
        for (Map.Entry<SkyDef, Float> e : weights.entrySet()) {
            float w = e.getValue();
            float[] f = e.getKey().fog();
            r += f[0] * w;
            g += f[1] * w;
            bl += f[2] * w;
            sum += w;
            if (w > w1) {
                second = first;
                w2 = w1;
                first = e.getKey();
                w1 = w;
            } else if (w > w2) {
                second = e.getKey();
                w2 = w;
            }
        }
        a = first;
        b = second;
        wB = second == null ? 0F : w2 / (w1 + w2);
        hasFog = sum > 0;
        if (hasFog) {
            fog[0] = r / sum;
            fog[1] = g / sum;
            fog[2] = bl / sum;
        }
    }

    public static @Nullable SkyDef skyA() { return a; }

    public static @Nullable SkyDef skyB() { return b; }

    public static float weightB() { return wB; }

    public static boolean hasFog() { return hasFog; }

    public static float[] fog() { return fog; }
}
