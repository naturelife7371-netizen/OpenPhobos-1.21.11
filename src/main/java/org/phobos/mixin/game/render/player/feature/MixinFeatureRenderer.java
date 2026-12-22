package org.phobos.mixin.game.render.player.feature;

import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FeatureRenderer.class)
public abstract class MixinFeatureRenderer<T extends EntityRenderState, M extends EntityModel<? super T>> {
   @Shadow
   public abstract M getContextModel();
}
