package org.phobos.core.render.shader;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.phobos.api.PostEffectShader;
import org.phobos.api.ShaderProgramHandle;
import org.phobos.api.ShaderRegistry;
import org.phobos.api.WindowCallback;
import org.phobos.api.WorldRendererCallback;

public final class ShaderManager implements ShaderRegistry {
   public static final ShaderManager INSTANCE = new ShaderManager();
   public final Set<ManagedShader<?>> managedShaderSet = new ReferenceOpenHashSet();
   private final Map<ManagedShader<?>, Integer> attempts = new Reference2IntOpenHashMap<>();
   private ResourceFactory resourceFactory;
   private boolean retryFailureLogged;

   @Override
   public ShaderProgramHandle resolveShaderProgramHandle(Identifier identifier, VertexFormat vertexFormat, Consumer<ShaderProgramHandle> consumer) {
      ManagedShaderProgram managedShaderProgram = new ManagedShaderProgram(identifier, vertexFormat, consumer);
      this.managedShaderSet.add(managedShaderProgram);
      return managedShaderProgram;
   }

   public void handleInt(int i, int i2) {
      if (this.managedShaderSet.isEmpty()) {
         return;
      }

      if (this.resourceFactory == null) {
         this.resourceFactory = MinecraftClient.getInstance().getResourceManager();
      }

      if (RenderSystem.tryGetDevice() == null) {
         return;
      }

      for (ManagedShader<?> managedShader : this.managedShaderSet) {
         if (managedShader.check()) {
            managedShader.handleInt(i, i2);
         } else if (this.attempts.getOrDefault(managedShader, 0) < 20) {
            this.attempts.put(managedShader, this.attempts.getOrDefault(managedShader, 0) + 1);

            try {
               managedShader.handleResourceFactory(this.resourceFactory);
            } catch (Exception exception) {
               if (!this.retryFailureLogged) {
                  this.retryFailureLogged = true;
                  LogUtils.getLogger().warn("Could not load shader {}: {}", managedShader.getIdentifier(), exception.toString());
               }
            }
         }
      }
   }

   public ShaderManager() {
      ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         this.resourceFactory = client.getResourceManager();

         try {
            this.handleResourceFactory(this.resourceFactory);
         } catch (Exception exception) {
            LogUtils.getLogger().warn("Could not load Phobos shaders on client start", exception);
         }
      });
      WindowCallback.windowCallbackEvent
         .register((WindowCallback)(minecraftClient, window) -> this.handleInt2(window.getFramebufferWidth(), window.getFramebufferHeight()));
      WorldRendererCallback.worldRendererCallbackEvent.register((WorldRendererCallback)worldRenderer -> {
         Window window = MinecraftClient.getInstance().getWindow();
         this.handleInt(window.getFramebufferWidth(), window.getFramebufferHeight());
      });
   }

   public void handleResourceFactory(ResourceFactory resourceFactory) {
      this.resourceFactory = resourceFactory;

      for (ManagedShader<?> managedShader : this.managedShaderSet) {
         managedShader.handleResourceFactory2(resourceFactory);
      }
   }

   public ResourceFactory getResourceFactory() {
      return this.resourceFactory;
   }

   public void handleInt2(int i, int i2) {
      this.handleInt(i, i2);
   }

   @Override
   public PostEffectShader resolvePostEffectShader(Identifier identifier) {
      return this.resolvePostEffectShader2(identifier, postEffectShader -> {});
   }

   @Override
   public ShaderProgramHandle resolveShaderProgramHandle2(Identifier identifier, VertexFormat vertexFormat) {
      return this.resolveShaderProgramHandle(identifier, vertexFormat, shaderProgramHandle -> {});
   }

   @Override
   public ShaderProgramHandle resolveShaderProgramHandle3(Identifier identifier) {
      return this.resolveShaderProgramHandle2(identifier, VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL);
   }

   @Override
   public PostEffectShader resolvePostEffectShader2(Identifier identifier, Consumer<PostEffectShader> consumer) {
      ManagedPostEffect managedPostEffect = new ManagedPostEffect(identifier, consumer);
      this.managedShaderSet.add(managedPostEffect);
      return managedPostEffect;
   }
}
