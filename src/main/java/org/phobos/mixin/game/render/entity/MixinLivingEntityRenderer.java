package org.phobos.mixin.game.render.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.render.EntityRenderLayers;
import org.phobos.event.RenderEvent3;
import org.phobos.module.render.ChamsModule;
import org.phobos.module.client.GameTiersModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends MixinEntityRenderer<T>
   implements EventSubscriber,
   MinecraftHolder {
   @Shadow
   protected M model;
   @Shadow
   @Final
   protected List<FeatureRenderer<S, M>> features;
   @Unique
   private LivingEntity phobosEntity;

   @Inject(method = "updateRenderState", at = @At("TAIL"))
   private void updateRenderStateHook(T entity, S state, float tickProgress, CallbackInfo ci) {
      this.phobosEntity = entity;
   }

   @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
   private void getRenderLayerHook(S state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderLayer> cir) {
      if (this.phobosEntity != null && ChamsModule.testLivingEntity(this.phobosEntity) && !translucent && showBody) {
         cir.setReturnValue(EntityRenderLayers.resolveRenderLayer(this.getTexture(state)));
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void renderHook(
      S state, MatrixStack matrixStack, OrderedRenderCommandQueue queue, CameraRenderState cameraState, CallbackInfo ci
   ) {
      if (this.phobosEntity != null && !ChamsModule.flag) {
         RenderEvent3 event = new RenderEvent3(
            this.phobosEntity,
            state.limbSwingAnimationProgress,
            MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false),
            matrixStack,
            state.light,
            this.model,
            this.features
         );
         ChamsModule.handleRenderEvent32(event);
      }
   }

   @Shadow
   public abstract Identifier getTexture(S state);

   @ModifyExpressionValue(
      method = "hasLabel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;getCameraEntity()Lnet/minecraft/entity/Entity;")
   )
   private Entity hasLabel(Entity original) {
      return GameTiersModule.check2() ? null : original;
   }
}
