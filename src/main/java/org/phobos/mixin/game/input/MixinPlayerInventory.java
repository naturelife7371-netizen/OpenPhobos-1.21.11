package org.phobos.mixin.game.input;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityEquipment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.earthhack.mixin.EventSubscriber;
import org.phobos.core.inventory.InventoryManager;
import org.phobos.core.PhobosLog;
import org.phobos.event.SetStackEvent;
import org.phobos.module.player.SilentHotbarModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public abstract class MixinPlayerInventory implements EventSubscriber {
   @Shadow
   @Final
   public PlayerEntity player;
   @Shadow
   @Final
   private DefaultedList<ItemStack> main;
   @Shadow
   @Final
   private EntityEquipment equipment;

   @Redirect(method = "swapSlotWithHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"))
   private void swapSlotWithHotbarHook(PlayerInventory instance, int value) {
      InventoryManager.handleLock(InventoryManager.reentrantLock, () -> instance.setSelectedSlot(value));
   }

   @ModifyExpressionValue(
      method = {"dropSelectedItem", "getSelectedStack"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerInventory;selectedSlot:I")
   )
   private int overrideSlot(int original) {
      return ((PlayerInventory)(Object)this).player == MinecraftClient.getInstance().player ? SilentHotbarModule.getSilentHotbarManager().value() : original;
   }

   @Inject(method = "setStack", at = @At("RETURN"))
   private void setStackHook(int slot, ItemStack stack, CallbackInfo ci) {
      this.invoke(new SetStackEvent(this.player, slot, stack));
   }

   @Overwrite
   @SuppressWarnings("overwrite")
   public void removeOne(ItemStack stack) {
      for (int i = 0; i < this.main.size(); i++) {
         try {
            if (this.main.get(i) == stack) {
               this.main.set(i, ItemStack.EMPTY);
               return;
            }
         } catch (ArrayIndexOutOfBoundsException exception) {
            PhobosLog.handleText("Minecraft", "Caught generic minecraft exception while iterating over inventory stack");
         }
      }

      for (EquipmentSlot equipmentSlot : PlayerInventory.EQUIPMENT_SLOTS.values()) {
         if (this.equipment.get(equipmentSlot) == stack) {
            this.equipment.put(equipmentSlot, ItemStack.EMPTY);
            return;
         }
      }
   }
}
