package org.phobos.mixin.game.render.process;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.awt.Color;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.phobos.core.ClientHolder;
import org.phobos.event.ApplyFogEvent;
import org.phobos.module.render.AmbienceModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class MixinBackgroundRenderer {
   @Unique
   private static <T> T post(T obj) {
      ClientHolder.getEventBus().handleObject2(obj);
      return obj;
   }

   @ModifyReturnValue(method = "getFogColor", at = @At("RETURN"))
   private Vector4f getFogColorHook(Vector4f original) {
      if (AmbienceModule.getAmbienceModule().check7() && AmbienceModule.getAmbienceModule().getBackground().getValue()) {
         Color color = AmbienceModule.getAmbienceModule().getBackgroundColor().getValue();
         return new Vector4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, original.w);
      } else {
         return original;
      }
   }

   @Inject(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At("TAIL")
   )
   private static void applyFogHook(
      Camera camera, int viewDistance, RenderTickCounter renderTickCounter, float f, ClientWorld clientWorld, CallbackInfoReturnable<Vector4f> cir
   ) {
      post(new ApplyFogEvent(FogRenderer.FogType.WORLD, viewDistance, renderTickCounter.getTickProgress(false), false));
   }
}
