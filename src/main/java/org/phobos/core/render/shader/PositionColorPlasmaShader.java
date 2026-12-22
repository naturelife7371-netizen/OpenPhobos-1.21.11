package org.phobos.core.render.shader;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.awt.Color;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform1;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform2;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.KeyValue;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderRegistry;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.FloatUniform4;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.util.BufferUtils;
import org.phobos.api.ShaderProgramHandle;
import org.phobos.core.render.ColorUtils;

public class PositionColorPlasmaShader implements MinecraftHolder {
   public FloatUniform1 floatUniform1;
   public FloatUniform4 floatUniform4;
   public FloatUniform4 floatUniform42;
   public FloatUniform2 floatUniform2;
   public static final ShaderProgramHandle shaderProgramHandle = ShaderRegistry.getINSTANCE()
      .resolveShaderProgramHandle2(Identifier.of("phobos", "position_color_plasma"), VertexFormats.POSITION_COLOR);

   public void run() {
      this.floatUniform1 = shaderProgramHandle.resolveFloatUniform1("time");
      this.floatUniform4 = shaderProgramHandle.resolveFloatUniform4("color1");
      this.floatUniform42 = shaderProgramHandle.resolveFloatUniform4("color2");
      this.floatUniform2 = shaderProgramHandle.resolveFloatUniform2("resolution");
   }

   public void handleKeyValue(KeyValue<Color, Color> keyValue) {
      this.floatUniform1.handleFloat5(ShaderEffectManager.floatValue * 0.1F);
      this.floatUniform4.handleVector4f(ColorUtils.createVector4f(keyValue.getObject()));
      this.floatUniform42.handleVector4f(ColorUtils.createVector4f(keyValue.getObject2()));
      this.floatUniform2.handleFloat(mc.getWindow().getScaledWidth() * 2.0F, mc.getWindow().getScaledHeight() * 2.0F);
   }

   public PositionColorPlasmaShader() {
      this.run();
   }

   public void run3() {
      BufferUtils.setActiveShader(shaderProgramHandle);
   }
}

