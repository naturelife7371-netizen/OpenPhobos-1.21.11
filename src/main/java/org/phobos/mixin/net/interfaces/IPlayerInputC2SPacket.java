package org.phobos.mixin.net.interfaces;

import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerInputC2SPacket.class)
public interface IPlayerInputC2SPacket {
   @Mutable
   @Accessor("input")
   void setInput(PlayerInput var1);
}
