package org.phobos.mixin.game.render.entity;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.event.ShouldRenderEvent;
import org.phobos.module.render.NametagsModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer<T extends Entity> implements EventSubscriber {
   @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
   private void shouldRenderHook(T entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
      ShouldRenderEvent<T> event = this.invoke(new ShouldRenderEvent<>(entity));
      if (event.isCancelled()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
   private void hasLabelHook(T entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
      if (entity instanceof PlayerEntity && NametagsModule.check2()) {
         cir.setReturnValue(false);
      }
   }
}
