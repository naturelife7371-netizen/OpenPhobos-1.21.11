package org.phobos.core.entity;

import java.util.List;
import java.util.TreeSet;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

public final class EntityPositionUtils {
   public static Vec3d resolveVec3d(Entity entity, Vec3d vec3d, float f) {
      Box box3 = entity.getBoundingBox();
      World world = entity.getEntityWorld();
      List<VoxelShape> list2 = world.getEntityCollisions(entity, box3.stretch(vec3d));
      Vec3d vec3d3 = vec3d.lengthSquared() == 0.0 ? vec3d : Entity.adjustMovementForCollisions(entity, vec3d, box3, world, list2);
      boolean flag = vec3d.x != vec3d3.x;
      boolean flag2 = vec3d.y != vec3d3.y;
      boolean flag3 = vec3d.z != vec3d3.z;
      boolean flag4 = flag2 && vec3d.y < 0.0;
      if (f > 0.0F && (flag4 || entity.isOnGround()) && (flag || flag3)) {
         Box box = flag4 ? box3.offset(0.0, vec3d3.y, 0.0) : box3;
         Box box2 = box.stretch(vec3d.x, f, vec3d.z);
         if (!flag4) {
            box2 = box2.stretch(0.0, -1.0E-5F, 0.0);
         }

         List<VoxelShape> list = Entity.findCollisions(entity, world, box2);
         float f3 = (float)vec3d3.y;
         float[] floats = collectStepHeights(box, list, f, f3);

         for (float f2 : floats) {
            Vec3d vec3d2 = adjustMovementForCollisions(new Vec3d(vec3d.x, f2, vec3d.z), box, list);
            if (vec3d2.horizontalLengthSquared() > vec3d3.horizontalLengthSquared()) {
               double d = box3.minY - box.minY;
               return vec3d2.add(0.0, -d, 0.0);
            }
         }
      }

      return vec3d3;
   }

   private static float[] collectStepHeights(Box collisionBox, List<VoxelShape> collisions, float f, float stepHeight) {
      TreeSet<Float> treeSet = new TreeSet<>();

      for (VoxelShape voxelShape : collisions) {
         for (double d : voxelShape.getPointPositions(Direction.Axis.Y)) {
            float g = (float)(d - collisionBox.minY);
            if (!(g < 0.0F) && g != stepHeight) {
               if (g > f) {
                  break;
               }

               treeSet.add(g);
            }
         }
      }

      float[] fs = new float[treeSet.size()];
      int i = 0;

      for (float g : treeSet) {
         fs[i++] = g;
      }

      return fs;
   }

   private static Vec3d adjustMovementForCollisions(Vec3d movement, Box entityBoundingBox, List<VoxelShape> collisions) {
      if (collisions.isEmpty()) {
         return movement;
      } else {
         Vec3d vec3d = Vec3d.ZERO;

         for (Direction.Axis axis : Direction.getCollisionOrder(movement)) {
            double d = movement.getComponentAlongAxis(axis);
            if (d != 0.0) {
               double e = VoxelShapes.calculateMaxOffset(axis, entityBoundingBox.offset(vec3d), collisions, d);
               vec3d = vec3d.withAxis(axis, e);
            }
         }

         return vec3d;
      }
   }

   public EntityPositionUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
