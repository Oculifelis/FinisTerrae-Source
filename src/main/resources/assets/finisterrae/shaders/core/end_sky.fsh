#version 330
#extension GL_ARB_separate_shader_objects : require

// Finis Terrae End sky. One look per style id; the palette, seed and style come from the sky JSON.
// Angles: az 0 = north, growing east; el = elevation. PX is one pixel of the 1196x672 design stills.

layout(std140) uniform SkyParams {
    vec4 Info;      // x: weight of sky B, y: style A, z: style B, w: seed A
    vec4 Info2;     // x: seed B
    vec4 PalA[5];   // deep, mid, glow, accent, accent2
    vec4 PalB[5];
    vec4 DripA[49]; // 196 sepia strand tops (elevation, < -5 = none)
    vec4 DripB[49];
};

layout(location = 0) in vec3 vDir;
layout(location = 0) out vec4 fragColor;

const float TAU = 6.28318531;
const float PI = 3.14159265;
const float PX = 1.0 / 480.0;
const int DRIP_COLS = 196;

vec3 C0, C1, C2, C3, C4; // deep, mid, glow, accent, accent2 of the sky being drawn
float PXS;               // design pixels per screen pixel
int DRIPSET;

// ------------------------------------------------------------------ noise (periodic in az)

uint hsh(int ix, int iy, int s) {
    uint h = uint(ix) * 374761393u + uint(iy) * 668265263u + uint(s) * 1442695041u;
    h = (h ^ (h >> 13)) * 1274126177u;
    return h ^ (h >> 16);
}
float h01(int ix, int iy, int s) { return float(hsh(ix, iy, s)) / 4294967295.0; }
int wrapi(int i, int p) { if (p <= 0) return i; int m = i % p; return m < 0 ? m + p : m; }
float sm(float a, float b, float x) { float t = clamp((x - a) / (b - a), 0.0, 1.0); return t * t * (3.0 - 2.0 * t); }
float kq(float k) { return max(1.0, floor(k * TAU + 0.5)) / TAU; }
int kp(float k) { return int(max(1.0, floor(k * TAU + 0.5))); }
float wd(float a, float b) { float d = a - b; return d - TAU * floor((d + PI) / TAU); }

float vn(vec2 q, int s, int P) {
    vec2 i = floor(q);
    vec2 f = q - i;
    vec2 u = f * f * (3.0 - 2.0 * f);
    int x0 = int(i.x), y0 = int(i.y);
    int x1 = wrapi(x0 + 1, P);
    x0 = wrapi(x0, P);
    float a = h01(x0, y0, s), b = h01(x1, y0, s), c = h01(x0, y0 + 1, s), d = h01(x1, y0 + 1, s);
    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 q, int s, int oct, int P) {
    float a = 1.0, sum = 0.0, n = 0.0, f = 1.0;
    int per = P;
    for (int i = 0; i < oct; i++) {
        sum += a * vn(q * f + vec2(float(i) * 17.3, -float(i) * 9.1), s + i * 101, per);
        n += a;
        a *= 0.5;
        f *= 2.0;
        per *= 2;
    }
    return sum / n;
}

// fbm(az * kx + ox, el * ky + oy) with az made seamless
float F(float kx, float ky, float az, float el, float ox, float oy, int s, int oct) {
    return fbm(vec2(az * kq(kx) + ox, el * ky + oy), s, oct, kp(kx));
}

float worley(vec2 q, int s, int P) {
    vec2 i = floor(q);
    float f1 = 9.0, f2 = 9.0;
    for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
        vec2 c = i + vec2(x, y);
        int cx = wrapi(int(c.x), P), cy = int(c.y);
        vec2 pt = c + vec2(h01(cx, cy, s), h01(cx, cy, s + 77));
        float d = length(pt - q);
        if (d < f1) { f2 = f1; f1 = d; } else if (d < f2) { f2 = d; }
    }
    return f2 - f1;
}

vec3 irid(float ph) { return vec3(0.5 + 0.5 * cos(ph), 0.5 + 0.5 * cos(ph + 2.1), 0.5 + 0.5 * cos(ph + 4.2)); }

// ------------------------------------------------------------------ stars

vec3 dirOf(float az, float el) { return vec3(cos(el) * sin(az), sin(el), -cos(el) * cos(az)); }

// style 0: stars (small + some big). style 1: pearls (two soft glows).
float starField(vec3 dir, float az, float el, float dens, int seed, float bright, float bigFrac, int style) {
    float c = clamp(PX * sqrt(0.6 / dens), 0.006, 0.25);
    int naz = int(max(1.0, floor(TAU / c + 0.5)));
    float caz = TAU / float(naz);
    float cz = c;
    float lam = dens * caz * cz / (PX * PX);
    float z = dir.y;
    int ia = int(floor((az + PI) / caz));
    int iz = int(floor(z / cz));
    float sum = 0.0;
    float sS = max(0.55, 0.75 * PXS), sB = max(1.6, 0.75 * PXS);
    float sP1 = max(1.4, 0.75 * PXS), sP2 = max(6.0, 0.75 * PXS);
    for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
        int i = ia + dx, j = iz + dy;
        int wi = wrapi(i, naz);
        if (h01(wi, j, seed) > lam) continue;
        float sa = (float(i) + h01(wi, j, seed + 1)) * caz - PI;
        float sz = clamp((float(j) + h01(wi, j, seed + 2)) * cz, -1.0, 1.0);
        vec3 sd = dirOf(sa, asin(sz));
        float d = length(dir - sd) / PX;
        float u = h01(wi, j, seed + 3);
        float b = clamp((pow(max(1.0 - u, 1e-4), -1.0 / 2.2) - 1.0) * 0.25 + 0.15, 0.0, 2.5) * bright;
        if (style == 0) {
            sum += 3.0 * b / (TAU * sS * sS) * exp(-d * d / (2.0 * sS * sS));
            if (h01(wi, j, seed + 4) < bigFrac) sum += 15.0 * b / (TAU * sB * sB) * exp(-d * d / (2.0 * sB * sB));
        } else {
            b = mix(0.4, 1.0, u);
            sum += 30.0 * b / (TAU * sP1 * sP1) * exp(-d * d / (2.0 * sP1 * sP1));
            sum += 30.0 * b / (TAU * sP2 * sP2) * exp(-d * d / (2.0 * sP2 * sP2));
        }
    }
    return sum;
}

// ------------------------------------------------------------------ shared layers

vec3 gradient(float el, float hi, float power) {
    float up = clamp(el / hi, 0.0, 1.0);
    return mix(C1 * 0.8 + C2 * 0.18, C0, pow(up, power));
}

vec3 horizonGlow(float el, float a, vec3 col) {
    return (exp(-pow(el / 0.03, 2.0)) * 0.45 + exp(-pow(el / 0.13, 2.0)) * 0.3) * a * col;
}

float lightDisc(float az, float el, float a0, float e0, float r, float core, float halo) {
    float d = length(vec2(wd(az, a0), el - e0));
    return exp(-pow(d / r, 2.0)) * core + exp(-pow(d / (r * 6.0), 2.0)) * halo;
}

vec3 voidSea(vec3 dir, float az, float el, int s, float lightAz, float rough) {
    float d = max(-el, 0.0);
    float den = -dir.y + 0.018;
    float X = dir.x / den, Z = -dir.z / den;
    float wave = fbm(vec2(X * 0.55, Z * 0.18), s + 10, 5, 0);
    float fres = 0.12 + 0.88 * exp(-d * 9.0);
    vec3 horiz = C1 * 0.8 + C2 * 0.22;
    vec3 sea = mix(C0 * 0.5, horiz * 1.1 + C2 * 0.15, fres);
    sea *= 0.75 + 0.6 * rough * (wave - 0.5) * fres * 2.0;
    float sparkle = sm(0.72, 0.9, fbm(vec2(X * 2.2, Z * 0.9), s + 11, 3, 0));
    float path = exp(-pow(wd(az, lightAz) / (0.05 + 0.6 * d), 2.0));
    float swell = pow(1.0 - abs(2.0 * fbm(vec2(X * 0.3, Z * 0.12), s + 12, 3, 0) - 1.0), 6.0);
    // glints stay near the horizon: close in, the plane noise stretches into large soft spots
    float near = sm(0.22, 0.03, d);
    float glint = (sparkle * (0.06 + 1.5 * path) * exp(-d * 4.0) + swell * 0.18 * fres) * near;
    sea += glint * (C3 * 0.6 + C2 * 0.6);
    return sea + path * exp(-d * 3.0) * 0.18 * near * C2;
}

vec3 nebula(float az, float el, int seed, float amt, float scale, out float dd) {
    float v = el * scale;
    float w1 = F(scale, scale, az, el, 3.1, -1.7, seed + 1, 4);
    float w2 = F(scale, scale, az, el, -5.2, 2.3, seed + 2, 4);
    float n = fbm(vec2(az * kq(1.7 * scale) + 2.2 * w1, v * 1.7 + 2.2 * w2), seed + 3, 6, kp(1.7 * scale));
    float dens = sm(0.40, 0.82, n);
    float hue = fbm(vec2(az * kq(0.8 * scale) + w2, v * 0.8), seed + 4, 3, kp(0.8 * scale));
    vec3 c = hue < 0.5 ? mix(C1 * 1.6, C4, clamp(hue * 2.0, 0.0, 1.0)) : mix(C4, C3, clamp(hue * 2.0 - 1.0, 0.0, 1.0));
    float dust = sm(0.52, 0.78, fbm(vec2(az * kq(3.2 * scale) + w1 * 3.0, v * 3.2 - w2 * 2.0), seed + 5, 5, kp(3.2 * scale)));
    dd = dens * (1.0 - 0.8 * dust);
    return (c * pow(dd, 1.3) * 1.05 + C2 * pow(dd, 4.0) * 0.9) * amt;
}

float caustics(float az, float el, int seed) {
    float v = el * 4.2;
    float wx = fbm(vec2(az * kq(2.4 * 0.9) + 3.0, v * 0.9), seed + 1, 3, kp(2.4 * 0.9)) - 0.5;
    float wy = fbm(vec2(az * kq(2.4 * 0.9) - 7.0, v * 0.9 + 2.0), seed + 2, 3, kp(2.4 * 0.9)) - 0.5;
    float e1 = worley(vec2(az * kq(2.4 * 2.2) + wx * 2.8, v * 1.6 + wy * 2.8), seed + 3, kp(2.4 * 2.2));
    float e2 = worley(vec2(az * kq(2.4 * 4.1) - wy * 2.2 + 5.0, v * 3.0 + wx * 2.2), seed + 4, kp(2.4 * 4.1));
    float c = exp(-e1 * 13.0) * 0.6 + exp(-e2 * 16.0) * 0.12;
    float patchy = sm(0.3, 0.75, fbm(vec2(az * kq(2.4 * 0.45), v * 0.45), seed + 5, 3, kp(2.4 * 0.45)));
    float fade = sm(0.02, 0.2, el) * (1.0 - 0.97 * sm(0.16, 0.42, el));
    return c * fade * (0.25 + 0.75 * patchy);
}

// ------------------------------------------------------------------ the skies

vec3 skyMainIsland(vec3 dir, float az, float el, int s) {
    vec3 sky = C0 + gradient(el, 0.9, 0.6) * 0.25;
    float band = exp(-pow((el - 0.35 - 0.3 * sin(az)) / 0.09, 2.0));
    float river = band * (0.4 + 0.6 * sm(0.45, 0.8, F(6.0, 6.0, az, el, 0.0, 0.0, s + 2, 5)));
    sky += river * C4 * 0.35;
    sky += starField(dir, az, el, 0.006, s + 3, 0.9, 0.03, 0) * (0.3 + 0.7 * band + 0.25) * 0.7;
    float a0 = -0.25, e0 = 0.16, r = 0.085;
    float dz = wd(az, a0);
    float d = length(vec2(dz, el - e0));
    float ang = atan(el - e0, dz);
    float streaks = 0.5 + 0.5 * fbm(vec2(ang * kq(9.0), float(s)), s + 4, 3, kp(9.0));
    float out1 = d > r ? 1.0 : 0.0;
    float corona = exp(-max(d - r, 0.0) / 0.035) * out1 * (0.6 + 0.8 * streaks) + exp(-max(d - r, 0.0) / 0.14) * out1 * 0.35;
    sky += corona * (C2 * 0.6 + C3 * 0.5);
    float disc = sm(r + 0.003, r - 0.003, d);
    sky = sky * (1.0 - disc) + C0 * 0.2 * disc;
    if (el < 0.0) sky = voidSea(dir, az, el, s, a0, 0.7) * 0.8;
    sky += horizonGlow(el, 0.4, C3 * 0.6);
    float dd;
    vec3 n = nebula(az + 0.4, el, s + 40, 1.0, 1.3, dd);
    float keep = sm(0.30, 0.65, d) * sm(0.04, 0.22, el);
    return sky + n * 0.26 * keep;
}

// ---- Highlands: thin violet veins forking up from below the horizon into a near-black sky

vec3 skyHighlands(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sky = C0 + gradient(el, 1.0, 0.45) * 0.3;
    float dd;
    sky += nebula(az, el, s, 0.18, 1.0, dd);
    float v = el * 2.6;
    float wx = (F(2.6, 3.38, az, el, 0.0, 0.0, s + 1, 4) - 0.5) * 2.2;
    float wy = (F(2.6, 3.38, az, el, 5.0, 0.0, s + 2, 4) - 0.5) * 2.2;
    float e1 = worley(vec2(az * kq(4.8) + wx * 1.6, (v - 0.4) * 1.2 + wy * 2.0), s + 3, kp(4.8));
    float e2 = worley(vec2(az * kq(10.0) + wx * 2.0 + 7.0, v * 2.6 + wy * 2.4), s + 4, kp(10.0));
    float reach = exp(-e / 0.36) * sm(-0.01, 0.04, el);
    float thin = sm(0.35, 0.7, F(2.2, 2.08, az, el, 0.0, 0.0, s + 5, 3));
    float k = reach * (0.3 + 0.7 * thin);
    float vv = (exp(-e1 * 55.0) + exp(-e2 * 60.0) * 0.35) * k;
    float soft = (exp(-e1 * 13.0) * 0.25 + exp(-e2 * 7.0) * 0.04) * k;
    sky += C3 * vv * 0.38 + C2 * vv * vv * vv * 0.06 + C4 * soft * 0.45;
    sky += starField(dir, az, el, 0.0035, s + 6, 0.7, 0.03, 0) * C2 * 0.6;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.0, 0.4) * 0.4;
    return sky + horizonGlow(el, 0.5, C3 * 0.6);
}

vec3 skyMidlands(vec3 dir, float az, float el, int s) {
    vec3 sky = C0 + gradient(el, 0.9, 0.6) * 0.3;
    float t = el - 0.32 + 0.45 * sin(az);
    float band = exp(-pow(t / 0.2, 2.0));
    float w = F(3.0, 3.0, az, el, 0.0, 0.0, s + 1, 4);
    float core = sm(0.35, 0.85, fbm(vec2(az * kq(4.0) + 2.0 * w, el * 4.0), s + 2, 6, kp(4.0))) * band;
    float lane = sm(0.55, 0.75, fbm(vec2(az * kq(9.0) + 3.0 * w, el * 9.0), s + 3, 5, kp(9.0))) * band;
    sky += core * mix(C4, C3, w) * 1.7 * (1.0 - 0.8 * lane) + band * C4 * 0.18;
    sky += starField(dir, az, el, 0.014, s + 4, 0.8, 0.02, 0) * (0.25 + 1.6 * band) * C2;
    if (el < 0.0) sky *= 0.4 + 0.6 * exp(3.0 * el);
    return sky + horizonGlow(el, 0.3, C2);
}

vec3 skyBarrens(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sky = C0 + gradient(el, 0.9, 0.4) * 0.5;
    float haze = F(1.4, 5.0, az, el, 0.0, 0.0, s + 1, 5);
    sky += sm(0.45, 0.8, haze) * exp(-e / 0.3) * C1 * 0.6;
    sky += starField(dir, az, el, 0.0018, s + 3, 0.55, 0.01, 0) * C2;
    sky += lightDisc(az, el, 0.42, 0.42, 0.004, 1.8, 0.12) * C2;
    if (el < 0.0) sky *= 0.5 + 0.5 * exp(4.0 * el);
    return sky + horizonGlow(el, 0.25, C2);
}

vec3 skyHalo(vec3 dir, float az, float el, int s) {
    vec3 sky = C0 + gradient(el, 0.9, 0.6) * 0.35;
    float dd;
    sky += nebula(az, el, s, 0.35, 1.0, dd);
    sky += starField(dir, az, el, 0.004, s + 3, 0.8, 0.03, 0) * 0.7;
    float dx = wd(az, 0.05), dy = (el - 0.95) * 1.15;
    float d = length(vec2(dx, dy));
    float R = 0.78;
    float ang = atan(dy, dx);
    float grain = 0.6 + 0.4 * fbm(vec2(ang * kq(40.0), d * 30.0), s + 7, 3, kp(40.0));
    float ring = exp(-pow((d - R) / 0.018, 2.0)) * grain + exp(-pow((d - R) / 0.06, 2.0)) * 0.35;
    sky += ring * C2 * 0.9;
    sky += exp(-pow((d - R + 0.035) / 0.01, 2.0)) * 0.6 * C3;
    sky += sm(R, R - 0.25, d) * 0.08 * C3;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.05, 0.6) * 0.75;
    return sky + horizonGlow(el, 0.5, C2);
}

vec3 skyPearlgrass(vec3 dir, float az, float el, int s) {
    vec3 sky = gradient(el, 1.0, 0.7) * 1.05;
    float wisp = fbm(vec2(az * kq(1.2), el * 9.0 + 2.0 * F(2.0, 2.0, az, el, 0.0, 0.0, s + 1, 3)), s + 2, 5, kp(1.2));
    sky += sm(0.5, 0.82, wisp) * sm(0.0, 0.25, el) * (1.0 - sm(0.5, 1.0, el)) * C2 * 0.28;
    sky += exp(-pow(el / 0.18, 2.0)) * irid(az * 4.0 + el * 10.0 + 3.0 * F(2.0, 2.0, az, el, 0.0, 0.0, s + 3, 3)) * 0.18;
    sky += starField(dir, az, el, 0.0015, s + 4, 0.5, 0.03, 0) * sm(0.25, 0.6, el);
    sky += starField(dir, az, el, 0.0012, s + 5, 0.7, 0.2, 0) * C2 * 0.5;
    if (el < 0.0) sky *= 0.6 + 0.4 * exp(4.0 * el);
    return sky + horizonGlow(el, 0.7, C2);
}

vec3 skyFallow(vec3 dir, float az, float el, int s) {
    vec3 sky = gradient(el, 0.95, 0.55);
    sky += (C3 * 0.7 + C2 * 0.3) * caustics(az, el, s) * 0.75;
    sky += starField(dir, az, el, 0.0016, s + 6, 0.6, 0.03, 0) * C2 * sm(0.0, 0.3, el);
    sky += lightDisc(az, el, 0.18, 0.09, 0.012, 2.2, 0.35) * C2;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.18, 1.0);
    return sky + horizonGlow(el, 1.1, C2);
}

vec3 skyRimward(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sky = C0 + gradient(el, 1.0, 0.55) * 0.55;
    float sway = az + 0.08 * sin(7.0 * el + 3.0 * az) + 0.05 * (F(2.0, 2.0, az, el, 0.0, 0.0, s + 1, 3) - 0.5);
    float v1 = fbm(vec2(sway * kq(9.0), el * 1.2), s + 2, 4, kp(9.0));
    float v2 = fbm(vec2(sway * kq(22.0) + 4.0, el * 2.0), s + 3, 3, kp(22.0));
    float veil = sm(0.42, 0.78, v1) * (0.6 + 0.4 * v2);
    float height = 0.22 + 0.22 * F(2.2, 0.0, az, 0.0, 0.0, 0.0, s + 4, 3);
    veil *= exp(-e / height) * sm(-0.01, 0.02, el);
    sky += veil * (C2 * 0.35 + C3 * 0.25);
    sky += (exp(-pow(el / 0.012, 2.0)) * 0.9 + exp(-pow(el / 0.05, 2.0)) * 0.35) * (C2 * 0.6 + C3 * 0.4);
    sky += starField(dir, az, el, 0.005, s + 5, 0.9, 0.04, 0) * (1.0 - clamp(2.0 * veil, 0.0, 1.0)) * sm(0.05, 0.3, e) * 0.8;
    if (el < 0.0) {
        float spray = exp(-max(-el, 0.0) / 0.04) * sm(0.45, 0.8, F(14.0, 3.0, az, el, 0.0, 0.0, s + 6, 3));
        sky = voidSea(dir, az, el, s, 0.0, 0.7) * 0.85 + spray * C2 * 0.3;
    }
    return sky + horizonGlow(el, 0.4, C3);
}

vec3 skyNacre(vec3 dir, float az, float el, int s) {
    vec3 sky = C0 + gradient(el, 1.0, 0.5) * 0.4;
    float path = 0.32 + 0.22 * sin(az) + 0.06 * sin(3.0 * az + float(s));
    float wob = F(3.0, 3.0, az, el, 0.0, 0.0, s + 1, 4) - 0.5;
    float d = el - path + 0.05 * wob;
    float w = 0.07 + 0.03 * sin(2.0 * az + 1.0);
    float rib = exp(-pow(d / w, 2.0));
    float edge = exp(-pow((abs(d) - 0.8 * w) / 0.012, 2.0));
    float fold = 0.6 + 0.4 * (0.5 + 0.5 * sin(14.0 * az + 8.0 * wob));
    vec3 film = C2 * 0.62 + (irid(1.6 * d / w + az + 4.0 * wob) - 0.5) * 0.12;
    sky += film * rib * fold * 0.6 + edge * 0.35 * film + exp(-pow(d / (4.0 * w), 2.0)) * 0.08 * C3;
    sky += starField(dir, az, el, 0.000059, s + 7, 1.0, 0.0, 1) * (C2 * 0.8 + C4 * 0.15) * sm(0.08, 0.14, el);
    sky += starField(dir, az, el, 0.004, s + 3, 0.7, 0.03, 0) * 0.6;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.2, 0.5) * 0.85;
    return sky + horizonGlow(el, 0.6, C2 * 0.6 + C4 * 0.3);
}

vec3 skyEbb(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    float amt = 1.15;
    vec3 sky = gradient(el, 1.0, 0.6) * 0.8;
    float w = F(1.2, 1.6, az, el, 0.0, 0.0, s + 1, 4);
    float bands = pow(0.5 + 0.5 * cos(30.0 * el - 5.0 * w + az), 10.0) * sm(0.0, 0.05, el) * exp(-e / 0.4);
    bands *= (0.5 + 0.5 * sm(0.35, 0.7, F(3.0, 1.5, az, el, 0.0, 0.0, s + 2, 3))) * (0.75 + 0.25 * (0.5 + 0.5 * sin(40.0 * az + 8.0 * el + 10.0 * w)));
    sky += bands * (C3 * 0.8 + C2 * 0.25) * amt;
    sky += starField(dir, az, el, 0.006, s + 3, 1.0, 0.08, 0) * (0.15 + 3.0 * bands) * C2 * 1.4;
    sky += exp(-pow(el / 0.2, 2.0)) * C4 * 0.12;
    sky += starField(dir, az, el, 0.003, s + 4, 0.5, 0.03, 0) * C2 * 0.6;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.0, 0.8) * 0.9;
    return sky + horizonGlow(el, 0.8, C3 * 0.7);
}

vec3 skyOssarium(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sky = mix(C2 * 0.62, C1 * 0.85, sm(0.0, 0.22, e));
    sky = mix(sky, C0 * 1.1, sm(0.22, 0.65, e));
    float rr = length(vec2(wd(az, 0.05) * 0.75, el + 6.0));
    float wob = F(0.8, 0.8, az, el, 0.0, 0.0, s + 1, 3) - 0.5;
    float ph = (rr + wob * 0.10) * TAU / 0.13;
    float bands = pow(0.5 + 0.5 * cos(ph), 2.0);
    float fade = sm(0.03, 0.12, e) * (1.0 - sm(0.30, 0.55, e));
    float vary = 0.55 + 0.45 * sm(0.25, 0.75, F(1.4, 0.6, az, el, 0.0, 0.0, s + 2, 3));
    sky += bands * fade * vary * 0.05 * C4;
    sky -= (1.0 - bands) * fade * vary * 0.02 * C1;
    float grain = fbm(vec2(az, el) / PX / 1.6, s + 3, 2, 0) - 0.5;
    sky *= 1.0 + grain * 0.035 * sm(0.0, 0.3, e);
    sky += exp(-pow(el / 0.05, 2.0)) * C3 * 0.18;
    if (el < 0.0) sky = (voidSea(dir, az, el, s, 0.0, 0.3) * 0.4 + C1 * 0.35) * (0.55 + 0.45 * exp(max(el, -1.0) * 6.0));
    return sky + horizonGlow(el, 0.10, C2 * 0.7 + C3 * 0.3);
}

// ---- Sepia: a dark violet ink tide filling the upper sky, seen from below, with faint pale ripples

vec3 skySepia(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sky = C0 + gradient(el, 1.0, 0.5) * 0.5;
    float den = max(dir.y, 0.02);
    float X = dir.x / den, Z = -dir.z / den;
    float wave = fbm(vec2(X * 0.35, Z * 0.25), s + 1, 5, 0);
    float rip = pow(1.0 - abs(2.0 * fbm(vec2(X * 0.6 + wave * 2.0, Z * 0.45), s + 2, 4, 0) - 1.0), 8.0);
    float cover = sm(0.06, 0.22, e);
    vec3 ceil = mix(C4, C1 * 1.3, sm(0.3, 0.75, wave));
    sky = mix(sky, ceil, cover);
    sky += C3 * rip * cover * exp(-e / 0.8) * 0.5;
    float lip = exp(-pow((e - 0.11) / 0.05, 2.0)) * (0.6 + 0.4 * F(4.0, 4.0, az, el, 0.0, 0.0, s + 3, 3));
    sky += C2 * lip * 0.08;
    sky += starField(dir, az, el, 0.0018, s + 6, 0.5, 0.03, 0) * C2 * (1.0 - cover) * sm(0.0, 0.06, e) * 0.6;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.0, 0.4) * 0.5;
    return sky + horizonGlow(el, 0.5, C2);
}

// ---- Lantern Cliffs: flint night with a cold green horizon and a dark band that swallows stars

vec3 skyLantern(vec3 dir, float az, float el, int s) {
    float e = max(el, 0.0);
    vec3 sick = vec3(0.42, 0.95, 0.62);
    vec3 sky = mix(C1, C0, pow(sm(0.0, 0.5, e), 0.7));
    float air = exp(-pow((e - 0.16) / 0.09, 2.0)) * (0.7 + 0.3 * F(1.5, 4.0, az, el, 0.0, 0.0, s + 1, 3));
    sky += air * C4 * 0.10;
    float bleed = (exp(-e / 0.06) * 0.14 + exp(-e / 0.16) * 0.05) * (0.75 + 0.5 * F(2.0, 6.0, az, el, 0.0, 0.0, s + 31, 4));
    float pit = exp(-pow((e - 0.20) / 0.07, 2.0)) * (0.85 + 0.3 * F(1.2, 3.0, az, el, 0.0, 0.0, s + 32, 3));
    sky += bleed * sick - pit * 0.04;
    float stars = starField(dir, az, el, 0.0045, s + 3, 0.65, 0.03, 0) + starField(dir, az, el, 0.0006, s + 4, 1.4, 0.03, 0);
    vec3 tone = 0.85 + 0.3 * (F(30.0, 30.0, az, el, 0.0, 0.0, s + 5, 2) - 0.5) * vec3(1.0, 0.0, -1.0);
    float gain = sm(0.02, 0.12, e) * (1.0 - 0.85 * clamp(pit, 0.0, 1.0));
    sky += stars * C2 * tone * gain;
    if (el < 0.0) sky = voidSea(dir, az, el, s, 0.0, 0.3) * 0.45;
    float line = (exp(-pow(el / 0.010, 2.0)) * 0.28 + exp(-pow(el / 0.045, 2.0)) * 0.08) * 1.2;
    return max(sky + line * sick * 1.1, vec3(0.0));
}

vec3 skyOf(int style, vec3 dir, float az, float el, int s) {
    switch (style) {
        case 1: return skyHighlands(dir, az, el, s);
        case 2: return skyMidlands(dir, az, el, s);
        case 3: return skyBarrens(dir, az, el, s);
        case 4: return skyHalo(dir, az, el, s);
        case 5: return skyPearlgrass(dir, az, el, s);
        case 6: return skyFallow(dir, az, el, s);
        case 7: return skyRimward(dir, az, el, s);
        case 8: return skyNacre(dir, az, el, s);
        case 9: return skyEbb(dir, az, el, s);
        case 10: return skyOssarium(dir, az, el, s);
        case 11: return skySepia(dir, az, el, s);
        case 12: return skyLantern(dir, az, el, s);
        default: return skyMainIsland(dir, az, el, s);
    }
}

void main() {
    vec3 dir = normalize(vDir);
    PXS = max(length(fwidth(dir)) / PX, 0.25);
    float az = atan(dir.x, -dir.z);
    float el = asin(clamp(dir.y, -1.0, 1.0));
    float wB = Info.x;
    vec3 col = vec3(0.0);
    if (wB < 0.999) {
        C0 = PalA[0].rgb; C1 = PalA[1].rgb; C2 = PalA[2].rgb; C3 = PalA[3].rgb; C4 = PalA[4].rgb;
        DRIPSET = 0;
        col += skyOf(int(Info.y + 0.5), dir, az, el, int(Info.w + 0.5)) * (1.0 - wB);
    }
    if (wB > 0.001) {
        C0 = PalB[0].rgb; C1 = PalB[1].rgb; C2 = PalB[2].rgb; C3 = PalB[3].rgb; C4 = PalB[4].rgb;
        DRIPSET = 1;
        col += skyOf(int(Info.z + 0.5), dir, az, el, int(Info2.x + 0.5)) * wB;
    }
    col = (1.0 - exp(-max(col, vec3(0.0)) * 1.25)) / (1.0 - exp(-1.25));
    ivec2 fc = ivec2(gl_FragCoord.xy);
    col += (h01(fc.x, fc.y, 9) - 0.5) / 255.0;
    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
