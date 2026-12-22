package org.phobos.module.player;

import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.PlayerInput;
import org.phobos.core.PhobosClient;
import org.phobos.core.module.Categories;
import org.phobos.event.SneakPlayerTickListener;
import org.phobos.event.SneakTickListener;
import org.phobos.module.Module;

public class SneakModule extends Module {
   public void handleClientPlayerEntity4(ClientPlayerEntity clientPlayerEntity) {
      this.handleClientPlayerEntity2(clientPlayerEntity, () -> createPlayerInputPacket(clientPlayerEntity, false));
   }

   public void handleClientPlayerEntity(ClientPlayerEntity clientPlayerEntity) {
      this.handleClientPlayerEntity2(clientPlayerEntity, () -> createPlayerInputPacket(clientPlayerEntity, true));
   }

   private static Packet<?> createPlayerInputPacket(ClientPlayerEntity clientPlayerEntity, boolean sneaking) {
      PlayerInput playerInput = clientPlayerEntity.input.playerInput;
      return new PlayerInputC2SPacket(
         new PlayerInput(
            playerInput.forward(),
            playerInput.backward(),
            playerInput.left(),
            playerInput.right(),
            playerInput.jump(),
            sneaking,
            playerInput.sprint()
         )
      );
   }

   public void handleClientPlayerEntity2(ClientPlayerEntity clientPlayerEntity, Supplier<Packet<?>> supplier) {
      if (clientPlayerEntity != null) {
         clientPlayerEntity.networkHandler.sendPacket(supplier.get());
      }
   }

   @Override
   public void run4() {
      this.handleClientPlayerEntity4(mc.player);
   }

   public SneakModule(PhobosClient phobosClient) {
      super(phobosClient, "Sneak", Categories.player, "Makes you appear sneaking to others");
      this.handleListener(new SneakPlayerTickListener(this));
      this.handleListener(new SneakTickListener(this));
   }
}
