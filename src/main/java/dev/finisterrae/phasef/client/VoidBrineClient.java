package dev.finisterrae.phasef.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phasef.landmark.VoidBrine;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector3f;

/** Client look of Void Brine: its own still and flowing textures (untinted) and a short deep violet fog when inside it. */
@EventBusSubscriber(modid = FinisTerrae.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class VoidBrineClient {
    private static final float FOG_R = 0.13F, FOG_G = 0.07F, FOG_B = 0.24F;
    private static final ResourceLocation STILL = FinisTerrae.id("block/void_brine_still");
    private static final ResourceLocation FLOW = FinisTerrae.id("block/void_brine_flow");

    private VoidBrineClient() {}

    @SubscribeEvent
    public static void extensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOW;
            }

            @Override
            public int getTintColor() {
                return 0xFFFFFFFF;
            }

            @Override
            public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                                           float darkenWorldAmount, Vector3f fluidFogColor) {
                return new Vector3f(FOG_R, FOG_G, FOG_B);
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick,
                                        float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(-6F);
                RenderSystem.setShaderFogEnd(18F);
            }
        }, VoidBrine.TYPE.get());
    }
}
