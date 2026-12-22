package org.phobos.core.net;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.time.Instant;
import java.util.BitSet;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.encryption.NetworkEncryptionUtils.SecureRandomUtil;
import net.minecraft.network.message.LastSeenMessageList;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;

public final class PacketTypeUtils {
   public static Object2IntMap<?> object2IntMap;

   public static void setObject2IntMap(Object2IntMap<?> object2IntMap) {
      PacketTypeUtils.object2IntMap = object2IntMap;
   }

   public static int computePacketType(PacketType<?> packetType) {
      return object2IntMap.getInt(packetType);
   }

   public PacketTypeUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static ChatMessageC2SPacket createChatMessageC2SPacket(ClientPlayerEntity clientPlayerEntity, String text) {
      Instant instant = Instant.now();
      long l = SecureRandomUtil.nextLong();
      return new ChatMessageC2SPacket(text, instant, l, null, new LastSeenMessageList.Acknowledgment(0, new BitSet(), (byte)0));
   }
}
