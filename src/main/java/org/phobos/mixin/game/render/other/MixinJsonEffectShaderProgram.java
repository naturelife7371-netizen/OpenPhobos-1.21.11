package org.phobos.mixin.game.render.other;

import java.util.List;
import net.minecraft.client.gl.PostEffectPipeline;
import org.phobos.api.ShaderInfo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PostEffectPipeline.class)
public abstract class MixinJsonEffectShaderProgram implements ShaderInfo {
   @Override
   public boolean testText(String text) {
      return false;
   }

   @Override
   public List<Integer> getList2() {
      return List.of();
   }

   @Override
   public List<String> getList() {
      return List.of();
   }
}
