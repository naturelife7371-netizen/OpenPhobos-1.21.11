package org.phobos.mixin.game.render.player.feature;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;
import org.earthhack.ducks.ILivingEntity;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.player.SneakAnimationState;
import org.phobos.core.render.EntityRenderLayers;
import org.phobos.module.render.AnimationsModule;
import org.phobos.module.render.ChamsModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeFeatureRenderer.class)
public abstract class MixinCapeFeatureRenderer implements MinecraftHolder, EventSubscriber {
   @Shadow
   @Final
   private BipedEntityModel<PlayerEntityRenderState> model;

   @Inject(
      method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/PlayerEntityRenderState;FF)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void renderHook(
      MatrixStack matrixStack,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      int i,
      PlayerEntityRenderState playerEntityRenderState,
      float f,
      float g,
      CallbackInfo ci
   ) {
      ci.cancel();
      if (!playerEntityRenderState.invisible && playerEntityRenderState.capeVisible) {
         SkinTextures skinTextures = playerEntityRenderState.skinTextures;
         if (skinTextures.cape() != null) {
            ItemStack itemStack = playerEntityRenderState.equippedChestStack;
            if (!itemStack.isOf(Items.ELYTRA)) {
               AbstractClientPlayerEntity player = this.resolvePlayer(playerEntityRenderState);
               matrixStack.push();
               matrixStack.translate(0.0F, 0.0F, 0.125F);
               this.handleSneakAnimation(matrixStack, playerEntityRenderState, player);
               orderedRenderCommandQueue.submitModel(
                  this.model,
                  playerEntityRenderState,
                  matrixStack,
                  this.getRenderLayer(player, skinTextures),
                  i,
                  OverlayTexture.DEFAULT_UV,
                  playerEntityRenderState.outlineColor,
                  null
               );
               matrixStack.pop();
            }
         }
      }
   }

   @Unique
   private void handleSneakAnimation(MatrixStack matrixStack, PlayerEntityRenderState playerEntityRenderState, AbstractClientPlayerEntity player) {
      if (player != null) {
         ILivingEntity accessor = (ILivingEntity)(Object)player;
         boolean sneaking = playerEntityRenderState.isInPose(EntityPose.CROUCHING);
         accessor.set$sneaking(sneaking);
         if (AnimationsModule.check()) {
            accessor.getFloatAnimator().setFloatValue(sneaking ? 25.0F : 0.0F);
            accessor.getFloatAnimator().handleFloat3(50.0F, 0.08F);
         }

         SneakAnimationState event = this.invoke(new SneakAnimationState());
         if (event.getSneakAnimation() == AnimationsModule.SneakAnimation.Custom) {
            matrixStack.multiply(
               RotationAxis.POSITIVE_X.rotationDegrees(-(sneaking ? 25.0F : 0.0F) + accessor.getFloatAnimator().getFloatValue2())
            );
         }
      }
   }

   @Unique
   private AbstractClientPlayerEntity resolvePlayer(PlayerEntityRenderState playerEntityRenderState) {
      if (mc.world == null) {
         return null;
      }

      Entity entity = mc.world.getEntityById(playerEntityRenderState.id);
      return entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity ? abstractClientPlayerEntity : null;
   }

   @Unique
   private RenderLayer getRenderLayer(AbstractClientPlayerEntity player, SkinTextures skinTextures) {
      return player != null && ChamsModule.testLivingEntity(player)
         ? EntityRenderLayers.resolveRenderLayer3(skinTextures.cape().texturePath())
         : RenderLayers.entitySolid(skinTextures.cape().texturePath());
   }
}
