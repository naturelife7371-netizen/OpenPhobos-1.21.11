package org.phobos.mixin.game.render.internal;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.profiler.Profilers;
import org.earthhack.mixin.EventSubscriber;
import org.joml.Matrix4f;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.render.shader.ShaderManager;
import org.phobos.core.ClientHolder;
import org.phobos.core.hud.FpsCounter;
import org.phobos.core.render.Render3d;
import org.phobos.event.FindCrosshairTargetEvent;
import org.phobos.event.GetFovEvent;
import org.phobos.event.RenderEvent;
import org.phobos.event.RenderTransformedWorldEvent;
import org.phobos.module.render.NoBobModule;
import org.phobos.module.render.NoRenderModule;
import org.phobos.module.render.RescaleModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer implements MinecraftHolder, EventSubscriber {
   @Shadow
   private float viewDistanceBlocks;
   @Shadow
   @Final
   MinecraftClient client;

   @ModifyExpressionValue(
      method = "updateCrosshairTarget",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getCrosshairTarget(FLnet/minecraft/entity/Entity;)Lnet/minecraft/util/hit/HitResult;"
      )
   )
   private HitResult findCrosshairTargetHook(HitResult result, float tickProgress) {
      Entity camera = this.client.getCameraEntity();
      if (camera == null || camera != this.client.player) {
         return result;
      }

      FindCrosshairTargetEvent event = this.invoke(
         new FindCrosshairTargetEvent(
            result, camera, this.client.player.getBlockInteractionRange(), this.client.player.getEntityInteractionRange(), tickProgress
         )
      );
      return event.getHitResult();
   }

   @Inject(method = "preloadPrograms", at = @At("RETURN"))
   private void loadShaderPrograms(ResourceFactory factory, CallbackInfo ci) {
      ShaderManager.INSTANCE.handleResourceFactory(factory);
   }

   @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
   private void getFovHook(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
      GetFovEvent event = this.invoke(new GetFovEvent((double)cir.getReturnValue()));
      cir.setReturnValue((float)event.getDoubleValue());
   }

   @Shadow
   public abstract void render(RenderTickCounter var1, boolean var2);

   @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
   private void bobView(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
      this.invoke(new NoRenderModule.Bob(), ci);
      if (!ci.isCancelled()) {
         NoBobModule.handleMatrixStack(matrices, tickDelta, ci);
      }
   }

   @Inject(
      method = "renderWorld",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;renderHand(FZLorg/joml/Matrix4f;)V",
         shift = Shift.AFTER
      )
   )
   private void postRenderWorld(RenderTickCounter renderTickCounter, CallbackInfo ci) {
      if (mc.world != null && mc.player != null) {
         ClientHolder.getPhobosClient().getShaderEffectManager().run3();
      }
   }

   @Inject(method = "getBasicProjectionMatrix", at = @At("TAIL"), cancellable = true)
   public void matrixHook(float d, CallbackInfoReturnable<Matrix4f> cir) {
      MatrixStack stack = new MatrixStack();
      stack.peek().getPositionMatrix().identity();
      stack.peek()
         .getPositionMatrix()
         .mul(new Matrix4f().setPerspective(d * (float) (Math.PI / 180.0), RescaleModule.value(), 0.05F, this.viewDistanceBlocks * 4.0F));
      cir.setReturnValue(stack.peek().getPositionMatrix());
   }

   @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
   private void tiltViewWhenHurt(CallbackInfo ci) {
      this.invoke(new NoRenderModule.Hurt(), ci);
   }

   @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
   private void showFloatingItem(ItemStack floatingItem, CallbackInfo ci) {
      if (floatingItem != null && floatingItem.isOf(Items.TOTEM_OF_UNDYING)) {
         this.invoke(new NoRenderModule.Totems(), ci);
      }
   }

   @Inject(
      method = "renderWorld",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;renderHand(FZLorg/joml/Matrix4f;)V", shift = At.Shift.BEFORE)
   )
   private void renderTransformedWorldHook(RenderTickCounter renderTickCounter, CallbackInfo ci) {
      Profilers.get().push("PhobosLite-Game");
      Camera camera = mc.gameRenderer.getCamera();
      MatrixStack matrixStack = new MatrixStack();
      RenderSystem.getModelViewStack().pushMatrix().mul(matrixStack.peek().getPositionMatrix());
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
      Render3d.matrix4f3.set(mc.gameRenderer.getBasicProjectionMatrix(mc.options.getFov().getValue()));
      Render3d.matrix4f2.set(RenderSystem.getModelViewMatrix());
      Render3d.matrix4f.set(matrixStack.peek().getPositionMatrix());
      FpsCounter.run();
      this.invoke(new RenderTransformedWorldEvent(matrixStack, renderTickCounter.getTickProgress(false)));
      RenderSystem.getModelViewStack().popMatrix();
      Profilers.get().pop();
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;drawEntityOutlinesFramebuffer()V", shift = Shift.AFTER)
   )
   private void renderHook0(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
      this.invoke(new RenderEvent(tickCounter.getTickProgress(tick)));
   }
}
