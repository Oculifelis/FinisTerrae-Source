package dev.finisterrae.client;

import net.minecraft.util.Mth;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.world.level.BlockAndTintGetter;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A slow drift of colour over fallow bark, warm ivory to cool ash, from smooth noise on the block position. Its patches
 * run over a dozen blocks or more, so a trunk or limb reads as one weathered surface instead of a repeated tile. Only the
 * bark sides take it; the end grain stays as painted.
 */
public final class FallowBarkTint implements BlockColor {
    private static final int IVORY_R = 255, IVORY_G = 247, IVORY_B = 228;
    private static final int ASH_R = 218, ASH_G = 223, ASH_B = 232;

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null) return mix(0.35);
        double t = 0.72 * noise(pos.getX() / 19.0, pos.getY() / 15.0, pos.getZ() / 19.0, 0)
            + 0.28 * noise(pos.getX() / 7.0, pos.getY() / 6.0, pos.getZ() / 7.0, 1);
        // stretch the middle out so both ends show up, then clamp
        t = Mth.clamp((t - 0.5) * 1.8 + 0.5, 0.0, 1.0);
        return mix(t);
    }

    private static int mix(double t) {
        int r = (int) Math.round(IVORY_R + (ASH_R - IVORY_R) * t);
        int g = (int) Math.round(IVORY_G + (ASH_G - IVORY_G) * t);
        int b = (int) Math.round(IVORY_B + (ASH_B - IVORY_B) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Smooth value noise, 0..1. */
    private static double noise(double x, double y, double z, int layer) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y), z0 = (int) Math.floor(z);
        double fx = smooth(x - x0), fy = smooth(y - y0), fz = smooth(z - z0);
        double v = 0;
        for (int i = 0; i < 8; i++) {
            int ox = i & 1, oy = (i >> 1) & 1, oz = (i >> 2) & 1;
            double w = (ox == 1 ? fx : 1 - fx) * (oy == 1 ? fy : 1 - fy) * (oz == 1 ? fz : 1 - fz);
            v += w * hash(x0 + ox, y0 + oy, z0 + oz, layer);
        }
        return v;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double hash(int x, int y, int z, int layer) {
        long h = (layer + 0x5DEECE66DL) ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return (h >>> 11) * 0x1.0p-53;
    }
}
