package org.phobos.mixin.game.render.process;

import java.util.List;
import net.minecraft.client.render.model.json.GeneratedItemModel;
import net.minecraft.client.render.model.json.ModelElement;
import net.minecraft.client.texture.SpriteContents;
import org.phobos.core.render.texture.SpriteUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GeneratedItemModel.class)
public abstract class MixinItemModelGenerator {
   @Inject(method = "addSubComponents", at = @At("RETURN"), cancellable = true)
   private static void addSubComponentsHook(SpriteContents sprite, String key, int layer, CallbackInfoReturnable<List<ModelElement>> cir) {
      SpriteUtils.handleCallbackInfoReturnable(cir);
   }
}
