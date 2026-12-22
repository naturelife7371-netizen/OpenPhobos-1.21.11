package org.phobos.core.render.shader;

public final class UniformSlot {
   public static final int FLOAT = 0;
   public static final int INT = 1;
   public static final int MATRIX = 2;
   public final String name;
   public final int kind;
   public final int count;
   public final int offset;
   public final float[] defaults;

   public UniformSlot(String name, int kind, int count, int offset, float[] defaults) {
      this.name = name;
      this.kind = kind;
      this.count = count;
      this.offset = offset;
      this.defaults = new float[4];

      for (int i = 0; i < 4 && i < defaults.length; i++) {
         this.defaults[i] = defaults[i];
      }
   }
}
