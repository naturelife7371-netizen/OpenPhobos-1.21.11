package org.phobos.core.util;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;

public final class BufferUtils {
   public static void handleBufferBuilder(BufferBuilder bufferBuilder) {
      BuiltBuffer builtBuffer = bufferBuilder.endNullable();
      if (builtBuffer != null) {
         RenderLayer.of("phobos_immediate", RenderSetup.builder(RenderPipelines.GUI).build()).draw(builtBuffer);
      }
   }

   public BufferUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
