package org.phobos.mixin.game.render.interfaces;

import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface IGameRenderer {
   @Invoker("renderHand")
   void invokeRenderHand(float tickProgress, boolean sleeping, Matrix4f positionMatrix);
}
