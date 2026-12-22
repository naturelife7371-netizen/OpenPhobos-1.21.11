package org.phobos.core.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.BufferManager;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.opengl.GL30;
import org.phobos.module.client.RenderModule;

public class MultisampleFramebuffer extends Framebuffer {
   public final int intValue;
   public static final int intValue2 = GL30.glGetInteger(36183);
   public static final Map<Integer, MultisampleFramebuffer> integerMap = new HashMap<>();
   public int intValue3 = -1;
   public static final int intValue4 = 2;
   public int intValue5 = -1;
   public int fbo = -1;

   public void resize(int width, int height, boolean getError) {
      if (this.textureWidth != width || this.textureHeight != height) {
         super.resize(width, height);
      }
   }

   @Override
   public void initFbo(int width, int height) {
      this.initFbo(width, height, true);
   }

   public MultisampleFramebuffer(int i) {
      super(null, true);
      if (i < 2 || i > intValue2) {
         i = intValue2;
      }

      if ((i & i - 1) != 0) {
         throw new IllegalArgumentException("The number of samples must be a power of two.");
      }

      this.intValue = i;
   }

   public static void handleRunnable(Runnable runnable) {
      int i = RenderModule.value();
      if (i == -1) {
         runnable.run();
      } else {
         handleInt(i, MinecraftClient.getInstance().getFramebuffer(), runnable);
      }
   }

   public static void handleInt(int i, Framebuffer framebuffer, Runnable runnable) {
      RenderSystem.assertOnRenderThread();
      MultisampleFramebuffer multisampleFramebuffer = resolveMultisampleFramebuffer(i);
      multisampleFramebuffer.resize(framebuffer.textureWidth, framebuffer.textureHeight, true);
      int j = getFramebufferId(framebuffer);
      GlStateManager._glBindFramebuffer(36008, j);
      GlStateManager._glBindFramebuffer(36009, multisampleFramebuffer.fbo);
      GlStateManager._glBlitFrameBuffer(
         0, 0, multisampleFramebuffer.textureWidth, multisampleFramebuffer.textureHeight, 0, 0, multisampleFramebuffer.textureWidth, multisampleFramebuffer.textureHeight, 16384, 9729
      );
      multisampleFramebuffer.beginWrite(true);
      runnable.run();
      multisampleFramebuffer.endWrite();
      GlStateManager._glBindFramebuffer(36008, multisampleFramebuffer.fbo);
      GlStateManager._glBindFramebuffer(36009, j);
      GlStateManager._glBlitFrameBuffer(
         0, 0, multisampleFramebuffer.textureWidth, multisampleFramebuffer.textureHeight, 0, 0, multisampleFramebuffer.textureWidth, multisampleFramebuffer.textureHeight, 16384, 9729
      );
      multisampleFramebuffer.clear(true);
      GlStateManager._glBindFramebuffer(36160, j);
      GlStateManager._viewport(0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
   }

   private static int getFramebufferId(Framebuffer framebuffer) {
      BufferManager bufferManager = ((GlBackend)RenderSystem.getDevice()).getBufferManager();
      return ((GlTexture)framebuffer.getColorAttachment()).getOrCreateFramebuffer(bufferManager, framebuffer.getDepthAttachment());
   }

   public void beginWrite(boolean bl) {
      GlStateManager._glBindFramebuffer(36160, this.fbo);
      GlStateManager._viewport(0, 0, this.textureWidth, this.textureHeight);
   }

   public void endWrite() {
      GlStateManager._glBindFramebuffer(36009, 0);
   }

   public void endRead() {
      GlStateManager._glBindFramebuffer(36008, 0);
   }

   public void clear(boolean getError) {
      RenderSystem.assertOnRenderThread();
      GL30.glClearColor(1.0F, 1.0F, 1.0F, 0.0F);
      GL30.glClear(16384);
   }

   public void checkFramebufferStatus() {
      int i = GL30.glCheckFramebufferStatus(36160);
      if (i != 36053) {
         throw new RuntimeException("Framebuffer is not complete: " + Integer.toHexString(i));
      }
   }

   @Override
   public void delete() {
      RenderSystem.assertOnRenderThread();
      this.endRead();
      this.endWrite();
      if (this.fbo > -1) {
         GlStateManager._glBindFramebuffer(36160, 0);
         GlStateManager._glDeleteFramebuffers(this.fbo);
         this.fbo = -1;
      }

      if (this.intValue3 > -1) {
         GL30.glDeleteRenderbuffers(this.intValue3);
         this.intValue3 = -1;
      }

      if (this.intValue5 > -1) {
         GL30.glDeleteRenderbuffers(this.intValue5);
         this.intValue5 = -1;
      }

      this.colorAttachment = null;
      this.depthAttachment = null;
      this.colorAttachmentView = null;
      this.depthAttachmentView = null;
      this.textureWidth = -1;
      this.textureHeight = -1;
   }

   public static MultisampleFramebuffer resolveMultisampleFramebuffer(int i) {
      return integerMap.computeIfAbsent(i, integer -> new MultisampleFramebuffer(i));
   }

   public void initFbo(int width, int height, boolean getError) {
      RenderSystem.assertOnRenderThread();
      int i = RenderSystem.getDevice().getMaxTextureSize();
      if (width > 0 && width <= i && height > 0 && height <= i) {
         this.textureWidth = width;
         this.textureHeight = height;
         this.fbo = GlStateManager.glGenFramebuffers();
         GlStateManager._glBindFramebuffer(36160, this.fbo);
         this.intValue3 = GL30.glGenRenderbuffers();
         GL30.glBindRenderbuffer(36161, this.intValue3);
         GL30.glRenderbufferStorageMultisample(36161, this.intValue, 32856, width, height);
         GL30.glBindRenderbuffer(36161, 0);
         this.intValue5 = GL30.glGenRenderbuffers();
         GL30.glBindRenderbuffer(36161, this.intValue5);
         GL30.glRenderbufferStorageMultisample(36161, this.intValue, 6402, width, height);
         GL30.glBindRenderbuffer(36161, 0);
         GL30.glFramebufferRenderbuffer(36160, 36064, 36161, this.intValue3);
         GL30.glFramebufferRenderbuffer(36160, 36096, 36161, this.intValue5);
         this.colorAttachment = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
         this.depthAttachment = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
         this.checkFramebufferStatus();
         this.clear(getError);
         this.endRead();
      } else {
         throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + i + ")");
      }
   }
}
