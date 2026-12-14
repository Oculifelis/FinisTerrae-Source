package dev.finisterrae.link.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.finisterrae.FinisTerrae;
import java.io.Reader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/**
 * The Outer Coil's look, read from a resource pack: assets/finisterrae/finisterrae_fx/outer_coil.json. Ring spacing and
 * size, the miasma shroud's colour, thickness, pulse and drift, and how many particles it sheds. Missing fields keep the
 * values below.
 */
public final class CoilFx {
    public static final ResourceLocation FILE = FinisTerrae.id("finisterrae_fx/outer_coil.json");

    public static float spacing = 3.1F;
    public static float scale = 1.0F;
    public static int hazeColor = 0x5B4573;
    public static int hazeColorAngry = 0x7A3A3A;
    public static float hazeAlpha = 0.42F;
    public static float hazePulse = 0.12F;
    public static float hazePulseSpeed = 0.05F;
    public static float hazeDrift = 0.25F;
    public static float hazeDensity = 1.0F;
    public static int particleColor = 0x6B4E8A;
    public static float particleSize = 2.2F;
    public static float particlesPerTick = 3.0F;
    public static float wispChance = 0.25F;
    public static float starChance = 0.04F;
    public static float spinCoast = 0.012F;
    public static float spinBurst = 0.24F;
    public static float spinSpeedLow = 0.26F;
    public static float spinSpeedHigh = 0.5F;
    public static float spinEase = 0.12F;
    public static float slinkAmplitude = 0.85F;
    public static float slinkWavelength = 7.0F;
    public static float slinkRate = 0.05F;
    public static float slinkRateSpeed = 0.45F;
    public static float teethScale = 1.0F;

    private CoilFx() {}

    /** Spin rate the rings settle toward at this head speed (blocks per tick): slow while coasting, fast on a big move. */
    public static float targetSpin(float speed) {
        float f = Mth.clamp((speed - spinSpeedLow) / Math.max(1.0E-3F, spinSpeedHigh - spinSpeedLow), 0.0F, 1.0F);
        f = f * f * (3.0F - 2.0F * f);
        return Mth.lerp(f, spinCoast, spinBurst);
    }

    /** How far the slink wave's phase moves in one tick at this head speed. */
    public static float slinkStep(float speed) {
        return slinkRate + slinkRateSpeed * speed;
    }

    public static void reload(ResourceManager rm) {
        spacing = 3.1F;
        scale = 1.0F;
        hazeColor = 0x5B4573;
        hazeColorAngry = 0x7A3A3A;
        hazeAlpha = 0.42F;
        hazePulse = 0.12F;
        hazePulseSpeed = 0.05F;
        hazeDrift = 0.25F;
        hazeDensity = 1.0F;
        particleColor = 0x6B4E8A;
        particleSize = 2.2F;
        particlesPerTick = 3.0F;
        wispChance = 0.25F;
        starChance = 0.04F;
        spinCoast = 0.012F;
        spinBurst = 0.24F;
        spinSpeedLow = 0.26F;
        spinSpeedHigh = 0.5F;
        spinEase = 0.12F;
        slinkAmplitude = 0.85F;
        slinkWavelength = 7.0F;
        slinkRate = 0.05F;
        slinkRateSpeed = 0.45F;
        teethScale = 1.0F;
        Resource r = rm.getResource(FILE).orElse(null);
        if (r == null) {
            return;
        }
        try (Reader in = r.openAsReader()) {
            JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
            spacing = f(o, "spacing", spacing);
            scale = f(o, "scale", scale);
            hazeColor = color(o, "haze_color", hazeColor);
            hazeColorAngry = color(o, "haze_color_angry", hazeColorAngry);
            hazeAlpha = f(o, "haze_alpha", hazeAlpha);
            hazePulse = f(o, "haze_pulse", hazePulse);
            hazePulseSpeed = f(o, "haze_pulse_speed", hazePulseSpeed);
            hazeDrift = f(o, "haze_drift", hazeDrift);
            hazeDensity = f(o, "haze_density", hazeDensity);
            particleColor = color(o, "particle_color", particleColor);
            particleSize = f(o, "particle_size", particleSize);
            particlesPerTick = f(o, "particles_per_tick", particlesPerTick);
            wispChance = f(o, "wisp_chance", wispChance);
            starChance = f(o, "star_chance", starChance);
            spinCoast = f(o, "spin_coast", spinCoast);
            spinBurst = f(o, "spin_burst", spinBurst);
            spinSpeedLow = f(o, "spin_speed_low", spinSpeedLow);
            spinSpeedHigh = f(o, "spin_speed_high", spinSpeedHigh);
            spinEase = f(o, "spin_ease", spinEase);
            slinkAmplitude = f(o, "slink_amplitude", slinkAmplitude);
            slinkWavelength = f(o, "slink_wavelength", slinkWavelength);
            slinkRate = f(o, "slink_rate", slinkRate);
            slinkRateSpeed = f(o, "slink_rate_speed", slinkRateSpeed);
            teethScale = f(o, "teeth_scale", teethScale);
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Bad {}: {}", FILE, e.toString());
        }
    }

    private static float f(JsonObject o, String k, float fallback) {
        return o.has(k) ? o.get(k).getAsFloat() : fallback;
    }

    private static int color(JsonObject o, String k, int fallback) {
        if (!o.has(k)) {
            return fallback;
        }
        String s = o.get(k).getAsString().trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        return Integer.parseInt(s, 16) & 0xFFFFFF;
    }
}
