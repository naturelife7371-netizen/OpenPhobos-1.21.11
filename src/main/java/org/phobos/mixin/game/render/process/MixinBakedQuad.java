package org.phobos.mixin.game.render.process;

import net.minecraft.client.render.model.BakedQuad;
import org.earthhack.ducks.IBakedQuad;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BakedQuad.class)
public abstract class MixinBakedQuad implements IBakedQuad {
   @Shadow
   public abstract Vector3fc getPosition(int index);

   @Override
   public float getZ(int vertex) {
      return this.getPosition(vertex).z();
   }

   @Override
   public float getY(int vertex) {
      return this.getPosition(vertex).y();
   }

   @Override
   public float getX(int vertex) {
      return this.getPosition(vertex).x();
   }
}
