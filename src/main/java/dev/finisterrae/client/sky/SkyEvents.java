package dev.finisterrae.client.sky;

import net.minecraftforge.event.TickEvent;
import dev.finisterrae.FinisTerrae;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ViewportEvent;

/** Hooks the End sky into the game: biome blend each tick, fog tint always (also under shader packs). */
@Mod.EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class SkyEvents {
    private SkyEvents() {}

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!SkyConfig.enabled() || mc.level == null || mc.player == null) {
            SkyState.tick(null, null);
            return;
        }
        SkyState.tick(mc.level, mc.player.blockPosition());
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor event) {
        if (!SkyState.hasFog() || !SkyConfig.enabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.END) return;
        float[] f = SkyState.fog();
        event.setRed(f[0]);
        event.setGreen(f[1]);
        event.setBlue(f[2]);
    }
}
