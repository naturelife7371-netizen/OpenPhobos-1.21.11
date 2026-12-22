package org.phobos.mixin.game.render.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel.ArmPose;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.event.events.PlayerAnimationEvent;
import org.phobos.module.player.LegacyModule;
import org.phobos.event.InitEvent2;
import org.phobos.event.RenderArmEvent;
import org.phobos.mixin.game.render.interfaces.ILimbAnimator;
import org.phobos.module.render.AnimationsModule;
import org.phobos.module.render.ChamsModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
public abstract class MixinPlayerEntityRenderer
   extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityRenderState, PlayerEntityModel>
   implements EventSubscriber,
   MinecraftHolder {
   @Overwrite
   @SuppressWarnings("overwrite")
   public void render(
      PlayerEntityRenderState playerEntityRenderState,
      MatrixStack matrixStack,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      CameraRenderState cameraRenderState
   ) {
      AbstractClientPlayerEntity abstractClientPlayerEntity = null;
      if (playerEntityRenderState.id != 0
         && MinecraftClient.getInstance().world != null
         && MinecraftClient.getInstance().world.getEntityById(playerEntityRenderState.id) instanceof AbstractClientPlayerEntity abstractClientPlayerEntity2) {
         abstractClientPlayerEntity = abstractClientPlayerEntity2;
      }

      if (abstractClientPlayerEntity != null) {
         if (AnimationsModule.check2()) {
            abstractClientPlayerEntity.limbAnimator.setSpeed(0.0F);
            ((ILimbAnimator)(Object)abstractClientPlayerEntity.limbAnimator).setPos(0.0F);
         }

         if (abstractClientPlayerEntity.isMainPlayer() && !ChamsModule.flag) {
            PlayerAnimationEvent event = this.invoke(new PlayerAnimationEvent(abstractClientPlayerEntity));
            if (event.isCancelled()) {
               float yaw = abstractClientPlayerEntity.getYaw();
               float lastYaw = abstractClientPlayerEntity.lastYaw;
               float bodyYaw = abstractClientPlayerEntity.bodyYaw;
               float prevBodyYaw = abstractClientPlayerEntity.lastBodyYaw;
               float headYaw = abstractClientPlayerEntity.headYaw;
               float prevHeadYaw = abstractClientPlayerEntity.lastHeadYaw;
               float pitch = abstractClientPlayerEntity.getPitch();
               float lastPitch = abstractClientPlayerEntity.lastPitch;
               abstractClientPlayerEntity.setYaw(event.getFloatValue());
               abstractClientPlayerEntity.lastYaw = event.getFloatValue32();
               abstractClientPlayerEntity.setBodyYaw(event.getFloatValue3());
               abstractClientPlayerEntity.lastBodyYaw = event.getFloatValue4();
               abstractClientPlayerEntity.setHeadYaw(event.getFloatValue());
               abstractClientPlayerEntity.lastHeadYaw = event.getFloatValue32();
               abstractClientPlayerEntity.setPitch(event.getFloatValue2());
               abstractClientPlayerEntity.lastPitch = event.getFloatValue6();
               super.render(playerEntityRenderState, matrixStack, orderedRenderCommandQueue, cameraRenderState);
               abstractClientPlayerEntity.setYaw(yaw);
               abstractClientPlayerEntity.lastYaw = lastYaw;
               abstractClientPlayerEntity.setBodyYaw(bodyYaw);
               abstractClientPlayerEntity.lastBodyYaw = prevBodyYaw;
               abstractClientPlayerEntity.setHeadYaw(headYaw);
               abstractClientPlayerEntity.lastHeadYaw = prevHeadYaw;
               abstractClientPlayerEntity.setPitch(pitch);
               abstractClientPlayerEntity.lastPitch = lastPitch;
               return;
            }
         }
      }

      super.render(playerEntityRenderState, matrixStack, orderedRenderCommandQueue, cameraRenderState);
   }

   public MixinPlayerEntityRenderer(Context ctx, PlayerEntityModel model, float shadowRadius) {
      super(ctx, model, shadowRadius);
      throw new IllegalStateException("MixinPlayerEntityRenderer constructor called!");
   }

   @Inject(method = "renderRightArm", at = @At("HEAD"), cancellable = true)
   private void renderRightArmHook(
      MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Identifier skinTexture, boolean sleeveVisible, CallbackInfo ci
   ) {
      ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
      if (clientPlayerEntity != null) {
         PlayerEntityModel playerEntityModel = this.getModel();
         this.invoke(new RenderArmEvent(matrices, playerEntityModel, clientPlayerEntity, playerEntityModel.rightArm, playerEntityModel.rightSleeve), ci);
      }
   }

   @Inject(method = "renderLeftArm", at = @At("HEAD"), cancellable = true)
   private void renderLeftArmHook(
      MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Identifier skinTexture, boolean sleeveVisible, CallbackInfo ci
   ) {
      ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
      if (clientPlayerEntity != null) {
         PlayerEntityModel playerEntityModel = this.getModel();
         this.invoke(new RenderArmEvent(matrices, playerEntityModel, clientPlayerEntity, playerEntityModel.leftArm, playerEntityModel.leftSleeve), ci);
      }
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void initHook(Context ctx, boolean slim, CallbackInfo ci) {
      this.addFeature(new InitEvent2(this));
   }

   @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
   private static void getArmPoseHook(PlayerLikeEntity player, Arm arm, CallbackInfoReturnable<ArmPose> cir) {
      if (player instanceof AbstractClientPlayerEntity abstractClientPlayerEntity && abstractClientPlayerEntity.isMainPlayer()) {
         if (LegacyModule.check2()) {
            cir.setReturnValue(player.getMainArm() == arm ? ArmPose.BLOCK : ArmPose.EMPTY);
         }
      }
   }
}
