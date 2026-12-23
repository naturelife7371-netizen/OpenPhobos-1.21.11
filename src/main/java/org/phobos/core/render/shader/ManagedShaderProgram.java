package org.phobos.core.render.shader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.CompiledShaderPipeline;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.UniformType;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.phobos.api.ShaderProgramHandle;
import org.phobos.api.TextureUniform;
import org.phobos.core.render.Render3d;

public final class ManagedShaderProgram extends ManagedShader<ShaderProgram> implements ShaderProgramHandle {
   public final Map<String, ProgramSamplerVariable> textMap2 = new LinkedHashMap<>();
   public final Consumer<ShaderProgramHandle> shaderProgramHandleConsumer;
   public final VertexFormat vertexFormat;
   private final Map<String, UniformSlot> slots = new LinkedHashMap<>();
   private final List<String> samplers = new ArrayList<>();
   private final Map<VertexFormat.DrawMode, RenderPipeline> pipelines = new EnumMap<>(VertexFormat.DrawMode.class);
   private final Map<VertexFormat.DrawMode, ShaderProgram> programs = new EnumMap<>(VertexFormat.DrawMode.class);
   private int blockSize;
   private int alignedBlockSize;
   private MappableRingBuffer ringBuffer;
   private int ringUsed;
   private static final int RING_CAPACITY = 64;

   public ManagedShaderProgram(Identifier identifier, VertexFormat vertexFormat, Consumer<ShaderProgramHandle> consumer) {
      super(identifier);
      this.vertexFormat = vertexFormat;
      this.shaderProgramHandleConsumer = consumer;
   }

   public VertexFormat getVertexFormat() {
      return this.vertexFormat;
   }

   public List<String> getSamplerNames() {
      return this.samplers;
   }

   private ResourceFactory resourceFactory;

   @Override
   public ShaderProgram createFabricShaderProgram(ResourceFactory resourceFactory, MinecraftClient minecraftClient, Identifier identifier) throws IOException {
      this.resourceFactory = resourceFactory;
      JsonObject jsonObject;
      try (BufferedReader bufferedReader = resourceFactory.openAsReader(identifier.withPath(text -> "shaders/core/" + text + ".json"))) {
         jsonObject = JsonParser.parseReader(bufferedReader).getAsJsonObject();
      }

      this.parseLayout(jsonObject);
      VertexFormat.DrawMode drawMode = this.primaryDrawMode();
      RenderPipeline renderPipeline = this.getPipeline(drawMode);
      if (renderPipeline == null) {
         throw new IOException("Could not compile shader program " + identifier);
      } else {
         return this.programs.get(drawMode);
      }
   }

   private void parseLayout(JsonObject jsonObject) {
      this.slots.clear();
      this.samplers.clear();
      Std140SizeCalculator std140SizeCalculator = new Std140SizeCalculator();
      if (jsonObject.has("uniforms")) {
         for (JsonElement jsonElement : jsonObject.getAsJsonArray("uniforms")) {
            JsonObject jsonObject2 = jsonElement.getAsJsonObject();
            String string = jsonObject2.get("name").getAsString();
            String string2 = jsonObject2.has("type") ? jsonObject2.get("type").getAsString() : "float";
            int i = jsonObject2.has("count") ? jsonObject2.get("count").getAsInt() : 1;
            float[] floats = readFloatValues(jsonObject2);
            int kind;
            int j;
            switch (string2) {
               case "matrix4x4":
                  kind = UniformSlot.MATRIX;
                  std140SizeCalculator.align(16);
                  j = std140SizeCalculator.get();
                  std140SizeCalculator.putMat4f();
                  break;
               case "int":
                  kind = UniformSlot.INT;
                  switch (i) {
                     case 2 -> {
                        std140SizeCalculator.align(8);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putIVec2();
                     }
                     case 3 -> {
                        std140SizeCalculator.align(16);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putIVec3();
                     }
                     case 4 -> {
                        std140SizeCalculator.align(16);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putIVec4();
                     }
                     default -> {
                        std140SizeCalculator.align(4);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putInt();
                     }
                  }
                  break;
               default:
                  kind = UniformSlot.FLOAT;
                  switch (i) {
                     case 2 -> {
                        std140SizeCalculator.align(8);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putVec2();
                     }
                     case 3 -> {
                        std140SizeCalculator.align(16);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putVec3();
                     }
                     case 4 -> {
                        std140SizeCalculator.align(16);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putVec4();
                     }
                     default -> {
                        std140SizeCalculator.align(4);
                        j = std140SizeCalculator.get();
                        std140SizeCalculator.putFloat();
                     }
                  }
            }

            this.slots.put(string, new UniformSlot(string, kind, i, j, floats));
         }
      }

      if (jsonObject.has("samplers")) {
         for (JsonElement jsonElement : jsonObject.getAsJsonArray("samplers")) {
            if (jsonElement.isJsonObject()) {
               JsonObject jsonObject3 = jsonElement.getAsJsonObject();
               if (jsonObject3.has("name")) {
                  this.samplers.add(jsonObject3.get("name").getAsString());
               }
            } else {
               String string3 = jsonElement.getAsString();
               if (!string3.isEmpty()) {
                  this.samplers.add(string3);
               }
            }
         }
      }

      this.blockSize = std140SizeCalculator.get();
   }

   private static float[] readFloatValues(JsonObject jsonObject) {
      float[] floats = new float[0];
      if (jsonObject.has("values")) {
         JsonArray jsonArray = jsonObject.getAsJsonArray("values");
         floats = new float[jsonArray.size()];
         for (int i = 0; i < jsonArray.size(); i++) {
            floats[i] = jsonArray.get(i).getAsFloat();
         }
      }

      return floats;
   }

   public VertexFormat.DrawMode primaryDrawMode() {
      return VertexFormat.DrawMode.QUADS;
   }

   public RenderPipeline getPipeline(VertexFormat.DrawMode drawMode) {
      RenderPipeline renderPipeline = this.pipelines.get(drawMode);
      if (renderPipeline != null) {
         return renderPipeline;
      }

      Identifier identifier = Identifier.of("phobos", "pipeline/" + this.identifier.getPath() + "/" + drawMode.name().toLowerCase(Locale.ROOT));
      Identifier identifier2 = Identifier.of(this.identifier.getNamespace(), "core/" + this.identifier.getPath());
      RenderPipeline.Builder builder = RenderPipeline.builder()
         .withLocation(identifier)
         .withVertexShader(identifier2)
         .withFragmentShader(identifier2)
         .withUniform("PhobosParams", UniformType.UNIFORM_BUFFER)
         .withBlend(BlendFunction.TRANSLUCENT)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withVertexFormat(this.vertexFormat, drawMode);

      for (String string : this.samplers) {
         builder.withSampler(string);
      }

      RenderPipeline renderPipeline2 = builder.build();
      ResourceFactory resourceFactory = this.resourceFactory;
      CompiledRenderPipeline compiledRenderPipeline = RenderSystem.getDevice().precompilePipeline(renderPipeline2, (id, type) -> {
         if (resourceFactory == null) {
            return null;
         }

         try (BufferedReader bufferedReader = resourceFactory.openAsReader(type.idConverter().toResourcePath(id))) {
            return bufferedReader.lines().collect(java.util.stream.Collectors.joining("\n"));
         } catch (IOException iOException) {
            return null;
         }
      });
      if (compiledRenderPipeline instanceof CompiledShaderPipeline compiledShaderPipeline && compiledShaderPipeline.isValid()) {
         this.pipelines.put(drawMode, renderPipeline2);
         this.programs.put(drawMode, compiledShaderPipeline.program());
         return renderPipeline2;
      } else {
         LogUtils.getLogger().error("Could not compile shader pipeline for {}", this.identifier);
         return null;
      }
   }

   public boolean isDrawable() {
      return this.autoCloseable != null && org.lwjgl.opengl.GL20.glIsProgram(this.autoCloseable.getGlRef());
   }

   private long lastLoadAttempt;

   public boolean ensureDrawable() {
      if (this.isDrawable()) {
         return true;
      }

      if (System.currentTimeMillis() - this.lastLoadAttempt < 5000L) {
         return false;
      }

      this.lastLoadAttempt = System.currentTimeMillis();
      ResourceFactory resourceFactory = ShaderManager.INSTANCE.getResourceFactory();
      if (resourceFactory == null) {
         return false;
      }

      try {
         this.handleResourceFactory(resourceFactory);
      } catch (Exception exception) {
         LogUtils.getLogger().warn("Could not load shader {}", this.identifier, exception);
         return false;
      }

      return this.isDrawable();
   }

   @Override
   public void run() {
      this.autoCloseable = null;
      this.programs.clear();
      this.pipelines.clear();
      this.flag = false;
   }

   public GpuBufferSlice writeUniforms(boolean gui) {
      return this.uploadUniforms(this.captureUniforms(gui));
   }

   public int getAlignedBlockSize() {
      this.ensureRingBuffer();
      return this.alignedBlockSize;
   }

   private void ensureRingBuffer() {
      if (this.ringBuffer == null) {
         int i = RenderSystem.getDevice().getUniformOffsetAlignment();
         this.alignedBlockSize = (this.blockSize + i - 1) / i * i;
         this.ringBuffer = new MappableRingBuffer(
            () -> "Phobos uniform buffer " + this.identifier, GpuBuffer.USAGE_MAP_WRITE | GpuBuffer.USAGE_UNIFORM, this.alignedBlockSize * RING_CAPACITY
         );
      }
   }

   public java.nio.ByteBuffer captureUniforms(boolean gui) {
      java.nio.ByteBuffer byteBuffer = java.nio.ByteBuffer.allocateDirect(this.getAlignedBlockSize()).order(java.nio.ByteOrder.nativeOrder());
      Std140Builder std140Builder = Std140Builder.intoBuffer(byteBuffer);
      this.writeValues(std140Builder, gui);
      byteBuffer.position(0);
      return byteBuffer;
   }

   public GpuBufferSlice uploadUniforms(java.nio.ByteBuffer data) {
      this.ensureRingBuffer();
      if (this.ringUsed >= RING_CAPACITY) {
         this.ringBuffer.rotate();
         this.ringUsed = 0;
      }

      int i = this.ringUsed * this.alignedBlockSize;
      GpuBuffer gpuBuffer = this.ringBuffer.getBlocking();

      try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice()
            .createCommandEncoder()
            .mapBuffer(gpuBuffer.slice(i, this.alignedBlockSize), false, true)) {
         mappedView.data().put(data.duplicate());
      }

      this.ringUsed++;
      return gpuBuffer.slice(i, this.alignedBlockSize);
   }

   private void writeValues(Std140Builder std140Builder, boolean gui) {
      Matrix4f matrix4f = gui ? new Matrix4f() : new Matrix4f(RenderSystem.getModelViewMatrix());
      Matrix4f matrix4f2 = gui ? guiProjection() : worldProjection();

      for (UniformSlot uniformSlot : this.slots.values()) {
         UniformVariable uniformVariable = this.textMap.get(uniformSlot.name);
         switch (uniformSlot.kind) {
            case UniformSlot.MATRIX:
               Matrix4f matrix4f3;
               if (uniformVariable != null && uniformVariable.hasValue && uniformVariable.matrixValue != null) {
                  matrix4f3 = uniformVariable.matrixValue;
               } else if (uniformSlot.name.equals("ModelViewMat")) {
                  matrix4f3 = matrix4f;
               } else if (uniformSlot.name.equals("ProjMat")) {
                  matrix4f3 = matrix4f2;
               } else {
                  matrix4f3 = new Matrix4f();
               }

               std140Builder.putMat4f(matrix4f3);
               break;
            case UniformSlot.INT:
               int[] is = this.resolveInts(uniformSlot, uniformVariable);
               switch (uniformSlot.count) {
                  case 2 -> std140Builder.putIVec2(is[0], is[1]);
                  case 3 -> std140Builder.putIVec3(is[0], is[1], is[2]);
                  case 4 -> std140Builder.putIVec4(is[0], is[1], is[2], is[3]);
                  default -> std140Builder.putInt(is[0]);
               }
               break;
            default:
               float[] fs = this.resolveFloats(uniformSlot, uniformVariable);
               switch (uniformSlot.count) {
                  case 2 -> std140Builder.putVec2(fs[0], fs[1]);
                  case 3 -> std140Builder.putVec3(fs[0], fs[1], fs[2]);
                  case 4 -> std140Builder.putVec4(fs[0], fs[1], fs[2], fs[3]);
                  default -> std140Builder.putFloat(fs[0]);
               }
         }
      }
   }

   private static Matrix4f guiProjection() {
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      return new Matrix4f()
         .setOrtho(
            0.0F,
            (float)minecraftClient.getWindow().getFramebufferWidth(),
            (float)minecraftClient.getWindow().getFramebufferHeight(),
            0.0F,
            -1000.0F,
            1000.0F
         );
   }

   private static Matrix4f worldProjection() {
      Matrix4f matrix4f = Render3d.matrix4f3;
      return matrix4f == null ? new Matrix4f() : new Matrix4f(matrix4f);
   }

   private float[] resolveFloats(UniformSlot uniformSlot, UniformVariable uniformVariable) {
      if (uniformVariable != null && uniformVariable.hasValue) {
         return uniformVariable.floatValues;
      }

      return switch (uniformSlot.name) {
         case "ColorModulator" -> new float[]{1.0F, 1.0F, 1.0F, 1.0F};
         case "FogColor" -> new float[]{0.0F, 0.0F, 0.0F, 0.0F};
         case "FogEnd" -> new float[]{1000000.0F};
         case "LineWidth" -> new float[]{1.0F};
         case "ScreenSize" -> new float[]{
            (float)MinecraftClient.getInstance().getWindow().getFramebufferWidth(),
            (float)MinecraftClient.getInstance().getWindow().getFramebufferHeight()
         };
         default -> uniformSlot.defaults;
      };
   }

   private int[] resolveInts(UniformSlot uniformSlot, UniformVariable uniformVariable) {
      if (uniformVariable != null && uniformVariable.hasValue) {
         return uniformVariable.intValues;
      }

      return new int[4];
   }

   @Override
   public ShaderProgram getShaderProgram() {
      return this.autoCloseable;
   }

   @Override
   public void handleInt(int i, int i2) {
      if (this.autoCloseable != null) {
         this.shaderProgramHandleConsumer.accept(this);
      }
   }

   @Override
   public boolean testShaderVariable(ShaderVariable shaderVariable, ShaderProgram shaderProgram) {
      return shaderVariable instanceof UniformVariable
         ? this.slots.containsKey(shaderVariable.getName())
         : this.samplers.contains(shaderVariable.getName());
   }

   @Override
   public void handleIOException(IOException iOException) {
      LogUtils.getLogger().error("Could not create shader program {}", this.getIdentifier(), iOException);
   }

   @Override
   public TextureUniform resolveTextureUniform(String text) {
      return this.resolveShaderVariable(this.textMap2, ProgramSamplerVariable::new, text, "sampler");
   }
}
