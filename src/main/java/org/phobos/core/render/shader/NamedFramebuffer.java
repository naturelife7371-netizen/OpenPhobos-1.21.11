package org.phobos.core.render.shader;

import com.mojang.logging.LogUtils;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.util.Window;
import org.phobos.api.FramebufferHolder;

public final class NamedFramebuffer implements FramebufferHolder {
   public final String name;
   public Framebuffer framebuffer;

   @Override
   public Framebuffer getFramebuffer() {
      return this.framebuffer;
   }

   @Override
   public void handleInt(int i, int i2, boolean flag) {
      if (this.framebuffer != null) {
         this.framebuffer.blitToScreen();
      }
   }

   public String getName() {
      return this.name;
   }

   @Override
   public void clear() {
      this.handleFlag2(false);
   }

   public NamedFramebuffer(String text) {
      this.name = text;
   }

   public void handlePostEffectProcessor(PostEffectProcessor postEffectProcessor) {
      this.framebuffer = null;
      if (postEffectProcessor != null) {
         LogUtils.getLogger().warn("No target framebuffer found with name {}: post effect targets are no longer exposed", this.name);
      }
   }

   @Override
   public void handleFlag(boolean flag) {
      // Writing into an arbitrary framebuffer is now done through a RenderPass, which cannot be held across calls.
   }

   @Override
   public void handleFlag2(boolean flag) {
      if (this.framebuffer != null) {
         try (com.mojang.blaze3d.systems.RenderPass renderPass = com.mojang.blaze3d.systems.RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "clear " + this.name, this.framebuffer.getColorAttachmentView(), OptionalInt.of(0))) {
         }
      }
   }

   @Override
   public void run() {
      Window window = MinecraftClient.getInstance().getWindow();
      this.handleInt(window.getFramebufferWidth(), window.getFramebufferHeight(), true);
   }
}
