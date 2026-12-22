package org.phobos.core.gui;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import org.phobos.api.GuiGraphics;
import org.phobos.api.MinecraftHolder;
import org.phobos.module.client.UIModule;
import org.phobos.core.ClientHolder;
import org.phobos.core.math.MathUtils;
import org.phobos.core.render.RenderUtils;

public class ScreenDrawContext implements GuiGraphics, MinecraftHolder {
   public DrawContext drawContext;
   public int intValue;
   public int intValue2;
   public boolean flag;

   @Override
   public void handleDouble12(double d, double d2, double d3, double d4, Color color) {
      this.drawContext.fill((int)d, (int)d2, (int)d3, (int)d4, color.getRGB());
   }

   @Override
   public void handleDouble10(double d, double d2, double d3, double d4, Color color) {
      int i = (int)d;
      int i2 = (int)d2;
      int i3 = (int)d3;
      int i4 = (int)d4;
      int i5 = color.getRGB();
      this.drawContext.fill(i, i2, i3, i2 + 1, i5);
      this.drawContext.fill(i, i4 - 1, i3, i4, i5);
      this.drawContext.fill(i, i2 + 1, i + 1, i4 - 1, i5);
      this.drawContext.fill(i3 - 1, i2 + 1, i3, i4 - 1, i5);
   }

   @Override
   public boolean testInt(int i) {
      boolean flag = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), i) == 1;
      if (flag) {
         this.intValue = i;
      }

      return flag;
   }

   public int getIntValue() {
      return this.intValue;
   }

   @Override
   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   @Override
   public void handleText(String text, float f, float f2, Color color, float f3, boolean flag) {
      this.drawContext.getMatrices().pushMatrix();
      this.drawContext.getMatrices().translate(0.0F, 0.0F);
      if (!UIModule.getUIModule().cPMODE.getValue()) {
         ClientHolder.getPhobosClient().getRenderManager().handleDrawContext(this.drawContext, text, f, f2, color, f3, flag);
      } else {
         String text2 = switch (MathUtils.computeInt2(3)) {
            case 0 -> "CP";
            case 1 -> "FAGGOT";
            default -> "NIGGER";
         };
         ClientHolder.getPhobosClient()
            .getRenderManager()
            .handleDrawContext(this.drawContext, text2, f, f2, Color.RED, MathUtils.computeFloat8(1.5F, 3.0F), flag);
      }

      this.drawContext.getMatrices().popMatrix();
   }

   @Override
   public void setFlag(boolean flag) {
      this.flag = flag;
   }

   @Override
   public double computeText(String text) {
      return ClientHolder.getPhobosClient().getRenderManager().computeText(text);
   }

   public void setIntValue(int i) {
      this.intValue = i;
   }

   @Override
   public void setIntValue2(int i) {
      this.intValue2 = i;
   }

   @Override
   public int getIntValue2() {
      return this.intValue2;
   }

   @Override
   public boolean isFlag5() {
      return this.flag;
   }

   @Override
   public boolean testInt2(int i) {
      if (this.intValue == -1) {
         return false;
      }

      boolean flag = i == this.intValue;
      this.intValue = -1;
      return flag;
   }

   @Override
   public void setDrawContext(DrawContext drawContext) {
      this.drawContext = drawContext;
   }

   @Override
   public double computeText5(String text) {
      return ClientHolder.getPhobosClient().getRenderManager().computeText5(text);
   }
}
