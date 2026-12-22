package org.phobos.mixin.game.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.earthhack.ducks.IInventoryScreen;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.phobos.api.TimeGate;
import org.phobos.api.KeyValue;
import org.phobos.core.inventory.ClickScheduler;
import org.phobos.core.inventory.ScheduledClick;
import org.phobos.core.PhobosClient;
import org.phobos.core.ClientHolder;
import org.phobos.module.combat.AutoTotemModule;
import org.phobos.module.render.ChamsModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class MixinInventoryScreen extends MixinHandledScreen<PlayerScreenHandler> implements IInventoryScreen {
   @Unique
   private final TimeGate.Threaded openTime = new TimeGate.Threaded();

   @Overwrite
   @SuppressWarnings("overwrite")
   public static void drawEntity(
      DrawContext context, int x1, int y1, int x2, int y2, int size, float scale, float mouseX, float mouseY, LivingEntity entity
   ) {
      float f = (x1 + x2) / 2.0F;
      float g = (y1 + y2) / 2.0F;
      float h = (float)Math.atan((f - mouseX) / 40.0F);
      float i = (float)Math.atan((g - mouseY) / 40.0F);
      Quaternionf quaternionf = new Quaternionf().rotateZ((float) Math.PI);
      Quaternionf quaternionf2 = new Quaternionf().rotateX(i * 20.0F * (float) (Math.PI / 180.0));
      quaternionf.mul(quaternionf2);
      EntityRenderManager entityRenderManager = MinecraftClient.getInstance().getEntityRenderDispatcher();
      EntityRenderer<? super LivingEntity, ?> entityRenderer = entityRenderManager.getRenderer(entity);
      EntityRenderState entityRenderState = entityRenderer.getAndUpdateRenderState(entity, 1.0F);
      entityRenderState.light = 15728880;
      entityRenderState.shadowPieces.clear();
      entityRenderState.outlineColor = 0;
      if (entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
         livingEntityRenderState.bodyYaw = 180.0F + h * 20.0F;
         livingEntityRenderState.relativeHeadYaw = h * 20.0F;
         if (livingEntityRenderState.pose != EntityPose.GLIDING) {
            livingEntityRenderState.pitch = -i * 20.0F;
         } else {
            livingEntityRenderState.pitch = 0.0F;
         }

         livingEntityRenderState.width = livingEntityRenderState.width / livingEntityRenderState.baseScale;
         livingEntityRenderState.height = livingEntityRenderState.height / livingEntityRenderState.baseScale;
         livingEntityRenderState.baseScale = 1.0F;
      }

      Vector3f vector3f = new Vector3f(0.0F, entityRenderState.height / 2.0F + scale, 0.0F);
      ChamsModule.flag = true;
      context.addEntity(entityRenderState, size, vector3f, quaternionf, quaternionf2, x1, y1, x2, y2);
      ChamsModule.flag = false;
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void renderHook(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      Slot focused = this.focusedSlot;
      if (focused != null) {
         ScheduledClick action = ClickScheduler.getINSTANCE().resolveScheduledClick(focused);
         if (action != null) {
            ClientHolder.getPhobosClient().getInventoryManager().handleConsumer2(ctx -> ctx.handleSlot(focused, action));
         } else if (AutoTotemModule.check4()) {
            if (focused.getStack().isOf(Items.TOTEM_OF_UNDYING)) {
               if (AutoTotemModule.check6()) {
                  this.doTick(focused);
               }
            }
         }
      }
   }

   @Override
   public TimeGate.Threaded getOpenTime() {
      return this.openTime;
   }

   @Unique
   private void doTick(Slot slot) {
      PhobosClient phobos = ClientHolder.getPhobosClient();
      phobos.getInventoryManager().handleConsumer2(ctx -> {
         if (!ctx.getSlot2().equals(slot)) {
            if (ctx.getSlot2().getStack().isOf(Items.TOTEM_OF_UNDYING) || AutoTotemModule.check8() && !AutoTotemModule.testFlag(true)) {
               KeyValue<Boolean, Integer> doubleHand = AutoTotemModule.getKeyValue();
               if (doubleHand.getObject()) {
                  ctx.handleInt(doubleHand.getObject2() - 1, mainhand -> {
                     if (!mainhand.getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                        if (AutoTotemModule.testFlag2(true)) {
                           ctx.handleInt5(slot.id, mainhand.getIndex(), SlotActionType.SWAP);
                           AutoTotemModule.run2();
                        }
                     }
                  });
               }
            } else {
               ctx.handleInt5(slot.id, 40, SlotActionType.SWAP);
               AutoTotemModule.run2();
            }
         }
      });
   }

   @Inject(method = "init", at = @At("HEAD"))
   private void initHook(CallbackInfo ci) {
      this.openTime.run();
   }
}
