package org.phobos.core.util;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.phobos.api.ShaderProgramHandle;
import org.phobos.core.render.shader.ManagedShaderProgram;
import org.phobos.core.render.shader.ProgramSamplerVariable;

public final class BufferUtils {
   private static ManagedShaderProgram activeShader;

   public static void setActiveShader(ShaderProgramHandle shaderProgramHandle) {
      activeShader = shaderProgramHandle instanceof ManagedShaderProgram managedShaderProgram ? managedShaderProgram : null;
   }

   public static ManagedShaderProgram getActiveShader() {
      return activeShader;
   }

   public static void handleBufferBuilder(BufferBuilder bufferBuilder) {
      BuiltBuffer builtBuffer = bufferBuilder.endNullable();
      if (builtBuffer != null) {
         ManagedShaderProgram managedShaderProgram = activeShader;
         activeShader = null;
         if (managedShaderProgram == null) {
            RenderLayer.of("phobos_immediate", RenderSetup.builder(RenderPipelines.GUI).build()).draw(builtBuffer);
         } else if (!managedShaderProgram.ensureDrawable()) {
            builtBuffer.close();
         } else {
            drawWithShader(managedShaderProgram, builtBuffer);
         }
      }
   }

   private static void drawWithShader(ManagedShaderProgram managedShaderProgram, BuiltBuffer builtBuffer) {
      BuiltBuffer.DrawParameters drawParameters = builtBuffer.getDrawParameters();
      RenderPipeline renderPipeline = managedShaderProgram.getPipeline(drawParameters.mode());
      if (renderPipeline == null) {
         builtBuffer.close();
         return;
      }

      boolean bl = isGuiDraw(builtBuffer);
      Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
      GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride != null
         ? RenderSystem.outputColorTextureOverride
         : framebuffer.getColorAttachmentView();
      GpuTextureView gpuTextureView2 = null;
      if (framebuffer.useDepthAttachment) {
         gpuTextureView2 = RenderSystem.outputDepthTextureOverride != null
            ? RenderSystem.outputDepthTextureOverride
            : framebuffer.getDepthAttachmentView();
      }

      try {
         GpuBufferSlice gpuBufferSlice = managedShaderProgram.writeUniforms(bl);

         try (RenderPass renderPass = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(
                  () -> "Phobos " + managedShaderProgram.getIdentifier(), gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty()
               )) {
            renderPass.setPipeline(renderPipeline);
            renderPass.setUniform("PhobosParams", gpuBufferSlice);
            bindSamplers(managedShaderProgram, renderPass);
            ScissorState scissorState = RenderSystem.getScissorStateForRenderTypeDraws();
            if (scissorState.isEnabled()) {
               renderPass.enableScissor(scissorState.getX(), scissorState.getY(), scissorState.getWidth(), scissorState.getHeight());
            }

            renderPass.setVertexBuffer(0, drawParameters.format().uploadImmediateVertexBuffer(builtBuffer.getBuffer()));
            if (builtBuffer.getSortedBuffer() != null) {
               renderPass.setIndexBuffer(drawParameters.format().uploadImmediateIndexBuffer(builtBuffer.getSortedBuffer()), drawParameters.indexType());
            } else {
               RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(drawParameters.mode());
               renderPass.setIndexBuffer(shapeIndexBuffer.getIndexBuffer(drawParameters.indexCount()), shapeIndexBuffer.getIndexType());
            }

            renderPass.drawIndexed(0, 0, drawParameters.indexCount(), 1);
         }
      } catch (IllegalStateException illegalStateException) {
         if (loggedSkips.add(managedShaderProgram.getIdentifier())) {
            LogUtils.getLogger().warn("Skipped Phobos draw for {}: {}", managedShaderProgram.getIdentifier(), illegalStateException.getMessage());
         }
      } finally {
         builtBuffer.close();
      }
   }

   private static final java.util.Set<Identifier> loggedSkips = java.util.concurrent.ConcurrentHashMap.newKeySet();

   private static void bindSamplers(ManagedShaderProgram managedShaderProgram, RenderPass renderPass) {
      for (String string : managedShaderProgram.getSamplerNames()) {
         ProgramSamplerVariable programSamplerVariable = managedShaderProgram.textMap2.get(string);
         if (programSamplerVariable == null) {
            continue;
         }

         Object object = programSamplerVariable.object;
         if (object == null) {
            continue;
         }

         GpuTextureView gpuTextureView = null;
         GpuSampler gpuSampler = null;
         if (object instanceof Framebuffer framebuffer) {
            try {
               gpuTextureView = framebuffer.getColorAttachmentView();
            } catch (RuntimeException runtimeException) {
               continue;
            }

            gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
         } else if (object instanceof AbstractTexture abstractTexture) {
            try {
               gpuTextureView = abstractTexture.getGlTextureView();
            } catch (RuntimeException runtimeException2) {
               continue;
            }

            gpuSampler = abstractTexture.getSampler();
         }

         if (gpuTextureView != null && gpuSampler != null) {
            renderPass.bindTexture(string, gpuTextureView, gpuSampler);
         }
      }
   }

   private static boolean isGuiDraw(BuiltBuffer builtBuffer) {
      VertexFormat vertexFormat = builtBuffer.getDrawParameters().format();
      int i = vertexFormat.getOffset(VertexFormatElement.POSITION);
      if (i < 0) {
         return true;
      }

      int j = vertexFormat.getVertexSize();
      int k = builtBuffer.getDrawParameters().vertexCount();
      if (j <= 0 || k <= 0) {
         return true;
      }

      ByteBuffer byteBuffer = builtBuffer.getBuffer().duplicate();
      byteBuffer.position(0);

      for (int l = 0; l < k; l++) {
         if (byteBuffer.getFloat(l * j + i + 8) != 0.0F) {
            return false;
         }
      }

      return true;
   }

   public BufferUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
