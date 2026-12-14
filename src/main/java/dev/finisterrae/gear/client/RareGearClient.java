package dev.finisterrae.gear.client;

import dev.finisterrae.FinisTerrae;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the rare gear: the Veilwing Cape's worn layer on players and mannequins. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class RareGearClient {
    private RareGearClient() {}

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<?> player = event.getPlayerRenderer(skin);
            if (player != null) {
                player.addLayer(new VeilwingCapeLayer(player, event.getEntityModels()));
            }
            AvatarRenderer<?> mannequin = event.getMannequinRenderer(skin);
            if (mannequin != null) {
                mannequin.addLayer(new VeilwingCapeLayer(mannequin, event.getEntityModels()));
            }
        }
    }
}
