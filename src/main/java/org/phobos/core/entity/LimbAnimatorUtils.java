package org.phobos.core.entity;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LimbAnimator;

public final class LimbAnimatorUtils {
   public static final Map<AbstractClientPlayerEntity, double[]> CAPE_POSITIONS = new WeakHashMap<>();

   public static void handleAbstractClientPlayerEntity(AbstractClientPlayerEntity abstractClientPlayerEntity, double[] doubles) {
      CAPE_POSITIONS.put(abstractClientPlayerEntity, doubles);
   }

   public static void handleLimbAnimator(LimbAnimator limbAnimator, float[] floats) {
      limbAnimator.animationProgress = floats[0];
      limbAnimator.lastSpeed = floats[1];
      limbAnimator.setSpeed(floats[2]);
   }

   public LimbAnimatorUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static double[] values(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      double[] doubles = CAPE_POSITIONS.get(abstractClientPlayerEntity);
      return doubles != null ? doubles : new double[]{0.0, 0.0, 0.0};
   }

   public static float[] values2(LimbAnimator limbAnimator) {
      return new float[]{limbAnimator.animationProgress, limbAnimator.lastSpeed, limbAnimator.getSpeed()};
   }
}
