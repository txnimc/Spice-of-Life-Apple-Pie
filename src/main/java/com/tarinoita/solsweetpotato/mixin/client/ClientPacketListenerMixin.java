package com.tarinoita.solsweetpotato.mixin.client;

import com.tarinoita.solsweetpotato.tracking.FoodList;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    /** Another world: nothing eaten until the server says so. */
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void solapplepie$newServer(ClientboundLoginPacket packet, CallbackInfo ci) {
        FoodList.CLIENT.clearFood();
        FoodList.CLIENT.resetFoodsEaten();
    }
}
