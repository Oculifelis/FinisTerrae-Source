package dev.finisterrae.phaseg.client;

import dev.finisterrae.FinisTerrae;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;

/**
 * Per-boss health bars. Each boss has a frame texture (the empty bar with its decoration) and a 182x5 fill strip that
 * sits where the vanilla bar track is. Layout numbers are in GUI pixels relative to the vanilla bar origin, which is
 * (screen centre - 91, 12) for the first bar. The boss is found by the translation key of the bar's name, so a boss
 * renamed with a name tag keeps the vanilla bar.
 *
 * <p>Lost health leaves a pale trail after the fill, one colour per track row (top to bottom). When the boss is hit the
 * trail holds at the old health for {@code hold} ms, then drains to the new health over {@code drain} ms.
 */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class BossBars {
    private static final int TRACK_X = 122;
    private static final int TRACK_Y = 12;
    private static final int FILL_W = 182;
    private static final int FILL_H = 5;
    private static final int CREST = 2;

    private static final int HOLD_MS = 500;
    private static final int DRAIN_MS = 750;

    private record Bar(ResourceLocation frame, ResourceLocation fill, int ox, int oy, int w, int h, int fy, int titleY, int shadow,
                       int[] trail, int hold, int drain) {}

    /** Trail state of one boss bar on screen. */
    private static final class Trail {
        float from;
        float last;
        long dropAt;
    }

    private static final Map<String, Bar> BARS = new HashMap<>();
    private static final Map<LerpingBossEvent, Trail> TRAILS = new WeakHashMap<>();

    static {
        bar("void_leviathan", 95, 3, 236, 41, 22, 5, 0x3F3F3F, 0xE3DDCD, 0xCDC7B7, 0xB8B2A2, 0xB9B4A0, 0xA09A8C);
        bar("void_hunter", 105, 2, 215, 35, 20, 5, 0x3F3F3F, 0xCEC6B9, 0xBAACAB, 0xB8ABA5, 0xB8AFA0, 0xA18F9F);
        bar("void_shell", 96, 2, 234, 35, 22, 5, 0x3F3F3F, 0xC9ACDC, 0xAE82BF, 0xAF7FBD, 0xAA81BD, 0x7F6290);
        bar("shulker_golem", 99, 1, 228, 50, 27, 5, 0x120918, 0xECE2D0, 0xD6D1AA, 0xB1AE82, 0xAEAA87, 0x857873);
        bar("chain_warden", 101, 3, 224, 46, 19, 5, 0x3F3F3F, 0x9299AB, 0x717A8B, 0x727890, 0x72788E, 0x505C68);
        bar("reliquary_warden", 96, 0, 234, 45, 30, 6, 0x0E040C, 0xFFE59E, 0xF1C663, 0xDC9B47, 0xD19F44, 0xAE7727);
        bar("orrery", 92, 2, 241, 40, 22, 5, 0x3F3F3F, 0xFEFCFF, 0xF5FFFC, 0xF7FCFF, 0xFBFEFF, 0xF6FEFF);
    }

    private BossBars() {}

    private static void bar(String id, int ox, int oy, int w, int h, int fy, int titleY, int shadow, int... trail) {
        int[] rows = new int[FILL_H];
        for (int i = 0; i < FILL_H; i++) {
            rows[i] = 0xFF000000 | trail[i];
        }
        BARS.put("entity." + FinisTerrae.MODID + "." + id, new Bar(
            FinisTerrae.id("textures/gui/boss_bar/" + id + "_frame.png"),
            FinisTerrae.id("textures/gui/boss_bar/" + id + "_fill.png"),
            ox, oy, w, h, fy, titleY, 0xFF000000 | shadow, rows, HOLD_MS, DRAIN_MS));
    }

    /** Where the trail ends this frame, as a fraction of the bar. */
    private static float trail(LerpingBossEvent boss, Bar bar, float p) {
        long now = Util.getMillis();
        Trail t = TRAILS.get(boss);
        if (t == null) {
            t = new Trail();
            t.from = p;
            t.last = p;
            TRAILS.put(boss, t);
            return p;
        }
        float cur = current(t, bar, p, now);
        if (p < t.last) {
            // hit (or still easing down from one): hold at what is showing now
            t.from = cur;
            t.dropAt = now;
        }
        t.last = p;
        if (cur <= p) {
            t.from = p;
            return p;
        }
        return current(t, bar, p, now);
    }

    private static float current(Trail t, Bar bar, float p, long now) {
        long since = now - t.dropAt - bar.hold();
        if (since <= 0) {
            return Math.max(t.from, p);
        }
        float k = Math.min(1.0F, since / (float) bar.drain());
        return Math.max(p, Mth.lerp(k, t.from, p));
    }

    private static Bar find(Component name) {
        if (name.getContents() instanceof TranslatableContents tc) {
            return BARS.get(tc.getKey());
        }
        return null;
    }

    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        LerpingBossEvent boss = event.getBossEvent();
        Bar bar = find(boss.getName());
        if (bar == null) {
            return;
        }
        event.setCanceled(true);
        GuiGraphics g = event.getGuiGraphics();
        RenderSystem.enableBlend();
        int ax = event.getX() - TRACK_X;
        int ay = event.getY() - TRACK_Y;

        g.blit(bar.frame(), ax + bar.ox(), ay + bar.oy(), 0, 0, bar.w(), bar.h(), bar.w(), bar.h());

        float p = boss.getProgress();
        int n = dev.finisterrae.port.Ent.lerpDiscrete(p, 0, FILL_W);
        int fx = event.getX();
        int fy = ay + bar.fy();
        int tn = dev.finisterrae.port.Ent.lerpDiscrete(trail(boss, bar, p), 0, FILL_W);
        if (tn > n) {
            for (int r = 0; r < FILL_H; r++) {
                g.fill(fx + n, fy + r, fx + tn, fy + r + 1, bar.trail()[r]);
            }
        }
        if (n > CREST) {
            g.blit(bar.fill(), fx, fy, 0, 0, n - CREST, FILL_H, FILL_W, FILL_H);
        }
        if (n > 0) {
            int c = Math.min(n, CREST);
            g.blit(bar.fill(), fx + n - c, fy, FILL_W - c, 0, c, FILL_H, FILL_W, FILL_H);
        }

        Font font = Minecraft.getInstance().font;
        Component name = boss.getName();
        int tx = event.getX() + FILL_W / 2 - font.width(name) / 2;
        int ty = ay + bar.titleY();
        g.drawString(font, name, tx + 1, ty + 1, bar.shadow(), false);
        g.drawString(font, name, tx, ty, 0xFFFFFFFF, false);

        RenderSystem.disableBlend();
        event.setIncrement(Math.max(event.getIncrement(), bar.oy() + bar.h() + 1));
    }
}
