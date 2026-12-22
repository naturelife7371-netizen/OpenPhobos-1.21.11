package org.phobos.mixin.game.render.process;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import org.phobos.api.ShaderInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ShaderProgram.class)
public abstract class MixinShaderProgram implements ShaderInfo {
   @Shadow
   @Final
   private Map<String, GlUniform> uniformsByName;

   @Override
   public boolean testText(String name) {
      return this.uniformsByName.get(name) instanceof GlUniform.Sampler;
   }

   @Override
   public List<String> getList() {
      return this.uniformsByName.entrySet().stream().filter(entry -> entry.getValue() instanceof GlUniform.Sampler).map(Map.Entry::getKey).toList();
   }

   @Override
   public List<Integer> getList2() {
      return this.uniformsByName
         .values()
         .stream()
         .filter(uniform -> uniform instanceof GlUniform.Sampler)
         .map(uniform -> ((GlUniform.Sampler)uniform).location())
         .toList();
   }
}
