package org.phobos.mixin.game.render.entity;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.earthhack.ducks.IEntityRenderDispatcher;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.api.MinecraftHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityRenderManager.class)
public abstract class MixinEntityRenderDispatcher implements EventSubscriber, IEntityRenderDispatcher, MinecraftHolder {
   @Shadow
   public Camera camera;

   @Override
   public double renderPosY() {
      return this.camera.getCameraPos().y;
   }

   @Override
   public double renderPosX() {
      return this.camera.getCameraPos().x;
   }

   @Override
   public double renderPosZ() {
      return this.camera.getCameraPos().z;
   }
}
