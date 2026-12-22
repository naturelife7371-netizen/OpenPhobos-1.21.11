package org.phobos.core.render;

import java.awt.Color;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.phobos.api.TooltipDataProvider;

public class ContainerTooltip implements TooltipComponent, TooltipDataProvider {
   public final Color color;
   public static final Identifier identifier = Identifier.of("phobos", "textures/container.png");
   public final ItemStack[] itemStackArray;

   public ContainerTooltip(ItemStack[] itemStacks, Color color) {
      this.itemStackArray = itemStacks;
      this.color = color;
   }

   public int getHeight(TextRenderer textRenderer) {
      return 67;
   }

   public int getWidth(TextRenderer textRenderer) {
      return 176;
   }

   public void drawItems(TextRenderer textRenderer, int x, int y, int width, int height, DrawContext context) {
      context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, identifier, x, y, 176, 67, this.color.getRGB());
      int i = 0;
      int i2 = 0;

      for (ItemStack itemStack : this.itemStackArray) {
         Matrix3x2fStack matrixStack = context.getMatrices();
         matrixStack.pushMatrix();
         matrixStack.scale(1.0F, 1.0F);
         matrixStack.translate(0.0F, 0.0F);
         context.drawItem(itemStack, x + 8 + i * 18, y + 7 + i2 * 18);
         context.drawStackOverlay(textRenderer, itemStack, x + 8 + i * 18, y + 7 + i2 * 18);
         matrixStack.popMatrix();
         if (++i >= 9) {
            i = 0;
            i2++;
         }
      }
   }

   @Override
   public TooltipComponent getTooltipComponent() {
      return this;
   }
}
