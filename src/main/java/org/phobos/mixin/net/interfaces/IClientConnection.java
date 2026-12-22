package org.phobos.mixin.net.interfaces;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientConnection.class)
public interface IClientConnection {
   @Invoker("sendInternal")
   void invokeSendInternal(Packet<?> var1, @Nullable ChannelFutureListener var2, boolean var3);
}
