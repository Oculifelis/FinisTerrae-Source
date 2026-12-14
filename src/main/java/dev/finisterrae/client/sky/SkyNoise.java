package dev.finisterrae.client.sky;

/** Java copy of the sky shader's noise, used to find where Sepia's ink strands hang. Keep in step with end_sky.fsh. */
public final class SkyNoise {
    public static final float TAU = 6.28318531F;
    public static final float PI = 3.14159265F;
    public static final float PX = 1.0F / 480.0F;
    public static final int DRIP_COLS = 196;

    private SkyNoise() {}

    static float h01(int ix, int iy, int s) {
        int h = ix * 374761393 + iy * 668265263 + s * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (float) ((h & 0xFFFFFFFFL) / 4294967295.0);
    }

    static int wrapi(int i, int p) {
        if (p <= 0) return i;
        int m = i % p;
        return m < 0 ? m + p : m;
    }

    static float sm(float a, float b, float x) {
        float t = net.minecraft.util.Mth.clamp((x - a) / (b - a), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    static float kq(float k) { return Math.max(1.0F, (float) Math.floor(k * TAU + 0.5F)) / TAU; }

    static int kp(float k) { return (int) Math.max(1.0F, (float) Math.floor(k * TAU + 0.5F)); }

    static float vn(float qx, float qy, int s, int P) {
        float ix = (float) Math.floor(qx), iy = (float) Math.floor(qy);
        float fx = qx - ix, fy = qy - iy;
        float ux = fx * fx * (3 - 2 * fx), uy = fy * fy * (3 - 2 * fy);
        int x0 = (int) ix, y0 = (int) iy;
        int x1 = wrapi(x0 + 1, P);
        x0 = wrapi(x0, P);
        float a = h01(x0, y0, s), b = h01(x1, y0, s), c = h01(x0, y0 + 1, s), d = h01(x1, y0 + 1, s);
        float ab = a + (b - a) * ux, cd = c + (d - c) * ux;
        return ab + (cd - ab) * uy;
    }

    static float fbm(float qx, float qy, int s, int oct, int P) {
        float a = 1, sum = 0, n = 0, f = 1;
        int per = P;
        for (int i = 0; i < oct; i++) {
            sum += a * vn(qx * f + i * 17.3F, qy * f - i * 9.1F, s + i * 101, per);
            n += a;
            a *= 0.5F;
            f *= 2.0F;
            per *= 2;
        }
        return sum / n;
    }

    static float F(float kx, float ky, float az, float el, float ox, float oy, int s, int oct) {
        return fbm(az * kq(kx) + ox, el * ky + oy, s, oct, kp(kx));
    }

    /** Sepia ink thickness, same as skySepia in the shader. */
    static float sepiaThick(float az, float el, int s) {
        float e = Math.max(el, 0);
        float v = el * 1.4F;
        float q1 = F(1.4F, 1.4F, az, el, 1.7F, 9.2F, s + 1, 4);
        float q2 = F(1.4F, 1.4F, az, el, 8.3F, 2.8F, s + 2, 4);
        float u = az * kq(1.4F);
        float r1 = fbm(u + 4 * q1 + 1.7F, v + 4 * q2 + 9.2F, s + 3, 5, kp(1.4F));
        float r2 = fbm(u + 4 * q1 + 8.3F, v + 4 * q2 + 2.8F, s + 4, 5, kp(1.4F));
        float f = fbm(az * kq(1.12F) + 3 * r1, 0.8F * v + 3 * r2, s + 5, 4, kp(1.12F));
        float curl = Math.abs(r1 - r2);
        float reach = sm(0.06F, 0.4F, e);
        float ink = sm(0.5F, 0.64F, f + 0.2F * reach - 0.1F) * sm(0.07F, 0.2F, e);
        return ink * (0.55F + 0.45F * sm(0.3F, 0.7F, 3 * curl));
    }

    /** For each strand column round the sky: the elevation of the ink underside it hangs from, or -10 for none. */
    public static float[] sepiaDripTops(int s) {
        float[] tops = new float[DRIP_COLS];
        float colW = TAU / DRIP_COLS;
        for (int col = 0; col < DRIP_COLS; col++) {
            float az0 = (col + 0.5F + (h01(col, 0, s + 50) - 0.5F) * 0.7F) * colW - PI;
            tops[col] = -10;
            for (float el = 0.07F; el < 0.42F; el += PX) {
                if (sepiaThick(az0, el, s) > 0.64F) {
                    tops[col] = el;
                    break;
                }
            }
        }
        return tops;
    }
}
