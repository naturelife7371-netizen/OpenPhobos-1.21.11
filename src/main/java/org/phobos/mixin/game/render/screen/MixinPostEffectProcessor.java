package org.phobos.mixin.game.render.screen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;
import org.earthhack.ducks.IPostEffectProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PostEffectProcessor.class)
public abstract class MixinPostEffectProcessor implements IPostEffectProcessor {
   @Unique
   private final List<String> buffers = new ArrayList<>();

   @Override
   public void createBuffer(String name, Framebuffer buffer) {
      if (!this.buffers.contains(name)) {
         this.buffers.add(name);
      }
   }

   
}
