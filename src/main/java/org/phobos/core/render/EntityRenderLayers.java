package org.phobos.core.render;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.earthhack.ducks.IRenderLayer;
import org.lwjgl.opengl.GL11C;

public class EntityRenderLayers {
   public static final BiFunction<Identifier, Boolean, RenderLayer> identifierBiFunction2 = Util.memoize(
      (identifier, booleanValue) -> {
         RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
            .texture("Sampler0", identifier)
            .useLightmap()
            .useOverlay()
            .crumbling()
            .translucent()
            .expectedBufferSize(1536)
            .outlineMode(booleanValue ? RenderSetup.OutlineMode.AFFECTS_OUTLINE : RenderSetup.OutlineMode.NONE)
            .build();
         RenderLayer multiPhase = RenderLayer.of("entity_cutout_see_through", renderSetup);
         handleMultiPhase(multiPhase);
         return multiPhase;
      }
   );
   public static final BiFunction<Identifier, Boolean, RenderLayer> identifierBiFunction = Util.memoize(
      (identifier, booleanValue) -> {
         RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
            .texture("Sampler0", identifier)
            .useLightmap()
            .useOverlay()
            .crumbling()
            .translucent()
            .expectedBufferSize(1536)
            .outlineMode(booleanValue ? RenderSetup.OutlineMode.AFFECTS_OUTLINE : RenderSetup.OutlineMode.NONE)
            .build();
         return RenderLayer.of("entity_cutout_transparency", renderSetup);
      }
   );
   public static final Function<Identifier, RenderLayer> identifierFunction = Util.memoize(
      identifier -> {
         RenderSetup renderSetup = RenderSetup.builder(RenderPipelines.ENTITY_SOLID)
            .texture("Sampler0", identifier)
            .useLightmap()
            .useOverlay()
            .crumbling()
            .translucent()
            .expectedBufferSize(1536)
            .outlineMode(RenderSetup.OutlineMode.AFFECTS_OUTLINE)
            .build();
         RenderLayer multiPhase = RenderLayer.of("entity_solid_see_through", renderSetup);
         handleMultiPhase(multiPhase);
         return multiPhase;
      }
   );
   public static final RenderLayer renderLayer = resolveRenderLayer(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);

   public static void handleMultiPhase(RenderLayer multiPhase) {
      IRenderLayer iRenderLayer = (IRenderLayer)(Object)multiPhase;
      iRenderLayer.setStarter(() -> {
         GL11C.glEnable(32823);
         GL11C.glPolygonOffset(1.0F, -1100000.0F);
      });
      iRenderLayer.setFinisher(() -> {
         GL11C.glPolygonOffset(1.0F, 1100000.0F);
         GL11C.glDisable(32823);
      });
   }

   public static RenderLayer resolveRenderLayer(Identifier identifier) {
      return identifierBiFunction2.apply(identifier, true);
   }

   public static RenderLayer getRenderLayer() {
      return renderLayer;
   }

   public static RenderLayer resolveRenderLayer2(Identifier identifier) {
      return identifierBiFunction.apply(identifier, true);
   }

   public static RenderLayer resolveRenderLayer3(Identifier identifier) {
      return identifierFunction.apply(identifier);
   }
}
