package org.phobos.core.render.shader;

import com.mojang.blaze3d.opengl.GlStateManager;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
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

public class LinesFluidShader implements MinecraftHolder {
   public static final ShaderProgramHandle shaderProgramHandle = ShaderRegistry.getINSTANCE()
      .resolveShaderProgramHandle2(Identifier.of("phobos", "rendertype_lines_fluid"), VertexFormats.POSITION_COLOR_NORMAL);
   public FloatUniform2 floatUniform2;
   public FloatUniform1 floatUniform1;

   public void run() {
      this.floatUniform1 = shaderProgramHandle.resolveFloatUniform1("time");
      this.floatUniform2 = shaderProgramHandle.resolveFloatUniform2("resolution");
   }

   public void run3() {
      BufferUtils.setActiveShader(shaderProgramHandle);
   }

   public LinesFluidShader() {
      this.run();
   }

   public void run2() {
      this.floatUniform1.handleFloat5(ShaderEffectManager.floatValue);
      this.floatUniform2.handleFloat(mc.getWindow().getScaledWidth() * 2.0F, mc.getWindow().getScaledHeight() * 2.0F);
   }
}

