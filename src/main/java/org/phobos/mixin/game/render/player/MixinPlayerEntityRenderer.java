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
