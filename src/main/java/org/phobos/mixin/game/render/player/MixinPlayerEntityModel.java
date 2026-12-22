package org.phobos.mixin.game.render.player;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import org.phobos.api.CloakAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PlayerCapeModel.class)
public abstract class MixinPlayerEntityModel implements CloakAccess {
   @Shadow
   @Final
   private ModelPart cape;

   @Override
   public ModelPart getCloak() {
      return this.cape;
   }
}
