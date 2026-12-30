package com.tarinoita.solsweetpotato.mixin;

import com.tarinoita.solsweetpotato.ConfigHandler;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "loadLevel", at = @At("HEAD"))
    private void solapplepie$readConfig(CallbackInfo ci) {
        ConfigHandler.onServerStart((MinecraftServer) (Object) this);
    }

    // /reload
    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void solapplepie$readConfigAgain(Collection<String> packs, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        ConfigHandler.reload((MinecraftServer) (Object) this);
    }
}
