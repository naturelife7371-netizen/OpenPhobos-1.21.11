package org.phobos.mixin.game.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.earthhack.ducks.IChat;
import org.earthhack.mixin.EventSubscriber;
import org.jetbrains.annotations.Nullable;
import org.phobos.core.animation.EasedAnimation;
import org.phobos.core.chat.SignedMessage;
import org.phobos.event.AddMessageEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class MixinChatHud implements IChat, EventSubscriber {
   @Unique
   private int prevScrolledLines;
   @Unique
   private boolean logLock = false;
   @Unique
   private final EasedAnimation chatAnimation = new EasedAnimation(150L);
   @Shadow
   private int scrolledLines;
   @Shadow
   @Final
   private List<Visible> visibleMessages;
   @Unique
   private boolean flag = false;
   @Shadow
   @Final
   private List<ChatHudLine> messages;
   @Unique
   private long prevAnimation;

   @Inject(method = "addVisibleMessage", at = @At("HEAD"))
   private void addVisibleMessageHook(ChatHudLine message, CallbackInfo ci) {
      this.chatAnimation.setLongValue3(System.currentTimeMillis());
   }

   @Unique
   private void withLogLock(Runnable runnable) {
      this.logLock = true;
      runnable.run();
      this.logLock = false;
   }

   @Shadow
   public abstract void addMessage(Text var1, @Nullable MessageSignatureData var2, @Nullable MessageIndicator var3);

   @Shadow
   protected abstract void refresh();

   @Override
   public void backup() {
      this.prevScrolledLines = this.scrolledLines;
      this.prevAnimation = this.chatAnimation.getLongValue3();
   }

   @Inject(method = "logChatMessage", at = @At("HEAD"), cancellable = true)
   private void logChatMessage(ChatHudLine message, CallbackInfo ci) {
      if (this.logLock) {
         ci.cancel();
      }
   }

   @Inject(
      method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void addMessageHook(Text message, MessageSignatureData signatureData, MessageIndicator indicator, CallbackInfo ci) {
      if (!this.flag) {
         AddMessageEvent event = this.invoke(new AddMessageEvent(message, signatureData));
         if (event.isCancelled()) {
            ci.cancel();
         } else {
            if (event.isFlag()) {
               ci.cancel();
               this.flag = true;
               this.addMessage(event.getText(), signatureData, indicator);
               this.flag = false;
            }
         }
      }
   }

   @Override
   public void run() {
      List<ChatHudLine> lines = new ArrayList<>(this.messages);
      this.messages.clear();
      this.visibleMessages.clear();
      this.withLogLock(() -> {
         for (ChatHudLine line : lines) {
            this.addMessage(line.content(), line.signature(), line.indicator());
         }
      });
   }

   @Override
   public void delete(MessageSignatureData signature, boolean all) {
      if (signature != null) {
         ListIterator<ChatHudLine> iterator = this.messages.listIterator();
         boolean update = false;

         while (iterator.hasNext()) {
            ChatHudLine line = iterator.next();
            if (signature.equals(line.signature())) {
               this.invoke(new SignedMessage(line.content(), line.signature()));
               iterator.remove();
               update = true;
               if (!all) {
                  break;
               }
            }
         }

         if (update) {
            this.refresh();
         }
      }
   }

   @Override
   public List<ChatHudLine> getMessages() {
      return this.messages;
   }

   @Override
   public void run2() {
      this.scrolledLines = this.prevScrolledLines;
      this.chatAnimation.setLongValue3(this.prevAnimation);
   }

   @Inject(method = "addMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", at = @At("HEAD"))
   private void addMessageHook(ChatHudLine message, CallbackInfo ci) {
      this.chatAnimation.setLongValue3(System.currentTimeMillis());
   }
}
