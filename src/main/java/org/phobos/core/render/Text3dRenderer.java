package org.phobos.core.render;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.Color;
import net.minecraft.client.font.BakedGlyphImpl;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.phobos.api.MinecraftHolder;

public class Text3dRenderer implements MinecraftHolder {
   public static final Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.03F);

   public int computeText(
      Text text,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      return this.computeOrderedText3(text.asOrderedText(), f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3);
   }

   public static int computeInt(int i) {
      return (i & -67108864) == 0 ? i | 0xFF000000 : i;
   }

   public float computeText2(
      String text,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      this.handleText2(text, f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3, false);
      return f + mc.textRenderer.getWidth(text);
   }

   public String describeText(String text) {
      try {
         Bidi bidi = new Bidi(new ArabicShaping(8).shape(text), 127);
         bidi.setReorderingMode(0);
         return bidi.writeReordered(2);
      } catch (ArabicShapingException arabicShapingException) {
         return text;
      }
   }

   public void handleMatrixStack(MatrixStack matrixStack, String text, float f, float f2, int i) {
      this.handleMatrixStack3(matrixStack, text, f, f2, i, false);
   }

   public void handleGlyphRenderer(
      BakedGlyphImpl glyphRenderer,
      boolean flag,
      boolean flag2,
      float f,
      float f2,
      float f3,
      Matrix4f matrix4f,
      VertexConsumer vertexConsumer,
      float f4,
      float f5,
      float f6,
      float f7,
      int i
   ) {
      int i2 = ColorHelper.fromFloats(f7, f4, f5, f6);
      Style style = flag2 ? Style.EMPTY.withItalic(true) : Style.EMPTY;
      float f8 = flag ? 1.0F : 0.0F;
      TextDrawable.DrawnGlyphRect drawnGlyphRect = glyphRenderer.create(f2, f3, i2, 0, style, f8, 0.0F);
      if (drawnGlyphRect != null) {
         drawnGlyphRect.render(matrix4f, vertexConsumer, i, false);
      }

      if (flag) {
         TextDrawable.DrawnGlyphRect drawnGlyphRect2 = glyphRenderer.create(f2 + f, f3, i2, 0, style, f8, 0.0F);
         if (drawnGlyphRect2 != null) {
            drawnGlyphRect2.render(matrix4f, vertexConsumer, i, false);
         }
      }
   }

   public void handleText(
      String text,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3,
      boolean flag2
   ) {
      this.handleText2(text, f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3, flag2);
   }

   public void handleMatrixStack2(MatrixStack matrixStack, String text, float f, float f2, int i) {
      if (text != null) {
         Immediate immediate = VertexConsumerProvider.immediate(new BufferAllocator(786432));
         mc.textRenderer.draw(text, f, f2, i, true, matrixStack.peek().getPositionMatrix(), immediate, TextLayerType.SEE_THROUGH, 0, 15728880);
         mc.textRenderer.draw(text, f, f2, i, false, matrixStack.peek().getPositionMatrix(), immediate, TextLayerType.POLYGON_OFFSET, 0, 15728880);
         immediate.draw();
      }
   }

   public void handleText2(
      String text,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3,
      boolean flag2
   ) {
      if (flag2) {
         text = this.describeText(text);
      }

      i = computeInt(i);
      mc.textRenderer.draw(text, f, f2, i, flag, new Matrix4f(matrix4f), vertexConsumerProvider, textLayerType, i2, i3);
   }

   public void handleMatrixStack3(MatrixStack matrixStack, String text, float f, float f2, int i, boolean flag) {
      if (text != null) {
         Immediate immediate = VertexConsumerProvider.immediate(new BufferAllocator(786432));
         if (flag) {
            this.handleMatrixStack2(matrixStack, text, f, f2, i);
         } else {
            mc.textRenderer.draw(text, f, f2, i, false, matrixStack.peek().getPositionMatrix(), immediate, TextLayerType.NORMAL, 0, 15728880);
            immediate.draw();
         }
      }
   }

   public void handleOrderedText(
      OrderedText orderedText, float f, float f2, int i, int i2, Matrix4f matrix4f, VertexConsumerProvider vertexConsumerProvider, int i3
   ) {
      mc.textRenderer.draw(orderedText, f, f2, computeInt(i), false, matrix4f, vertexConsumerProvider, TextLayerType.NORMAL, 0, i3);
      mc.textRenderer.draw(orderedText, f, f2, computeInt(i2), false, matrix4f, vertexConsumerProvider, TextLayerType.POLYGON_OFFSET, 0, i3);
   }

   public float computeOrderedText(
      OrderedText orderedText,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      mc.textRenderer.draw(orderedText, f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3);
      return f + mc.textRenderer.getWidth(orderedText);
   }

   public boolean check() {
      return Language.getInstance().isRightToLeft();
   }

   public void handleText3(
      String text,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      this.handleText(text, f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3, this.check());
   }

   public int computeOrderedText2(
      OrderedText orderedText,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      i = computeInt(i);
      Matrix4f matrix4f2 = new Matrix4f(matrix4f);
      if (flag) {
         this.computeOrderedText(orderedText, f, f2, i, true, matrix4f, vertexConsumerProvider, textLayerType, i2, i3);
         matrix4f2.translate(vector3f);
      }

      float f3 = this.computeOrderedText(orderedText, f, f2, i, false, matrix4f2, vertexConsumerProvider, textLayerType, i2, i3);
      return (int)f3 + (flag ? 1 : 0);
   }

   public int computeInt2(int i) {
      Color color = new Color(i);
      return new Color(color.getRed() / 255.0F * 0.25F, color.getGreen() / 255.0F * 0.25F, color.getBlue() / 255.0F * 0.25F, color.getAlpha() / 255.0F)
         .hashCode();
   }

   public int computeOrderedText3(
      OrderedText orderedText,
      float f,
      float f2,
      int i,
      boolean flag,
      Matrix4f matrix4f,
      VertexConsumerProvider vertexConsumerProvider,
      TextLayerType textLayerType,
      int i2,
      int i3
   ) {
      return this.computeOrderedText2(orderedText, f, f2, i, flag, matrix4f, vertexConsumerProvider, textLayerType, i2, i3);
   }
}
