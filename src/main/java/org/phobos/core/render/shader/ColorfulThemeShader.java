package org.phobos.core.render.shader;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.BufferManager;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.GlTexture;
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
import org.phobos.api.MinecraftHolder;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderProgramHandle;

public class ColorfulThemeShader implements MinecraftHolder {
   public FloatUniform1 floatUniform1;
   public FloatUniform1 floatUniform12;
   public FloatUniform2 floatUniform2;
   public static final ShaderProgramHandle shaderProgramHandle = ShaderRegistry.getINSTANCE()
      .resolveShaderProgramHandle2(Identifier.of("phobos", "theme_shader_colorful"), VertexFormats.POSITION);
   public Framebuffer framebuffer;

   public void run3() {
      Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
      if (this.framebuffer != null
         && (this.framebuffer.textureWidth != mc.getWindow().getFramebufferWidth() || this.framebuffer.textureHeight != mc.getWindow().getFramebufferHeight())) {
         this.framebuffer.resize(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
      }

      if (this.framebuffer != null) {
         BufferManager bufferManager = ((GlBackend)RenderSystem.getDevice()).getBufferManager();
         int i = ((GlTexture)this.framebuffer.getColorAttachment()).getOrCreateFramebuffer(bufferManager, this.framebuffer.getDepthAttachment());
         int j = ((GlTexture)framebuffer.getColorAttachment()).getOrCreateFramebuffer(bufferManager, framebuffer.getDepthAttachment());
         GlStateManager._glBindFramebuffer(36009, i);
         GlStateManager._glBindFramebuffer(36008, j);
         GL30.glBlitFramebuffer(
            0, 0, framebuffer.textureWidth, framebuffer.textureHeight, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight, 16384, 9729
         );
         GlStateManager._glBindFramebuffer(36160, j);
      }

      this.floatUniform2.handleFloat(framebuffer.textureWidth, framebuffer.textureHeight);
      BufferUtils.setActiveShader(shaderProgramHandle);
   }

   public ColorfulThemeShader() {
      this.run();
   }

   public void handleFloat(float f) {
      if (this.framebuffer == null) {
         this.framebuffer = new SimpleFramebuffer(null, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), false);
      }

      this.floatUniform12.handleFloat5(ShaderEffectManager.getFloatValue());
      this.floatUniform1.handleFloat5(f);
   }

   public void run() {
      this.floatUniform2 = shaderProgramHandle.resolveFloatUniform2("InputResolution");
      this.floatUniform12 = shaderProgramHandle.resolveFloatUniform1("time");
      this.floatUniform1 = shaderProgramHandle.resolveFloatUniform1("alpha");
      WindowCallback.windowCallbackEvent.register((WindowCallback)(minecraftClient, window) -> {
         if (this.framebuffer != null) {
            this.framebuffer.resize(window.getFramebufferWidth(), window.getFramebufferHeight());
         }
      });
   }
}

