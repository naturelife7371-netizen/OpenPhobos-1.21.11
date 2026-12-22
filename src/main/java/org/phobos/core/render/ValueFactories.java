package org.phobos.core.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.Window;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.util.StagedPipeline;

public final class ValueFactories implements MinecraftHolder {
   public static final StagedPipeline<Double> doubleValueStagedPipeline = StagedPipeline.createStagedPipeline2(
      (propertyBag, doubleValue) -> {
         Window window = mc.getWindow();
         Matrix4f matrix4f = new Matrix4f()
            .setOrtho(0.0F, (float)(window.getFramebufferWidth() / doubleValue), (float)(window.getFramebufferHeight() / doubleValue), 0.0F, 1000.0F, 21000.0F);
         GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
            .write(matrix4f, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
         RenderSystem.setProjectionMatrix(gpuBufferSlice, ProjectionType.ORTHOGRAPHIC);
         Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
         matrix4fStack.popMatrix();
         matrix4fStack.pushMatrix();
         matrix4fStack.translation(0.0F, 0.0F, -11000.0F);
      },
      (propertyBag, doubleValue) -> {
      }
   );

   public static StagedPipeline<Double> getDoubleValueStagedPipeline() {
      return doubleValueStagedPipeline;
   }

   public ValueFactories() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
