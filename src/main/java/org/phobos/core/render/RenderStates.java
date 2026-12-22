package org.phobos.core.render;

public class RenderStates {
   public static Runnable runnable = () -> {};
   public static Runnable runnable2 = () -> {};
   public static Runnable runnable3 = () -> {};

   public static boolean testRunnable(Runnable runnable) {
      runnable.run();
      return true;
   }
}
