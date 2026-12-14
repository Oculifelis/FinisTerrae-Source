package dev.finisterrae.client.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.mixin.LevelRendererAccessor;
import java.util.OptionalDouble;
import java.util.Optional;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Draws the per-biome End sky: one cube round the camera, every pixel worked out in end_sky.fsh from the sky data. */
public final class EndSkyRenderer implements CustomSkyboxRenderer {
    public static final EndSkyRenderer INSTANCE = new EndSkyRenderer();

    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
        .withLocation(FinisTerrae.id("pipeline/end_sky"))
        .withVertexShader(FinisTerrae.id("core/end_sky"))
        .withFragmentShader(FinisTerrae.id("core/end_sky"))
        .withBindGroupLayout(BindGroupLayout.builder().withUniform("SkyParams", UniformType.UNIFORM_BUFFER).build())
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withVertexBinding(0, DefaultVertexFormat.POSITION)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .build();

    /** Frames drawn so far; read by the automated test. */
    public static long drawCount;

    private static final int UBO_SIZE = (2 + 5 + 5 + 49 + 49) * 16;
    private GpuBuffer cube;
    private MappableRingBuffer ubo;

    private EndSkyRenderer() {}

    @Override
    public boolean renderSky(LevelRenderState levelState, SkyRenderState state, Matrix4fc modelView, Runnable setupFog) {
        if (state.skybox != DimensionType.Skybox.END) return false;
        SkyDef a = SkyState.skyA();
        if (a == null) return false;
        SkyDef b = SkyState.skyB();
        float wB = b == null ? 0F : SkyState.weightB();
        if (b == null) b = a;
        setupFog.run();
        if (cube == null) cube = buildCube();
        if (ubo == null) ubo = new MappableRingBuffer(() -> "Finis Terrae sky UBO", 130, UBO_SIZE);
        write(a, b, wB);

        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = autoIndices.getBuffer(36);
        GpuTextureView color = Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTextureView();
        GpuTextureView depth = Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView();
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
            .writeTransform(new Matrix4f(modelView), new Vector4f(1, 1, 1, 1), new Vector3f(), new Matrix4f());
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Finis Terrae End sky", color, Optional.empty(), depth, OptionalDouble.empty())) {
            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setUniform("SkyParams", ubo.currentBuffer());
            pass.setVertexBuffer(0, cube.slice());
            pass.setIndexBuffer(indexBuffer, autoIndices.type());
            pass.drawIndexed(36, 1, 0, 0, 0);
        }
        ubo.rotate();
        drawCount++;

        SkyRenderer sky = ((LevelRendererAccessor) Minecraft.getInstance().levelRenderer).finisterrae$skyRenderer();
        if (sky != null && state.endFlashIntensity > 1.0E-5F) {
            sky.renderEndFlash(new PoseStack(), state.endFlashIntensity, state.endFlashXAngle, state.endFlashYAngle);
        }
        return true;
    }

    private void write(SkyDef a, SkyDef b, float wB) {
        try (GpuBufferSlice.MappedView view = ubo.currentBuffer().map(false, true)) {
            Std140Builder s = Std140Builder.intoBuffer(view.data());
            s.putVec4(wB, a.style(), b.style(), a.seed());
            s.putVec4(b.seed(), 0, 0, 0);
            for (SkyDef d : new SkyDef[] {a, b}) {
                float[] p = d.palette();
                for (int i = 0; i < 5; i++) s.putVec4(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], 1);
            }
            for (SkyDef d : new SkyDef[] {a, b}) {
                float[] t = d.dripTops();
                for (int i = 0; i < 49; i++) s.putVec4(t[i * 4], t[i * 4 + 1], t[i * 4 + 2], t[i * 4 + 3]);
            }
        }
    }

    private static GpuBuffer buildCube() {
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION.getVertexSize())) {
            BufferBuilder bb = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);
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
                bb.addVertex(pose, -100F, -100F, -100F);
                bb.addVertex(pose, -100F, -100F, 100F);
                bb.addVertex(pose, 100F, -100F, 100F);
                bb.addVertex(pose, 100F, -100F, -100F);
            }
            try (MeshData mesh = bb.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "Finis Terrae End sky cube", 40, mesh.vertexBuffer());
            }
        }
    }
}
