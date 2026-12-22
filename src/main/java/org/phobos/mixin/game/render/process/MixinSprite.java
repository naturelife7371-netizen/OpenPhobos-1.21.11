package org.phobos.mixin.game.render.process;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteContents;
import org.phobos.core.render.texture.SpriteUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sprite.class)
public abstract class MixinSprite {
   @Shadow
   public abstract SpriteContents getContents();

   @Inject(method = "createAnimator", at = @At("HEAD"), cancellable = true)
   private void createAnimatorHook(GpuBufferSlice bufferSlice, int animationInfoSize, CallbackInfoReturnable<SpriteContents.Animator> cir) {
      if (this.getContents().getId().equals(SpriteUtils.identifier)) {
         cir.setReturnValue(null);
      }
   }
}
