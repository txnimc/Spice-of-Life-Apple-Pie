package com.tarinoita.solsweetpotato.mixin;

import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    // first, so that the health that is copied next fits
    @Inject(method = "restoreFrom", at = @At("HEAD"))
    private void solapplepie$respawn(ServerPlayer old, boolean alive, CallbackInfo ci) {
        FoodTracker.onRespawn((ServerPlayer) (Object) this, old, alive);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void solapplepie$tick(CallbackInfo ci) {
        FoodTracker.onTick((ServerPlayer) (Object) this);
    }
}
