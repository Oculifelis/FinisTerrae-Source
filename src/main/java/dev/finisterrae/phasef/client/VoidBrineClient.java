package dev.finisterrae.phasef.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.landmark.VoidBrine;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

/** Client look of Void Brine: its own still and flowing textures (untinted) and a short deep violet fog when inside it. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT)
public final class VoidBrineClient {
    private static final float FOG_R = 0.13F, FOG_G = 0.07F, FOG_B = 0.24F;

    private VoidBrineClient() {}

    @SubscribeEvent
    public static void models(RegisterFluidModelsEvent event) {
        event.register(new FluidModel.Unbaked(
            new Material(FinisTerrae.id("block/void_brine_still")),
            new Material(FinisTerrae.id("block/void_brine_flow")),
            null,
            (FluidTintSource) null), VoidBrine.SOURCE, VoidBrine.FLOWING);
    }

    @SubscribeEvent
    public static void extensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                                       float darkenWorldAmount, Vector4f fluidFogColor) {
                fluidFogColor.set(FOG_R, FOG_G, FOG_B, 1F);
            }

            @Override
            public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance,
                                        float partialTick, FogData fogData) {
                fogData.environmentalStart = -6F;
                fogData.environmentalEnd = 18F;
                fogData.skyEnd = 18F;
                fogData.cloudEnd = 18F;
                fogData.color.set(FOG_R, FOG_G, FOG_B, 1F);
            }
        }, VoidBrine.TYPE.get());
    }
}
