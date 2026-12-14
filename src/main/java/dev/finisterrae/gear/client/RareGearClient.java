package dev.finisterrae.gear.client;

import dev.finisterrae.FinisTerrae;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the rare gear: the Veilwing Cape's worn layer on players. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class RareGearClient {
    private RareGearClient() {}

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer player) {
                player.addLayer(new VeilwingCapeLayer(player));
            }
        }
    }
}
