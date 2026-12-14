package dev.finisterrae.client.sky;

import dev.finisterrae.FinisTerrae;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Hooks the End sky into the game: biome blend each tick, the renderer each frame, fog tint always (also under shader packs). */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class SkyEvents {
    private SkyEvents() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!SkyConfig.enabled() || mc.level == null || mc.player == null) {
            SkyState.tick(null, null);
            return;
        }
        SkyState.tick(mc.level, mc.player.blockPosition());
    }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        if (event.getRenderState().customSkyboxRenderer != null) return; // another mod already owns this sky
        if (event.getLevel().dimension() != Level.END || !SkyConfig.enabled() || ShaderPacks.active()) return;
        if (SkyState.skyA() == null) return;
        event.getRenderState().customSkyboxRenderer = EndSkyRenderer.INSTANCE;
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
