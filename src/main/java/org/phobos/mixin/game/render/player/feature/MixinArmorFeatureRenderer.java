package org.phobos.mixin.game.render.player.feature;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.module.render.NoRenderModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public abstract class MixinArmorFeatureRenderer<S extends BipedEntityRenderState, M extends BipedEntityModel<S>, A extends BipedEntityModel<S>>
   implements EventSubscriber {
   @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
   private void renderArmorHook(
      MatrixStack matrices, OrderedRenderCommandQueue queue, ItemStack stack, EquipmentSlot equipmentSlot, int i, S state, CallbackInfo ci
   ) {
      this.invoke(new NoRenderModule.Armor(), ci);
   }
}
