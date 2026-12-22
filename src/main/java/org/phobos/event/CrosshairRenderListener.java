package org.phobos.event;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import org.phobos.module.render.CrosshairModule;

public final class CrosshairRenderListener extends ModuleListener<CrosshairModule, RenderEvent2> {
   public void handleObject2(RenderEvent2 renderEvent2) {
      this.module.floatAnimator.handleFloat3(10.0F, 0.1F);
      this.module.floatAnimator2.handleFloat3(10.0F, 0.08F);
      if (mc.options.getPerspective().isFirstPerson()) {
         Color color = this.module.color.getValue();
         DrawContext drawContext = renderEvent2.getDrawContext();
         int i = mc.getWindow().getScaledWidth();
         int i2 = mc.getWindow().getScaledHeight();
         switch ((CrosshairModule.Style)this.module.style.getValue()) {
            case Default:
               double d = (this.module.animate.getValue() ? this.module.floatAnimator.getFloatValue2() : 0.0F) + this.module.shift.getValue();
               float f = this.module.length.getValue();
               double d2 = i / 2.0;
               double d3 = i2 / 2.0;
               drawContext.fill((int)d2, (int)(d3 + d), (int)d2 + 1, (int)(d3 + d + f), color.getRGB());
               drawContext.fill((int)d2, (int)(d3 - d - f), (int)d2 + 1, (int)(d3 - d + 1.0), color.getRGB());
               drawContext.fill((int)(d2 + d - 1.0), (int)d3, (int)(d2 + d + f), (int)d3 + 1, color.getRGB());
               drawContext.fill((int)(d2 - d - f), (int)d3, (int)(d2 - d), (int)d3 + 1, color.getRGB());
               break;
            case Dot:
               double d4 = i / 2.0;
               double d5 = i2 / 2.0;
               double d6 = d4 - 1.0;
               double d7 = d5 + 1.0;
               drawContext.fill((int)d6, (int)d5, (int)d4, (int)d7, color.getRGB());
         }

         if (this.module.hit.getValue()) {
            this.module
               .hitCrosshair
               .handleDrawContext(drawContext, this.module.hitColor.getValue(), this.module.floatAnimator2.getFloatValue2(), this.module.hitLength.getValue());
         }
      }
   }

   public CrosshairRenderListener(CrosshairModule crosshairModule) {
      super(crosshairModule, RenderEvent2.class);
   }
}
