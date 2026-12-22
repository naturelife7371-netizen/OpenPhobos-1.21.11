package org.phobos.core.render;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.TextureTransform;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.BufferAllocator;

public class GlintRenderLayers {
   public static RenderLayer renderLayer5 = resolveRenderLayer7("glint_color");
   public static RenderLayer renderLayer6 = resolveRenderLayer2("entity_glint_color");
   public static RenderLayer renderLayer7 = resolveRenderLayer6("glint_direct_color");
   public static RenderLayer renderLayer2 = resolveRenderLayer5("entity_glint_direct_color");
   public static RenderLayer renderLayer = resolveRenderLayer4("armor_glint_color");
   public static RenderLayer renderLayer4 = resolveRenderLayer("armor_entity_glint_color");
   public static RenderLayer renderLayer3 = resolveRenderLayer3("translucent_glint_color");

   public static RenderLayer resolveRenderLayer(String text) {
      return RenderLayer.of(
         "armor_entity_glint_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
            .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static RenderLayer resolveRenderLayer2(String text) {
      return RenderLayer.of(
         "entity_glint_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
            .outputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static RenderLayer resolveRenderLayer3(String text) {
      return RenderLayer.of(
         "glint_translucent_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.GLINT_TEXTURING)
            .outputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static void handleObject2ObjectLinkedOpenHashMap(Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator> object2ObjectLinkedOpenHashMap) {
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer5);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer6);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer7);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer2);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer4);
      handleObject2ObjectLinkedOpenHashMap2(object2ObjectLinkedOpenHashMap, renderLayer3);
   }

   public static RenderLayer resolveRenderLayer4(String text) {
      return RenderLayer.of(
         "armor_glint_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.GLINT_TEXTURING)
            .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static RenderLayer resolveRenderLayer5(String text) {
      return RenderLayer.of(
         "entity_glint_direct_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static RenderLayer resolveRenderLayer6(String text) {
      return RenderLayer.of(
         "glint_direct_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.GLINT_TEXTURING)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static RenderLayer resolveRenderLayer7(String text) {
      return RenderLayer.of(
         "glint_" + text,
         RenderSetup.builder(RenderPipelines.GLINT)
            .texture("Sampler0", ItemRenderer.ITEM_ENCHANTMENT_GLINT)
            .textureTransform(TextureTransform.GLINT_TEXTURING)
            .expectedBufferSize(256)
            .build()
      );
   }

   public static void handleObject2ObjectLinkedOpenHashMap2(
      Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator> object2ObjectLinkedOpenHashMap, RenderLayer renderLayer
   ) {
      if (!object2ObjectLinkedOpenHashMap.containsKey(renderLayer)) {
         object2ObjectLinkedOpenHashMap.put(renderLayer, new BufferAllocator(renderLayer.getExpectedBufferSize()));
      }
   }
}
