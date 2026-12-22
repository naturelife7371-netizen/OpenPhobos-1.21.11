package org.phobos.core.render.shader;

import com.google.common.base.Preconditions;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.CompiledShaderPipeline;
import net.minecraft.client.gl.ShaderProgram;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import org.phobos.api.TextureUniform;
import org.phobos.api.ShaderProgramHandle;

public final class ManagedShaderProgram extends ManagedShader<ShaderProgram> implements ShaderProgramHandle {
   public final Map<String, ProgramSamplerVariable> textMap2 = new HashMap<>();
   public final Consumer<ShaderProgramHandle> shaderProgramHandleConsumer;
   public final VertexFormat vertexFormat;

   @Override
   public void handleInt(int i, int i2) {
      Preconditions.checkNotNull(this.autoCloseable);

      for (ShaderVariable shaderVariable : this.getShaderVariableList()) {
         this.testShaderVariable(shaderVariable, this.autoCloseable);
      }

      this.shaderProgramHandleConsumer.accept(this);
   }

   public ShaderProgram createFabricShaderProgram(ResourceFactory resourceFactory, MinecraftClient minecraftClient, Identifier identifier) throws IOException {
      JsonObject jsonObject;
      try (BufferedReader bufferedReader = resourceFactory.openAsReader(identifier.withPath(text -> "shaders/core/" + text + ".json"))) {
         jsonObject = JsonParser.parseReader(bufferedReader).getAsJsonObject();
      }

      RenderPipeline.Builder builder = RenderPipeline.builder()
         .withLocation(identifier)
         .withVertexShader(resolveShaderIdentifier(jsonObject.get("vertex").getAsString()))
         .withFragmentShader(resolveShaderIdentifier(jsonObject.get("fragment").getAsString()))
         .withVertexFormat(this.vertexFormat, VertexFormat.DrawMode.QUADS);
      if (jsonObject.has("samplers")) {
         for (JsonElement jsonElement : jsonObject.getAsJsonArray("samplers")) {
            builder.withSampler(jsonElement.getAsString());
         }
      }

      RenderPipeline renderPipeline = builder.build();
      CompiledRenderPipeline compiledRenderPipeline = RenderSystem.getDevice().precompilePipeline(renderPipeline, (id, type) -> {
         try (BufferedReader bufferedReader2 = resourceFactory.openAsReader(type.idConverter().toResourcePath(id))) {
            return bufferedReader2.lines().collect(Collectors.joining("\n"));
         } catch (IOException iOException) {
            return null;
         }
      });
      if (compiledRenderPipeline instanceof CompiledShaderPipeline compiledShaderPipeline && compiledShaderPipeline.isValid()) {
         return compiledShaderPipeline.program();
      } else {
         throw new IOException("Could not compile shader program " + identifier);
      }
   }

   private static Identifier resolveShaderIdentifier(String string) {
      Identifier identifier = Identifier.tryParse(string);
      if (identifier == null) {
         return Identifier.ofVanilla("core/" + string);
      } else {
         return identifier.getPath().contains("/") ? identifier : identifier.withPath(text -> "core/" + text);
      }
   }

   @Override
   public ShaderProgram getShaderProgram() {
      return this.autoCloseable;
   }

   public ManagedShaderProgram(Identifier identifier, VertexFormat vertexFormat, Consumer<ShaderProgramHandle> consumer) {
      super(identifier);
      this.vertexFormat = vertexFormat;
      this.shaderProgramHandleConsumer = consumer;
   }

   @Override
   public void handleIOException(IOException iOException) {
      LogUtils.getLogger().error("Could not create shader program {}", this.getIdentifier(), iOException);
   }

   @Override
   public TextureUniform resolveTextureUniform(String text) {
      return this.resolveShaderVariable(this.textMap2, ProgramSamplerVariable::new, text, "sampler");
   }

   public boolean testShaderVariable(ShaderVariable shaderVariable, ShaderProgram shaderProgram) {
      return shaderVariable.testShaderProgram(shaderProgram);
   }
}
