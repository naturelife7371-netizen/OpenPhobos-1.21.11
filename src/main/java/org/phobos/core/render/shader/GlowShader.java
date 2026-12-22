package org.phobos.core.render.shader;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL30;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.WindowCallback;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform1;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform2;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderRegistry;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.TextureUniform;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform4;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderProgramHandle;

public class GlowShader implements MinecraftHolder {
   public FloatUniform2 floatUniform2;
   public FloatUniform4 floatUniform4;
   public TextureUniform textureUniform;
   public Framebuffer framebuffer;
   public FloatUniform2 floatUniform22;
   public FloatUniform1 floatUniform1;
   public FloatUniform2 floatUniform23;
   public static final ShaderProgramHandle shaderProgramHandle = ShaderRegistry.getINSTANCE().resolveShaderProgramHandle2(Identifier.of("phobos", "c_glow"), VertexFormats.POSITION);

   public void run3() {
      Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
      if (this.framebuffer != null && framebuffer.getColorAttachment() != null && this.framebuffer.getColorAttachment() != null) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(
               framebuffer.getColorAttachment(),
               this.framebuffer.getColorAttachment(),
               0,
               0,
               0,
               0,
               0,
               Math.min(framebuffer.textureWidth, this.framebuffer.textureWidth),
               Math.min(framebuffer.textureHeight, this.framebuffer.textureHeight)
            );
      }

      if (this.framebuffer != null
         && (this.framebuffer.textureWidth != mc.getWindow().getFramebufferWidth() || this.framebuffer.textureHeight != mc.getWindow().getFramebufferHeight())) {
         this.framebuffer.resize(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
      }

      this.floatUniform23.handleFloat(framebuffer.textureWidth, framebuffer.textureHeight);
      if (this.framebuffer != null) {
         this.textureUniform.handleFramebuffer(this.framebuffer);
      }
      BufferUtils.setActiveShader(shaderProgramHandle);
   }

   public void handleFloat(float f, float f2, Color color, float f3) {
      if (this.framebuffer == null) {
         this.framebuffer = new SimpleFramebuffer("GlowShader", mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), false);
      }

      float f4 = (float)mc.getWindow().getScaleFactor();
      int i = mc.getWindow().getScaledHeight();
      int i2 = mc.getWindow().getScaledWidth();
      this.floatUniform1.handleFloat5(f3 * f4);
      this.floatUniform22.handleFloat(i2 * f4, i * f4);
      this.floatUniform2.handleFloat(f, f2);
      this.floatUniform4.handleFloat3(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
      this.textureUniform.handleFramebuffer(this.framebuffer);
   }

   public void run() {
      this.floatUniform23 = shaderProgramHandle.resolveFloatUniform2("InputResolution");
      this.floatUniform2 = shaderProgramHandle.resolveFloatUniform2("coord");
      this.floatUniform4 = shaderProgramHandle.resolveFloatUniform4("color1");
      this.floatUniform22 = shaderProgramHandle.resolveFloatUniform2("uSize");
      this.floatUniform1 = shaderProgramHandle.resolveFloatUniform1("radius");
      this.textureUniform = shaderProgramHandle.resolveTextureUniform("InputSampler");
      WindowCallback.windowCallbackEvent.register((WindowCallback)(minecraftClient, window) -> {
         if (this.framebuffer != null) {
            this.framebuffer.resize(window.getFramebufferWidth(), window.getFramebufferHeight());
         }
      });
   }

   public GlowShader() {
      this.run();
   }
}

