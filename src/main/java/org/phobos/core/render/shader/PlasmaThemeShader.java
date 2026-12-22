package org.phobos.core.render.shader;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.opengl.GlStateManager;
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
import org.phobos.api.FloatUniform4;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderProgramHandle;

public class PlasmaThemeShader implements MinecraftHolder {
   public FloatUniform4 floatUniform4;
   public FloatUniform1 floatUniform1;
   public FloatUniform2 floatUniform2;
   public Framebuffer framebuffer;
   public static final ShaderProgramHandle shaderProgramHandle = ShaderRegistry.getINSTANCE()
      .resolveShaderProgramHandle2(Identifier.of("phobos", "theme_shader_plasma"), VertexFormats.POSITION);

   public PlasmaThemeShader() {
      this.run();
   }

   public void run() {
      this.floatUniform2 = shaderProgramHandle.resolveFloatUniform2("InputResolution");
      this.floatUniform1 = shaderProgramHandle.resolveFloatUniform1("time");
      this.floatUniform4 = shaderProgramHandle.resolveFloatUniform4("color");
      WindowCallback.windowCallbackEvent.register((WindowCallback)(minecraftClient, window) -> {
         if (this.framebuffer != null) {
            this.framebuffer.resize(window.getFramebufferWidth(), window.getFramebufferHeight());
         }
      });
   }

   public void run3() {
      Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
      if (this.framebuffer != null
         && (this.framebuffer.textureWidth != mc.getWindow().getFramebufferWidth() || this.framebuffer.textureHeight != mc.getWindow().getFramebufferHeight())) {
         this.framebuffer.resize(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
      }

      this.floatUniform2.handleFloat(framebuffer.textureWidth, framebuffer.textureHeight);
      BufferUtils.setActiveShader(shaderProgramHandle);
   }

   public void handleColor(Color color) {
      if (this.framebuffer == null) {
         this.framebuffer = new SimpleFramebuffer("phobos_plasma_theme", mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), false);
      }

      this.floatUniform1.handleFloat5(ShaderEffectManager.getFloatValue());
      this.floatUniform4.handleFloat3(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }
}

