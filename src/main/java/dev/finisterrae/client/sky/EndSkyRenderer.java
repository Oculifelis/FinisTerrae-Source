package dev.finisterrae.client.sky;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.finisterrae.FinisTerrae;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;

/**
 * Draws the per-biome End sky: one cube round the camera, every pixel worked out in end_sky.fsh from the sky data.
 * Called in place of the vanilla End sky (LevelRendererMixin); a dimension effect that draws its own sky still wins.
 */
public final class EndSkyRenderer {
    /** Frames drawn so far; read by the automated test. */
    public static long drawCount;

    private static @Nullable ShaderInstance shader;
    private static int program = -1;
    private static int locPose, locInfo, locInfo2, locPalA, locPalB, locDripA, locDripB;

    private EndSkyRenderer() {}

    public static void registerShader(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), FinisTerrae.id("end_sky"), DefaultVertexFormat.POSITION),
                s -> shader = s);
        } catch (IOException e) {
            com.mojang.logging.LogUtils.getLogger().error("Could not load the End sky shader", e);
        }
    }

    /** Draws the sky and returns true, or returns false to leave the vanilla End sky in place. */
    public static boolean render(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        ShaderInstance sh = shader;
        if (sh == null || mc.level == null || mc.level.dimension() != Level.END || !SkyConfig.enabled() || ShaderPacks.active()) {
            return false;
        }
        SkyDef a = SkyState.skyA();
        if (a == null) return false;
        SkyDef b = SkyState.skyB();
        float wB = b == null ? 0F : SkyState.weightB();
        if (b == null) b = a;

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(() -> sh);

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (int i = 0; i < 6; i++) {
            Matrix4f pose = new Matrix4f();
            switch (i) {
                case 1 -> pose.rotationX((float) (Math.PI / 2));
                case 2 -> pose.rotationX((float) (-Math.PI / 2));
                case 3 -> pose.rotationX((float) Math.PI);
                case 4 -> pose.rotationZ((float) (Math.PI / 2));
                case 5 -> pose.rotationZ((float) (-Math.PI / 2));
                default -> { }
            }
            bb.vertex(pose, -100F, -100F, -100F).endVertex();
            bb.vertex(pose, -100F, -100F, 100F).endVertex();
            bb.vertex(pose, 100F, -100F, 100F).endVertex();
            bb.vertex(pose, 100F, -100F, -100F).endVertex();
        }

        ProgramManager.glUseProgram(sh.getId());
        upload(sh.getId(), poseStack.last().pose(), a, b, wB);
        BufferUploader.drawWithShader(bb.end());

        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        drawCount++;
        return true;
    }

    /** Sky data as plain uniforms; the program must be bound. */
    private static void upload(int id, Matrix4f pose, SkyDef a, SkyDef b, float wB) {
        if (id != program) {
            program = id;
            locPose = GL20.glGetUniformLocation(id, "SkyPose");
            locInfo = GL20.glGetUniformLocation(id, "Info");
            locInfo2 = GL20.glGetUniformLocation(id, "Info2");
            locPalA = GL20.glGetUniformLocation(id, "PalA");
            locPalB = GL20.glGetUniformLocation(id, "PalB");
            locDripA = GL20.glGetUniformLocation(id, "DripA");
            locDripB = GL20.glGetUniformLocation(id, "DripB");
        }
        GL20.glUniformMatrix4fv(locPose, false, pose.get(new float[16]));
        GL20.glUniform4f(locInfo, wB, a.style(), b.style(), a.seed());
        GL20.glUniform4f(locInfo2, b.seed(), 0, 0, 0);
        GL20.glUniform4fv(locPalA, palette(a));
        GL20.glUniform4fv(locPalB, palette(b));
        GL20.glUniform4fv(locDripA, drips(a));
        GL20.glUniform4fv(locDripB, drips(b));
    }

    private static float[] palette(SkyDef d) {
        float[] p = d.palette();
        float[] out = new float[20];
        for (int i = 0; i < 5; i++) {
            out[i * 4] = p[i * 3];
            out[i * 4 + 1] = p[i * 3 + 1];
            out[i * 4 + 2] = p[i * 3 + 2];
            out[i * 4 + 3] = 1F;
        }
        return out;
    }

    private static float[] drips(SkyDef d) {
        float[] t = d.dripTops();
        float[] out = new float[49 * 4];
        System.arraycopy(t, 0, out, 0, Math.min(t.length, out.length));
        return out;
    }
}
