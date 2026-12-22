package org.phobos.core.util;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.phobos.mixin.net.interfaces.IPlayerPositionLookS2CPacket;

public final class LookPacketUtils {
   public static void setYaw(PlayerPositionLookS2CPacket packet, float yaw) {
      IPlayerPositionLookS2CPacket accessor = (IPlayerPositionLookS2CPacket)(Object)packet;
      accessor.setChange(accessor.getChange().withRotation(yaw, accessor.getChange().pitch()));
   }

   public static void setPitch(PlayerPositionLookS2CPacket packet, float pitch) {
      IPlayerPositionLookS2CPacket accessor = (IPlayerPositionLookS2CPacket)(Object)packet;
      accessor.setChange(accessor.getChange().withRotation(accessor.getChange().yaw(), pitch));
   }

   private LookPacketUtils() {
   }
}
