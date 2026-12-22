package org.phobos.mixin.game.render.screen;

import java.awt.Color;
import net.minecraft.client.font.DrawnTextConsumer;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Style;
import org.earthhack.ducks.IChatScreen;
import org.earthhack.ducks.IClickEvent;
import org.jetbrains.annotations.Nullable;
import org.phobos.api.MinecraftHolder;
import org.phobos.core.command.ChatPrefix;
import org.phobos.core.command.CommandManager;
import org.phobos.core.gui.MenuNavigation;
import org.phobos.core.ClientHolder;
import org.phobos.core.render.ColorUtils;
import org.phobos.core.gui.CursorUtils;
import org.phobos.core.gui.CursorUtils;
import org.phobos.mixin.game.ui.MixinScreen;
import org.phobos.module.misc.ChatModule;
import org.phobos.module.client.ColorsModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends MixinScreen implements IChatScreen, MinecraftHolder {
   @Shadow
   protected TextFieldWidget chatField;

   @Unique
   private void renderOutline(MenuNavigation uiManager, DrawContext instance, int x1, int y1, int x2, int y2) {
      float alpha = uiManager.getFloatAnimator5().getFloatValue2();
      if (!(alpha <= 0.05F)) {
         Color color = ColorUtils.createColor6(ColorsModule.getColorsModule().color2.getValue(), alpha);
         instance.drawStrokedRectangle(x1, y1, x2 - x1, y2 - y1, color.hashCode());
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud;render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V", shift = Shift.AFTER), cancellable = true)
   private void renderHook2(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (ChatModule.check2()) {
         ci.cancel();
      }
   }

   @Inject(method = "onChatFieldUpdate", at = @At("HEAD"))
   private void onChatFieldUpdateHook(String chatText, CallbackInfo ci) {
      ClientHolder.getPhobosClient().getCommandManager().handleText3(this.chatField.getText());
   }

   @Override
   public TextFieldWidget getChatField() {
      return this.chatField;
   }

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   private void keyPressedHook(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
      if (keyInput.key() == 258) {
         CommandManager manager = ClientHolder.getPhobosClient().getCommandManager();
         String suggestion = manager.getCommandCompletion().describe2();
         if (suggestion != null) {
            this.chatField.setText(suggestion);
            cir.setReturnValue(true);
         }
      }
   }

   

   

   @Inject(method = "render", at = @At("TAIL"))
   private void renderHook1(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      DrawnTextConsumer.ClickHandler clickHandler = new DrawnTextConsumer.ClickHandler(mc.textRenderer, mouseX, mouseY)
         .insert(mc.isShiftPressed());
      mc.inGameHud.getChatHud().render(clickHandler, mc.getWindow().getScaledHeight(), mc.inGameHud.getTicks(), true);
      Style style = clickHandler.getStyle();
      if (style == null) {
         CursorUtils.run2();
      } else {
         ClickEvent event = style.getClickEvent();
         if (event == null) {
            CursorUtils.run2();
         } else {
            if (IClickEvent.getCallbacks(event).isEmpty()) {
               CursorUtils.run2();
            } else {
               CursorUtils.handleStyle(CursorUtils.Style.Link);
            }
         }
      }
   }
}
