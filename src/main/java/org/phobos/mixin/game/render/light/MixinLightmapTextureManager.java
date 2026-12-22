package org.phobos.mixin.game.render.light;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.LightmapTextureManager;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.module.render.FullbrightModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
public abstract class MixinLightmapTextureManager implements EventSubscriber {
   @ModifyExpressionValue(
      method = "update",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;", ordinal = 2)
   )
   private Object gammaHook(Object original) {
      return FullbrightModule.check() ? 16.0 : original;
   }
}
