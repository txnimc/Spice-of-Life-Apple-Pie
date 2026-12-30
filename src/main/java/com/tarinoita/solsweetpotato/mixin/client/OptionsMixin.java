package com.tarinoita.solsweetpotato.mixin.client;

import com.tarinoita.solsweetpotato.client.Keys;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the key to the game's list before the options are read, so its binding is saved and loaded like any other. */
@Mixin(Options.class)
public abstract class OptionsMixin {
    @Mutable
    @Final
    @Shadow
    public KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void solapplepie$addKey(CallbackInfo ci) {
        for (KeyMapping key : keyMappings) if (key == Keys.OPEN_FOOD_BOOK) return;
        keyMappings = Arrays.copyOf(keyMappings, keyMappings.length + 1);
        keyMappings[keyMappings.length - 1] = Keys.OPEN_FOOD_BOOK;
    }
}
