package org.phobos.core.render.shader;

import java.util.List;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.ShaderProgram;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.phobos.api.FloatUniform1;
import org.phobos.api.FloatUniform2;
import org.phobos.api.FloatUniform3;
import org.phobos.api.FloatUniform4;
import org.phobos.api.IntUniform1;
import org.phobos.api.IntUniform2;
import org.phobos.api.IntUniform3;
import org.phobos.api.IntUniform4;
import org.phobos.api.MatrixUniform;

public final class UniformVariable
   extends ShaderVariable
   implements IntUniform1,
   IntUniform2,
   IntUniform3,
   IntUniform4,
   FloatUniform1,
   FloatUniform2,
   FloatUniform3,
   FloatUniform4,
   MatrixUniform {
   public final int componentCount;
   public final float[] floatValues = new float[4];
   public final int[] intValues = new int[4];
   public Matrix4f matrixValue;
   public boolean hasValue;

   public UniformVariable(String text, int componentCount) {
      super(text);
      this.componentCount = componentCount;
   }

   @Override
   public void handleFloat5(float f) {
      this.floatValues[0] = f;
      this.hasValue = true;
   }

   @Override
   public void handleFloat(float f, float f2) {
      this.floatValues[0] = f;
      this.floatValues[1] = f2;
      this.hasValue = true;
   }

   @Override
   public void handleVector2f(Vector2f vector2f) {
      this.handleFloat(vector2f.x(), vector2f.y());
   }

   @Override
   public void handleFloat2(float f, float f2, float f3) {
      this.floatValues[0] = f;
      this.floatValues[1] = f2;
      this.floatValues[2] = f3;
      this.hasValue = true;
   }

   @Override
   public void handleVector3f(Vector3f vector3f) {
      this.handleFloat2(vector3f.x(), vector3f.y(), vector3f.z());
   }

   @Override
   public void handleFloat3(float f, float f2, float f3, float f4) {
      this.floatValues[0] = f;
      this.floatValues[1] = f2;
      this.floatValues[2] = f3;
      this.floatValues[3] = f4;
      this.hasValue = true;
   }

   @Override
   public void handleVector4f(Vector4f vector4f) {
      this.handleFloat3(vector4f.x(), vector4f.y(), vector4f.z(), vector4f.w());
   }

   @Override
   public void handleFloat4(float[] floats) {
      if (this.componentCount != floats.length) {
         throw new IllegalArgumentException("Mismatched values size, expected " + this.componentCount + " but got " + floats.length);
      }

      if (floats.length == 16) {
         this.matrixValue = new Matrix4f().set(floats);
      } else {
         System.arraycopy(floats, 0, this.floatValues, 0, Math.min(4, floats.length));
      }

      this.hasValue = true;
   }

   @Override
   public void handleInt3(int i) {
      this.intValues[0] = i;
      this.hasValue = true;
   }

   @Override
   public void handleInt2(int i, int i2) {
      this.intValues[0] = i;
      this.intValues[1] = i2;
      this.hasValue = true;
   }

   @Override
   public void handleInt4(int i, int i2, int i3) {
      this.intValues[0] = i;
      this.intValues[1] = i2;
      this.intValues[2] = i3;
      this.hasValue = true;
   }

   @Override
   public void handleInt(int i, int i2, int i3, int i4) {
      this.intValues[0] = i;
      this.intValues[1] = i2;
      this.intValues[2] = i3;
      this.intValues[3] = i4;
      this.hasValue = true;
   }

   @Override
   public void handleMatrix4f(Matrix4f matrix4f) {
      this.matrixValue = new Matrix4f(matrix4f);
      this.hasValue = true;
   }

   public void run() {
      // Values are stored here and uploaded to the std140 uniform buffer by ManagedShaderProgram.
   }

   @Override
   public boolean testList(List<PostEffectPass> list) {
      return false;
   }

   @Override
   public boolean testShaderProgram(ShaderProgram shaderProgram) {
      return true;
   }
}
