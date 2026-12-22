package org.phobos.mixin.game.render.interfaces;

import net.minecraft.entity.LimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LimbAnimator.class)
public interface ILimbAnimator {
   @Accessor("lastSpeed")
   void setPrevSpeed(float var1);

   @Accessor("lastSpeed")
   float getPrevSpeed();

   @Accessor("animationProgress")
   void setPos(float var1);
}
