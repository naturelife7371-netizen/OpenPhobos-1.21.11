package org.earthhack.ducks;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public interface IPlayerInteractEntityC2SPacket {
   Entity entity();

   void setEntity(Entity var1);

   boolean attack();

   void setAttack(boolean var1);

   int getEntityId();

   default Entity getEntityById(World world) {
      return world.getEntityById(this.getEntityId());
   }
}
