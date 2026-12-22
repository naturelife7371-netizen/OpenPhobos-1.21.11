package org.phobos.mixin.game.render.sodium;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.module.render.NoRenderModule;
import org.phobos.module.render.XRayModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", remap = false)
public abstract class MixinBlockOcclusionCache implements EventSubscriber {
   @Shadow
   protected BlockState state;

   @Inject(method = "shouldDrawSide", at = @At("RETURN"), cancellable = true)
   private void shouldRenderHook(Direction facing, CallbackInfoReturnable<Boolean> cir) {
      if (NoRenderModule.testBlockState(this.state)) {
         cir.setReturnValue(false);
      } else {
         XRayModule.handleBlock(this.state.getBlock(), cir);
      }
   }
}
